package com.example.ecommercebackend.controller;

import com.example.ecommercebackend.anotation.RateLimit;
import com.example.ecommercebackend.dto.AddressCreateDto;
import com.example.ecommercebackend.dto.AddressDetailDto;
import com.example.ecommercebackend.dto.*;
import com.example.ecommercebackend.entity.Address;
import com.example.ecommercebackend.entity.Customer;
import com.example.ecommercebackend.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/customer")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @PostMapping
    public ResponseEntity<Customer> createCustomer(@Valid @RequestBody CustomerCreateDto customerCreateDto) {
        return new ResponseEntity<>(customerService.createCustomer(customerCreateDto), HttpStatus.CREATED);
    }




    @RateLimit(limit = 3, duration = 1, unit = TimeUnit.SECONDS)
    @PostMapping("/list")
    public ResponseEntity<List<CustomerResponseDto>> getAll(@RequestBody(required = false)CustomerFilterRequestDto customerFilterRequestDto){
        return new ResponseEntity<>(customerService.getAll(customerFilterRequestDto),HttpStatus.OK);
    }
    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @GetMapping("/profile")
    public ResponseEntity<CustomerProfileDto> getProfile(){
        return new ResponseEntity<>(customerService.getProfile(),HttpStatus.OK);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @PutMapping("/profile")
    public ResponseEntity<String> updateCustomer(@RequestBody(required = false) CustomerUpdateDto customerUpdateDto){
        return new ResponseEntity<>(customerService.updateCustomer(customerUpdateDto),HttpStatus.CREATED);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @PutMapping("/update-password")
    public ResponseEntity<String> updatePassword(@RequestBody(required = false) PasswordUpdateDto passwordUpdateDto){
        return new ResponseEntity<>(customerService.updatePassword(passwordUpdateDto),HttpStatus.CREATED);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @PostMapping("/address")
    public ResponseEntity<AddressDetailDto> createAddress(@RequestBody AddressCreateDto addressCreateDto) {
        return new ResponseEntity<>(customerService.createAddress(addressCreateDto), HttpStatus.CREATED);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @PutMapping("/address")
    public ResponseEntity<AddressDetailDto> updateAddress(@RequestParam Integer addressId,@RequestBody AddressCreateDto addressCreateDto) {
        return new ResponseEntity<>(customerService.updateAddress(addressId,addressCreateDto),HttpStatus.CREATED);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @GetMapping("/address")
    public ResponseEntity<Set<AddressDetailDto>> getAllAddresses() {
        return new ResponseEntity<>(customerService.getAddresses(), HttpStatus.OK);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @DeleteMapping("/address")
    public ResponseEntity<String> deleteAddress(@RequestParam Integer addressId) {
        return new ResponseEntity<>(customerService.deleteAddress(addressId),HttpStatus.OK);
    }











}
