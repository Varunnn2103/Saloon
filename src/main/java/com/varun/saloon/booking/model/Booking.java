package com.varun.saloon.booking.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@Table(name = "booking", indexes = {
        @Index(name = "idx_booking_saloon_time", columnList = "saloonId, start_time, endTime"),
        @Index(name = "idx_booking_saloon_status", columnList = "saloonId, status"),
        @Index(name = "idx_booking_customer", columnList = "customerId")
})
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Long saloonId;

    private Long customerId;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "booking_service_ids", joinColumns = @JoinColumn(name = "booking_id"))
    @Column(name = "service_id")
    private Set<Long> serviceIds;

    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.PENDING;

    private int totalPrice;
}
