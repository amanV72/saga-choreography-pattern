package com.saga.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepo orderRepo;
    private final KafkaProducer producer;

    public void createOrder(OrderModel model) {
        OrderModel newOrder=orderRepo.save(model);
        producer.send("order-created", String.valueOf(newOrder.getOrderId()),newOrder);
    }
}
