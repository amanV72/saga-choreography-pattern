package com.saga.inventory;

public record InventoryFailedEvent(
        Long orderId,
        Long productId,
        String reason
) {}
