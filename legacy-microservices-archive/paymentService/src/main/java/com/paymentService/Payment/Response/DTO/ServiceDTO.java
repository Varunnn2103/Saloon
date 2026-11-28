package com.paymentService.Payment.Response.DTO;

import lombok.Data;

@Data
public class ServiceDTO {
    private Long id;

    private String name;

    private String description;

    private int price;

    private int duration; // duration in minutes

    private Long saloonId;

    private Long category;

    private String image;
}
