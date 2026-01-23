package com.saga.inventory.kafka.dto;

public record InventoryFailedEvent(
        Long orderId,
        Long productId,
        String reason
) {}
