package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Integer> {
    boolean existsBySupplierNameEqualsIgnoreCase(String supplierName);

}
