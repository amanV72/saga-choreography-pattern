package com.saga.inventory.kafka.dto;

public record PaymentFailedEvent(
        Long orderId,
        Long productId,
        Integer quantity,
        String reason
) {
}
