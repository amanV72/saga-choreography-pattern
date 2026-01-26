package com.saga.inventory.service;

import com.saga.inventory.kafka.dto.*;
import com.saga.inventory.model.InventoryModel;
import com.saga.inventory.kafka.KafkaProducer;
import com.saga.inventory.repo.InventoryRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepo inventoryRepo;
    private final KafkaProducer kafkaProducer;

    public void checkStock(OrderCreatedEvent event) {
        Optional<InventoryModel> optionalModel = inventoryRepo.findById(event.productId());

        if (optionalModel.isEmpty()) {
            kafkaProducer.send(
                    "Inventory-failed",
                    event.orderId().toString(),
                    new InventoryFailedEvent(
                            event.orderId(),
                            event.productId(),
                            "Product-not-available"
                    )
            );
            return;
        }
        InventoryModel model = optionalModel.get();

        Integer totalQuantity = model.getTotalQuantity();
        Integer reservedQuantity = model.getReservedQuantity();
        Integer requestedQuantity = event.quantity();

        if (totalQuantity < requestedQuantity) {
            kafkaProducer.send("Inventory-failed",
                    String.valueOf(event.orderId()),
                    new InventoryFailedEvent(
                            event.orderId(),
                            event.productId(),
                            "Insufficient Stocks for product"
                    )
            );
        } else {
            model.setReservedQuantity(reservedQuantity + requestedQuantity);
            model.setTotalQuantity(totalQuantity - requestedQuantity);
            inventoryRepo.save(model);
            kafkaProducer.send("Inventory-success", String.valueOf(event.orderId()), event);
        }

    }


    @Transactional
    public void revertChanges(PaymentFailedEvent event) {

        Optional<InventoryModel> optionalInventoryModel = inventoryRepo.findById(event.productId());
        if (optionalInventoryModel.isEmpty()) {
            return;
        }
        InventoryModel model = optionalInventoryModel.get();

        Integer requestedQuantity = event.quantity();
        Integer reservedQuantity = model.getReservedQuantity();
        Integer totalQuantity = model.getTotalQuantity();

        model.setReservedQuantity(reservedQuantity - requestedQuantity);
        model.setTotalQuantity(totalQuantity + requestedQuantity);

        inventoryRepo.save(model);
        kafkaProducer.send("Inventory-reverted",
                event.orderId().toString(),
                new InventoryRevertedEvent(
                        event.orderId(),
                        event.productId(),
                        "PAYMENT-FAILED"
                )
        );

    }

    @Transactional
    public void finalizeOnPaymentSuccess(PaymentSuccessEvent paymentEvent) {
        Integer finalizedQuantity = paymentEvent.quantity();
        Optional<InventoryModel> optionalInventoryModel = inventoryRepo.findById(paymentEvent.productId());
        if (optionalInventoryModel.isEmpty()) {
            return;
        }
        InventoryModel model = optionalInventoryModel.get();

        Integer reservedQuantity = model.getReservedQuantity();
        Integer soldQuantity = model.getSold();

        if (reservedQuantity < finalizedQuantity) {
            // duplicate or invalid event → idempotent ignore
            return;
        }
        model.setReservedQuantity(reservedQuantity - finalizedQuantity);

        model.setSold(soldQuantity + finalizedQuantity);
        log.info("Quantity is set to sold state");
        inventoryRepo.save(model);

    }
}
