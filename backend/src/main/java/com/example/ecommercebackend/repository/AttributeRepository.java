package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Attribute;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttributeRepository extends JpaRepository<Attribute, Integer> {
    boolean existsByAttributeNameEqualsIgnoreCase(String attributeName);
}
