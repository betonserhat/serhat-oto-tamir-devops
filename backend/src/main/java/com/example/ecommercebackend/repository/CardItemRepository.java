package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.CardItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface CardItemRepository extends JpaRepository<CardItem, Integer> {
    List<CardItem> findAllByUpdateAtBetween(Instant startDate, Instant endDate);

}
