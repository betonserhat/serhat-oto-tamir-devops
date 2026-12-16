package com.example.ecommercebackend.builder;

import com.example.ecommercebackend.dto.AdminCreateDto;
import com.example.ecommercebackend.entity.Admin;
import com.example.ecommercebackend.entity.Role;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class AdminBuilder {

    public Admin AdminCreateDtoToAdmin(AdminCreateDto adminCreateDto,String hashPassword, Set<Role> roles) {
        return new Admin(
                adminCreateDto.getFirstName(),
                adminCreateDto.getLastName(),
                adminCreateDto.getPhoneNumber(),
                adminCreateDto.getUsername(),
                hashPassword,
                roles,
                true,
                true
        );
    }

}
