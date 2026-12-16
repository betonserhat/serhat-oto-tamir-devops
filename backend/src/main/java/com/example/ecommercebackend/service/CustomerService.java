package com.example.ecommercebackend.service;

import com.example.ecommercebackend.anotation.NotNullParam;
import com.example.ecommercebackend.builder.CustomerBuilder;
import com.example.ecommercebackend.config.EncryptionUtils;
import com.example.ecommercebackend.dto.AddressApiDto;
import com.example.ecommercebackend.dto.AddressCreateDto;
import com.example.ecommercebackend.dto.AddressDetailDto;
import com.example.ecommercebackend.dto.*;
import com.example.ecommercebackend.entity.Card;
import com.example.ecommercebackend.entity.Order;
import com.example.ecommercebackend.entity.Product;
import com.example.ecommercebackend.entity.Sell;
import com.example.ecommercebackend.entity.*;
import com.example.ecommercebackend.exception.BadRequestException;
import com.example.ecommercebackend.exception.ExceptionMessage;
import com.example.ecommercebackend.exception.NotFoundException;
import com.example.ecommercebackend.exception.ResourceAlreadyExistException;
import com.example.ecommercebackend.repository.CardRepository;
import com.example.ecommercebackend.repository.CustomerRepository;
import com.example.ecommercebackend.service.OrderService;
import com.example.ecommercebackend.service.MemoryStoreService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class CustomerService {


    private final CustomerRepository customerRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;
    private final CustomerBuilder customerBuilder;
    private final AddressService addressService;
    private final MemoryStoreService memoryStoreService;
    private final OrderService orderService;

    public CustomerService(CustomerRepository customerRepository, UserService userService, PasswordEncoder passwordEncoder, RoleService roleService, CustomerBuilder customerBuilder, AddressService addressService, MemoryStoreService memoryStoreService, OrderService orderService) {
        this.customerRepository = customerRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.roleService = roleService;
        this.customerBuilder = customerBuilder;
        this.addressService = addressService;
        this.memoryStoreService = memoryStoreService;
        this.orderService = orderService;
    }

    public Customer findByUsername(String username) {
        return customerRepository.findByUsername(username).orElseThrow(()-> new NotFoundException("Customer "+ExceptionMessage.NOT_FOUND.getMessage()));
    }

    public Optional<Customer> findByUsernameNull(String username) {
        return customerRepository.findByUsername(username);
    }


    public Customer createCustomer(CustomerCreateDto customerCreateDto){
        if (customerRepository.findByUsername(customerCreateDto.getUsername()).isPresent())
            throw new ResourceAlreadyExistException("Bu kullanıcı e postası kullanılmaktadır!");

        User user = userService.getUserByUsernameOrNull(customerCreateDto.getUsername());

        if (!customerCreateDto.getPassword().equals(customerCreateDto.getRePassword()))
            throw new BadRequestException(ExceptionMessage.PASSWORD_NOT_MATCHES.getMessage());

        Set<Role> roles = new HashSet<>();

        roles.add(roleService.findByRoleName("CUSTOMER"));

        String hashPassword = passwordEncoder.encode(customerCreateDto.getPassword());


        if (user == null) {

            Customer customer = customerBuilder.customerCreateDtoToCustomer(customerCreateDto,hashPassword,roles);
            Customer save = customerRepository.save(customer);

            Card card = new Card(save);
            save.setCard(card);




            return customerRepository.save(save);
        }else {
            if (user instanceof Guest guest){
                Customer customer = customerBuilder.customerCreateDtoToCustomer(customerCreateDto,hashPassword,roles);

                List<Order> guestOrders = orderService.changeSuccessGuestNull(guest);
                userService.deleteUser(guest);

                Customer save = customerRepository.save(customer);
                orderService.changeSuccessCustomerOrder(save,guestOrders);

                Card card = new Card(save);
                save.setCard(card);
                Customer save1 = customerRepository.save(save);


                return customerRepository.save(save1);
            }else
                throw new ResourceAlreadyExistException("Bu e posta kullanılmaktadır");
        }
    }


    public Customer save(Customer customer) {
        return customerRepository.save(customer);
    }




    @Transactional
    public AddressDetailDto createAddress(AddressCreateDto addressCreateDto) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof Customer customer){
            Customer customer1 = findByUsername(customer.getUsername());
            if (addressCreateDto.getTitle() == null || addressCreateDto.getTitle().isBlank()) {
                addressCreateDto.setTitle(nextAddressTitle(customer1));
            }
            String newTitle = addressCreateDto.getTitle().trim().toLowerCase();
            boolean titleExists = customer1.getAddresses().stream()
                    .anyMatch(address -> address.getTitle() != null &&
                            address.getTitle().trim().equalsIgnoreCase(newTitle));
            if (titleExists)
                throw new ResourceAlreadyExistException("Address "+ExceptionMessage.ALREADY_EXISTS.getMessage());
            Address address = addressService.createAddress(addressCreateDto,true);
            customer1.getAddresses().add(address);
            customerRepository.save(customer1);

            return new AddressDetailDto(
                    address.getId(),
                    address.getTitle(),
                    address.getFirstName(),
                    address.getLastName(),
                    address.getUsername(),
                    address.getCountry().getUpperName(),
                    address.getCountry().getIso(),
                    address.getCity().getName(),
                    address.getCity().getCityCode(),
                    address.getDistrict().getName(),
                    address.getDistrict().getDistrictId(),
                    address.getPostalCode(),
                    address.getPhoneNo(),
                    address.getAddressLine1()
            );
        }else
            throw new BadRequestException("Customer Not Authenticated");
    }

    private String nextAddressTitle(Customer customer) {
        int n = customer.getAddresses().size() + 1;
        String title = "Adres " + n;
        while (true) {
            final String candidate = title;
            boolean exists = customer.getAddresses().stream()
                    .anyMatch(a -> a.getTitle() != null && a.getTitle().equalsIgnoreCase(candidate));
            if (!exists) return title;
            title = "Adres " + (++n);
        }
    }

    public Set<AddressDetailDto> getAddresses(){
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof Customer customer){
            Customer customer1 = findByUsername(customer.getUsername());
            Set<Address> addresses = customer1.getAddresses();
            return addresses.stream().map(x-> {
                return new AddressDetailDto(
                        x.getId(),
                        x.getTitle(),
                        x.getFirstName(),
                        x.getLastName(),
                        x.getUsername(),
                        x.getCountry().getUpperName(),
                        x.getCountry().getIso(),
                        x.getCity().getName(),
                        x.getCity().getCityCode(),
                        x.getDistrict().getName(),
                        x.getDistrict().getDistrictId(),
                        x.getPostalCode(),
                        x.getPhoneNo(),
                        x.getAddressLine1());
            }).collect(Collectors.toSet());
        }else
            throw new BadRequestException("Customer Not Authenticated");

    }

    @Transactional
    public AddressDetailDto updateAddress(Integer addressId, AddressCreateDto addressCreateDto) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof Customer customer){
            Customer customer1 = findByUsername(customer.getUsername());

            Address targetAddress = customer1.getAddresses().stream()
                        .filter(address -> address.getId() == addressId)
                        .findFirst()
                        .orElseThrow(()-> new NotFoundException("Address "+ExceptionMessage.NOT_FOUND.getMessage()));

            customer1.getAddresses().remove(targetAddress);

            if (addressCreateDto.getTitle() == null || addressCreateDto.getTitle().isBlank()) {
                addressCreateDto.setTitle(targetAddress.getTitle());
            }
            String newTitle = addressCreateDto.getTitle().trim().toLowerCase();
            boolean titleExists = customer1.getAddresses().stream()
                        .anyMatch(address -> address.getTitle() != null &&
                                address.getTitle().trim().equalsIgnoreCase(newTitle));
            if (titleExists)
                throw new ResourceAlreadyExistException("Address "+ExceptionMessage.ALREADY_EXISTS.getMessage());
            else
                customer1.getAddresses().add(targetAddress);

            Address updateAddress = addressService.updateAddressById(addressId, addressCreateDto);
            return new AddressDetailDto(
                    updateAddress.getId(),
                    updateAddress.getTitle(),
                    updateAddress.getFirstName(),
                    updateAddress.getLastName(),
                    updateAddress.getUsername(),
                    updateAddress.getCountry().getUpperName(),
                    updateAddress.getCountry().getIso(),
                    updateAddress.getCity().getName(),
                    updateAddress.getCity().getCityCode(),
                    updateAddress.getDistrict().getName(),
                    updateAddress.getDistrict().getDistrictId(),
                    updateAddress.getPostalCode(),
                    updateAddress.getPhoneNo(),
                    updateAddress.getAddressLine1()
            );
        }else
            throw new BadRequestException("Customer Not Authenticated");
    }

    @Transactional
    public String deleteAddress(Integer addressId) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof Customer customer){
            Customer customer1 = findByUsername(customer.getUsername());
            Address address = addressService.findAddressById(addressId);
            boolean removed = customer1.getAddresses().removeIf(a -> a.getId() == address.getId());

            if (removed){
                customerRepository.save(customer1);
                return "address deleted";
            }else
                throw new NotFoundException("Address :"+ExceptionMessage.NOT_FOUND.getMessage());
        }else
            throw new BadRequestException("Customer Not Authenticated");

    }

    public Customer findById(Integer id){
        return customerRepository.findById(id).orElse(null);
    }

    public List<CustomerResponseDto> getAll(CustomerFilterRequestDto customerFilterRequestDto) {
        Sort sort = Sort.unsorted();
        if (customerFilterRequestDto.getSortBy() != null) {
            sort = Sort.by(Sort.Direction.fromString(customerFilterRequestDto.getSortDirection()), customerFilterRequestDto.getSortBy());
        }
        Specification<Customer> customerSpecification = Specification
                        .where(isEnable(customerFilterRequestDto.getEnable()))
                        .and(hasDateBetween(customerFilterRequestDto.getStartDate(),customerFilterRequestDto.getEndDate()));

        return customerRepository.findAll(customerSpecification,sort).stream().map(customerBuilder::customerToCustomerResponseDto).toList();
    }

    @Transactional
    public String updatePassword(@NotNullParam PasswordUpdateDto passwordUpdateDto) {
        if (passwordUpdateDto.getOldPassword().isEmpty() || passwordUpdateDto.getPassword().isEmpty() || passwordUpdateDto.getRePassword().isEmpty())
            throw new BadRequestException("Lütfen tüm dataları doldurunuz");

        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof Customer customer){

            if (!passwordEncoder.matches(passwordUpdateDto.getOldPassword(), customer.getPassword()))
                throw new BadRequestException("Eski Parolanız yanlıştır.");


            if (!passwordUpdateDto.getPassword().equals(passwordUpdateDto.getRePassword()))
                throw new BadRequestException("Parolalarınız eşleşmiyor");

            customer.setPassword(passwordEncoder.encode(passwordUpdateDto.getPassword()));
            customerRepository.save(customer);
            return "Password updated";
        }else
            throw new BadRequestException("Customer Not Authenticated");


    }

    public boolean existByPhoneNo(String phoneNo){
        return customerRepository.existsByPhoneNumber(EncryptionUtils.encrypt(phoneNo));
    }

    @Transactional
    public String updateCustomer(@NotNullParam CustomerUpdateDto customerUpdateDto) {

        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof Customer customer){

            if (customerUpdateDto.getName() != null)
                customer.setFirstName(customerUpdateDto.getName());

            if (customerUpdateDto.getLastName() != null)
                customer.setLastName(customerUpdateDto.getLastName());

            if (customerUpdateDto.getPhoneNumber() != null)
                if (!existByPhoneNo(customerUpdateDto.getPhoneNumber()))
                    customer.setPhoneNumber(customerUpdateDto.getPhoneNumber());

            customerRepository.save(customer);

            return "customer updated";
        }else
            throw new BadRequestException("Customer Not Authenticated");



    }

    public CustomerProfileDto getProfile() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof Customer customer){
            String phone = "";
            if (customer.getPhoneNumber() != null){
                phone = customer.getPhoneNumber();
            }
            return new CustomerProfileDto(customer.getFirstName(),customer.getLastName(),customer.getUsername(),phone);
        }else
            throw new BadRequestException("Customer Not Authenticated");
    }

    public static Specification<Customer> hasDateBetween(Instant start, Instant end) {
        return (Root<Customer> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();
            if (start != null) {
                predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("createdAt"), start));
            }
            if (end != null) {
                predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("createdAt"), end));
            }
            return predicate;
        };
    }

    public List<Customer> getAllBetweenAddress(Instant startDate, Instant endDate) {
        Sort sort = Sort.by(Sort.Direction.ASC, "createdAt");
        Specification<Customer> where = Specification.where(hasDateBetween(startDate, endDate)).and(isEnable(true));
        return customerRepository.findAll(where,sort);
    }

    public Specification<Customer> isEnable(Boolean isEnable) {
        return (Root<Customer> root, CriteriaQuery<?> query, CriteriaBuilder cb) ->
                cb.equal(root.get("enabled"), isEnable);
    }
}
