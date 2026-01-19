package com.saga.inventory;

public record OrderCreatedEvent(
        Long orderId,
        Long userId,
        String status,
        Long productId,
        Integer quantity,
        Long totalAmount
) {}