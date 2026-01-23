package com.saga.payment.Kafka.dto;

public record PaymentFailedEvent(
        Long orderId,
        Long productId,
        Integer quantity,
        String reason
) {
}
