package com.example.ecommercebackend.service;

import com.example.ecommercebackend.entity.OrderStatus;
import com.example.ecommercebackend.exception.NotFoundException;
import com.example.ecommercebackend.repository.OrderStatusRepository;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OrderStatusService {
    private final OrderStatusRepository orderStatusRepository;


    public OrderStatusService(OrderStatusRepository orderStatusRepository) {
        this.orderStatusRepository = orderStatusRepository;
    }

    public OrderStatus createOrderStatus(OrderStatus.Status status,OrderStatus.Privacy privacy, OrderStatus.Color color) {
        OrderStatus orderStatus = new OrderStatus(status,privacy,color);
        return orderStatusRepository.save(orderStatus);
    }

    public OrderStatus updateOrderStatus(OrderStatus orderStatus) {
        return orderStatusRepository.save(orderStatus);
    }

    public OrderStatus findById(Integer orderStatusId) {
        return orderStatusRepository.findById(orderStatusId).orElseThrow(() -> new NotFoundException("Order status bulunamadı!"));
    }
}
