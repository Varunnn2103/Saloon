package com.varun.saloon.saloon.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Embeddable
@Data
public class BookingRules {
    private int minNoticeMinutes;
    private int maxDaysAhead;
    private int cancellationWindowHours;
    private int bufferMinutes;
}
