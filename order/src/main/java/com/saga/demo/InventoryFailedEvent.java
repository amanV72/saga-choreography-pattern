package com.saga.demo;

public record InventoryFailedEvent(
        Long orderId,
        Long productId,
        String reason
) {}
