package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Integer> {
}
