package com.delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "delivery_modes")
public class DeliveryMode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private DeliveryModeType mode;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private int estimatedDays;

    public enum DeliveryModeType {
        DRIVE,
        DELIVERY,
        DELIVERY_TODAY,
        DELIVERY_ASAP
    }
}

