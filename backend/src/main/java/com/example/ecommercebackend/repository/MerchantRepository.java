package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantRepository extends JpaRepository<Merchant, Long> {
}
