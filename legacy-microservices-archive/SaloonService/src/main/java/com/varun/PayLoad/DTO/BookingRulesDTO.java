package com.varun.PayLoad.DTO;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class BookingRulesDTO {
    @Min(0)
    private int minNoticeMinutes;
    @Min(1)
    private int maxDaysAhead = 90;
    @Min(0)
    private int cancellationWindowHours;
    @Min(0)
    private int bufferMinutes;
}
