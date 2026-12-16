package com.example.ecommercebackend.controller;

import com.example.ecommercebackend.dto.OrderPackageResponseDto;
import com.example.ecommercebackend.dto.OrderPackageUpdateDto;
import com.example.ecommercebackend.entity.OrderPackage;
import com.example.ecommercebackend.service.OrderPackageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/order-package")
public class OrderPackageController {
    private final OrderPackageService orderPackageService;

    public OrderPackageController(OrderPackageService orderPackageService) {
        this.orderPackageService = orderPackageService;
    }


    @GetMapping("/id")
    public ResponseEntity<OrderPackageResponseDto> getDetails(@RequestParam Integer id) {
        return new ResponseEntity<>(orderPackageService.getDetails(id), HttpStatus.OK);
    }

    @PutMapping("/manuel-update")
    public ResponseEntity<String> orderPackageUpdate(@RequestParam(required = false) Integer orderPackageId, @RequestBody(required = false) OrderPackageUpdateDto orderPackageUpdateDto){
        return new ResponseEntity<>(orderPackageService.orderPackageUpdate(orderPackageId, orderPackageUpdateDto), HttpStatus.OK);
    }
}
