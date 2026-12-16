package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.ProductTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductTemplateRepository extends JpaRepository<ProductTemplate,Integer>, JpaSpecificationExecutor<ProductTemplate> {
    Boolean existsByName(String name);
}
