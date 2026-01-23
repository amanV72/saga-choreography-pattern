package com.saga.payment.Kafka.dto;

public record InventorySuccessEvent(
        Long orderId,
        Long userId,
        String status,
        Long productId,
        Integer quantity,
        Long totalAmount
) {
}
