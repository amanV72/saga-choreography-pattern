package com.saga.payment.Kafka;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saga.payment.Kafka.dto.InventorySuccessEvent;
import com.saga.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumers {

    private final PaymentService paymentService;
    private final ObjectMapper mapper;

    @KafkaListener(topics = "Inventory-success",groupId = "payment-service-group")
    public void checkOrder(String event){
        try{
            InventorySuccessEvent inventoryEvent=mapper.readValue(event, InventorySuccessEvent.class);
            log.info("Received order is: {}", inventoryEvent.orderId());
            paymentService.doPayment(inventoryEvent);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Order event. Bad JSON: {}", event, e);
        }
    }
}
