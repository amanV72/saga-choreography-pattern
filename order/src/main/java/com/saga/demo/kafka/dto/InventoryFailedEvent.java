package com.saga.demo.kafka.dto;

public record InventoryFailedEvent(
        Long orderId,
        Long productId,
        String reason
) {}
