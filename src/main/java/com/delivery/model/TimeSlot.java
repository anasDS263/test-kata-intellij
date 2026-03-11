package com.delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "time_slots")
public class TimeSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "delivery_mode_id", nullable = false)
    private DeliveryMode deliveryMode;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    @Column(nullable = false)
    private int maxCapacity;

    @Column(nullable = false)
    private int availableSlots;

    @Column(nullable = false)
    private boolean active = true;

    public boolean isAvailable() {
        return availableSlots > 0 && active;
    }

    public void bookSlot() {
        if (availableSlots > 0) {
            availableSlots--;
        }
    }

    public void cancelBooking() {
        if (availableSlots < maxCapacity) {
            availableSlots++;
        }
    }
}

