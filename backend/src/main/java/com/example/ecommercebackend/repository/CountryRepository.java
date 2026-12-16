package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CountryRepository extends JpaRepository<Country, Integer> {
    Optional<Country> findByIso3(String iso3);
    Optional<Country> findByUpperName(String upperName);
}
