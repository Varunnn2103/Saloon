package com.Varun.boooking.service.DTO;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class BookingRequest {

    @NotNull
    @Future
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @NotEmpty
    private Set<Long> serviceIds;
}
