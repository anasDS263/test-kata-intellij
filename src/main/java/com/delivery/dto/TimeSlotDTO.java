package com.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeSlotDTO {
    private Long id;
    private String deliveryMode;
    private LocalDateTime date;
    private LocalTime startTime;
    private LocalTime endTime;
    private int maxCapacity;
    private int availableSlots;
    private boolean available;
}

