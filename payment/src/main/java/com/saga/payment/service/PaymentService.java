package com.saga.payment.service;

import com.saga.payment.Kafka.KafkaProducer;
import com.saga.payment.Kafka.dto.InventorySuccessEvent;
import com.saga.payment.Kafka.dto.PaymentFailedEvent;
import com.saga.payment.Kafka.dto.PaymentSuccessEvent;
import com.saga.payment.model.PaymentModel;
import com.saga.payment.repo.PaymentRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepo paymentRepo;
    private final KafkaProducer kafkaProducer;

    @Transactional
    public void doPayment(InventorySuccessEvent event) {
        System.out.println("Inevntory success event is: "+event);
        try {
            Long amount = event.totalAmount();
            Long productId = event.productId();
            Long userId = event.userId();
            Long orderId = event.orderId();

            PaymentModel payment = new PaymentModel(
                    userId,
                    productId,
                    amount,
                    orderId
            );
            PaymentModel newPayment = paymentRepo.save(payment);

            kafkaProducer.send("payment-success",
                    orderId.toString(),
                    new PaymentSuccessEvent(
                            orderId,
                            newPayment.getPaymentId(),
                            userId,
                            event.quantity(),
                            productId,
                            amount
                    ));


        } catch (Exception e) {
            kafkaProducer.send("payment-failed",
                    event.orderId().toString(),
                    new PaymentFailedEvent(
                            event.orderId(),
                            event.productId(),
                            event.quantity(),
                            "PAYMENT-FAILED"
                    )
            );
        }


    }
}
