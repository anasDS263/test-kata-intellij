package com.delivery.controller;

import com.delivery.model.DeliveryMode;
import com.delivery.dto.DeliveryModeDTO;
import com.delivery.service.DeliveryModeService;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/delivery-modes")
@RequiredArgsConstructor
public class DeliveryModeController {

    private final DeliveryModeService deliveryModeService;

    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<DeliveryModeDTO>>> getAllDeliveryModes() {
        List<EntityModel<DeliveryModeDTO>> modes = deliveryModeService.getAllDeliveryModes()
                .stream()
                .map(this::convertToDTO)
                .map(dto -> EntityModel.of(dto,
                        linkTo(methodOn(DeliveryModeController.class).getDeliveryModeById(dto.getId())).withSelfRel(),
                        linkTo(methodOn(DeliveryModeController.class).getAllDeliveryModes()).withRel("all-modes")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(modes,
                linkTo(methodOn(DeliveryModeController.class).getAllDeliveryModes()).withSelfRel()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<DeliveryModeDTO>> getDeliveryModeById(@PathVariable Long id) {
        return deliveryModeService.getDeliveryModeById(id)
                .map(mode -> EntityModel.of(convertToDTO(mode),
                        linkTo(methodOn(DeliveryModeController.class).getDeliveryModeById(id)).withSelfRel(),
                        linkTo(methodOn(DeliveryModeController.class).getAllDeliveryModes()).withRel("all-modes")))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<EntityModel<DeliveryModeDTO>> createDeliveryMode(@RequestBody DeliveryModeDTO modeDTO) {
        DeliveryMode mode = new DeliveryMode();
        mode.setMode(DeliveryMode.DeliveryModeType.valueOf(modeDTO.getMode()));
        mode.setDescription(modeDTO.getDescription());
        mode.setEstimatedDays(modeDTO.getEstimatedDays());

        DeliveryMode savedMode = deliveryModeService.createDeliveryMode(mode);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(EntityModel.of(convertToDTO(savedMode),
                linkTo(methodOn(DeliveryModeController.class).getDeliveryModeById(savedMode.getId())).withSelfRel(),
                linkTo(methodOn(DeliveryModeController.class).getAllDeliveryModes()).withRel("all-modes")));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<DeliveryModeDTO>> updateDeliveryMode(@PathVariable Long id, @RequestBody DeliveryModeDTO modeDTO) {
        DeliveryMode mode = new DeliveryMode();
        mode.setDescription(modeDTO.getDescription());
        mode.setEstimatedDays(modeDTO.getEstimatedDays());

        DeliveryMode updatedMode = deliveryModeService.updateDeliveryMode(id, mode);
        
        return ResponseEntity.ok(EntityModel.of(convertToDTO(updatedMode),
                linkTo(methodOn(DeliveryModeController.class).getDeliveryModeById(id)).withSelfRel(),
                linkTo(methodOn(DeliveryModeController.class).getAllDeliveryModes()).withRel("all-modes")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeliveryMode(@PathVariable Long id) {
        deliveryModeService.deleteDeliveryMode(id);
        return ResponseEntity.noContent().build();
    }

    private DeliveryModeDTO convertToDTO(DeliveryMode mode) {
        return new DeliveryModeDTO(
                mode.getId(),
                mode.getMode().toString(),
                mode.getDescription(),
                mode.getEstimatedDays()
        );
    }
}

