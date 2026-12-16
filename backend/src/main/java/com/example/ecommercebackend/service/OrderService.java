package com.example.ecommercebackend.service;

import com.example.ecommercebackend.anotation.NotNullParam;
import com.example.ecommercebackend.builder.OrderBuilder;
import com.example.ecommercebackend.config.EncryptionUtils;
import com.example.ecommercebackend.dto.RefundCreateDto;
import com.example.ecommercebackend.dto.CardResponseDetails;
import com.example.ecommercebackend.dto.*;
import com.example.ecommercebackend.dto.OrderItemRefundDto;
import com.example.ecommercebackend.dto.OrderItemRequestDto;
import com.example.ecommercebackend.dto.OrderItemResponseDto;
import com.example.ecommercebackend.dto.*;
import com.example.ecommercebackend.dto.AddressOrderCreateDto;
import com.example.ecommercebackend.entity.Merchant;
import com.example.ecommercebackend.entity.Payment;
import com.example.ecommercebackend.entity.Card;
import com.example.ecommercebackend.entity.CardItem;
import com.example.ecommercebackend.entity.CorporateInvoice;
import com.example.ecommercebackend.entity.IndividualInvoice;
import com.example.ecommercebackend.entity.Invoice;
import com.example.ecommercebackend.entity.Order;
import com.example.ecommercebackend.entity.OrderItem;
import com.example.ecommercebackend.entity.OrderPackage;
import com.example.ecommercebackend.entity.OrderStatus;
import com.example.ecommercebackend.entity.Coupon;
import com.example.ecommercebackend.entity.CustomerCoupon;
import com.example.ecommercebackend.entity.Product;
import com.example.ecommercebackend.entity.ProductTemplate;
import com.example.ecommercebackend.entity.Address;
import com.example.ecommercebackend.entity.Customer;
import com.example.ecommercebackend.entity.Guest;
import com.example.ecommercebackend.entity.User;
import com.example.ecommercebackend.exception.BadRequestException;
import com.example.ecommercebackend.exception.ExceptionMessage;
import com.example.ecommercebackend.exception.NotFoundException;
import com.example.ecommercebackend.exception.ResourceAlreadyExistException;
import com.example.ecommercebackend.repository.OrderRepository;
import com.example.ecommercebackend.repository.CustomerRepository;
import com.example.ecommercebackend.service.InvoiceService;
import com.example.ecommercebackend.service.MerchantService;
import com.example.ecommercebackend.service.CouponService;
import com.example.ecommercebackend.service.CustomerCouponService;
import com.example.ecommercebackend.service.ProductService;
import com.example.ecommercebackend.service.CountryService;
import com.example.ecommercebackend.service.CityService;
import com.example.ecommercebackend.service.DistrictService;
import com.example.ecommercebackend.service.GuestService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.persistence.criteria.*;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepository;
    private final GuestService guestService;
    private final OrderStatusService orderStatusService;
    private final OrderItemService orderItemService;
    private final ProductService productService;
    private final OrderBuilder orderBuilder;
    private final MerchantService merchantService;
    private final CustomerRepository customerRepository;
    private final InvoiceService invoiceService;
    private final CustomerCouponService customerCouponService;
    private final OrderPackageService orderPackageService;
    private final CouponService couponService;

    @Value("${domain.name}")
    private String domainName;





    public OrderService(OrderRepository orderRepository, GuestService guestService, OrderStatusService orderStatusService, OrderItemService orderItemService, ProductService productService, OrderBuilder orderBuilder, MerchantService merchantService, CustomerRepository customerRepository, InvoiceService invoiceService, CustomerCouponService customerCouponService, OrderPackageService orderPackageService, CouponService couponService) {
        this.orderRepository = orderRepository;
        this.guestService = guestService;
        this.orderStatusService = orderStatusService;
        this.orderItemService = orderItemService;
        this.productService = productService;
        this.orderBuilder = orderBuilder;
        this.merchantService = merchantService;
        this.customerRepository = customerRepository;
        this.invoiceService = invoiceService;
        this.customerCouponService = customerCouponService;
        this.orderPackageService = orderPackageService;
        this.couponService = couponService;
    }

    private Coupon isCouponValidationNew(Coupon coupon,List<CardItem> items,Customer customer) {
        if (!coupon.getActive()){
            System.out.println("Kupon aktif değildir");
            return null;
        }

        if (coupon.getTimesUsed() >= coupon.getTotalUsageLimit()){
            System.out.println("Kuponun Kullanım Limiti Dolmuştur");
            return null;
        }

        Instant now = Instant.now();

        if (coupon.getCouponStartDate() != null && now.isBefore(coupon.getCouponStartDate())) {
            System.out.println("Kupon henüz geçerli değildir!");
            return null;
        }

        if (coupon.getCouponEndDate() != null && now.isAfter(coupon.getCouponEndDate())) {
            System.out.println("Kuponun geçerlilik süresi sona ermiştir!");
            return null;
        }

        if (coupon.getProductAssigned()){
            List<Product> couponProducts = new ArrayList<>(coupon.getProducts());
            boolean flag = false;
            for (CardItem item : items) {
                for (Product couponProduct : couponProducts) {
                    if (couponProduct.getId() == item.getProduct().getId()) {
                        flag = true;
                    }
                }
            }
            if (!flag)
                return null;
        }

        CustomerCoupon customerCoupon = customerCouponService.findCouponAndCustomer(coupon,customer);
        if (customerCoupon != null) {
            if (customerCoupon.getUsed())
                throw new ResourceAlreadyExistException("Bu kupon kullanılmıştır!");
        }

        BigDecimal orderPrice = BigDecimal.valueOf(0);

        for (CardItem orderItem : items) {
            BigDecimal discountPrice = orderItem.getProduct().getComparePrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));
            orderPrice = orderPrice.add(discountPrice);
        }


        // orderPrice hesaplandıktan sonra kontroller
        // Minimum sepet tutarı kontrolü
        if (coupon.getMinOrderAmountLimit() != null &&
                orderPrice.compareTo(coupon.getMinOrderAmountLimit()) < 0) {
            return null;
        }

        // Maksimum sepet tutarı kontrolü
        if (coupon.getMaxOrderAmountLimit() != null &&
                orderPrice.compareTo(coupon.getMaxOrderAmountLimit()) > 0) {
            return null;
        }

        return coupon;
    }

    @Transactional
    public Order createOrder(@NotNullParam OrderCreateDto orderCreateDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        OrderStatus orderStatus = orderStatusService.createOrderStatus(OrderStatus.Status.PENDING, OrderStatus.Privacy.PUBLIC,OrderStatus.Color.RED);

        if (authentication.getPrincipal() instanceof Customer customer1) {
            Customer customer = customerRepository.findById(customer1.getId()).get();

            if (customer.getCard().getItems().isEmpty())
                throw new BadRequestException("Lütfen Sepete Ürün Ekleyiniz");

            Coupon coupon = null;

            if (orderCreateDto.getCode() != null && !orderCreateDto.getCode().isEmpty()) {
                System.out.println("kupon kodu: "+ orderCreateDto.getCode());
                coupon = couponService.findByCode(orderCreateDto.getCode());
                System.out.println(coupon.getCode());
            }

            if (coupon != null) {
                coupon = isCouponValidationNew(coupon, customer.getCard().getItems(),customer);
            }

            if (coupon == null) {
                System.out.println("kupon null mı");
                customer.getCard().setCoupon(null);
                customerRepository.save(customer);
            }

            CustomerCoupon customerCoupon;
            if (coupon != null){
                System.out.println(coupon.getCode());
                customerCoupon = customerCouponService.findCouponAndCustomer(coupon, customer);
                if (customerCoupon != null) {
                    if (customerCoupon.getUsed()){
                        customer.getCard().setCoupon(null);
                        customerRepository.save(customer);
                        throw new BadRequestException("Bu kuponun kullanım hakkı bitmiştir!");
                    }
                    customerCoupon.setUpdateAt(Instant.now());
                }else {
                    customerCoupon = new CustomerCoupon(
                            customer,
                            coupon,
                            BigDecimal.ZERO,
                            Instant.now(),
                            Instant.now()
                    );
                }
            }else{
                customerCoupon = null;
            }

            Set<OrderItem> orderItems = createOrderItemWithCustomer(customer.getCard());
            BigDecimal orderPrice = orderPrice(orderItems,coupon);
            TotalProcessDto totalPriceWithCargo = processTotalPrice(orderItems);

            BigDecimal totalTax = calculateTax(totalPriceWithCargo.getSavedOrderItems());
            Invoice invoice = getInvoice(
                    totalPriceWithCargo.getTotalPrice(),
                    totalTax,
                    orderCreateDto);

            Order order = saveOrder(
                    customer,
                    orderCreateDto.getAddress(),
                    totalPriceWithCargo.getSavedOrderItems(),
                    orderStatus,
                    totalPriceWithCargo.getTotalPrice(),
                    orderPrice,
                    invoice,
                    customerCoupon,
                    totalPriceWithCargo.getShippingFee()
            );

            return orderRepository.save(order);

        } else if (authentication.getPrincipal().equals("anonymousUser")) {

            if (orderCreateDto.getOrderItemCreateDtos() == null || orderCreateDto.getOrderItemCreateDtos().isEmpty()){
                throw new BadRequestException("Lütfen sepete ürün ekleyiniz!");
            }

            for (OrderItemCreateDto item : orderCreateDto.getOrderItemCreateDtos()) {
                Product product = productService.findProductById(item.productId());

                if (item.quantity() <= 0) {
                    throw new BadRequestException("Sepette 0 ve altında ürün sayısı bulunamaz");
                }
            }



            if (customerRepository.findByUsername(orderCreateDto.getAddress().username()).isPresent()){
                Customer customer = customerRepository.findByUsername(orderCreateDto.getAddress().username()).get();
                Set<OrderItem> savedOrderItems = createOrderItemWithAnon(orderCreateDto);

                BigDecimal orderPrice = orderPrice(savedOrderItems,null);
                TotalProcessDto totalProcessDto = processTotalPrice(savedOrderItems);
                BigDecimal totalTax = calculateTax(totalProcessDto.getSavedOrderItems());
                Invoice invoice = getInvoice(totalProcessDto.getTotalPrice(),totalTax,orderCreateDto);
                Invoice saveInvoice = invoiceService.save(invoice);
                Order order = saveOrder(customer, orderCreateDto.getAddress(), savedOrderItems, orderStatus, totalProcessDto.getTotalPrice(), orderPrice, saveInvoice,null,totalProcessDto.getShippingFee());
                return orderRepository.save(order);

            }else {
                Guest guest = guestService.findByUsernameOrNull(orderCreateDto.getAddress().username());
                if (guest == null){
                    guest = guestService.save(orderCreateDto.getAddress().firstName(),
                            orderCreateDto.getAddress().lastName(),
                            orderCreateDto.getAddress().phoneNo(),
                            orderCreateDto.getAddress().username(),
                            false,
                            false);
                }

                Set<OrderItem> savedOrderItems = createOrderItemWithAnon(orderCreateDto);
                BigDecimal orderPrice = orderPrice(savedOrderItems,null);
                TotalProcessDto totalProcessDto = processTotalPrice(savedOrderItems);
                BigDecimal totalTax = calculateTax(totalProcessDto.getSavedOrderItems());
                Invoice invoice = getInvoice(totalProcessDto.getTotalPrice(),totalTax,orderCreateDto);
                Invoice saveInvoice = invoiceService.save(invoice);
                Order order = saveOrder(guest, orderCreateDto.getAddress(), savedOrderItems, orderStatus, totalProcessDto.getTotalPrice(), orderPrice, saveInvoice,null,totalProcessDto.getShippingFee());
                return orderRepository.save(order);
            }

        }else{
            throw new BadRequestException("Geçersiz Kullanıcı Tipi!");
        }


    }

