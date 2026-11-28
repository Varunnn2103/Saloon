package com.Varun.boooking.service.Service.Impl;

import com.Varun.boooking.service.DTO.BookingRequest;
import com.Varun.boooking.service.DTO.SaloonDTO;
import com.Varun.boooking.service.DTO.ServiceDTO;
import com.Varun.boooking.service.DTO.UserDTO;
import com.Varun.boooking.service.Repository.BookingRepository;
import com.Varun.boooking.service.model.Booking;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookingServiceImplTest {
    @Test
    void createsBookingUsingSelectedServicesAndIgnoresClientEndTime() throws Exception {
        BookingRepository repository = mock(BookingRepository.class);
        when(repository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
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
        haircut.setSaloonId(9L);
        haircut.setDuration(30);
        haircut.setPrice(400);
        ServiceDTO coloring = new ServiceDTO();
        coloring.setId(6L);
        coloring.setSaloonId(9L);
        coloring.setDuration(45);
        coloring.setPrice(800);

        Booking booking = service.createBooking(request, user(3L), saloon, Set.of(haircut, coloring));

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

        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.createBooking(new BookingRequest(), user(3L), saloon, Set.of(serviceFromOtherSaloon)));
    }

    private UserDTO user(Long id) {
        UserDTO user = new UserDTO();
        user.setId(id);
        return user;
    }
}
