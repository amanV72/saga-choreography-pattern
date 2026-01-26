package com.saga.payment.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class PaymentModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    private Long userId;

    private Long productId;

    private Long totalAmount;

    private Long orderId;

    public PaymentModel(Long userId, Long productId, Long totalAmount, Long orderId) {
        this.userId = userId;
        this.productId = productId;
        this.totalAmount = totalAmount;
        this.orderId = orderId;
    }
}
