package com.saga.demo.controller;

import com.saga.demo.service.OrderService;
import com.saga.demo.model.OrderModel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/api/order")
    public ResponseEntity<?> getOrderDetails(@RequestBody OrderModel model){
        orderService.createOrder(model);
        return ResponseEntity.ok(model);
    }
}
