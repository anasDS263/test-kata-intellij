package com.delivery.service;

import com.delivery.model.DeliveryMode;
import com.delivery.repository.DeliveryModeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryModeServiceTest {

    @Mock
    private DeliveryModeRepository deliveryModeRepository;

    @InjectMocks
    private DeliveryModeService deliveryModeService;

    private DeliveryMode testMode;

    @BeforeEach
    void setUp() {
        testMode = new DeliveryMode();
        testMode.setId(1L);
        testMode.setMode(DeliveryMode.DeliveryModeType.DRIVE);
        testMode.setDescription("Test Drive Mode");
        testMode.setEstimatedDays(0);
    }

    @Test
    void testGetDeliveryModeById() {
        when(deliveryModeRepository.findById(1L)).thenReturn(Optional.of(testMode));

        Optional<DeliveryMode> result = deliveryModeService.getDeliveryModeById(1L);

        assertTrue(result.isPresent());
        assertEquals("Test Drive Mode", result.get().getDescription());
        verify(deliveryModeRepository, times(1)).findById(1L);
    }

    @Test
    void testCreateDeliveryMode() {
        when(deliveryModeRepository.save(testMode)).thenReturn(testMode);

        DeliveryMode result = deliveryModeService.createDeliveryMode(testMode);

        assertNotNull(result);
        assertEquals("Test Drive Mode", result.getDescription());
        verify(deliveryModeRepository, times(1)).save(testMode);
    }
}

