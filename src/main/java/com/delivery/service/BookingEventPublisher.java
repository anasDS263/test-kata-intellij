package com.delivery.service;

import com.delivery.model.Booking;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishBookingConfirmed(Booking booking) {
        try {
            String message = objectMapper.writeValueAsString(booking);
            sendMessage("booking-events", "booking.confirmed", message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish booking confirmed event", e);
        }
    }

    public void publishBookingCancelled(Long bookingId) {
        String message = "Booking cancelled: " + bookingId;
        sendMessage("booking-events", "booking.cancelled", message);
    }

    private void sendMessage(String topic, String eventType, String payload) {
        Message<String> message = MessageBuilder
                .withPayload(payload)
                .setHeader(KafkaHeaders.TOPIC, topic)
                .setHeader("event-type", eventType)
                .build();

        kafkaTemplate.send(message);
    }
}

