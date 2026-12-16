package com.example.ecommercebackend.dto;

import com.example.ecommercebackend.dto.ImageDetailDto;

import java.util.List;

public class CategoryDto {
    private int id;
    private String categoryName;
    private String categoryLinkName;
    private String categoryDescription;
    private ImageDetailDto coverImage;
    private boolean isSubCategory;
    private boolean isActive;
    private List<CategoryDto> subCategories;

    public CategoryDto() {
    }

    public CategoryDto(int id, String categoryName, String categoryLinkName, String categoryDescription, ImageDetailDto coverImage, boolean isSubCategory, boolean isActive, List<CategoryDto> subCategories) {
        this.id = id;
        this.categoryName = categoryName;
        this.categoryLinkName = categoryLinkName;
        this.categoryDescription = categoryDescription;
        this.coverImage = coverImage;
        this.isSubCategory = isSubCategory;
        this.isActive = isActive;
        this.subCategories = subCategories;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryLinkName() {
        return categoryLinkName;
    }

    public void setCategoryLinkName(String categoryLinkName) {
        this.categoryLinkName = categoryLinkName;
    }

    public String getCategoryDescription() {
        return categoryDescription;
    }

    public void setCategoryDescription(String categoryDescription) {
        this.categoryDescription = categoryDescription;
    }

    public ImageDetailDto getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(ImageDetailDto coverImage) {
        this.coverImage = coverImage;
    }

    public boolean isSubCategory() {
        return isSubCategory;
    }

    public void setSubCategory(boolean subCategory) {
        isSubCategory = subCategory;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public List<CategoryDto> getSubCategories() {
        return subCategories;
    }

    public void setSubCategories(List<CategoryDto> subCategories) {
        this.subCategories = subCategories;
    }
}
