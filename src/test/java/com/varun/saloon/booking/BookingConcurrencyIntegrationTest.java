package com.varun.saloon.booking;

import com.varun.saloon.BaseIntegrationTest;
import com.varun.saloon.booking.dto.BookingRequest;
import com.varun.saloon.booking.model.Booking;
import com.varun.saloon.booking.model.BookingStatus;
import com.varun.saloon.booking.repository.BookingRepository;
import com.varun.saloon.booking.service.BookingService;
import com.varun.saloon.offering.dto.ServiceDTO;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.repository.SaloonRepository;
import com.varun.saloon.user.dto.UserDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BookingConcurrencyIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private SaloonRepository saloonRepository;

    @Autowired
    private BookingRepository bookingRepository;

    private Long testSaloonId;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        saloonRepository.deleteAll();

        Saloon saloon = new Saloon();
        saloon.setName("Concurrency Test Saloon");
        saloon.setAddress("123 Scale Ave");
        saloon.setCity("Metropolis");
        saloon.setEmail("concurrency@saloon.com");
        saloon.setPhoneNumber("+1234567890");
        saloon.setOwnerId(1L);
        saloon.setOpenTime(LocalTime.of(8, 0));
        saloon.setCloseTime(LocalTime.of(20, 0));
        saloon.setActive(true);
        Saloon saved = saloonRepository.save(saloon);
        testSaloonId = saved.getId();
    }

    @Test
    void preventsDoubleBookingUnderHighConcurrentTraffic() throws Exception {
        int numberOfThreads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch readyLatch = new CountDownLatch(numberOfThreads);
        CountDownLatch startLatch = new CountDownLatch(1);

        LocalDateTime slotTime = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0).withSecond(0).withNano(0);

        SaloonDTO saloonDTO = new SaloonDTO();
        saloonDTO.setId(testSaloonId);
        saloonDTO.setIsActive(true);
        saloonDTO.setOpenTime(LocalTime.of(8, 0));
        saloonDTO.setCloseTime(LocalTime.of(20, 0));

        ServiceDTO service = new ServiceDTO();
        service.setId(101L);
        service.setName("Rapid Styling");
        service.setSaloonId(testSaloonId);
        service.setDuration(45);
        service.setPrice(500);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        AtomicInteger otherErrors = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < numberOfThreads; i++) {
            final long customerId = 1000L + i;
            futures.add(executor.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await(); // Wait for all threads to be ready to fire simultaneously

                    BookingRequest request = new BookingRequest();
                    request.setStartTime(slotTime);
                    request.setServiceIds(Set.of(101L));

                    UserDTO customer = new UserDTO();
                    customer.setId(customerId);

                    bookingService.createBooking(request, customer, saloonDTO, Set.of(service));
                    successCount.incrementAndGet();
                } catch (org.springframework.web.server.ResponseStatusException ex) {
                    if (ex.getStatusCode().value() == 409) {
                        conflictCount.incrementAndGet();
                    } else {
                        otherErrors.incrementAndGet();
                    }
                } catch (Exception ex) {
                    otherErrors.incrementAndGet();
                }
            }));
        }

        readyLatch.await(5, TimeUnit.SECONDS);
        startLatch.countDown(); // Release all threads at the exact same instant

        for (Future<?> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        executor.shutdown();

        // Under high concurrency, exactly ONE transaction should claim the slot
        assertEquals(1, successCount.get(), "Exactly one concurrent booking should succeed");
        assertEquals(numberOfThreads - 1, conflictCount.get(), "All other concurrent attempts must be rejected with 409 Conflict");
        assertEquals(0, otherErrors.get(), "No unexpected errors should occur");

        List<Booking> bookedSlots = bookingRepository.findBySaloonId(testSaloonId);
        assertEquals(1, bookedSlots.size(), "Only one booking must exist in the database for that saloon slot");
        assertEquals(BookingStatus.PENDING, bookedSlots.get(0).getStatus());
    }
}
