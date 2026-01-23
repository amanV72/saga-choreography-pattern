package com.saga.demo.kafka.dto;

public record OrderCreatedEvent(
        Long orderId,
        Long userId,
        String status,
        Long productId,
        Integer quantity,
        Long totalAmount
) {}