//
//        // Authentication nesnesini güvenlik bağlamından alıyoruz
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Object principal = authentication.getPrincipal();
//
//        OrderStatus orderStatus = orderStatusService.createOrderStatus(OrderStatus.Status.PENDING, OrderStatus.Privacy.PUBLIC,OrderStatus.Color.RED);
//        if (principal instanceof Customer customer) {
//            System.out.println("OrderCode: "+ orderCreateDto.getCode());
//
//            Set<OrderItem> savedOrderItems = createOrderItemWithCustomer(customer.getCard());
//
//            CustomerCoupon customerCoupon = null;
//            Coupon coupon = null;
//            if (orderCreateDto.getCode() != null && !orderCreateDto.getCode().isEmpty()) {
//                customerCoupon = customerCouponService.findCouponByCodeAndActive(orderCreateDto.getCode(), customer);
//
//                if (customerCoupon != null) {
//                    if (customerCoupon.getUsed())
//                        throw new ResourceAlreadyExistException("Bu kupon kullanılmıştır!");
//                    customerCoupon = new CustomerCoupon(
//                            customer,
//                            coupon,
//                            BigDecimal.ZERO,
//                            Instant.now(),
//                            Instant.now()
//                    );
//                coupon = couponService.findByCodeNull(orderCreateDto.getCode());
//                customerCoupon.setCoupon(coupon);
//                if (coupon != null) {
//                    isCouponValidation(coupon,savedOrderItems,customer);
//
//            if (customer.getCard().getItems().isEmpty())
//                throw new BadRequestException("Lütfen Sepete Ürün Ekleyiniz");
//
//            BigDecimal orderPrice = orderPrice(savedOrderItems,coupon);
//
//            TotalProcessDto totalPriceDto = processTotalPrice(savedOrderItems);
//
//            BigDecimal totalTax = calculateTax(totalPriceDto.getSavedOrderItems());
//
//            Invoice invoice = getInvoice(totalPriceDto.getTotalPrice(),totalTax,orderCreateDto);
//
//            Invoice saveInvoicce = invoiceService.save(invoice);
//
//            Order order = saveOrder(
//                    customer,
//                    orderCreateDto.getAddress(),
//                    totalPriceDto.getSavedOrderItems(),
//                    orderStatus,
//                    totalPriceDto.getTotalPrice(),
//                    orderPrice,
//                    saveInvoicce,
//                    customerCoupon
//            );
//
//
//        if (authentication instanceof AnonymousAuthenticationToken) {
//            if (orderCreateDto.getOrderItemCreateDtos().isEmpty())
//                throw new BadRequestException("Lütfen Sepete Ürün Ekleyiniz");
//            for (OrderItemCreateDto item : orderCreateDto.getOrderItemCreateDtos()) {
//                if (item.quantity() <= 0) {
//                    throw new BadRequestException("Sepette 0 ve altında ürün sayısı bulunamaz");
//
//            if (customerRepository.findByUsername(orderCreateDto.getAddress().username()).isPresent()){
//                Customer customer = customerRepository.findByUsername(orderCreateDto.getAddress().username()).get();
//                Set<OrderItem> savedOrderItems = createOrderItemWithAnon(orderCreateDto);
//
//                BigDecimal orderPrice = orderPrice(savedOrderItems,null);
//                TotalProcessDto totalProcessDto = processTotalPrice(savedOrderItems);
//                BigDecimal totalTax = calculateTax(totalProcessDto.getSavedOrderItems());
//                Invoice invoice = getInvoice(totalProcessDto.getTotalPrice(),totalTax,orderCreateDto);
//                Invoice saveInvoicce = invoiceService.save(invoice);
//                Order order = saveOrder(customer, orderCreateDto.getAddress(), savedOrderItems, orderStatus, totalProcessDto.getTotalPrice(), orderPrice, saveInvoicce,null);
//
//                Guest guest = guestService.findByUsernameOrNull(orderCreateDto.getAddress().username());
//                if (guest == null){
//                    guest = guestService.save(orderCreateDto.getAddress().firstName(),
//                            orderCreateDto.getAddress().lastName(),
//                            orderCreateDto.getAddress().phoneNo(),
//                            orderCreateDto.getAddress().username(),
//                            false,
//                            false);
//
//                Set<OrderItem> savedOrderItems = createOrderItemWithAnon(orderCreateDto);
//                BigDecimal orderPrice = orderPrice(savedOrderItems,null);
//                TotalProcessDto totalProcessDto = processTotalPrice(savedOrderItems);
//                BigDecimal totalTax = calculateTax(totalProcessDto.getSavedOrderItems());
//                Invoice invoice = getInvoice(totalProcessDto.getTotalPrice(),totalTax,orderCreateDto);
//                Invoice saveInvoicce = invoiceService.save(invoice);
//                Order order = saveOrder(guest, orderCreateDto.getAddress(), savedOrderItems, orderStatus, totalProcessDto.getTotalPrice(), orderPrice, saveInvoicce,null);
//            throw new BadRequestException("Geçersiz Kullanıcı");

    private BigDecimal calculateTax(Set<OrderItem> savedOrderItems) {
        BigDecimal totalTaxAmount = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItem item : savedOrderItems) {
            BigDecimal price = item.getDiscountPrice();
            Integer quantity = item.getQuantity();
            BigDecimal taxRate = item.getProduct().getTaxRate();

            if (taxRate == null) {
                taxRate = BigDecimal.ZERO;
            }

            BigDecimal itemTotal = price.multiply(BigDecimal.valueOf(quantity));
            BigDecimal itemTax = itemTotal.multiply(taxRate);

            totalAmount = totalAmount.add(itemTotal);
            totalTaxAmount = totalTaxAmount.add(itemTax);
        }

        if (totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO; // Bölme hatasını önler
        }

        return totalTaxAmount.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
    }

    public BigDecimal orderPrice(Set<OrderItem> orderItems,Coupon coupon) {
        BigDecimal orderPrice = BigDecimal.valueOf(0);

        if (coupon != null) {
            if (coupon.getDiscountType().equals(Coupon.DiscountType.PERCENTAGE)) {
                BigDecimal discountValue = coupon.getDiscountValue(); // Örneğin %10 ise 10 gelir
                System.out.println("kupon 3");
                if (discountValue == null) {
                    throw new BadRequestException("İndirim yüzdesi belirtilmemiş!");
                }
                System.out.println("kupon 4");
                for (OrderItem orderItem : orderItems) {

                    if (coupon.getProductAssigned()){
                        boolean isProductInCoupon = coupon.getProducts().stream()
                                .anyMatch(product -> product.equals(orderItem.getProduct()));

                        if (isProductInCoupon) {
                            System.out.println("fiçeride");
                            BigDecimal substractDiscountPrice =  orderItem.getPrice().multiply(discountValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                            System.out.println("substractDiscountPrice: "+substractDiscountPrice);
                            BigDecimal discountPrice = orderItem.getPrice().subtract(substractDiscountPrice);
                            orderPrice = orderPrice.add(discountPrice);
                            System.out.println("orderprice: "+ orderPrice);
                            orderItem.setDiscountPrice(discountPrice);
                            orderItem.setSubstractDiscountPrice(substractDiscountPrice);
                        } else {
                            orderPrice = orderPrice.add(orderItem.getPrice());
                            orderItem.setDiscountPrice(orderItem.getPrice());
                            orderItem.setSubstractDiscountPrice(BigDecimal.ZERO);
                        }
                    }else{
                        System.out.println("fiçeride");
                        BigDecimal substractDiscountPrice =orderItem.getPrice().multiply(discountValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                        BigDecimal discountPrice = orderItem.getPrice().subtract(substractDiscountPrice);
                        orderPrice = orderPrice.add(discountPrice);
                        System.out.println("orderprice: "+ orderPrice);
                        orderItem.setDiscountPrice(discountPrice);
                        orderItem.setSubstractDiscountPrice(substractDiscountPrice);
                    }
                }

                return orderPrice;

            } else if (coupon.getDiscountType().equals(Coupon.DiscountType.FIXEDAMOUNT)) {
                BigDecimal discountValue = coupon.getDiscountValue();

                if (discountValue == null) {
                    throw new BadRequestException("İndirim Miktarı belirtilmemiştir!");
                }

                if (coupon.getProductAssigned()) {
                    int orderItemSize = 0;
                    for(OrderItem orderItem : orderItems) {
                        if (coupon.getProducts().contains(orderItem.getProduct())) {
                            orderItemSize +=1;
                        }
                    }
                    BigDecimal substract = coupon.getDiscountValue()
                            .divide(BigDecimal.valueOf(orderItemSize), 2, RoundingMode.HALF_UP);

                    for (OrderItem orderItem: orderItems) {
                        if (coupon.getProducts().contains(orderItem.getProduct())) {
                            BigDecimal discountPrice = orderItem.getPrice().subtract(substract);
                            orderPrice = orderPrice.add(discountPrice);
                            orderItem.setDiscountPrice(discountPrice);
                            orderItem.setSubstractDiscountPrice(substract);
                        }else{
                            orderPrice = orderPrice.add(orderItem.getPrice());
                            orderItem.setDiscountPrice(orderItem.getPrice());
                            orderItem.setSubstractDiscountPrice(BigDecimal.ZERO);
                        }
                    }
                }else{
                    int orderItemSize = orderItems.size();

                    BigDecimal substract = coupon.getDiscountValue()
                            .divide(BigDecimal.valueOf(orderItemSize), 2, RoundingMode.HALF_UP);

                    for (OrderItem orderItem: orderItems) {
                        BigDecimal discountPrice = orderItem.getPrice().subtract(substract);
                        orderPrice = orderPrice.add(discountPrice);
                        orderItem.setDiscountPrice(discountPrice);
                        orderItem.setSubstractDiscountPrice(substract);
                    }
                }

                return orderPrice;

            }else
                throw new BadRequestException("Geçersiz İndirim Tipi");
        }else{
            System.out.println("Kupon yok");
            for (OrderItem orderItem: orderItems) {
                orderPrice = orderPrice.add(orderItem.getPrice());
                orderItem.setDiscountPrice(orderItem.getPrice());
                orderItem.setSubstractDiscountPrice(BigDecimal.ZERO);
            }

            return orderPrice;
        }
    }

    public Set<OrderItem> createOrderItemWithCustomer(Card card) {
        Set<OrderItem> orderItems = new HashSet<>();
        for (CardItem cardItem: card.getItems()){
            BigDecimal orderItemPrice = cardItem.getProduct().getComparePrice().multiply(new BigDecimal(cardItem.getQuantity()));
            OrderItem orderItem = new OrderItem(
                    cardItem.getProduct(),
                    orderItemPrice,
                    cardItem.getQuantity());
            orderItems.add(orderItem);
        }
        return orderItemService.saveOrderItems(orderItems);
    }

    public Set<OrderItem> createOrderItemWithAnon(OrderCreateDto orderCreateDto) {
        Set<OrderItem> orderItems = new HashSet<>();

        for (OrderItemCreateDto orderItemCreateDto: orderCreateDto.getOrderItemCreateDtos()){
            Product product = productService.findProductById(orderItemCreateDto.productId());

            BigDecimal orderItemPrice = product.getComparePrice().multiply(new BigDecimal(orderItemCreateDto.quantity()));
            OrderItem orderItem = new OrderItem(product,orderItemPrice, orderItemCreateDto.quantity());
            orderItems.add(orderItem);
        }

        return orderItemService.saveOrderItems(orderItems);
    }



    public Order saveOrder(User user, AddressOrderCreateDto addressOrderCreateDto, Set<OrderItem> orderItems, OrderStatus orderStatus, BigDecimal totalPrice, BigDecimal orderPrice,Invoice invoice,CustomerCoupon customerCoupon,BigDecimal shippingFee) {
        Order order = new Order(
                user,
                customerCoupon,
                addressOrderCreateDto.firstName(),
                addressOrderCreateDto.lastName(),
                addressOrderCreateDto.username(),
                addressOrderCreateDto.countryName(),
                addressOrderCreateDto.countryIso(),
                addressOrderCreateDto.city(),
                addressOrderCreateDto.cityCode(),
                addressOrderCreateDto.district(),
                addressOrderCreateDto.districtId(),
                addressOrderCreateDto.addressLine1(),
                addressOrderCreateDto.postalCode(),
                addressOrderCreateDto.phoneNo(),
                orderItems,
                orderStatus,
                totalPrice,
                orderPrice,
                shippingFee,
                orderItems.stream()
                        .map(OrderItem::getSubstractDiscountPrice)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                invoice
        );
        order.setPayments(null);
        order.setCity(addressOrderCreateDto.city());
        order.setDistrict(addressOrderCreateDto.district());
        order.setCountryName(addressOrderCreateDto.countryName());
        return order;

    }

    public Invoice getInvoice(BigDecimal totalPrice,BigDecimal totalTax,OrderCreateDto orderCreateDto){
        Invoice invoice;
        if (Invoice.InvoiceType.CORPORATE == Invoice.InvoiceType.valueOf(orderCreateDto.getInvoiceType())){
            if (orderCreateDto.getDiffAddress()){
                if (orderCreateDto.getCorporateInvoice()!= null){
                    return new CorporateInvoice(
                            null,
                            totalPrice,
                            totalTax,
                            Invoice.InvoiceType.CORPORATE,
                            orderCreateDto.getInvoiceAddress().firstName(),
                            orderCreateDto.getInvoiceAddress().lastName(),
                            orderCreateDto.getInvoiceAddress().username(),
                            orderCreateDto.getInvoiceAddress().countryName(),
                            orderCreateDto.getInvoiceAddress().city(),
                            orderCreateDto.getInvoiceAddress().cityCode(),
                            orderCreateDto.getInvoiceAddress().district(),
                            orderCreateDto.getInvoiceAddress().districtId(),
                            orderCreateDto.getInvoiceAddress().addressLine1(),
                            orderCreateDto.getInvoiceAddress().postalCode(),
                            orderCreateDto.getInvoiceAddress().phoneNo(),
                            orderCreateDto.getCorporateInvoice().companyName(),
                            orderCreateDto.getCorporateInvoice().taxNumber(),
                            orderCreateDto.getCorporateInvoice().taxOffice());
                }else
                    throw new BadRequestException("Farklı address bulunamamaktadır");

            }else{
                return new CorporateInvoice(
                        null,
                        totalPrice,
                        totalTax,
                        Invoice.InvoiceType.CORPORATE,
                        orderCreateDto.getAddress().firstName(),
                        orderCreateDto.getAddress().lastName(),
                        orderCreateDto.getAddress().username(),
                        orderCreateDto.getAddress().countryName(),
                        orderCreateDto.getAddress().city(),
                        orderCreateDto.getAddress().cityCode(),
                        orderCreateDto.getAddress().district(),
                        orderCreateDto.getAddress().districtId(),
                        orderCreateDto.getAddress().addressLine1(),
                        orderCreateDto.getAddress().postalCode(),
                        orderCreateDto.getAddress().phoneNo(),
                        orderCreateDto.getCorporateInvoice().companyName(),
                        orderCreateDto.getCorporateInvoice().taxNumber(),
                        orderCreateDto.getCorporateInvoice().taxOffice());
            }

        } else if (Invoice.InvoiceType.INDIVIDUAL == Invoice.InvoiceType.valueOf(orderCreateDto.getInvoiceType())) {
            if (orderCreateDto.getDiffAddress()){
                if (orderCreateDto.getInvoiceAddress() != null){
                    return new IndividualInvoice(
                            null,
                            totalPrice,
                            totalTax,
                            Invoice.InvoiceType.INDIVIDUAL,
                            orderCreateDto.getInvoiceAddress().firstName(),
                            orderCreateDto.getInvoiceAddress().lastName(),
                            orderCreateDto.getInvoiceAddress().username(),
                            orderCreateDto.getInvoiceAddress().countryName(),
                            orderCreateDto.getInvoiceAddress().city(),
                            orderCreateDto.getInvoiceAddress().cityCode(),
                            orderCreateDto.getInvoiceAddress().district(),
                            orderCreateDto.getInvoiceAddress().districtId(),
                            orderCreateDto.getInvoiceAddress().addressLine1(),
                            orderCreateDto.getInvoiceAddress().postalCode(),
                            orderCreateDto.getInvoiceAddress().phoneNo());
                }else
                    throw new BadRequestException("Farklı address bulunamamaktadır");
            }else{
                return new IndividualInvoice(
                        null,
                        totalPrice,
                        totalTax,
                        Invoice.InvoiceType.INDIVIDUAL,
                        orderCreateDto.getAddress().firstName(),
                        orderCreateDto.getAddress().lastName(),
                        orderCreateDto.getAddress().username(),
                        orderCreateDto.getAddress().countryName(),
                        orderCreateDto.getAddress().city(),
                        orderCreateDto.getAddress().cityCode(),
                        orderCreateDto.getAddress().district(),
                        orderCreateDto.getAddress().districtId(),
                        orderCreateDto.getAddress().addressLine1(),
                        orderCreateDto.getAddress().postalCode(),
                        orderCreateDto.getAddress().phoneNo());
            }
        }else
            throw new BadRequestException("Geçersiz Fatura Tipi");
    }





    private TotalProcessDto processTotalPrice(Set<OrderItem> savedOrderItems) {
        Merchant merchant = merchantService.getMerchant();
        BigDecimal kargoPrice = merchant.getShippingFee();
        System.out.println("******************** kargoprice: "+ kargoPrice);
        BigDecimal minPrice = merchant.getMinOrderAmount();
        BigDecimal totalPrice = BigDecimal.valueOf(0);

        //Set<OrderItem> newOrderItems = new HashSet<>();
        for (OrderItem orderItem: savedOrderItems) {
            totalPrice = totalPrice.add(orderItem.getDiscountPrice());
        }
        if (totalPrice.compareTo(minPrice) < 0) {
            totalPrice = totalPrice.add(kargoPrice);
        }else{
            kargoPrice = BigDecimal.ZERO;
        }
        return new TotalProcessDto(totalPrice,savedOrderItems,kargoPrice);
    }



    public Order findByOrderCode(String orderCode) {
        return orderRepository.findByOrderCode(orderCode).orElseThrow(()-> new NotFoundException("Order "+ ExceptionMessage.NOT_FOUND.getMessage()));
    }

    public OrderStatus updateOrderStatus(OrderStatus orderStatus) {
        return orderStatusService.updateOrderStatus(orderStatus);
    }

    public Order save(Order order) {
        return orderRepository.save(order);
    }

    public List<OrderDetailDto> filterOrder(OrderFilterRequest orderFilterRequest, int page, int size) {
        Sort sort = Sort.unsorted();
        if (orderFilterRequest.getSortBy() != null) {
            sort = Sort.by(Sort.Direction.fromString(orderFilterRequest.getSortDirection()), orderFilterRequest.getSortBy());
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        return orderRepository.findAll(filterOrders(orderFilterRequest.getOrderStatus(),orderFilterRequest.getOrderPackageStatusCode(),orderFilterRequest.getPaymentStatus(),orderFilterRequest.getRefundOrder()),pageable).stream().map(orderBuilder::orderToOrderDetailDto).collect(Collectors.toList());
    }

    public List<Order> filterGuestSuccessOrder(User user){
        Sort sort = Sort.by(Sort.Direction.DESC,"id");
        Specification<Order> specification = filterGuestSuccessOrders(user);
        return orderRepository.findAll(specification,sort);
    }

    private Specification<Order> filterOrders(OrderStatus.Status status, OrderPackage.OrderPackageStatusCode orderPackageStatusCode, Payment.PaymentStatus paymentStatus,Boolean refundOrder) {
        Specification<Order> spec = Specification.where(null);

        if (refundOrder != null && refundOrder) {
            spec = spec.and(hasRefundOrder());
        }else {
            if (status != null && status.equals(OrderStatus.Status.CANCEL)) {
                spec = spec.and(hasStatus(OrderStatus.Status.CANCEL));
            }else{
                spec = spec.and(hasStatus(status));

                if (orderPackageStatusCode != null) {
                    spec = spec.and(hasStatusCode(orderPackageStatusCode));
                } else {
                    spec = spec.and(hasNullStatusCode());
                }

                if (paymentStatus != null) {
                    spec = spec.and(hasPaymentStatus(paymentStatus));
                } else {
                    spec = spec.and(hasNullPaymentStatus());
                }
            }

        }

        return spec;
    }

    private Specification<Order> hasRefundOrder() {
        return (root, query, cb) -> {
            // Siparişin orderStatus alanına INNER JOIN yapılıyor
            Join<Order, OrderStatus> statusJoin = root.join("orderStatus", JoinType.INNER);

            // orderStatus.status IN (REFUNDED, PARTIAL_REFUNDED)

            return statusJoin.get("status").in(
                    OrderStatus.Status.REFUNDED,
                    OrderStatus.Status.PARTIAL_REFUNDED
            ); // cb.or(statusPredicate) yerine direkt predicate dönebiliriz
        };
    }

    private Specification<Order> filterGuestSuccessOrders(User user) {
        return Specification.where(hasStatus(OrderStatus.Status.APPROVED).or(hasStatus(OrderStatus.Status.REFUNDED)).or(hasStatus(OrderStatus.Status.CANCEL))).and(hasUser(user));
    }



    public BigDecimal getTotalPrice(Instant startDate, Instant endDate) {
        return orderRepository.findSuccessTotalPriceBetweenDates(OrderStatus.Status.APPROVED,startDate, endDate);
    }


    public List<Order> changeSuccessGuestNull(Guest guest) {
        Specification<Order> getGuestSuccessOrder = Specification.where(hasStatus(OrderStatus.Status.APPROVED)).and(hasUser(guest));
        List<Order> all = orderRepository.findAll(getGuestSuccessOrder);
        for (Order order : all) {
            order.setUser(null);
            orderRepository.save(order);
        }
        return all;
    }


    public void changeSuccessCustomerOrder(Customer save, List<Order> guestOrders) {
        for (Order order : guestOrders) {
            order.setUser(save);
            orderRepository.save(order);
        }
    }

    public List<OrderDetailDto> findSuccessOrderByUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof Customer customer) {
            return filterGuestSuccessOrder(customer).stream().map(orderBuilder::orderToOrderDetailDto).collect(Collectors.toList());
        }else
            throw new BadRequestException("User Not Authanticated");

    }

    public List<Order> findSuccessOrderBetweenDates(Instant startDate, Instant endDate) {
        Sort sort = Sort.by(Sort.Direction.DESC,"createdAt");
        Specification<Order> where = Specification
                .where(hasPaymentStatus(Payment.PaymentStatus.SUCCESS)
                        .or(hasPaymentStatus(Payment.PaymentStatus.REFUNDED))
                        .or(hasPaymentStatus(Payment.PaymentStatus.CANCEL)))
                .and(hasDateBetween(startDate, endDate));
        return orderRepository.findAll(where, sort);
    }

    public List<Order> findRefundOrderBetweenDates(Instant startDate, Instant endDate) {
        Sort sort = Sort.by(Sort.Direction.DESC,"createdAt");
        Specification<Order> where = Specification.where(hasRefundPaymentStatus().and(hasDateBetween(startDate, endDate)));
        return orderRepository.findAll(where, sort);
    }

    private Specification<Order> hasPaymentStatus(Payment.PaymentStatus paymentStatus) {
        return (root, query, cb) -> {
            if (paymentStatus == null) {
                return cb.conjunction();
            }

            Join<Order, Payment> paymentJoin = root.join("payments");

            if (paymentStatus == Payment.PaymentStatus.REFUNDED) {
                return paymentJoin.get("paymentStatus").in(
                        Payment.PaymentStatus.REFUNDED,
                        Payment.PaymentStatus.PARTIAL_REFUNDED
                );
            }

            return cb.equal(paymentJoin.get("paymentStatus"), paymentStatus);
        };
    }


    public Specification<Order> hasRefundPaymentStatus() {
        return (root, query, cb) -> {
            Join<Order, Payment> paymentJoin = root.join("payments", JoinType.INNER);
            return paymentJoin.get("paymentStatus").in(
                    Payment.PaymentStatus.REFUNDED,
                    Payment.PaymentStatus.PARTIAL_REFUNDED,
                    Payment.PaymentStatus.CANCEL
            );
        };
    }


    public Specification<Order> hasStatus(OrderStatus.Status status) {
        return (root, query, cb) -> {
            if (status == null) {
                return cb.conjunction(); // filtre uygulanmaz
            }

            Join<Order, OrderStatus> statusJoin = root.join("orderStatus");

            if (status == OrderStatus.Status.REFUNDED) {
                // REFUNDED gelirse hem REFUNDED hem PARTIAL_REFUNDED getir
                return statusJoin.get("status").in(OrderStatus.Status.REFUNDED, OrderStatus.Status.PARTIAL_REFUNDED);
            } else {
                return cb.equal(statusJoin.get("status"), status);
            }
        };
    }

    public Specification<Order> hasRefundStatus() {
        return (root, query, cb) -> {
            Join<Order, OrderStatus> statusJoin = root.join("orderStatus");
            return statusJoin.get("status").in(
                    OrderStatus.Status.REFUNDED,
                    OrderStatus.Status.PARTIAL_REFUNDED
            );
        };
    }


    public Specification<Order> hasStatusCode(OrderPackage.OrderPackageStatusCode orderPackageStatusCode) {
        return (root, query, cb) -> {
            Join<Order, OrderStatus> statusJoin = root.join("orderStatus", JoinType.LEFT);

            if (orderPackageStatusCode == null) {
                // orderPackages ilişkisi boş olanları getir
                return cb.isEmpty(statusJoin.get("orderPackages"));
            }

            // orderPackages içinde statusCode eşleşenleri getir
            Join<OrderStatus, OrderPackage> packageJoin = statusJoin.join("orderPackages", JoinType.LEFT);
            return cb.equal(packageJoin.get("orderPackageStatusCode"), orderPackageStatusCode);
        };
    }

    private Specification<Order> hasNullStatus() {
        return (root, query, cb) -> {
            Join<Order, OrderStatus> statusJoin = root.join("orderStatus", JoinType.LEFT);
            return cb.isNull(statusJoin.get("status"));
        };
    }

    private Specification<Order> hasNullStatusCode() {
        return (root, query, cb) -> {
            Join<Order, OrderStatus> statusJoin = root.join("orderStatus", JoinType.LEFT);
            // OrderStatus'tan OrderPackage ilişkisi
            ListJoin<OrderStatus, OrderPackage> packages = statusJoin.joinList("orderPackages", JoinType.LEFT);
            return cb.isNull(packages.get("orderPackageStatusCode"));
        };
    }

    private Specification<Order> hasNullPaymentStatus() {
        return (root, query, cb) -> {
            Join<Order, Payment> paymentJoin = root.join("payments", JoinType.LEFT);
            return cb.isNull(paymentJoin.get("paymentStatus"));
        };
    }




    public Specification<Order> hasCargoStatus(OrderPackage.CargoStatus cargoStatus) {
        return (root, query, cb) -> {
            if (cargoStatus == null) {
                return cb.conjunction();
            }
            Join<Order, OrderStatus> statusJoin = root.join("orderStatus");
            Join<OrderStatus, OrderPackage> packageJoin = statusJoin.join("orderPackages");
            return cb.equal(packageJoin.get("cargoStatus"), cargoStatus);
        };
    }

    public Specification<Order> hasCargoCompany(OrderPackage.CargoCompany cargoCompany) {
        return (root, query, cb) -> {
            if (cargoCompany == null) {
                return cb.conjunction();
            }
            Join<Order, OrderStatus> statusJoin = root.join("orderStatus");
            Join<OrderStatus, OrderPackage> packageJoin = statusJoin.join("orderPackages");
            return cb.equal(packageJoin.get("cargoCompany"), cargoCompany);
        };
    }



    public Specification<Order> hasUser(User user) {
        return (Root<Order> root,CriteriaQuery<?> query,CriteriaBuilder cb) ->
                user == null ? null : cb.equal(root.get("user"), user);
    }

    public List<OrderDetailDto> getAll() {
        return orderRepository.findAll().stream().map(orderBuilder::orderToOrderDetailDto).collect(Collectors.toList());
    }

    public Specification<Order> hasDateBetween(Instant startDate, Instant endDate) {
        return (Root<Order> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            if (startDate == null && endDate == null) {
                return null;
            }
            if (startDate != null && endDate != null) {
                return cb.between(root.get("createdAt"), startDate, endDate);
            }
            if (startDate != null) {
                return cb.greaterThanOrEqualTo(root.get("createdAt"), startDate);
            }
            return cb.lessThanOrEqualTo(root.get("createdAt"), endDate);
        };
    }


    public OrderDetailDto findOrderDetailByOrderCode(@NotNullParam String orderCode) {
        return orderBuilder.orderToOrderDetailDto(findByOrderCode(orderCode));
    }





    public List<OfferApproveUserDto> cargoManuel(@NotNullParam CargoManuelDesiRequestAdminDto cargoOfferDesiRequestAdminDto) {
        Order order = findByOrderCode(cargoOfferDesiRequestAdminDto.getOrderCode());
        Merchant merchant = merchantService.getMerchant();
        validateAllItemsFullyShipped(order,cargoOfferDesiRequestAdminDto);

        for (CargoManuelDesiRequestAdminDataDto cargoBuyDesiRequestAdminDataDto: cargoOfferDesiRequestAdminDto.getCargoBuyDesiRequestAdminDataDto()){

            String shippingId = cargoOfferDesiRequestAdminDto.getCargoCode();
            OrderPackage orderPackage = new OrderPackage(
                    true,
                    new HashSet<>(order.getOrderItems()),
                    order.getFirstName()+ " " + order.getLastName(),
                    cargoBuyDesiRequestAdminDataDto.getLength(),
                    cargoBuyDesiRequestAdminDataDto.getWidth(),
                    cargoBuyDesiRequestAdminDataDto.getHeight(),
                    cargoBuyDesiRequestAdminDataDto.getWeight(),
                    ProductTemplate.DistanceUnit.valueOf(cargoBuyDesiRequestAdminDataDto.getDistanceUnit()),
                    ProductTemplate.MassUnit.valueOf(cargoBuyDesiRequestAdminDataDto.getMassUnit()),
                    shippingId,
                    "",
                    merchant.getShippingFee(),
                    cargoBuyDesiRequestAdminDataDto.getCargoCompany(),
                    OrderPackage.CargoStatus.package_accepted,
                    shippingId,
                    "manuel-barcode",
                    false,
                    false,
                    false,
                    "Alıcı Şubede"
            );
            orderPackage.setShipmentId(cargoOfferDesiRequestAdminDto.getCargoCode());
            orderPackage.setOrderPackageStatusCode(OrderPackage.OrderPackageStatusCode.TRANSIT);

            order.getOrderStatus().getOrderPackages().add(orderPackage);
        }

        Order saveOrder = orderRepository.save(order);

        return saveOrder.getOrderStatus().getOrderPackages().stream().map(x->{
            return new OfferApproveUserDto(
                    new ShipmentUserDto(
                            String.valueOf(x.getId()),
                            x.getCreateAt().atZone(ZoneId.of("Europe/Istanbul")).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                            x.getUpdateAt().atZone(ZoneId.of("Europe/Istanbul")).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                            false,
                            x.getBarcode(),
                            null,
                            x.getResponsiveLabelURL(),
                            x.getOrderPackageStatusCode().name(),
                            x.getResponsiveLabelURL()
                    )
            );
        }).toList();
    }


    public String cargoManuelRefund(RefundCreateDto refundCreateDto) {
        Order order = findByOrderCode(refundCreateDto.getOrderCode());
        Set<OrderItem> orderItems = order.getOrderItems();
        Set<OrderItem> refundOrderItems = order.getRefundOrderItems();
        Set<OrderItem> refundItems = new HashSet<>();

        if (order.getOrderStatus().getOrderPackages().isEmpty())
            throw new BadRequestException("KArgoya verilmiş herhangi bir sipariş bulunamamaktadır!");


        OrderPackage orderPackage = order.getOrderStatus().getOrderPackages().get(0);
        if(!orderPackage.getManuel())
            throw new BadRequestException("Bu kargo manuel eklenmemiştir!");

        for (OrderItemRefundDto refundDto : refundCreateDto.getOrderItemRefundDtos()) {

            Integer refundOrderItemId = refundDto.orderItemId();
            int refundProductId = refundDto.productId();

            System.out.println("İade talebi kontrol ediliyor -> OrderItemId: " + refundOrderItemId + ", ProductId: " + refundProductId);

            OrderItem matchingOrderItem = null;

            for (OrderItem orderItem : orderItems) {
                System.out.println("Kontrol edilen OrderItem -> Id: " + orderItem.getId()
                        + ", ProductId: " + orderItem.getProduct().getId());

                if (orderItem.getId().equals(refundOrderItemId) &&
                        orderItem.getProduct().getId() == refundProductId) {
                    matchingOrderItem = orderItem;
                    break;
                }
            }

            OrderItem matchingRefundOrderItem = null;

            for (OrderItem refundOrderItem : refundOrderItems) {
                System.out.println("Kontrol edilen OrderItem -> Id: " + refundOrderItem.getId()
                        + ", ProductId: " + refundOrderItem.getProduct().getId());

                if (refundOrderItem.getId().equals(refundOrderItemId) &&
                        refundOrderItem.getProduct().getId() == refundProductId) {
                    matchingRefundOrderItem = refundOrderItem;
                    break;
                }
            }

            if (matchingOrderItem == null) {
                System.err.println("UYARI: Eşleşen OrderItem bulunamadı! İstenen -> OrderItemId: "
                        + refundOrderItemId + ", ProductId: " + refundProductId);
                throw new BadRequestException(
                        "Siparişte bu ürün kalemi bulunmamaktadır! OrderItemId: " +
                                refundOrderItemId + ", ProductId: " + refundProductId
                );
            }else{
                if (matchingRefundOrderItem != null) {
                    if ((matchingOrderItem.getQuantity()-refundDto.quantity()-matchingRefundOrderItem.getQuantity()) < 0)
                        throw new BadRequestException("Siparişte verilen miktardan fazla iade edemezsiniz!");
                }
            }

            System.out.println("Eşleşen OrderItem bulundu -> Id: " + matchingOrderItem.getId()
                    + ", ProductId: " + matchingOrderItem.getProduct().getId());

            if (matchingRefundOrderItem != null) {
                matchingRefundOrderItem.setQuantity(matchingRefundOrderItem.getQuantity()+refundDto.quantity());
                refundItems.add(matchingRefundOrderItem);
            }else{
                OrderItem refundOrderItem = new OrderItem();
                refundOrderItem.setProduct(matchingOrderItem.getProduct());
                refundOrderItem.setQuantity(refundDto.quantity());
                refundOrderItem.setRefund(true);
                refundOrderItem.setPrice(matchingOrderItem.getPrice()
                        .divide(BigDecimal.valueOf(matchingOrderItem.getQuantity()), 2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(refundDto.quantity())));
                refundOrderItem.setDiscountPrice(matchingOrderItem.getDiscountPrice()
                        .divide(BigDecimal.valueOf(matchingOrderItem.getQuantity()), 2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(refundDto.quantity())));

                refundItems.add(refundOrderItem);
            }

        }

        if (refundItems.isEmpty()) {
            throw new BadRequestException("İade Edilecek ürün bulunamamıştır");
        }

        order.setRefundOrderItems(refundItems);
        Order saveOrder = orderRepository.save(order);

        OrderPackage refundOrderPackage = new OrderPackage();
        refundOrderPackage.setManuel(true);
        refundOrderPackage.setLength(orderPackage.getLength());
        refundOrderPackage.setWeight(orderPackage.getWeight());
        refundOrderPackage.setWidth(orderPackage.getWidth());
        refundOrderPackage.setHeight(orderPackage.getHeight());
        refundOrderPackage.setDistanceUnit(orderPackage.getDistanceUnit());
        refundOrderPackage.setMassUnit(orderPackage.getMassUnit());
        refundOrderPackage.setOrderPackageStatusCode(OrderPackage.OrderPackageStatusCode.PRE_TRANSIT);
        refundOrderPackage.setCargoCompany(orderPackage.getCargoCompany());
        refundOrderPackage.setCargoStatus(OrderPackage.CargoStatus.information_received);
        refundOrderPackage.setProductPaymentOnDelivery(orderPackage.getProductPaymentOnDelivery());
        refundOrderPackage.setCreateAt(Instant.now());
        refundOrderPackage.setUpdateAt(Instant.now());

        String refundOrderPackageId = UUID.randomUUID().toString();

        refundOrderPackage.setShipmentId(refundOrderPackageId);
        Set<OrderItem> refundOrderItemed = new HashSet<>(saveOrder.getRefundOrderItems());
        refundOrderPackage.setOrderItems(refundOrderItemed);
        refundOrderPackage.setResponsiveLabelURL("");
        refundOrderPackage.setCargoId(refundOrderPackageId);
        refundOrderPackage.setBarcode("manuel-barcode");
        refundOrderPackage.setCanceled(false);
        refundOrderPackage.setLocation(orderPackage.getLocation());

        OrderPackage saveRefundOrderPackage = orderPackageService.createOrderPackage(refundOrderPackage);
        List<OrderPackage> refundSaveOrderPackage = new ArrayList<>();
        refundSaveOrderPackage.add(saveRefundOrderPackage);
        saveOrder.getOrderStatus().setOrderRefundPackages(refundSaveOrderPackage);

        boolean allProductsFullyRefunded = true;

        for (OrderItem orderItem : saveOrder.getOrderItems()) {
            boolean matched = false;
            for (OrderItem refundOrderItem : saveOrder.getRefundOrderItems()) {
                if (Objects.equals(refundOrderItem.getProduct().getId(), orderItem.getProduct().getId())) {
                    if (Objects.equals(refundOrderItem.getQuantity(), orderItem.getQuantity())) {
                        matched = true;
                        break;
                    }
                }
            }
            if (!matched) {
                allProductsFullyRefunded = false;
                break;
            }
        }

        if (allProductsFullyRefunded){
            saveOrder.getOrderStatus().setStatus(OrderStatus.Status.REFUNDED);
            saveOrder.getOrderStatus().setColor(OrderStatus.Color.BLUE);
        }else{
            saveOrder.getOrderStatus().setStatus(OrderStatus.Status.PARTIAL_REFUNDED);
            saveOrder.getOrderStatus().setColor(OrderStatus.Color.TURQUISE);
        }

        orderRepository.save(saveOrder);

        return "Verilen siparişler başarıyla iade edildi!";
    }

    public String cargoManuelCancel(String orderCode,Integer orderPackageId){
        Order order = findByOrderCode(orderCode);
        OrderPackage orderPackage = order.getOrderStatus().getOrderPackages().stream().filter(x-> orderPackageId == x.getId()).findFirst().orElse(null);

        if (orderPackage == null) {
            order.getOrderStatus().setColor(OrderStatus.Color.RED);
            order.getOrderStatus().setStatus(OrderStatus.Status.CANCEL);
            order.getOrderStatus().setUpdatedAt(Instant.now());
            orderRepository.save(order);
            return "Sipariş iptal edildi!";
        }

        order.getOrderStatus().setColor(OrderStatus.Color.RED);
        order.getOrderStatus().setStatus(OrderStatus.Status.CANCEL);
        order.getOrderStatus().setUpdatedAt(Instant.now());
        orderRepository.save(order);

        orderPackage.setUpdateAt(Instant.now());
        orderPackage.setCanceled(true);
        orderPackage.setCargoStatus(OrderPackage.CargoStatus.cancel);
        orderPackage.setOrderPackageStatusCode(OrderPackage.OrderPackageStatusCode.FAILURE);
        orderPackageService.save(orderPackage);
        return "Kargo iptal edildi";
    }







    /**
     * Siparişteki tüm ürünlerin eksiksiz ve fazlasız şekilde kargoya verildiğini doğrular.
     * Aksi takdirde BadRequestException fırlatır.
     *
     * @param order Sipariş nesnesi
     * @param dto Kargo desi istek DTO'su
     */
    public void validateAllItemsFullyShipped(Order order, CargoManuelDesiRequestAdminDto dto) {
        Map<Integer, Integer> orderItemQuantities = order.getOrderItems().stream()
                .collect(Collectors.toMap(
                        oi -> oi.getProduct().getId(),
                        OrderItem::getQuantity
                ));

        System.out.println("===> Siparişteki ürün miktarları:");
        orderItemQuantities.forEach((id, qty) ->
                System.out.println("Product ID: " + id + ", Ordered Quantity: " + qty));

        Map<Integer, Integer> requestedQuantities = new HashMap<>();

        for (CargoManuelDesiRequestAdminDataDto cargoDto : dto.getCargoBuyDesiRequestAdminDataDto()) {
            for (OrderItemRequestDto itemDto : cargoDto.getOrderItems()) {
                requestedQuantities.merge(
                        itemDto.getProductId(),
                        itemDto.getProductQuantity(),
                        Integer::sum
                );
                System.out.println("===> Kargoya eklenen ürün: Product ID: " + itemDto.getProductId()
                        + ", Quantity: " + itemDto.getProductQuantity());
            }
        }

        System.out.println("===> Toplam kargoya verilen ürün miktarları:");
        requestedQuantities.forEach((id, qty) ->
                System.out.println("Product ID: " + id + ", Total Requested Quantity: " + qty));

        for (Map.Entry<Integer, Integer> entry : orderItemQuantities.entrySet()) {
            Integer productId = entry.getKey();
            int orderedQuantity = entry.getValue();
            int requestedQuantity = requestedQuantities.getOrDefault(productId, -1);

            System.out.println("Kontrol ediliyor: Product ID: " + productId +
                    ", Ordered: " + orderedQuantity + ", Requested: " + requestedQuantity);

            if (requestedQuantity == -1) {
                throw new BadRequestException("Ürün eksik: " + productId + " hiç kargoya verilmemiş.");
            }

            if (orderedQuantity != requestedQuantity) {
                throw new BadRequestException("Ürün miktarı uyuşmuyor (Ürün ID: " + productId +
                        ") — Sipariş: " + orderedQuantity + ", Kargoya verilen: " + requestedQuantity);
            }
        }
    }





    public String cargoCancel(@NotNullParam String orderCode,Integer orderPackageId) {
        Order order = findByOrderCode(orderCode);

        if (orderPackageId == null) {
            order.getOrderStatus().setColor(OrderStatus.Color.RED);
            order.getOrderStatus().setStatus(OrderStatus.Status.CANCEL);
            order.getOrderStatus().setUpdatedAt(Instant.now());
            orderRepository.save(order);
            return "Sipariş iptal edildi!";
        }

        OrderPackage orderPackage = order.getOrderStatus().getOrderPackages().stream().filter(x-> orderPackageId == x.getId()).findFirst().orElse(null);

        if (orderPackage == null) {
            throw new BadRequestException("Siparişin kargosu bulunamadı!");
        }

        order.getOrderStatus().setColor(OrderStatus.Color.RED);
        order.getOrderStatus().setStatus(OrderStatus.Status.CANCEL);
        order.getOrderStatus().setUpdatedAt(Instant.now());
        orderRepository.save(order);

        orderPackage.setUpdateAt(Instant.now());
        orderPackage.setCanceled(true);
        orderPackage.setCargoStatus(OrderPackage.CargoStatus.cancel);
        orderPackage.setOrderPackageStatusCode(OrderPackage.OrderPackageStatusCode.FAILURE);
        orderPackageService.save(orderPackage);
        return "Kargo iptal edildi";
    }


    public List<OrderDetailDto> getAllOrderByUsername(@NotNullParam String username) {
        Sort sort = Sort.by(Sort.Direction.DESC,"id");
        Specification<Order> orderSpecification;
        if (isEmail(username)) {
            orderSpecification = Specification.where(hasEmail(username));
        }else if (isPhoneNumber(username)) {
            orderSpecification = Specification.where(hasPhoneNumber(username));
        }else
            throw new BadRequestException("Bilinmeyen geçersiz bilgi");

        return orderRepository.findAll(orderSpecification,sort).stream().map(orderBuilder::orderToOrderDetailDto).collect(Collectors.toList());
    }

    private Specification<Order> hasPhoneNumber(String username) {
        return (Root<Order> root,CriteriaQuery<?> query,CriteriaBuilder cb) ->
                username == null ? null : cb.equal(root.get("phoneNumber"), username);
    }

    private Specification<Order> hasEmail(String username) {
        return (Root<Order> root,CriteriaQuery<?> query,CriteriaBuilder cb) ->
                username == null ? null : cb.equal(root.get("username"), username);
    }

    private boolean isEmail(String input) {
        return input != null && input.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private boolean isPhoneNumber(String input) {
        return input != null && input.matches("^\\+?[0-9]{10,15}$");
    }




    public List<OrderDetailDto> getAllOrderByUserId(Integer userId) {
        User user = customerRepository.findById(userId).orElseThrow(()-> new NotFoundException("Kullanıcı bulunamadı!"));
        Specification<Order> orderSpecification = Specification.where(hasUser(user));
        Sort sort = Sort.by(Sort.Direction.DESC,"createdAt");
        return orderRepository.findAll(orderSpecification,sort).stream().map(orderBuilder::orderToOrderDetailDto).collect(Collectors.toList());
    }
}
