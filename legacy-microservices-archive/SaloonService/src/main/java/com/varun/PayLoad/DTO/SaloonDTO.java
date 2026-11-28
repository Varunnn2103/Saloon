package com.varun.PayLoad.DTO;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import lombok.Data;

import java.time.LocalTime;
import java.util.List;

@Data
public class SaloonDTO {

    private Long id;

    @NotBlank
    private String name;

    private List<String> images;

    @NotBlank
    private String address;

    @NotBlank
    private String phoneNumber;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String city;

    private Long ownerId;

    @NotNull
    private LocalTime openTime;

    @NotNull
    private LocalTime closeTime;

    private String timezone;

    private Boolean isActive;

    private String description;

    @Valid
    private BookingRulesDTO bookingRules;
}
