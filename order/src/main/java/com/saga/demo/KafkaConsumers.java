package com.saga.demo;

import org.apache.kafka.common.protocol.types.Field;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class KafkaConsumers {

    @KafkaListener(topics = "Inventory-failed",groupId = "inventory-consumer")
    public void inventoryFailed(InventoryFailedEvent failedMessage){
        System.out.println("failedInventory :"+ failedMessage.reason());
    }
}
