package com.varun.saloon.booking.service;

import com.varun.saloon.booking.dto.BookingRequest;
import com.varun.saloon.booking.model.Booking;
import com.varun.saloon.booking.model.BookingStatus;
import com.varun.saloon.booking.model.SaloonReport;
import com.varun.saloon.offering.dto.ServiceDTO;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.user.dto.UserDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface BookingService {

    Booking createBooking(BookingRequest booking,
                          UserDTO user,
                          SaloonDTO saloonDTO,
                          Set<ServiceDTO> serviceDTOSet) throws Exception;

    List<Booking> getBookingsByCustomer(Long customerId);

    List<Booking> getBookingsBySaloon(Long saloonId);

    Page<Booking> getBookingsBySaloons(List<Long> saloonIds, Pageable pageable);

    Booking getBookingById(Long id) throws Exception;

    Booking updateBookingStatus(Long bookingId, BookingStatus status) throws Exception;

    List<Booking> getBookingByDate(LocalDate date, Long saloonId);

    SaloonReport getSaloonReport(Long saloonId);

    List<Booking> getAllSaloons();
}
