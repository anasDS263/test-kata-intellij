package com.delivery.service;

import com.delivery.model.TimeSlot;
import com.delivery.model.DeliveryMode;
import com.delivery.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;

    @Cacheable("timeSlots")
    public List<TimeSlot> getAllTimeSlots() {
        return timeSlotRepository.findAll();
    }

    @Cacheable(value = "timeSlot", key = "#id")
    public Optional<TimeSlot> getTimeSlotById(Long id) {
        return timeSlotRepository.findById(id);
    }

    public List<TimeSlot> getAvailableSlotsByMode(DeliveryMode deliveryMode) {
        return timeSlotRepository.findByDeliveryModeAndActiveTrueAndAvailableSlots(deliveryMode, 0);
    }

    public List<TimeSlot> getAvailableSlotsByModeAndDateRange(DeliveryMode deliveryMode, LocalDateTime startDate, LocalDateTime endDate) {
        return timeSlotRepository.findAvailableSlotsByModeAndDateRange(deliveryMode, startDate, endDate);
    }

    @CacheEvict(value = "timeSlots", allEntries = true)
    public TimeSlot createTimeSlot(TimeSlot timeSlot) {
        timeSlot.setAvailableSlots(timeSlot.getMaxCapacity());
        return timeSlotRepository.save(timeSlot);
    }

    @CacheEvict(value = {"timeSlot", "timeSlots"}, allEntries = true)
    public TimeSlot updateTimeSlot(Long id, TimeSlot timeSlot) {
        return timeSlotRepository.findById(id)
                .map(existingSlot -> {
                    existingSlot.setStartTime(timeSlot.getStartTime());
                    existingSlot.setEndTime(timeSlot.getEndTime());
                    existingSlot.setMaxCapacity(timeSlot.getMaxCapacity());
                    existingSlot.setActive(timeSlot.isActive());
                    return timeSlotRepository.save(existingSlot);
                })
                .orElseThrow(() -> new IllegalArgumentException("Time slot not found"));
    }

    @CacheEvict(value = {"timeSlot", "timeSlots"}, allEntries = true)
    public void deleteTimeSlot(Long id) {
        timeSlotRepository.deleteById(id);
    }
}

