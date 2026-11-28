package com.Varun.boooking.service.Repository;

import com.Varun.boooking.service.model.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {

    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findBySaloonId(Long saloonId);

    Page<Booking> findBySaloonIdIn(List<Long> saloonIds, Pageable pageable);


}
