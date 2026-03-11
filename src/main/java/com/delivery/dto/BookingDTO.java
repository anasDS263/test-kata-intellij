package com.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingDTO {
    private Long id;
    private String deliveryMode;
    private TimeSlotDTO timeSlot;
    private String customerId;
    private String status;
    private LocalDateTime createdAt;
}

