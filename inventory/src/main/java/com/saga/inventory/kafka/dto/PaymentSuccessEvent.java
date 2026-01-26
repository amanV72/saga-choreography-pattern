package com.saga.inventory.kafka.dto;

public record PaymentSuccessEvent(
        Long orderId,
        Long paymentId,
        Long userId,
        Integer quantity,
        Long productId,
        Long amount
) {}
