package com.saga.inventory.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saga.inventory.kafka.dto.PaymentFailedEvent;
import com.saga.inventory.kafka.dto.PaymentSuccessEvent;
import com.saga.inventory.service.InventoryService;
import com.saga.inventory.kafka.dto.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j // Add Lombok logs for visibility
public class KafkaConsumers {

    private final InventoryService inventoryService;
    private final ObjectMapper mapper;

    @KafkaListener(topics = "order-created", groupId = "inventory-service-group")
    public void checkOrder(String event) {
        try {
            OrderCreatedEvent orderEvent = mapper.readValue(event, OrderCreatedEvent.class);
            log.info("Received Order Event: {}", orderEvent.orderId());
            inventoryService.checkStock(orderEvent);
        } catch (JsonProcessingException e) {
            // Log the bad event so you can inspect it in Loki/logs later
            log.error("Failed to parse Order event. Bad JSON: {}", event, e);
            // We catch it here so the consumer moves on to the NEXT message
            // instead of retrying this bad one forever.
        }
    }

    @KafkaListener(topics = "payment-failed", groupId = "inventory-service-group")
    public void paymentFailed(String event) {
        try {
            PaymentFailedEvent paymentEvent = mapper.readValue(event, PaymentFailedEvent.class);
            log.info("Received Payment Failed Event for Order: {}", paymentEvent.orderId());
            inventoryService.revertChanges(paymentEvent);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Payment event. Bad JSON: {}", event, e);
        }
    }

    @KafkaListener(topics = "payment-success", groupId = "inventory-service-group")
    public void paymentSuccess(String event) {
        try {
            PaymentSuccessEvent paymentEvent = mapper.readValue(event, PaymentSuccessEvent.class);
            log.info("Received Payment success Event for Order: {}", paymentEvent.orderId());
            inventoryService.finalizeOnPaymentSuccess(paymentEvent);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Payment event. Bad JSON: {}", event, e);
        }
    }
}
