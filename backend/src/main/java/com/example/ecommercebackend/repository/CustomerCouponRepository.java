package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.CustomerCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerCouponRepository extends JpaRepository<CustomerCoupon, Integer>, JpaSpecificationExecutor<CustomerCoupon> {
}
