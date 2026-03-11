package com.delivery.controller;

import com.delivery.model.TimeSlot;
import com.delivery.model.DeliveryMode;
import com.delivery.dto.TimeSlotDTO;
import com.delivery.service.TimeSlotService;
import com.delivery.service.DeliveryModeService;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/time-slots")
@RequiredArgsConstructor
public class TimeSlotController {

    private final TimeSlotService timeSlotService;
    private final DeliveryModeService deliveryModeService;

    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<TimeSlotDTO>>> getAllTimeSlots() {
        List<EntityModel<TimeSlotDTO>> slots = timeSlotService.getAllTimeSlots()
                .stream()
                .map(this::convertToDTO)
                .map(dto -> EntityModel.of(dto,
                        linkTo(methodOn(TimeSlotController.class).getTimeSlotById(dto.getId())).withSelfRel()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(slots,
                linkTo(methodOn(TimeSlotController.class).getAllTimeSlots()).withSelfRel()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<TimeSlotDTO>> getTimeSlotById(@PathVariable Long id) {
        return timeSlotService.getTimeSlotById(id)
                .map(slot -> EntityModel.of(convertToDTO(slot),
                        linkTo(methodOn(TimeSlotController.class).getTimeSlotById(id)).withSelfRel(),
                        linkTo(methodOn(TimeSlotController.class).getAllTimeSlots()).withRel("all-slots")))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-mode/{modeId}")
    public ResponseEntity<CollectionModel<EntityModel<TimeSlotDTO>>> getSlotsByMode(@PathVariable Long modeId) {
        DeliveryMode mode = deliveryModeService.getDeliveryModeById(modeId)
                .orElseThrow(() -> new IllegalArgumentException("Delivery mode not found"));

        List<EntityModel<TimeSlotDTO>> slots = timeSlotService.getAvailableSlotsByMode(mode)
                .stream()
                .map(this::convertToDTO)
                .map(dto -> EntityModel.of(dto,
                        linkTo(methodOn(TimeSlotController.class).getTimeSlotById(dto.getId())).withSelfRel()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(slots,
                linkTo(methodOn(TimeSlotController.class).getSlotsByMode(modeId)).withSelfRel()));
    }

    @GetMapping("/by-mode-and-date/{modeId}")
    public ResponseEntity<CollectionModel<EntityModel<TimeSlotDTO>>> getSlotsByModeAndDate(
            @PathVariable Long modeId,
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {

        DeliveryMode mode = deliveryModeService.getDeliveryModeById(modeId)
                .orElseThrow(() -> new IllegalArgumentException("Delivery mode not found"));

        List<EntityModel<TimeSlotDTO>> slots = timeSlotService.getAvailableSlotsByModeAndDateRange(mode, startDate, endDate)
                .stream()
                .map(this::convertToDTO)
                .map(dto -> EntityModel.of(dto,
                        linkTo(methodOn(TimeSlotController.class).getTimeSlotById(dto.getId())).withSelfRel()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(slots,
                linkTo(methodOn(TimeSlotController.class).getSlotsByModeAndDate(modeId, startDate, endDate)).withSelfRel()));
    }

    @PostMapping
    public ResponseEntity<EntityModel<TimeSlotDTO>> createTimeSlot(@RequestBody TimeSlotDTO slotDTO) {
        DeliveryMode mode = deliveryModeService.getDeliveryModeById(slotDTO.getId())
                .orElseThrow(() -> new IllegalArgumentException("Delivery mode not found"));

        TimeSlot slot = new TimeSlot();
        slot.setDeliveryMode(mode);
        slot.setDate(slotDTO.getDate());
        slot.setStartTime(slotDTO.getStartTime());
        slot.setEndTime(slotDTO.getEndTime());
        slot.setMaxCapacity(slotDTO.getMaxCapacity());

        TimeSlot savedSlot = timeSlotService.createTimeSlot(slot);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(EntityModel.of(convertToDTO(savedSlot),
                linkTo(methodOn(TimeSlotController.class).getTimeSlotById(savedSlot.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<TimeSlotDTO>> updateTimeSlot(@PathVariable Long id, @RequestBody TimeSlotDTO slotDTO) {
        TimeSlot slot = new TimeSlot();
        slot.setStartTime(slotDTO.getStartTime());
        slot.setEndTime(slotDTO.getEndTime());
        slot.setMaxCapacity(slotDTO.getMaxCapacity());

        TimeSlot updatedSlot = timeSlotService.updateTimeSlot(id, slot);
        
        return ResponseEntity.ok(EntityModel.of(convertToDTO(updatedSlot),
                linkTo(methodOn(TimeSlotController.class).getTimeSlotById(id)).withSelfRel()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTimeSlot(@PathVariable Long id) {
        timeSlotService.deleteTimeSlot(id);
        return ResponseEntity.noContent().build();
    }

    private TimeSlotDTO convertToDTO(TimeSlot slot) {
        return new TimeSlotDTO(
                slot.getId(),
                slot.getDeliveryMode().getMode().toString(),
                slot.getDate(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.getMaxCapacity(),
                slot.getAvailableSlots(),
                slot.isAvailable()
        );
    }
}

