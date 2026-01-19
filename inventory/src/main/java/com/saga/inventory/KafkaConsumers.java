package com.saga.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class KafkaConsumers {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-created",groupId = "order-consumer")
    public void checkOrder(OrderCreatedEvent event){
        inventoryService.checkStock(event);
    }
}
