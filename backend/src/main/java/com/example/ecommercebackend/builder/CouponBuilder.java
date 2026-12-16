package com.example.ecommercebackend.builder;

import com.example.ecommercebackend.dto.CouponAdminResponseDto;
import com.example.ecommercebackend.dto.CouponResponseDto;
import com.example.ecommercebackend.dto.CouponCreateDto;
import com.example.ecommercebackend.entity.Coupon;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;

@Component
public class CouponBuilder {
    public CouponAdminResponseDto couponToCouponAdminResponseDto(Coupon coupon) {
        return new CouponAdminResponseDto(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountType().name(),
                coupon.getDiscountValue(),
                coupon.getTimesUsed(),
                coupon.getTotalUsageLimit(),
                coupon.getMinOrderAmountLimit(),
                coupon.getMaxOrderAmountLimit(),
                coupon.getCouponStartDate().atZone(ZoneId.of("Europe/Istanbul")).toLocalDateTime(),
                coupon.getCouponEndDate().atZone(ZoneId.of("Europe/Istanbul")).toLocalDateTime(),
                coupon.getActive()
        );
    }

}
