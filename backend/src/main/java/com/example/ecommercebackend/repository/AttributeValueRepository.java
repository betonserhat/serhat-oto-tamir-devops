package com.example.ecommercebackend.repository;

import com.example.ecommercebackend.entity.Attribute;
import com.example.ecommercebackend.entity.AttributeValue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttributeValueRepository extends JpaRepository<AttributeValue, Integer> {
    List<AttributeValue> findByAttribute(Attribute attribute);

}
