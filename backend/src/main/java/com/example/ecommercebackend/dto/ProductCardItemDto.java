package com.example.ecommercebackend.dto;

import com.example.ecommercebackend.dto.ImageDetailDto;

public class ProductCardItemDto {
    private Integer inCardItem;
    private Integer productId;
    private String productName;
    private ImageDetailDto coverImage;
    private Integer quantity;

    public ProductCardItemDto(Integer inCardItem, Integer productId, String productName, ImageDetailDto coverImage, Integer quantity) {
        this.inCardItem = inCardItem;
        this.productId = productId;
        this.productName = productName;
        this.coverImage = coverImage;
        this.quantity = quantity;
    }

    public ProductCardItemDto() {
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public ImageDetailDto getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(ImageDetailDto coverImage) {
        this.coverImage = coverImage;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getInCardItem() {
        return inCardItem;
    }

    public void setInCardItem(Integer inCardItem) {
        this.inCardItem = inCardItem;
    }
}
