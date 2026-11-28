package com.varun.saloon.booking.service;

import com.varun.saloon.booking.dto.BookingRequest;
import com.varun.saloon.booking.model.Booking;
import com.varun.saloon.booking.model.BookingStatus;
import com.varun.saloon.booking.model.SaloonReport;
import com.varun.saloon.booking.repository.BookingRepository;
import com.varun.saloon.offering.dto.ServiceDTO;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.repository.SaloonRepository;
import com.varun.saloon.user.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final SaloonRepository saloonRepository;

    public BookingServiceImpl(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
        this.saloonRepository = null;
    }

    @Autowired
    public BookingServiceImpl(BookingRepository bookingRepository, SaloonRepository saloonRepository) {
        this.bookingRepository = bookingRepository;
        this.saloonRepository = saloonRepository;
    }

    @Override
    @Transactional(rollbackFor = java.lang.Exception.class)
    public Booking createBooking(BookingRequest booking, UserDTO user, SaloonDTO saloonDTO, Set<ServiceDTO> serviceDTOSet) throws Exception {
        if (serviceDTOSet == null || serviceDTOSet.isEmpty()) {
            throw new IllegalArgumentException("At least one valid service is required");
        }
        if (serviceDTOSet.stream().anyMatch(service -> !saloonDTO.getId().equals(service.getSaloonId()))) {
            throw new IllegalArgumentException("Every selected service must belong to the requested saloon");
        }
        if (saloonDTO.getIsActive() != null && !saloonDTO.getIsActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Saloon is not accepting bookings");
        }

        // Under high concurrency, acquire row lock on saloon to serialize slot booking for this saloon
        if (saloonRepository != null) {
            saloonRepository.findByIdWithLock(saloonDTO.getId());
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
                                       LocalDateTime bookingEndTime) {
        LocalDateTime saloonOpenTime = saloonDTO.getOpenTime().atDate(bookingStartTime.toLocalDate());
        LocalDateTime saloonCloseTime = saloonDTO.getCloseTime().atDate(bookingStartTime.toLocalDate());
        if (bookingStartTime.isBefore(saloonOpenTime) || bookingEndTime.isAfter(saloonCloseTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Booking time must be within saloon operating hours");
        }

        long overlapping = bookingRepository.countOverlappingBookings(saloonDTO.getId(), bookingStartTime, bookingEndTime);
        if (overlapping > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Time slot is not available");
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
    @Cacheable(value = "bookings", key = "#id")
    public Booking getBookingById(Long id) throws Exception {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new Exception("Booking not found with id: " + id));
    }

    @Override
    @CacheEvict(value = "bookings", key = "#bookingId")
    public Booking updateBookingStatus(Long bookingId, BookingStatus status) throws Exception {
        Booking booking = getBookingById(bookingId);
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    @Override
    public List<Booking> getBookingByDate(LocalDate date, Long saloonId) {
        if (date == null) {
            return bookingRepository.findBySaloonId(saloonId);
        }
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return bookingRepository.findBySaloonIdAndDateRange(saloonId, startOfDay, endOfDay);
    }

    @Override
    public SaloonReport getSaloonReport(Long saloonId) {
        long totalBookings = bookingRepository.countBySaloonId(saloonId);
        long completedBookings = bookingRepository.countBySaloonIdAndStatus(saloonId, BookingStatus.COMPLETED);
        long cancelledBookings = bookingRepository.countBySaloonIdAndStatus(saloonId, BookingStatus.CANCELLED);
        Long totalEarnings = bookingRepository.sumTotalPriceBySaloonIdAndStatus(saloonId, BookingStatus.COMPLETED);
        Long totalRefund = bookingRepository.sumTotalPriceBySaloonIdAndStatus(saloonId, BookingStatus.CANCELLED);

        SaloonReport report = new SaloonReport();
        report.setSaloonId(saloonId);
        report.setTotalBookings((int) totalBookings);
        report.setCompletedBookings((int) completedBookings);
        report.setCancelledBookings((int) cancelledBookings);
        report.setTotalEarnings(totalEarnings != null ? totalEarnings.intValue() : 0);
        report.setTotalRefund(totalRefund != null ? totalRefund.doubleValue() : 0.0);

        return report;
    }

    @Override
    @Cacheable(value = "bookings", key = "'all_bookings'")
    public List<Booking> getAllSaloons() {
        return bookingRepository.findAll();
    }
}
