package com.Varun.boooking.service.DTO;

import lombok.Data;
import jakarta.validation.constraints.Positive;

@Data
public class ServiceDTO {
    private Long id;

    private String name;

    private String description;

    private int price;

    @Positive
    private int duration; // duration in minutes

    private Long saloonId;

    private Long category; // duration in minutes

    private String image;
}
