package com.Varun.boooking.service.Service;

import com.Varun.boooking.service.DTO.BookingRequest;
import com.Varun.boooking.service.DTO.SaloonDTO;
import com.Varun.boooking.service.DTO.ServiceDTO;
import com.Varun.boooking.service.DTO.UserDTO;
import com.Varun.boooking.service.model.Booking;
import com.Varun.boooking.service.model.SaloonReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;


public interface BookingService {

    Booking createBooking(BookingRequest booking, UserDTO user, SaloonDTO saloonDTO,
                          Set<ServiceDTO> serviceDTOSet) throws Exception;


    List<Booking> getBookingsByCustomer(Long customerId);
    List<Booking> getBookingsBySaloon(Long saloonId);
    Page<Booking> getBookingsBySaloons(List<Long> saloonIds, Pageable pageable);
    Booking getBookingById(Long id) throws Exception;
    Booking updateBookingStatus(Long bookingId, BookingStatus status) throws Exception;
    List<Booking> getBookingByDate(LocalDate date,Long saloonId);
    SaloonReport getSaloonReport(Long saloonId);
    List<Booking> getAllSaloons();
}
