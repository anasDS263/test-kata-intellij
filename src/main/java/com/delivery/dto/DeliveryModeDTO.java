package com.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryModeDTO {
    private Long id;
    private String mode;
    private String description;
    private int estimatedDays;
}

