package com.example.ecommercebackend.controller;

import com.example.ecommercebackend.anotation.RateLimit;
import com.example.ecommercebackend.dto.PaymentCreditCardRequestDto;
import com.example.ecommercebackend.dto.PaymentRefundCreateDto;
import com.example.ecommercebackend.dto.RefundCreateDto;
import com.example.ecommercebackend.dto.OrderCreateDto;
import com.example.ecommercebackend.dto.OrderItemRefundDto;
import com.example.ecommercebackend.entity.Payment;
import com.example.ecommercebackend.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/payment")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @RateLimit(limit = 2, duration = 1, unit = TimeUnit.SECONDS)
    public ResponseEntity<String> processCreditCardPayment(@RequestBody(required = false) OrderCreateDto orderCreateDto) {
        return new ResponseEntity<>(paymentService.processCreditCardPayment(orderCreateDto), HttpStatus.OK);
    }

    @PostMapping("/iban")
    @RateLimit(limit = 2, duration = 1, unit = TimeUnit.SECONDS)
    public ResponseEntity<String> processIBAN(@RequestBody(required = false) OrderCreateDto orderCreateDto) {
        return new ResponseEntity<>(paymentService.processIBAN(orderCreateDto), HttpStatus.OK);
    }

    @PutMapping("/iban-check")
    @RateLimit(limit = 2,duration = 1,unit = TimeUnit.SECONDS)
    public ResponseEntity<String > checkIBAN(@RequestParam(required = false) String orderCode,@RequestParam(required = false) Boolean check) {
        return new ResponseEntity<>(paymentService.checkedIBAN(orderCode,check), HttpStatus.OK);
    }




    @PostMapping("/refund")
    public ResponseEntity<String> refund(@RequestBody(required = false) PaymentRefundCreateDto orderItemRefundDtos){
        return new ResponseEntity<>(paymentService.refund(orderItemRefundDtos),HttpStatus.OK);
    }

    @GetMapping("/max-refund")
    public ResponseEntity<BigDecimal> maxRefund(@RequestParam String orderCode){
        return new ResponseEntity<>(paymentService.maxRefund(orderCode),HttpStatus.OK);
    }
}
