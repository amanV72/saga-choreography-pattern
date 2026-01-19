package com.saga.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepo inventoryRepo;
    private final KafkaProducer kafkaProducer;

    public void checkStock(OrderCreatedEvent event){
        Optional<InventoryModel> optionalModel=inventoryRepo.findById(event.productId());

        if(optionalModel.isEmpty()) {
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
        InventoryModel model= optionalModel.get();

        Integer availableQuantity= model.getTotalQuantity()- model.getReservedQuantity();
        Integer requestedQuantity= event.quantity();

        if(availableQuantity < requestedQuantity){
            kafkaProducer.send("Inventory-failed",
                    String.valueOf(event.orderId()),
                    new InventoryFailedEvent(
                            event.orderId(),
                            event.productId(),
                            "Insufficient Stocks for product"
                    )
            );
        }
        else{
            model.setReservedQuantity(requestedQuantity);
            model.setTotalQuantity(availableQuantity-requestedQuantity);
            inventoryRepo.save(model);
            kafkaProducer.send("Inventory-success",String.valueOf(event.orderId()),event);
        }

    }




}
