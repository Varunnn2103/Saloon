package com.Varun.DTO;

import jakarta.persistence.Column;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
public class ServiceDTO {
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String description;

    @Positive
    private int price;

    @Positive
    private int duration; // duration in minutes

    @NotNull
    private Long saloonId;

    @NotNull
    private Long category;

    private String image;
}
