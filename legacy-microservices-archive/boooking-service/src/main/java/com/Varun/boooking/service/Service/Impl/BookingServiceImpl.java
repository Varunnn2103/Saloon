package com.Varun.boooking.service.Service.Impl;


import com.Varun.boooking.service.DTO.BookingRequest;
import com.Varun.boooking.service.DTO.SaloonDTO;
import com.Varun.boooking.service.DTO.ServiceDTO;
import com.Varun.boooking.service.DTO.UserDTO;
import com.Varun.boooking.service.Repository.BookingRepository;
import com.Varun.boooking.service.Service.BookingService;
import com.Varun.boooking.service.model.Booking;
import com.Varun.boooking.service.model.SaloonReport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {


    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public Booking createBooking(BookingRequest booking,
                                 UserDTO user,
                                 SaloonDTO saloonDTO,
                                 Set<ServiceDTO> serviceDTOSet) throws Exception {
        if (serviceDTOSet.isEmpty()) {
            throw new IllegalArgumentException("At least one valid service is required");
        }
        if (serviceDTOSet.stream().anyMatch(service -> !saloonDTO.getId().equals(service.getSaloonId()))) {
            throw new IllegalArgumentException("Every selected service must belong to the requested saloon");
        }
        if (saloonDTO.getIsActive() != null && !saloonDTO.getIsActive()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "Saloon is not accepting bookings");
        }
        int totalDuration = serviceDTOSet.stream()
                .mapToInt(ServiceDTO::getDuration)
                .sum();

        LocalDateTime bookingStartTime = booking.getStartTime();
        LocalDateTime bookingEndTime = bookingStartTime.plusMinutes(totalDuration);


        isTimeSlotAvailable(saloonDTO, bookingStartTime, bookingEndTime);

        int totalPrice = serviceDTOSet.stream()
                .mapToInt(ServiceDTO::getPrice)
                .sum();

        Set<Long> idList = serviceDTOSet.stream()
                .map(ServiceDTO::getId)
                .collect(Collectors.toSet());

        Booking newBooking = new Booking();
        newBooking.setCustomerId(user.getId());
        newBooking.setSaloonId(saloonDTO.getId());
        newBooking.setStartTime(bookingStartTime);
        newBooking.setEndTime(bookingEndTime);
        newBooking.setServiceIds(idList);
        newBooking.setTotalPrice(totalPrice);
        newBooking.setStatus(BookingStatus.PENDING);

        return bookingRepository.save(newBooking);
    }

    public Boolean isTimeSlotAvailable(SaloonDTO saloonDTO,
                                       LocalDateTime bookingStartTime,
                                       LocalDateTime bookingEndTime) throws Exception {


        List<Booking> existingBookings = getBookingsBySaloon(saloonDTO.getId());
        LocalDateTime saloonOpenTime = saloonDTO.getOpenTime().atDate(bookingStartTime.toLocalDate());
        LocalDateTime saloonCloseTime = saloonDTO.getCloseTime().atDate(bookingStartTime.toLocalDate());
        if (bookingStartTime.isBefore(saloonOpenTime) || bookingEndTime.isAfter(saloonCloseTime)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Booking time must be within saloon operating hours");
        }

        for (Booking existingBooking : existingBookings){
            if (existingBooking.getStatus() != BookingStatus.PENDING
                    && existingBooking.getStatus() != BookingStatus.CONFIRMED) {
                continue;
            }
            LocalDateTime existingBookingStartTime = existingBooking.getStartTime();
            LocalDateTime existingBookingEndTime = existingBooking.getEndTime();

            if (bookingStartTime.isBefore(existingBookingEndTime)
                    && bookingEndTime.isAfter(existingBookingStartTime)) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.CONFLICT, "Time slot is not available");
            }
        }
        return true;

    }

    @Override
    public List<Booking> getBookingsByCustomer(Long customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    @Override
    public List<Booking> getBookingsBySaloon(Long saloonId) {
        return bookingRepository.findBySaloonId(saloonId);
    }

    @Override
    public Page<Booking> getBookingsBySaloons(List<Long> saloonIds, Pageable pageable) {
        return bookingRepository.findBySaloonIdIn(saloonIds, pageable);
    }

    @Override
    public Booking getBookingById(Long id) throws Exception {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            throw new Exception("Booking not found with id: " + id);
        } else {
            return booking;
        }
    }

    @Override
    public Booking updateBookingStatus(Long bookingId, BookingStatus status) throws Exception {
        Booking booking = getBookingById(bookingId);
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    @Override
    public List<Booking> getBookingByDate(LocalDate date, Long saloonId) {
        List<Booking> allBookings = getBookingsBySaloon(saloonId);

        if(date==null){
            return allBookings;
        }
        return allBookings.stream()
                .filter(booking ->isSameDate(booking.getStartTime(),date) ||
                        isSameDate(booking.getEndTime(),date))
                .collect(Collectors.toList());
    }

    private boolean isSameDate(LocalDateTime dateTime, LocalDate date) {
        return dateTime.toLocalDate().isEqual(date);
    }

    @Override
    public SaloonReport getSaloonReport(Long saloonId) {
        List<Booking> bookings = getBookingsBySaloon(saloonId);

        int totalEarnings = bookings.stream()
                .mapToInt(Booking::getTotalPrice)
                .sum();

        Integer totalBookings = bookings.size();

        List<Booking> cancelledBookings = bookings.stream()
                .filter(booking -> booking.getStatus().equals(BookingStatus.CANCELLED))
                .collect(Collectors.toList());

        Double totalRefund = cancelledBookings.stream()
                .mapToDouble(Booking::getTotalPrice)
                .sum();

        SaloonReport report = new SaloonReport();
        report.setSaloonId(saloonId);
        report.setCancelledBookings(cancelledBookings.size());
        report.setTotalBookings(totalBookings);
        report.setTotalEarnings(totalEarnings);
        report.setTotalRefund(totalRefund);

        return report;
    }

    @Override
    public List<Booking> getAllSaloons() {
        return bookingRepository.findAll();
    }
}
