package com.varun.saloon.booking.controller;

import com.varun.saloon.booking.dto.BookingDTO;
import com.varun.saloon.booking.dto.BookingRequest;
import com.varun.saloon.booking.dto.BookingSlotDTO;
import com.varun.saloon.booking.mapper.BookingMapper;
import com.varun.saloon.booking.model.Booking;
import com.varun.saloon.booking.model.BookingStatus;
import com.varun.saloon.booking.model.SaloonReport;
import com.varun.saloon.booking.service.BookingService;
import com.varun.saloon.offering.dto.ServiceDTO;
import com.varun.saloon.offering.model.ServiceOffering;
import com.varun.saloon.offering.service.ServiceOfferingService;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.mapper.SaloonMapper;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.service.SaloonService;
import com.varun.saloon.user.dto.UserDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final SaloonService saloonService;
    private final ServiceOfferingService serviceOfferingService;

    @PostMapping
    public ResponseEntity<Booking> createBooking(@RequestParam Long saloonId, @Valid @RequestBody BookingRequest bookingRequest, Authentication authentication) throws Exception {
        UserDTO user = new UserDTO();
        user.setId(Long.valueOf(authentication.getName()));

        Saloon saloonEntity;
        try {
            saloonEntity = saloonService.getSaloonById(saloonId);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Saloon not found: " + saloonId, exception);
        }
        SaloonDTO saloon = SaloonMapper.mapToDTO(saloonEntity);

        Set<ServiceOffering> offerings = serviceOfferingService.getServicesByIds(bookingRequest.getServiceIds());
        Set<Long> returnedIds = offerings.stream().map(ServiceOffering::getId).collect(Collectors.toSet());
        if (returnedIds.size() != bookingRequest.getServiceIds().size()
                || !returnedIds.containsAll(bookingRequest.getServiceIds())) {
            throw new IllegalArgumentException("One or more selected services do not exist");
        }

        Set<ServiceDTO> serviceDTOSet = offerings.stream().map(this::toServiceDTO).collect(Collectors.toSet());
        if (serviceDTOSet.stream().anyMatch(service -> !saloonId.equals(service.getSaloonId()))) {
            throw new IllegalArgumentException("Every selected service must belong to the requested saloon");
        }

        Booking booking = bookingService.createBooking(bookingRequest, user, saloon, serviceDTOSet);
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/customer")
    public ResponseEntity<Set<BookingDTO>> getBookingsByCustomer(Authentication authentication) {
        List<Booking> bookings = bookingService.getBookingsByCustomer(Long.valueOf(authentication.getName()));
        return ResponseEntity.ok(getBookingDTOs(bookings));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingDTO> getBookingById(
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
        if (owner && !admin) {
            Saloon saloon = saloonService.getSaloonById(booking.getSaloonId());
            if (!Long.valueOf(authentication.getName()).equals(saloon.getOwnerId())) {
                throw new AccessDeniedException("You can only view bookings for your saloons");
            }
        }

        return ResponseEntity.ok(BookingMapper.toDTO(booking));
    }

    private Set<BookingDTO> getBookingDTOs(List<Booking> bookings) {
        return bookings.stream()
                .map(BookingMapper::toDTO)
                .collect(Collectors.toSet());
    }

    @PutMapping("/{bookingId}/status")
    public ResponseEntity<BookingDTO> updateBookingStatus(
            @PathVariable Long bookingId,
            @RequestParam BookingStatus status,
            Authentication authentication
    ) throws Exception {
        Booking existing = bookingService.getBookingById(bookingId);
        Long currentUserId = Long.valueOf(authentication.getName());
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        boolean customer = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_CUSTOMER"));

        if (customer && !admin) {
            if (!currentUserId.equals(existing.getCustomerId())) {
                throw new AccessDeniedException("You can only cancel your own bookings");
            }
            if (status != BookingStatus.CANCELLED) {
                throw new AccessDeniedException("Customers can only cancel bookings");
            }
        } else if (!admin) {
            Saloon saloon = saloonService.getSaloonById(existing.getSaloonId());
            if (!currentUserId.equals(saloon.getOwnerId())) {
                throw new AccessDeniedException("You can only manage bookings for your saloons");
            }
        }

        Booking booking = bookingService.updateBookingStatus(bookingId, status);
        return ResponseEntity.ok(BookingMapper.toDTO(booking));
    }

    @GetMapping("/slots/saloon/{saloonId}/date/{date}")
    public ResponseEntity<List<BookingSlotDTO>> getBookSlot(
            @PathVariable Long saloonId,
            @PathVariable LocalDate date
    ) throws Exception {
        List<Booking> bookings = bookingService.getBookingByDate(date, saloonId);
        List<BookingSlotDTO> slotDTOs = bookings.stream()
                .map(booking -> {
                    BookingSlotDTO slotDTO = new BookingSlotDTO();
                    slotDTO.setStartTime(booking.getStartTime());
                    slotDTO.setEndTime(booking.getEndTime());
                    return slotDTO;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(slotDTOs);
    }

    @GetMapping("/report")
    public ResponseEntity<SaloonReport> getSaloonReport(
            @RequestParam Long saloonId,
            Authentication authentication
    ) throws Exception {
        Saloon saloon = saloonService.getSaloonById(saloonId);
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page must be non-negative and size must be positive");
        }
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        List<Long> saloonIds = (admin ? saloonService.getAllSaloons()
                : saloonService.getSaloonByOwnerId(Long.valueOf(authentication.getName())))
                .stream().map(Saloon::getId).toList();
        if (saloonIds.isEmpty()) {
            return ResponseEntity.ok(Page.empty());
        }
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("startTime").descending());
        return ResponseEntity.ok(bookingService.getBookingsBySaloons(saloonIds, pageable));
    }

    private ServiceDTO toServiceDTO(ServiceOffering service) {
        ServiceDTO dto = new ServiceDTO();
        dto.setId(service.getId());
        dto.setName(service.getName());
        dto.setDescription(service.getDescription());
        dto.setPrice(service.getPrice());
        dto.setDuration(service.getDuration());
        dto.setSaloonId(service.getSaloonId());
        dto.setCategory(service.getCategoryId());
        dto.setImage(service.getImage());
        return dto;
    }
}
