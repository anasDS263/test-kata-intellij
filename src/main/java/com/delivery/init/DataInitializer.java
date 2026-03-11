package com.delivery.init;

import com.delivery.model.DeliveryMode;
import com.delivery.model.TimeSlot;
import com.delivery.repository.DeliveryModeRepository;
import com.delivery.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final DeliveryModeRepository deliveryModeRepository;
    private final TimeSlotRepository timeSlotRepository;

    @Override
    public void run(String... args) throws Exception {
        if (deliveryModeRepository.count() == 0) {
            initializeDeliveryModes();
        }
        if (timeSlotRepository.count() == 0) {
            initializeTimeSlots();
        }
    }

    private void initializeDeliveryModes() {
        DeliveryMode drive = new DeliveryMode();
        drive.setMode(DeliveryMode.DeliveryModeType.DRIVE);
        drive.setDescription("Collect in store");
        drive.setEstimatedDays(0);
        deliveryModeRepository.save(drive);

        DeliveryMode delivery = new DeliveryMode();
        delivery.setMode(DeliveryMode.DeliveryModeType.DELIVERY);
        delivery.setDescription("Standard delivery");
        delivery.setEstimatedDays(3);
        deliveryModeRepository.save(delivery);

        DeliveryMode deliveryToday = new DeliveryMode();
        deliveryToday.setMode(DeliveryMode.DeliveryModeType.DELIVERY_TODAY);
        deliveryToday.setDescription("Delivery today");
        deliveryToday.setEstimatedDays(0);
        deliveryModeRepository.save(deliveryToday);

        DeliveryMode deliveryAsap = new DeliveryMode();
        deliveryAsap.setMode(DeliveryMode.DeliveryModeType.DELIVERY_ASAP);
        deliveryAsap.setDescription("Delivery ASAP");
        deliveryAsap.setEstimatedDays(1);
        deliveryModeRepository.save(deliveryAsap);
    }

    private void initializeTimeSlots() {
        DeliveryMode drive = deliveryModeRepository.findByMode(DeliveryMode.DeliveryModeType.DRIVE).orElse(null);
        DeliveryMode delivery = deliveryModeRepository.findByMode(DeliveryMode.DeliveryModeType.DELIVERY).orElse(null);
        DeliveryMode deliveryToday = deliveryModeRepository.findByMode(DeliveryMode.DeliveryModeType.DELIVERY_TODAY).orElse(null);

        if (drive != null) {
            TimeSlot slot1 = new TimeSlot();
            slot1.setDeliveryMode(drive);
            slot1.setDate(LocalDateTime.now());
            slot1.setStartTime(LocalTime.of(9, 0));
            slot1.setEndTime(LocalTime.of(12, 0));
            slot1.setMaxCapacity(10);
            slot1.setAvailableSlots(10);
            timeSlotRepository.save(slot1);

            TimeSlot slot2 = new TimeSlot();
            slot2.setDeliveryMode(drive);
            slot2.setDate(LocalDateTime.now());
            slot2.setStartTime(LocalTime.of(14, 0));
            slot2.setEndTime(LocalTime.of(17, 0));
            slot2.setMaxCapacity(10);
            slot2.setAvailableSlots(10);
            timeSlotRepository.save(slot2);
        }

        if (delivery != null) {
            for (int i = 1; i <= 3; i++) {
                TimeSlot slot = new TimeSlot();
                slot.setDeliveryMode(delivery);
                slot.setDate(LocalDateTime.now().plusDays(i));
                slot.setStartTime(LocalTime.of(8, 0));
                slot.setEndTime(LocalTime.of(17, 0));
                slot.setMaxCapacity(20);
                slot.setAvailableSlots(20);
                timeSlotRepository.save(slot);
            }
        }

        if (deliveryToday != null) {
            TimeSlot slot = new TimeSlot();
            slot.setDeliveryMode(deliveryToday);
            slot.setDate(LocalDateTime.now());
            slot.setStartTime(LocalTime.of(10, 0));
            slot.setEndTime(LocalTime.of(20, 0));
            slot.setMaxCapacity(15);
            slot.setAvailableSlots(15);
            timeSlotRepository.save(slot);
        }
    }
}

