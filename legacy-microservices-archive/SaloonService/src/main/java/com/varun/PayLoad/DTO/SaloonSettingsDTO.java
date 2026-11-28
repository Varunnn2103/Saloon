package com.varun.PayLoad.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SaloonSettingsDTO {
    @NotBlank
    private String timezone;

    private Boolean isActive;

    private String description;

    @Valid
    private BookingRulesDTO bookingRules;
}
