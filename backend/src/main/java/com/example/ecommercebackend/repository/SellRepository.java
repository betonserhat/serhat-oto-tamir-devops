package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Sell;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SellRepository extends JpaRepository<Sell, Integer>, JpaSpecificationExecutor<Sell> {
}
