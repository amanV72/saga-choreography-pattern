package com.saga.demo.kafka.dto;

public record OrderCreatedEvent(
        Long orderId,
        Long userId,
        Long productId,
        Integer quantity,
        Long totalAmount
) {}