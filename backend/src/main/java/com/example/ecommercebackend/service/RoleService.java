package com.example.ecommercebackend.service;

import com.example.ecommercebackend.entity.Role;
import com.example.ecommercebackend.exception.ExceptionMessage;
import com.example.ecommercebackend.exception.NotFoundException;
import com.example.ecommercebackend.exception.ResourceAlreadyExistException;
import com.example.ecommercebackend.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class RoleService {
    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role createRole(String roleName) {
        if (roleRepository.existsByRoleNameEqualsIgnoreCase(roleName))
            throw new ResourceAlreadyExistException("Role: "+ExceptionMessage.ALREADY_EXISTS.getMessage());

        Role role = new Role(roleName.toUpperCase(Locale.ROOT));
        return roleRepository.save(role);
    }

    public Role findById(int id) {
        return roleRepository.findById(id).orElseThrow(()-> new NotFoundException("Role "+ExceptionMessage.NOT_FOUND.getMessage()));
    }

    public Role findByRoleName(String roleName) {
        return roleRepository.findByRoleNameEqualsIgnoreCase(roleName).orElseThrow(()-> new NotFoundException("Role "+ExceptionMessage.NOT_FOUND.getMessage()));
    }


}
