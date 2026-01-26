package com.saga.demo.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saga.demo.kafka.dto.InventoryFailedEvent;
import com.saga.demo.kafka.dto.InventoryRevertedEvent;
import com.saga.demo.kafka.dto.PaymentSuccessEvent;
import com.saga.demo.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumers {
    private final OrderService orderService;
    private final ObjectMapper mapper;

    @KafkaListener(topics = "Inventory-failed", groupId = "order-service-group")
    public void inventoryFailed(String failedMessage) {
        InventoryFailedEvent inventoryFailedEvent = null;
        try {
            inventoryFailedEvent = mapper.readValue(failedMessage, InventoryFailedEvent.class);
            orderService.cancelOrder(inventoryFailedEvent.orderId(),inventoryFailedEvent.reason());
            log.info("failedInventory :{} with order Id : {}", inventoryFailedEvent.reason(),inventoryFailedEvent.orderId());
        } catch (JsonProcessingException e) {
            log.error("Failed to parse inventory event. Bad JSON: {}", failedMessage, e);
        }

    }

    @KafkaListener(topics = "Inventory-reverted", groupId = "order-service-group")
    public void inventoryReverted(String event) {
        InventoryRevertedEvent inventoryRevertedEvent = null;
        try {
            inventoryRevertedEvent = mapper.readValue(event, InventoryRevertedEvent.class);
            orderService.cancelOrder(inventoryRevertedEvent.orderId(),inventoryRevertedEvent.reason());
            log.info("Inventory reverted: {}", inventoryRevertedEvent.reason());

        } catch (JsonProcessingException e) {
            log.error("Failed to parse inventory reverted event. Bad JSON: {}", event, e);

        }

    }

    @KafkaListener(topics = "payment-success", groupId = "order-service-group")
    public void paymentSuccess(String event) {
        PaymentSuccessEvent paymentSuccessEvent= null;
        try {
            paymentSuccessEvent = mapper.readValue(event, PaymentSuccessEvent.class);
            orderService.saveOrder(paymentSuccessEvent.orderId());
            log.info("Payment Successful: {}", paymentSuccessEvent.paymentId());
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Payment success event. Bad JSON: {}", event, e);

        }

    }
}
