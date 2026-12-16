package com.example.ecommercebackend.dto;

import com.example.ecommercebackend.anotation.NotNullField;

import java.math.BigDecimal;

public class PaymentCreditCardRequestDto {
    @NotNullField
    private String paymentMethod;
    @NotNullField
    private CreditCardRequestDto creditCardRequestDto;


    public PaymentCreditCardRequestDto(String paymentMethod, CreditCardRequestDto creditCardRequestDto) {
        this.paymentMethod = paymentMethod;
        this.creditCardRequestDto = creditCardRequestDto;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }


    public CreditCardRequestDto getCreditCardRequestDto() {
        return creditCardRequestDto;
    }

    public void setCreditCardRequestDto(CreditCardRequestDto creditCardRequestDto) {
        this.creditCardRequestDto = creditCardRequestDto;
    }

}
