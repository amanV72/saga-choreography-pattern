package com.saga.demo.service;

import com.saga.demo.kafka.KafkaProducer;
import com.saga.demo.kafka.dto.OrderCreatedEvent;
import com.saga.demo.model.OrderModel;
import com.saga.demo.model.OrderStatus;
import com.saga.demo.repo.OrderRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepo orderRepo;
    private final KafkaProducer producer;

    @Transactional
    public void createOrder(OrderModel model) {
        model.setStatus(OrderStatus.PENDING);
        OrderModel newOrder=orderRepo.save(model);
        OrderCreatedEvent event=orderRequestToOrderDto(newOrder);
        producer.send("order-created", String.valueOf(newOrder.getOrderId()),event);
    }

    @Transactional
    public void cancelOrder(Long orderId,String reason){
        Optional<OrderModel> optionalOrderModel=orderRepo.findById(orderId);
        if(optionalOrderModel.isEmpty()) return;

        OrderModel model= optionalOrderModel.get();
        if (model.getStatus() == OrderStatus.CANCELLED) {
            return; // idempotent
        }
        model.setStatus(OrderStatus.CANCELLED);
        model.setCancelledReason(reason);

        orderRepo.save(model);
    }

    @Transactional
    public void saveOrder(Long orderId){
        Optional<OrderModel> optionalOrderModel=orderRepo.findById(orderId);
        if(optionalOrderModel.isEmpty()) return;

        OrderModel model= optionalOrderModel.get();
        if (model.getStatus() == OrderStatus.CONFIRMED ||
                model.getStatus() == OrderStatus.CANCELLED) {
            return; // idempotent
        }
        model.setStatus(OrderStatus.CONFIRMED);
        model.setCancelledReason("N/A");
        orderRepo.save(model);
    }

    public OrderCreatedEvent orderRequestToOrderDto(OrderModel model){
        return new OrderCreatedEvent(
                model.getOrderId(),
                model.getUserId(),
                model.getProductId(),
                model.getQuantity(),
                model.getTotalAmount()
        );
    }
}
