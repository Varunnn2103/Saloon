package com.varun.saloon.booking.model;

import lombok.Data;

@Data
public class SaloonReport {
    private Long saloonId;
    private String saloonName;

    /** Earnings from COMPLETED bookings only — actual realised revenue. */
    private int totalEarnings;

    /** All bookings regardless of status. */
    private Integer totalBookings;

    /** Bookings whose service session has been marked COMPLETED by the owner/admin. */
    private Integer completedBookings;

    /** Bookings cancelled by customer or owner. */
    private Integer cancelledBookings;

    /** Total refundable amount from cancelled bookings. */
    private Double totalRefund;
}
