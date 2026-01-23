package com.saga.demo.service;

import com.saga.demo.kafka.KafkaProducer;
import com.saga.demo.kafka.dto.OrderCreatedEvent;
import com.saga.demo.model.OrderModel;
import com.saga.demo.repo.OrderRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepo orderRepo;
    private final KafkaProducer producer;

    public void createOrder(OrderModel model) {
        OrderModel newOrder=orderRepo.save(model);
        OrderCreatedEvent event=orderRequestToOrderDto(newOrder);
        producer.send("order-created", String.valueOf(newOrder.getOrderId()),event);
    }
    public OrderCreatedEvent orderRequestToOrderDto(OrderModel model){
        return new OrderCreatedEvent(
                model.getOrderId(),
                model.getUserId(),
                model.getStatus(),
                model.getProductId(),
                model.getQuantity(),
                model.getTotalAmount()
        );
    }
}
