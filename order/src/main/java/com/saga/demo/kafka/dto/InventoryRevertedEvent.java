package com.saga.demo.kafka.dto;


public record InventoryRevertedEvent(
        Long orderId,
        Long productId,
        String reason
) {
}
