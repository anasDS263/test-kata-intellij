package com.delivery.listener;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class BookingEventListener {

    @KafkaListener(topics = "booking-events", groupId = "booking-group")
    public void listen(String message) {
        System.out.println("Received booking event: " + message);
        // Handle booking events
    }
}

