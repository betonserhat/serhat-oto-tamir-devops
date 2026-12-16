package com.example.ecommercebackend.dto;

import com.example.ecommercebackend.anotation.NotNullField;

import java.math.BigDecimal;
import java.util.Set;

public class ProductUpdateDto {
    @NotNullField
    private String name;
    @NotNullField
    private BigDecimal salePrice;
    @NotNullField
    private BigDecimal comparePrice;
    @NotNullField
    private String shortDescription;
    @NotNullField
    private String description;
    @NotNullField
    private Set<Integer> categoryIds;
    private String productType;
    @NotNullField
    private Boolean published;
    @NotNullField
    private BigDecimal taxRate;
    private Integer productTemplateId;

    public ProductUpdateDto(String name, BigDecimal salePrice, BigDecimal comparePrice, String shortDescription, String description, Set<Integer> categoryIds, String productType, Boolean published, BigDecimal taxRate, Integer productTemplateId) {
        this.name = name;
        this.salePrice = salePrice;
        this.comparePrice = comparePrice;
        this.shortDescription = shortDescription;
        this.description = description;
        this.categoryIds = categoryIds;
        this.productType = productType;
        this.published = published;
        this.taxRate = taxRate;
        this.productTemplateId = productTemplateId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public BigDecimal getComparePrice() {
        return comparePrice;
    }



    public String getShortDescription() {
        return shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public Set<Integer> getCategoryIds() {
        return categoryIds;
    }

    public String getProductType() {
        return productType;
    }

    public Boolean getPublished() {
        return published;
    }


    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }



    public Integer getProductTemplateId() {
        return productTemplateId;
    }

    public void setProductTemplateId(Integer productTemplateId) {
        this.productTemplateId = productTemplateId;
    }
}
