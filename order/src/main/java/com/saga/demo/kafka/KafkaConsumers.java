package com.saga.demo.kafka;

import com.saga.demo.kafka.dto.InventoryFailedEvent;
import com.saga.demo.kafka.dto.InventoryRevertedEvent;
import com.saga.demo.kafka.dto.PaymentSuccessEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaConsumers {

    @KafkaListener(topics = "Inventory-failed",groupId = "order-service-group")
    public void inventoryFailed(InventoryFailedEvent failedMessage){
        System.out.println("failedInventory :"+ failedMessage.reason());
    }

    @KafkaListener(topics = "Inventory-reverted",groupId = "order-service-group")
    public void inventoryReverted(InventoryRevertedEvent event){
        System.out.println("Inventory reverted: "+event.reason());

    }
    @KafkaListener(topics = "payment-success",groupId = "order-service-group")
    public void paymentSuccess(PaymentSuccessEvent event){
        System.out.println("Payment Successful: "+event.paymentId());
    }
}
