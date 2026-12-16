package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.OrderPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface OrderPackageRepository extends JpaRepository<OrderPackage, Integer>, JpaSpecificationExecutor<OrderPackage> {
    Optional<OrderPackage> findByCargoId(String orderId);

}
