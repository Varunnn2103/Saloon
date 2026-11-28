package com.Varun.boooking.service.Controller;

import com.Varun.boooking.service.DTO.*;
import com.Varun.boooking.service.Mapper.BookingMapper;
import com.Varun.boooking.service.Service.BookingService;
import com.Varun.boooking.service.Client.BookingReferenceClient;
import com.Varun.boooking.service.model.Booking;
import com.Varun.boooking.service.model.SaloonReport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor

public class BookingController {

    private final BookingService bookingService;
    private final BookingReferenceClient referenceClient;


    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @RequestParam Long saloonId,
            @Valid @RequestBody BookingRequest bookingRequest,
            Authentication authentication
            ) throws Exception {

        UserDTO user = new UserDTO();
        user.setId(Long.valueOf(authentication.getName()));

        SaloonDTO saloon = referenceClient.getSaloon(saloonId);
        if (!saloonId.equals(saloon.getId())) {
            throw new IllegalArgumentException("Saloon service returned a mismatched saloon");
        }
        List<ServiceDTO> services = referenceClient.getServices(bookingRequest.getServiceIds());
        Set<Long> returnedIds = services.stream().map(ServiceDTO::getId).collect(Collectors.toSet());
        if (returnedIds.size() != bookingRequest.getServiceIds().size()
                || !returnedIds.containsAll(bookingRequest.getServiceIds())) {
            throw new IllegalArgumentException("One or more selected services do not exist");
        }
        Set<ServiceDTO> serviceDTOSet = new java.util.HashSet<>(services);
        if (serviceDTOSet.stream().anyMatch(service -> !saloonId.equals(service.getSaloonId()))) {
            throw new IllegalArgumentException("Every selected service must belong to the requested saloon");
        }

        Booking booking = bookingService.createBooking(bookingRequest
                ,user
                ,saloon
                ,serviceDTOSet);
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/customer")
    public ResponseEntity<Set<BookingDTO>> getBookingsByCustomer(Authentication authentication){

        List<Booking> bookings = bookingService.getBookingsByCustomer(Long.valueOf(authentication.getName()));

        return ResponseEntity.ok(getBookingDTOs(bookings));
    }


    @GetMapping("/{bookingId}")
    public ResponseEntity <BookingDTO> getBookingById(
            @PathVariable Long bookingId,
            Authentication authentication
    ) throws Exception {

       Booking booking = bookingService.getBookingById(bookingId);
        boolean isCustomer = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_CUSTOMER"));
        if (isCustomer && !Long.valueOf(authentication.getName()).equals(booking.getCustomerId())) {
            throw new AccessDeniedException("You can only view your own bookings");
        }
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        boolean owner = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_OWNER"));
        if (owner && !admin && !Long.valueOf(authentication.getName())
                .equals(referenceClient.getSaloon(booking.getSaloonId()).getOwnerId())) {
            throw new AccessDeniedException("You can only view bookings for your saloons");
        }

        return ResponseEntity.ok(BookingMapper.toDTO(booking));
    }

    private Set<BookingDTO> getBookingDTOs(List<Booking> bookings){
        return bookings.stream()
                .map(booking->{
                    return BookingMapper.toDTO(booking);
                }).collect(Collectors.toSet());
    }

    @PutMapping ("/{bookingId}/status")
    public ResponseEntity<BookingDTO> updateBookingStatus(
            @PathVariable Long bookingId,
            @RequestParam BookingStatus status,
            Authentication authentication
    ) throws Exception {
        Booking existing = bookingService.getBookingById(bookingId);
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && !Long.valueOf(authentication.getName())
                .equals(referenceClient.getSaloon(existing.getSaloonId()).getOwnerId())) {
            throw new AccessDeniedException("You can only manage bookings for your saloons");
        }

        Booking booking = bookingService.updateBookingStatus(bookingId,status);

        return ResponseEntity.ok(BookingMapper.toDTO(booking));
    }


    @GetMapping("/slots/saloon/{saloonId}/date/{date}")
    public ResponseEntity <List<BookingSlotDTO>>getBookSlot(
            @PathVariable Long saloonId,
            @PathVariable LocalDate date
            ) throws Exception {

        List<Booking> bookings = bookingService.getBookingByDate(date, saloonId);

        List<BookingSlotDTO> slotDTOs = bookings.stream()
                .map(booking ->{
                    BookingSlotDTO slotDTO = new BookingSlotDTO();
                    slotDTO.setStartTime(booking.getStartTime());
                    slotDTO.setEndTime(booking.getEndTime());
                    return slotDTO;
                }).collect(Collectors.toList());
//        return ResponseEntity.ok(getBookingDTOs(booking));
        return ResponseEntity.ok(slotDTOs);
    }

    @GetMapping("/report")
    public ResponseEntity<SaloonReport> getSaloonReport(
            @RequestParam Long saloonId,
            Authentication authentication
    ) throws Exception {

        SaloonDTO saloon = referenceClient.getSaloon(saloonId);
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && !Long.valueOf(authentication.getName()).equals(saloon.getOwnerId())) {
            throw new AccessDeniedException("You can only view reports for your saloons");
        }
        SaloonReport report = bookingService.getSaloonReport(saloonId);

        return ResponseEntity.ok(report);
    }

    @GetMapping
    public ResponseEntity<Page<Booking>> getBookings(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return getBookingsForAuthority(authentication, page, size);
    }

    @Deprecated
    @GetMapping("/saloons")
    public ResponseEntity<Page<Booking>> getBookingsByLegacyRoute(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return getBookingsForAuthority(authentication, page, size);
    }

    private ResponseEntity<Page<Booking>> getBookingsForAuthority(
            Authentication authentication, int page, int size) {
        if (page < 0 || size < 1) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Page must be non-negative and size must be positive");
        }
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        List<Long> saloonIds = (admin ? referenceClient.getAllSaloons()
                : referenceClient.getSaloonsByOwner(Long.valueOf(authentication.getName())))
                .stream().map(SaloonDTO::getId).toList();
        if (saloonIds.isEmpty()) {
            return ResponseEntity.ok(Page.empty());
        }
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("startTime").descending());
        return ResponseEntity.ok(bookingService.getBookingsBySaloons(saloonIds, pageable));
    }


}
