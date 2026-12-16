package com.example.ecommercebackend.builder;

import com.example.ecommercebackend.dto.ProductSellDto;
import com.example.ecommercebackend.entity.Sell;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
public class SellBuilder {

    public ProductSellDto sellToProductSellDto(Sell sell) {
        String url = "";
        if (sell.getProduct().getCoverImage() != null) {
            url = sell.getProduct().getCoverImage().getUrl();
        }
        return new ProductSellDto(
                sell.getId(),
                sell.getProduct().getProductName(),
                sell.getPrice(),
                sell.getQuantity(),
                url,
                DateTimeFormatter.ofPattern("yyyy-MM-dd")
                        .withZone(ZoneId.of("Europe/Istanbul")).format(sell.getSellDate()),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                        .withZone(ZoneId.of("Europe/Istanbul")).format(sell.getSellDate())
        );
    }
}
