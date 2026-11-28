package com.varun.saloon.payment.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@Table(name = "payment_order", indexes = {
        @Index(name = "idx_payment_order_booking", columnList = "bookingId"),
        @Index(name = "idx_payment_order_user", columnList = "userId"),
        @Index(name = "idx_payment_order_saloon", columnList = "saloonId"),
        @Index(name = "idx_payment_order_link", columnList = "paymentLinkId")
})
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private Long amount;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentOrderStatus status = PaymentOrderStatus.PENDING;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    private String paymentLinkId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long bookingId;

    @Column(nullable = false)
    private Long saloonId;
}
