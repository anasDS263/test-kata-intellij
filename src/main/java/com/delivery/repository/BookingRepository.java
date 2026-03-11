package com.delivery.repository;

import com.delivery.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerId(String customerId);
    List<Booking> findByTimeSlotId(Long timeSlotId);
}

