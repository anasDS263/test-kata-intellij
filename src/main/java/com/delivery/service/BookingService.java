package com.delivery.service;

import com.delivery.model.Booking;
import com.delivery.model.TimeSlot;
import com.delivery.repository.BookingRepository;
import com.delivery.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Cacheable(value = "booking", key = "#id")
    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> getBookingsByCustomerId(String customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    @CacheEvict(value = "booking", allEntries = true)
    public Booking createBooking(Booking booking) {
        TimeSlot timeSlot = booking.getTimeSlot();
        
        if (!timeSlot.isAvailable()) {
            throw new IllegalArgumentException("No available slots for this time slot");
        }

        booking.setCreatedAt(LocalDateTime.now());
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        
        timeSlot.bookSlot();
        timeSlotRepository.save(timeSlot);
        
        Booking savedBooking = bookingRepository.save(booking);
        
        // Send event to Kafka
        kafkaTemplate.send("booking-events", "Booking confirmed: " + savedBooking.getId());
        
        return savedBooking;
    }

    @CacheEvict(value = "booking", allEntries = true)
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        
        TimeSlot timeSlot = booking.getTimeSlot();
        timeSlot.cancelBooking();
        timeSlotRepository.save(timeSlot);
        
        bookingRepository.save(booking);
        
        // Send event to Kafka
        kafkaTemplate.send("booking-events", "Booking cancelled: " + bookingId);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
}

