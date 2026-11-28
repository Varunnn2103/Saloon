package com.varun.saloon.saloon.dto;

import lombok.Data;

@Data
public class SaloonSettingsDTO {
    private String timezone;
    private Boolean isActive;
    private String description;
    private BookingRulesDTO bookingRules;
}
