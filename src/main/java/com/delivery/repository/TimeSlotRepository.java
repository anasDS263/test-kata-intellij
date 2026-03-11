package com.delivery.repository;

import com.delivery.model.TimeSlot;
import com.delivery.model.DeliveryMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    List<TimeSlot> findByDeliveryModeAndActiveTrueAndAvailableSlots(DeliveryMode deliveryMode, int available);

    @Query("SELECT ts FROM TimeSlot ts WHERE ts.deliveryMode = :deliveryMode AND ts.active = true AND ts.date >= :startDate AND ts.date <= :endDate AND ts.availableSlots > 0")
    List<TimeSlot> findAvailableSlotsByModeAndDateRange(@Param("deliveryMode") DeliveryMode deliveryMode, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}

