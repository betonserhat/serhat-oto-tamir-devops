package com.example.ecommercebackend.dto;

import com.example.ecommercebackend.dto.ProductSmallDto;
import com.example.ecommercebackend.dto.CustomerProfileDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CouponAdminResponseDto {
    private Integer id;
    private String code;
    private String description;
    private String discountType;
    private BigDecimal discountValue;
    private Integer timesUsed;
    private Integer totalUsageLimit; // Genel kullanım limiti (opsiyonel)

    private BigDecimal minOrderAmountLimit;
    private BigDecimal maxOrderAmountLimit;

    private LocalDateTime couponStartDate;
    private LocalDateTime couponEndDate;

    private Boolean isActive;

    public CouponAdminResponseDto(Integer id, String code, String description, String discountType, BigDecimal discountValue, Integer timesUsed, Integer totalUsageLimit, BigDecimal minOrderAmountLimit, BigDecimal maxOrderAmountLimit, LocalDateTime couponStartDate, LocalDateTime couponEndDate , Boolean isActive) {
        this.id = id;
        this.code = code;
        this.description = description;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.timesUsed = timesUsed;
        this.totalUsageLimit = totalUsageLimit;
        this.minOrderAmountLimit = minOrderAmountLimit;
        this.maxOrderAmountLimit = maxOrderAmountLimit;
        this.couponStartDate = couponStartDate;
        this.couponEndDate = couponEndDate;
        this.isActive = isActive;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    public Integer getTimesUsed() {
        return timesUsed;
    }

    public void setTimesUsed(Integer timesUsed) {
        this.timesUsed = timesUsed;
    }

    public Integer getTotalUsageLimit() {
        return totalUsageLimit;
    }

    public void setTotalUsageLimit(Integer totalUsageLimit) {
        this.totalUsageLimit = totalUsageLimit;
    }

    public BigDecimal getMinOrderAmountLimit() {
        return minOrderAmountLimit;
    }

    public void setMinOrderAmountLimit(BigDecimal minOrderAmountLimit) {
        this.minOrderAmountLimit = minOrderAmountLimit;
    }

    public LocalDateTime getCouponStartDate() {
        return couponStartDate;
    }

    public void setCouponStartDate(LocalDateTime couponStartDate) {
        this.couponStartDate = couponStartDate;
    }

    public LocalDateTime getCouponEndDate() {
        return couponEndDate;
    }

    public void setCouponEndDate(LocalDateTime couponEndDate) {
        this.couponEndDate = couponEndDate;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public BigDecimal getMaxOrderAmountLimit() {
        return maxOrderAmountLimit;
    }

    public void setMaxOrderAmountLimit(BigDecimal maxOrderAmountLimit) {
        this.maxOrderAmountLimit = maxOrderAmountLimit;
    }
}
