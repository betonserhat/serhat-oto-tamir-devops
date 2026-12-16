package com.example.ecommercebackend.builder;

import com.example.ecommercebackend.dto.CustomerCreateDto;
import com.example.ecommercebackend.dto.CustomerResponseDto;
import com.example.ecommercebackend.entity.Customer;
import com.example.ecommercebackend.entity.Role;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Set;

@Component
public class CustomerBuilder {
    public Customer customerCreateDtoToCustomer(CustomerCreateDto customerCreateDto, String hashpassword, Set<Role> roles) {
        return new Customer(
                customerCreateDto.getFirstName(),
                customerCreateDto.getLastName(),
                null,
                customerCreateDto.getUsername(),
                hashpassword,
                roles,
                true,
                true
        );
    }

    public CustomerResponseDto customerToCustomerResponseDto(Customer customer) {
        return new CustomerResponseDto(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhoneNumber(),
                customer.getUsername(),
                customer.getCreatedAt().atZone(ZoneId.of("Europe/Istanbul")).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );
    }
}
