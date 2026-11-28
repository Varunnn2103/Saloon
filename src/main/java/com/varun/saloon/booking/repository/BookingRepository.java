package com.varun.saloon.booking.repository;

import com.varun.saloon.booking.model.Booking;
import com.varun.saloon.booking.model.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findBySaloonId(Long saloonId);

    List<Booking> findBySaloonIdAndStatus(Long saloonId, BookingStatus status);

    Page<Booking> findBySaloonIdIn(List<Long> saloonIds, Pageable pageable);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.saloonId = :saloonId " +
           "AND b.status IN (com.varun.saloon.booking.model.BookingStatus.PENDING, com.varun.saloon.booking.model.BookingStatus.CONFIRMED) " +
           "AND b.startTime < :endTime AND b.endTime > :startTime")
    long countOverlappingBookings(@Param("saloonId") Long saloonId,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime);

    @Query("SELECT b FROM Booking b WHERE b.saloonId = :saloonId AND b.startTime >= :startOfDay AND b.startTime < :endOfDay")
    List<Booking> findBySaloonIdAndDateRange(@Param("saloonId") Long saloonId,
                                             @Param("startOfDay") LocalDateTime startOfDay,
                                             @Param("endOfDay") LocalDateTime endOfDay);

    long countBySaloonId(Long saloonId);

    long countBySaloonIdAndStatus(Long saloonId, BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalPrice), 0) FROM Booking b WHERE b.saloonId = :saloonId AND b.status = :status")
    Long sumTotalPriceBySaloonIdAndStatus(@Param("saloonId") Long saloonId, @Param("status") BookingStatus status);
}
