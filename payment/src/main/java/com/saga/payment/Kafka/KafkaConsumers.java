package com.saga.payment.Kafka;

import com.saga.payment.Kafka.dto.InventorySuccessEvent;
import com.saga.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaConsumers {

    private final PaymentService paymentService;

    @KafkaListener(topics = "Inventory-success",groupId = "payment-service-group")
    public void checkOrder(InventorySuccessEvent event){
        System.out.println("Received order is: "+event.orderId());
    }
}
