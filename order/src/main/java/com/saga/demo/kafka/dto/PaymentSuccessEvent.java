package com.saga.demo.kafka.dto;

public record PaymentSuccessEvent(
        Long orderId,
        Long paymentId,
        Long userId,
        Long productId,
        Long amount
) {}
