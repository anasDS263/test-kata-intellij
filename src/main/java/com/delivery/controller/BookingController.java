package com.delivery.controller;

import com.delivery.model.Booking;
import com.delivery.model.TimeSlot;
import com.delivery.model.DeliveryMode;
import com.delivery.dto.BookingRequestDTO;
import com.delivery.dto.BookingDTO;
import com.delivery.dto.TimeSlotDTO;
import com.delivery.service.BookingService;
import com.delivery.service.TimeSlotService;
import com.delivery.service.DeliveryModeService;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin("*")
public class BookingController {

    private final BookingService bookingService;
    private final TimeSlotService timeSlotService;
    private final DeliveryModeService deliveryModeService;

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<BookingDTO>> getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id)
                .map(booking -> EntityModel.of(convertToDTO(booking),
                        linkTo(methodOn(BookingController.class).getBookingById(id)).withSelfRel(),
                        linkTo(methodOn(BookingController.class).getAllBookings()).withRel("all-bookings"),
                        linkTo(methodOn(BookingController.class).cancelBooking(id)).withRel("cancel")))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<CollectionModel<EntityModel<BookingDTO>>> getBookingsByCustomer(@PathVariable String customerId) {
        List<EntityModel<BookingDTO>> bookings = bookingService.getBookingsByCustomerId(customerId)
                .stream()
                .map(this::convertToDTO)
                .map(dto -> EntityModel.of(dto,
                        linkTo(methodOn(BookingController.class).getBookingById(dto.getId())).withSelfRel(),
                        linkTo(methodOn(BookingController.class).cancelBooking(dto.getId())).withRel("cancel")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(bookings,
                linkTo(methodOn(BookingController.class).getBookingsByCustomer(customerId)).withSelfRel()));
    }

    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<BookingDTO>>> getAllBookings() {
        List<EntityModel<BookingDTO>> bookings = bookingService.getAllBookings()
                .stream()
                .map(this::convertToDTO)
                .map(dto -> EntityModel.of(dto,
                        linkTo(methodOn(BookingController.class).getBookingById(dto.getId())).withSelfRel(),
                        linkTo(methodOn(BookingController.class).cancelBooking(dto.getId())).withRel("cancel")))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(bookings,
                linkTo(methodOn(BookingController.class).getAllBookings()).withSelfRel()));
    }

    @PostMapping
    public ResponseEntity<EntityModel<BookingDTO>> createBooking(@RequestBody BookingRequestDTO requestDTO) {
        DeliveryMode mode = deliveryModeService.getDeliveryModeById(requestDTO.getDeliveryModeId())
                .orElseThrow(() -> new IllegalArgumentException("Delivery mode not found"));

        TimeSlot timeSlot = timeSlotService.getTimeSlotById(requestDTO.getTimeSlotId())
                .orElseThrow(() -> new IllegalArgumentException("Time slot not found"));

        Booking booking = new Booking();
        booking.setDeliveryMode(mode);
        booking.setTimeSlot(timeSlot);
        booking.setCustomerId(requestDTO.getCustomerId());

        Booking savedBooking = bookingService.createBooking(booking);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(EntityModel.of(convertToDTO(savedBooking),
                linkTo(methodOn(BookingController.class).getBookingById(savedBooking.getId())).withSelfRel(),
                linkTo(methodOn(BookingController.class).cancelBooking(savedBooking.getId())).withRel("cancel")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return ResponseEntity.noContent().build();
    }

    private BookingDTO convertToDTO(Booking booking) {
        TimeSlot timeSlot = booking.getTimeSlot();
        TimeSlotDTO slotDTO = new TimeSlotDTO(
                timeSlot.getId(),
                timeSlot.getDeliveryMode().getMode().toString(),
                timeSlot.getDate(),
                timeSlot.getStartTime(),
                timeSlot.getEndTime(),
                timeSlot.getMaxCapacity(),
                timeSlot.getAvailableSlots(),
                timeSlot.isAvailable()
        );

        return new BookingDTO(
                booking.getId(),
                booking.getDeliveryMode().getMode().toString(),
                slotDTO,
                booking.getCustomerId(),
                booking.getStatus().toString(),
                booking.getCreatedAt()
        );
    }
}

