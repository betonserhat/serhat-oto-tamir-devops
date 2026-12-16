package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Integer> {
    boolean existsByTagNameEqualsIgnoreCase(String tagName);
}
