package com.delivery.service;

import com.delivery.model.TimeSlot;
import com.delivery.model.DeliveryMode;
import com.delivery.repository.TimeSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeSlotServiceTest {

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @InjectMocks
    private TimeSlotService timeSlotService;

    private TimeSlot testSlot;
    private DeliveryMode testMode;

    @BeforeEach
    void setUp() {
        testMode = new DeliveryMode();
        testMode.setId(1L);
        testMode.setMode(DeliveryMode.DeliveryModeType.DRIVE);

        testSlot = new TimeSlot();
        testSlot.setId(1L);
        testSlot.setDeliveryMode(testMode);
        testSlot.setDate(LocalDateTime.now());
        testSlot.setStartTime(LocalTime.of(9, 0));
        testSlot.setEndTime(LocalTime.of(12, 0));
        testSlot.setMaxCapacity(10);
        testSlot.setAvailableSlots(10);
    }

    @Test
    void testGetTimeSlotById() {
        when(timeSlotRepository.findById(1L)).thenReturn(Optional.of(testSlot));

        Optional<TimeSlot> result = timeSlotService.getTimeSlotById(1L);

        assertTrue(result.isPresent());
        assertEquals(10, result.get().getAvailableSlots());
        verify(timeSlotRepository, times(1)).findById(1L);
    }

    @Test
    void testCreateTimeSlot() {
        when(timeSlotRepository.save(testSlot)).thenReturn(testSlot);

        TimeSlot result = timeSlotService.createTimeSlot(testSlot);

        assertNotNull(result);
        assertEquals(10, result.getAvailableSlots());
        verify(timeSlotRepository, times(1)).save(testSlot);
    }

    @Test
    void testTimeSlotIsAvailable() {
        assertTrue(testSlot.isAvailable());
        testSlot.setAvailableSlots(0);
        assertFalse(testSlot.isAvailable());
    }

    @Test
    void testBookSlot() {
        testSlot.bookSlot();
        assertEquals(9, testSlot.getAvailableSlots());
    }

    @Test
    void testCancelBooking() {
        testSlot.setAvailableSlots(5);
        testSlot.cancelBooking();
        assertEquals(6, testSlot.getAvailableSlots());
    }
}

