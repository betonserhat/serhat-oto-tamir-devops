package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GuestRepository extends JpaRepository<Guest, Integer> {
    Optional<Guest> findByUsername(String username);
}
