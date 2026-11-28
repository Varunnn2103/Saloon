package com.varun.saloon.booking;

import com.varun.saloon.booking.dto.BookingRequest;
import com.varun.saloon.booking.model.Booking;
import com.varun.saloon.booking.model.BookingStatus;
import com.varun.saloon.booking.model.SaloonReport;
import com.varun.saloon.booking.repository.BookingRepository;
import com.varun.saloon.booking.service.BookingServiceImpl;
import com.varun.saloon.offering.dto.ServiceDTO;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.user.dto.UserDTO;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class BookingServiceImplTest {

    @Test
    void createsBookingUsingSelectedServicesAndIgnoresClientEndTime() throws Exception {
        BookingRepository repository = mock(BookingRepository.class);
        when(repository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repository.countOverlappingBookings(any(), any(), any())).thenReturn(0L);
        BookingServiceImpl service = new BookingServiceImpl(repository);

        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        BookingRequest request = new BookingRequest();
        request.setStartTime(start);
        request.setEndTime(start.plusDays(2));
        request.setServiceIds(Set.of(5L, 6L));

        SaloonDTO saloon = new SaloonDTO();
        saloon.setId(9L);
        saloon.setIsActive(true);
        saloon.setOpenTime(LocalTime.of(9, 0));
        saloon.setCloseTime(LocalTime.of(18, 0));

        ServiceDTO haircut = new ServiceDTO();
        haircut.setId(5L);
        haircut.setName("Haircut");
        haircut.setDescription("Standard cut");
        haircut.setSaloonId(9L);
        haircut.setCategory(1L);
        haircut.setDuration(30);
        haircut.setPrice(400);

        ServiceDTO coloring = new ServiceDTO();
        coloring.setId(6L);
        coloring.setName("Coloring");
        coloring.setDescription("Color treatment");
        coloring.setSaloonId(9L);
        coloring.setCategory(1L);
        coloring.setDuration(45);
        coloring.setPrice(800);

        UserDTO user = new UserDTO();
        user.setId(3L);

        Booking booking = service.createBooking(request, user, saloon, Set.of(haircut, coloring));

        assertEquals(start, booking.getStartTime());
        assertEquals(start.plusMinutes(75), booking.getEndTime());
        assertEquals(Set.of(5L, 6L), booking.getServiceIds());
        assertEquals(1200, booking.getTotalPrice());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }

    @Test
    void rejectsServicesFromAnotherSaloon() {
        BookingRepository repository = mock(BookingRepository.class);
        BookingServiceImpl service = new BookingServiceImpl(repository);

        SaloonDTO saloon = new SaloonDTO();
        saloon.setId(9L);

        ServiceDTO serviceFromOtherSaloon = new ServiceDTO();
        serviceFromOtherSaloon.setId(5L);
        serviceFromOtherSaloon.setSaloonId(10L);

        UserDTO user = new UserDTO();
        user.setId(3L);

        assertThrows(IllegalArgumentException.class,
                () -> service.createBooking(new BookingRequest(), user, saloon, Set.of(serviceFromOtherSaloon)));
    }

    @Test
    void rejectsBookingWhenTimeSlotOverlaps() {
        BookingRepository repository = mock(BookingRepository.class);
        when(repository.countOverlappingBookings(eq(9L), any(), any())).thenReturn(1L);
        BookingServiceImpl service = new BookingServiceImpl(repository);

        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(11).withMinute(0);
        BookingRequest request = new BookingRequest();
        request.setStartTime(start);
        request.setServiceIds(Set.of(5L));

        SaloonDTO saloon = new SaloonDTO();
        saloon.setId(9L);
        saloon.setIsActive(true);
        saloon.setOpenTime(LocalTime.of(9, 0));
        saloon.setCloseTime(LocalTime.of(18, 0));

        ServiceDTO haircut = new ServiceDTO();
        haircut.setId(5L);
        haircut.setSaloonId(9L);
        haircut.setDuration(30);
        haircut.setPrice(300);

        UserDTO user = new UserDTO();
        user.setId(1L);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.createBooking(request, user, saloon, Set.of(haircut)));
        assertTrue(ex.getMessage().contains("Time slot is not available"));
    }

    @Test
    void rejectsBookingOutsideOperatingHours() {
        BookingRepository repository = mock(BookingRepository.class);
        BookingServiceImpl service = new BookingServiceImpl(repository);

        LocalDateTime earlyStart = LocalDateTime.now().plusDays(1).withHour(7).withMinute(0);
        BookingRequest request = new BookingRequest();
        request.setStartTime(earlyStart);
        request.setServiceIds(Set.of(5L));

        SaloonDTO saloon = new SaloonDTO();
        saloon.setId(9L);
        saloon.setIsActive(true);
        saloon.setOpenTime(LocalTime.of(9, 0));
        saloon.setCloseTime(LocalTime.of(18, 0));

        ServiceDTO haircut = new ServiceDTO();
        haircut.setId(5L);
        haircut.setSaloonId(9L);
        haircut.setDuration(30);
        haircut.setPrice(300);

        UserDTO user = new UserDTO();
        user.setId(1L);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.createBooking(request, user, saloon, Set.of(haircut)));
        assertTrue(ex.getMessage().contains("operating hours"));
    }

    @Test
    void retrievesBookingsByDateUsingOptimizedRangeQuery() {
        BookingRepository repository = mock(BookingRepository.class);
        BookingServiceImpl service = new BookingServiceImpl(repository);

        LocalDate date = LocalDate.of(2026, 12, 1);
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        Booking booking1 = new Booking();
        booking1.setId(101L);
        booking1.setSaloonId(5L);
        booking1.setStartTime(startOfDay.plusHours(10));

        when(repository.findBySaloonIdAndDateRange(5L, startOfDay, endOfDay)).thenReturn(List.of(booking1));

        List<Booking> results = service.getBookingByDate(date, 5L);

        assertEquals(1, results.size());
        assertEquals(101L, results.get(0).getId());
        verify(repository).findBySaloonIdAndDateRange(5L, startOfDay, endOfDay);
        verify(repository, never()).findBySaloonId(5L);
    }

    @Test
    void calculatesSaloonReportWithScalableDatabaseAggregations() {
        BookingRepository repository = mock(BookingRepository.class);
        BookingServiceImpl service = new BookingServiceImpl(repository);

        when(repository.countBySaloonId(10L)).thenReturn(25L);
        when(repository.countBySaloonIdAndStatus(10L, BookingStatus.COMPLETED)).thenReturn(20L);
        when(repository.countBySaloonIdAndStatus(10L, BookingStatus.CANCELLED)).thenReturn(3L);
        when(repository.sumTotalPriceBySaloonIdAndStatus(10L, BookingStatus.COMPLETED)).thenReturn(15000L);
        when(repository.sumTotalPriceBySaloonIdAndStatus(10L, BookingStatus.CANCELLED)).thenReturn(1200L);

        SaloonReport report = service.getSaloonReport(10L);

        assertEquals(10L, report.getSaloonId());
        assertEquals(25, report.getTotalBookings());
        assertEquals(20, report.getCompletedBookings());
        assertEquals(3, report.getCancelledBookings());
        assertEquals(15000, report.getTotalEarnings());
        assertEquals(1200.0, report.getTotalRefund());
    }
}
