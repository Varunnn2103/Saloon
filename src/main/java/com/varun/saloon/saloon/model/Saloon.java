package com.varun.saloon.saloon.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

@Data
@Entity
@NoArgsConstructor
@Table(name = "saloon", indexes = {
        @Index(name = "idx_saloon_owner", columnList = "ownerId"),
        @Index(name = "idx_saloon_city", columnList = "city"),
        @Index(name = "idx_saloon_active", columnList = "isActive")
})
public class Saloon {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "saloon_images", joinColumns = @JoinColumn(name = "saloon_id"))
    @Column(name = "image", columnDefinition = "TEXT")
    private List<String> images;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private Long ownerId;

    @Column(nullable = false)
    private LocalTime openTime;

    @Column(nullable = false)
    private LocalTime closeTime;

    @Column(nullable = false)
    private String timezone = "UTC";

    @Column(nullable = false)
    private boolean isActive = true;

    private String description;

    @Embedded
    private BookingRules bookingRules = new BookingRules();
}
