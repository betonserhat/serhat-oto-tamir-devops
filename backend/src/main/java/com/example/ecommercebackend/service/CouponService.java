package com.example.ecommercebackend.service;


import com.example.ecommercebackend.anotation.NotNullParam;
import com.example.ecommercebackend.builder.CouponBuilder;
import com.example.ecommercebackend.dto.CouponAdminResponseDto;
import com.example.ecommercebackend.dto.CouponCreateDto;
import com.example.ecommercebackend.entity.Coupon;
import com.example.ecommercebackend.entity.Product;
import com.example.ecommercebackend.entity.Customer;
import com.example.ecommercebackend.exception.BadRequestException;
import com.example.ecommercebackend.exception.NotFoundException;
import com.example.ecommercebackend.exception.ResourceAlreadyExistException;
import com.example.ecommercebackend.repository.CouponRepository;
import com.example.ecommercebackend.repository.CustomerRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CouponService {
    private final CouponRepository couponRepository;
    private final CustomerRepository customerRepository;
    private final ProductService productService;
    private final CouponBuilder couponBuilder;

    public CouponService(CouponRepository couponRepository, CustomerRepository customerRepository, ProductService productService, CouponBuilder couponBuilder) {
        this.couponRepository = couponRepository;
        this.customerRepository = customerRepository;
        this.productService = productService;
        this.couponBuilder = couponBuilder;
    }

    @Transactional
    public CouponAdminResponseDto createCoupon(@NotNullParam CouponCreateDto couponCreateDto){
        if (existByCode(couponCreateDto.getCode()))
            throw new ResourceAlreadyExistException("Bu kupon kodu kullanılmaktadır.");

        Coupon coupon = new Coupon();
        coupon.setCode(couponCreateDto.getCode());
        coupon.setDescription(couponCreateDto.getDescription());

        if (couponCreateDto.getDiscountType().equalsIgnoreCase("PERCENTAGE")) {
            BigDecimal discountValue = couponCreateDto.getDiscountValue();
            if (discountValue.compareTo(BigDecimal.ZERO) < 0 || discountValue.compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new BadRequestException("Sadece 0-100 arası değer seçebilirsiniz.");
            }else{
                coupon.setDiscountType(Coupon.DiscountType.valueOf(couponCreateDto.getDiscountType()));
                coupon.setDiscountValue(discountValue);
            }

        } else if (couponCreateDto.getDiscountType().equalsIgnoreCase("FIXEDAMOUNT")) {
            BigDecimal discountValue = couponCreateDto.getDiscountValue();
            if (discountValue.compareTo(BigDecimal.ZERO) < 0 ) {
                throw new BadRequestException("Sabit indirim miktarı 0 birimden düşük olamaz");
            }else {
                coupon.setDiscountType(Coupon.DiscountType.valueOf(couponCreateDto.getDiscountType()));
                coupon.setDiscountValue(discountValue);
            }
        } else
            throw new BadRequestException("Geçersiz İndirim tipi! Lütfen PERCENTAGE yada FIXEDAMOUNT seçiniz!");

        if (couponCreateDto.getMinOrderAmountLimit() != null &&
                couponCreateDto.getMaxOrderAmountLimit() != null &&
                couponCreateDto.getMinOrderAmountLimit().compareTo(couponCreateDto.getMaxOrderAmountLimit()) > 0) {
            throw new BadRequestException("Minimum sepet tutarı, maksimumdan büyük olamaz!");
        }

        if (couponCreateDto.getTatalUsageLimit()<=0){
            throw new BadRequestException("toplam kullanım limiti 0 dan yüksek değer olmalıdır");
        }else
            coupon.setTotalUsageLimit(couponCreateDto.getTatalUsageLimit());

        if (couponCreateDto.getMinOrderAmountLimit() != null &&
                couponCreateDto.getMinOrderAmountLimit().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Minimum sepet tutarı 0 dan büyük olmak zorundadır!");
        }else
            coupon.setMinOrderAmountLimit(couponCreateDto.getMinOrderAmountLimit());

        if (couponCreateDto.getMaxOrderAmountLimit() != null &&
                couponCreateDto.getMaxOrderAmountLimit().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Maksimum sepet tutarı 0'dan büyük olmak zorundadır!");
        } else {
            coupon.setMaxOrderAmountLimit(couponCreateDto.getMaxOrderAmountLimit());
        }

        Instant now = Instant.now();
        Instant startDate = couponCreateDto.getStartDate();

        if (startDate.isBefore(now)) {
            startDate = now;
        }

        Instant endDate = couponCreateDto.getEndDate();

        // Bitiş tarihi geçmiş olamaz
        if (endDate.isBefore(now)) {
            throw new BadRequestException("Kuponun bitiş tarihi geçmiş olamaz.");
        }

        // Bitiş tarihi, başlangıç tarihinden önce veya aynı olamaz
        if (!endDate.isAfter(startDate)) {
            throw new BadRequestException("Kuponun bitiş tarihi, başlangıç tarihinden sonra olmalıdır.");
        }

        // Setleme
        coupon.setCouponStartDate(startDate);
        coupon.setCouponEndDate(endDate);
        coupon.setActive(couponCreateDto.getActive());
        Set<Product> products = new HashSet<>();

        coupon.setProductAssigned(couponCreateDto.getProductAssigned());

        if (couponCreateDto.getProductAssigned()){
            if (couponCreateDto.getProductIds() != null && !couponCreateDto.getProductIds().isEmpty()){
                for (Integer productId : couponCreateDto.getProductIds()){
                    Product product = productService.findProductById(productId);
                    products.add(product);
                }
                coupon.setProducts(products);
            }else
                coupon.setProductAssigned(false);

        }else
            coupon.setProductAssigned(false);


        Set<Customer> customers = new HashSet<>();
        if (couponCreateDto.getCustomerAssigned()){
            if (couponCreateDto.getCustomerIds() != null && !couponCreateDto.getCustomerIds().isEmpty()){
                for (Integer customerId : couponCreateDto.getCustomerIds()){
                    customerRepository.findById(customerId).ifPresent(customers::add);
                }
                coupon.setCustomers(customers);
            }else
                coupon.setCustomerAssigned(false);
        }else
            coupon.setCustomerAssigned(false);

        return couponBuilder.couponToCouponAdminResponseDto(couponRepository.save(coupon));
    }

    public CouponAdminResponseDto changeActive(@NotNullParam String code,@NotNullParam Boolean active){
        System.out.println("code: "+code);
        Coupon coupon = findByCode(code);
        coupon.setActive(active);
        return couponBuilder.couponToCouponAdminResponseDto(couponRepository.save(coupon));
    }

    public List<CouponAdminResponseDto> getAll(Integer page, Integer size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable pageable = PageRequest.of(page, size, sort);
        return couponRepository.findAll(pageable).stream().map(couponBuilder::couponToCouponAdminResponseDto).collect(Collectors.toList());
    }

    public Boolean existByCode(String code){
        return couponRepository.existsByCode(code);
    }


    public Specification<Coupon> isActive(Boolean isActive){
        return (Root<Coupon> root,CriteriaQuery<?> query, CriteriaBuilder cb) ->
                cb.equal(root.get("isActive"), isActive);
    }

    public Specification<Coupon> hasCode(String code) {
        return (Root<Coupon> root, CriteriaQuery<?> query, CriteriaBuilder cb) ->
                cb.equal(root.get("code"), code);
    }


    public Coupon findByCodeNull(String code) {
        return couponRepository.findOne(Specification.where(hasCode(code))).orElse(null);
    }

    public Coupon findByCode(String code) {
        return couponRepository.findOne(Specification.where(hasCode(code))).orElseThrow(()-> new NotFoundException("Kupon bulunamadı!"));
    }




}
