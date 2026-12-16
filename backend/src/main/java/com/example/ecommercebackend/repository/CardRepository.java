package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Card;
import com.example.ecommercebackend.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Integer> {
    Optional<Card> findByCustomer(Customer customer);
}
