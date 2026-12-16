package com.example.ecommercebackend.controller;

import com.example.ecommercebackend.anotation.RateLimit;
import com.example.ecommercebackend.dto.RefundCreateDto;
import com.example.ecommercebackend.dto.*;
import com.example.ecommercebackend.dto.ProductFilterRequest;
import com.example.ecommercebackend.dto.CargoManuelDesiRequestAdminDto;
import com.example.ecommercebackend.entity.OrderPackage;
import com.example.ecommercebackend.entity.Product;
import com.example.ecommercebackend.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/order")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /*
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(@RequestBody OrderCreateDto orderCreateDto) {
        return new ResponseEntity<>(orderService.createOrder(orderCreateDto), HttpStatus.CREATED);
    }
*/

    @PostMapping("/filter")
    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    public ResponseEntity<List<OrderDetailDto>> filter(@RequestBody OrderFilterRequest orderFilterRequest,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        return new ResponseEntity<>(orderService.filterOrder(orderFilterRequest,page,size),HttpStatus.OK);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @GetMapping("/total-price")
    public ResponseEntity<BigDecimal> getTotalPrice(@RequestParam Instant startDate,
                                                    @RequestParam Instant endDate) {
        return new ResponseEntity<>(orderService.getTotalPrice(startDate,endDate), HttpStatus.OK);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @GetMapping("/user")
    public ResponseEntity<List<OrderDetailDto>> getAllOrders() {
        return new ResponseEntity<>(orderService.findSuccessOrderByUser(),HttpStatus.OK);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @GetMapping
    public ResponseEntity<List<OrderDetailDto>> getAllOrdersWithProducts() {
        return new ResponseEntity<>(orderService.getAll(),HttpStatus.OK);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @GetMapping("/by-order-code")
    public ResponseEntity<OrderDetailDto> findByOrderCode(@RequestParam(required = false) String orderCode) {
        return new ResponseEntity<>(orderService.findOrderDetailByOrderCode(orderCode),HttpStatus.OK);
    }




    @PostMapping("/cargo-cancel")
    public ResponseEntity<String> cargoCancel(@RequestParam(required = false) String orderCode,@RequestParam(required = false) Integer orderPackageId){
        return new ResponseEntity<>(orderService.cargoCancel(orderCode,orderPackageId),HttpStatus.OK);
    }

    @PostMapping("/cargo-manuel-cancel")
    public ResponseEntity<String> cargoManuelCancel(@RequestParam(required = false) String orderCode,@RequestParam(required = false) Integer orderPackageId){
        return new ResponseEntity<>(orderService.cargoManuelCancel(orderCode,orderPackageId),HttpStatus.OK);
    }

    @PostMapping("/cargo-manuel-refund")
    public ResponseEntity<String> manuelCargoRefund(@RequestBody(required = false) RefundCreateDto refundCreateDto){
        return new ResponseEntity<>(orderService.cargoManuelRefund(refundCreateDto),HttpStatus.OK);
    }

    @PostMapping("/cargo-manuel")
    public ResponseEntity<List<OfferApproveUserDto>> manuelCargo(@RequestBody(required = false) CargoManuelDesiRequestAdminDto cargoManuelDesiRequestAdminDto){
        return new ResponseEntity<>(orderService.cargoManuel(cargoManuelDesiRequestAdminDto),HttpStatus.OK);
    }





    @GetMapping("/username")
    public ResponseEntity<List<OrderDetailDto>> getAllOrderByUsername(@RequestParam(required = false) String username){
        return new ResponseEntity<>(orderService.getAllOrderByUsername(username),HttpStatus.OK);
    }





    @GetMapping("/user-order")
    public ResponseEntity<List<OrderDetailDto>> getAllUserOrder(@RequestParam(required = false) Integer userId){
        return new ResponseEntity<>(orderService.getAllOrderByUserId(userId),HttpStatus.OK);
    }


}
