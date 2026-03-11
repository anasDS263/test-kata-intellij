package com.delivery.controller;

import com.delivery.model.DeliveryMode;
import com.delivery.dto.DeliveryModeDTO;
import com.delivery.service.DeliveryModeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DeliveryModeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DeliveryModeService deliveryModeService;

    @Autowired
    private ObjectMapper objectMapper;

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
    void testGetAllDeliveryModes() throws Exception {
        mockMvc.perform(get("/api/delivery-modes"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetDeliveryModeById() throws Exception {
        when(deliveryModeService.getDeliveryModeById(1L)).thenReturn(Optional.of(testMode));

        mockMvc.perform(get("/api/delivery-modes/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testCreateDeliveryMode() throws Exception {
        DeliveryModeDTO dto = new DeliveryModeDTO(null, "DRIVE", "Test", 0);
        when(deliveryModeService.createDeliveryMode(any())).thenReturn(testMode);

        mockMvc.perform(post("/api/delivery-modes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }
}

