package com.Varun.boooking.service.DTO;

import lombok.Data;

import java.time.LocalTime;
import java.util.List;

@Data
public class SaloonDTO {

    private Long id;

    private String name;

    private List<String> images;

    private String address;

    private String phoneNumber;

    private String email;

    private String city;

    private LocalTime openTime;

    private LocalTime closeTime;

    private Boolean isActive;

    private Long ownerId;
}
