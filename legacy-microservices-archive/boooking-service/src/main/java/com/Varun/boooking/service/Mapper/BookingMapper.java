package com.Varun.boooking.service.Mapper;

import com.Varun.boooking.service.DTO.BookingDTO;
import com.Varun.boooking.service.model.Booking;

public class BookingMapper {

    public static BookingDTO toDTO(Booking booking){
        BookingDTO bookingDTO = new BookingDTO();
        bookingDTO.setId(booking.getId());
        bookingDTO.setSaloonId(booking.getSaloonId());
        bookingDTO.setCustomerId(booking.getCustomerId());
        bookingDTO.setStartTime(booking.getStartTime());
        bookingDTO.setEndTime(booking.getEndTime());
        bookingDTO.setStatus(booking.getStatus());
        bookingDTO.setServiceIds(booking.getServiceIds());
        return bookingDTO;
    }
}
