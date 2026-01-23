package com.saga.inventory.kafka.dto;


public record InventoryRevertedEvent(
        Long orderId,
        Long productId,
        String reason
) {
}
