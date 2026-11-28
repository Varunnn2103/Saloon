package com.varun.saloon.offering.dto;

import com.varun.saloon.upload.validation.ValidImageSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ServiceDTO {

    private Long id;

    @NotBlank(message = "Service name is mandatory")
    private String name;

    @NotBlank(message = "Description is mandatory")
    private String description;

    @Positive(message = "Price must be positive")
    private int price;

    @Positive(message = "Duration must be positive")
    private int duration; // duration in minutes

    @NotNull(message = "Saloon ID is mandatory")
    private Long saloonId;

    @NotNull(message = "Category ID is mandatory")
    private Long category;

    @ValidImageSource
    private String image;
}
