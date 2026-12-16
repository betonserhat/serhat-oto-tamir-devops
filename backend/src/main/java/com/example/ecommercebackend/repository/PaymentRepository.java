package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByConversationId(String conversationId);

}
