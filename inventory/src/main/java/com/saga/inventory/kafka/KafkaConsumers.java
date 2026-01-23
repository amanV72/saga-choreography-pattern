package com.saga.inventory.kafka;

import com.saga.inventory.kafka.dto.PaymentFailedEvent;
import com.saga.inventory.service.InventoryService;
import com.saga.inventory.kafka.dto.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaConsumers {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-created",groupId = "inventory-service-group")
    public void checkOrder(OrderCreatedEvent event){
        inventoryService.checkStock(event);
    }

    @KafkaListener(topics = "payment-failed",groupId = "inventory-service-group")
    public void paymentFailed(PaymentFailedEvent event){
        inventoryService.revertChanges(event);
    }
}
