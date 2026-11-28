package com.varun.saloon.offering.model;

import com.varun.saloon.upload.validation.ValidImageSource;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@Table(name = "service_offering", indexes = {
        @Index(name = "idx_service_offering_saloon", columnList = "saloonId"),
        @Index(name = "idx_service_offering_category", columnList = "categoryId")
})
public class ServiceOffering {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String name;

    @Column(nullable = false)
    @NotBlank
    private String description;

    @Column(nullable = false)
    @Positive
    private int price;

    @Column(nullable = false)
    @Positive
    private int duration; // duration in minutes

    private Long saloonId;

    @Column(nullable = false)
    private Long categoryId;

    @ValidImageSource
    @Column(columnDefinition = "TEXT")
    private String image;
}
