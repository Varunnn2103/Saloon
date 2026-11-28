package com.varun.saloon.saloon.dto;

import lombok.Data;

@Data
public class BookingRulesDTO {
    private int minNoticeMinutes;
    private int maxDaysAhead;
    private int cancellationWindowHours;
    private int bufferMinutes;
}
