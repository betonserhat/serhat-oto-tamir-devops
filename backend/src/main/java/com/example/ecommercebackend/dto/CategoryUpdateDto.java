package com.example.ecommercebackend.dto;

import com.example.ecommercebackend.anotation.NotNullField;

public class CategoryUpdateDto {
    @NotNullField
    private int id;
    @NotNullField
    private final String name;
    @NotNullField
    private final String description;
    private final boolean active;


    public CategoryUpdateDto(int id, String name, String description, boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.active = active;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getId() {
        return id;
    }

    public boolean isActive() {
        return active;
    }
}
