package com.example.ecommercebackend.dto;

import com.example.ecommercebackend.anotation.NotNullField;

public record OrderItemCreateDto(
        @NotNullField int productId,
        @NotNullField int quantity) {
}
