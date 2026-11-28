package com.varun.saloon.saloon.dto;

import com.varun.saloon.upload.validation.ValidImageSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalTime;
import java.util.List;

@Data
public class SaloonDTO {

    private Long id;

    @NotBlank(message = "Saloon name is mandatory")
    private String name;

    @Size(max = 10, message = "At most 10 salon images are allowed")
    private List<@ValidImageSource(allowBlank = false) String> images;

    @NotBlank(message = "Address is mandatory")
    private String address;

    @NotBlank(message = "Phone number is mandatory")
    private String phoneNumber;

    @NotBlank(message = "Email is mandatory")
    private String email;

    @NotBlank(message = "City is mandatory")
    private String city;

    private Long ownerId;

    @NotNull(message = "Opening time is mandatory")
    private LocalTime openTime;

    @NotNull(message = "Closing time is mandatory")
    private LocalTime closeTime;

    private String timezone = "UTC";

    private Boolean isActive = true;

    private String description;

    private BookingRulesDTO bookingRules;
}
