package com.delivery.service;

import com.delivery.model.DeliveryMode;
import com.delivery.repository.DeliveryModeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeliveryModeService {

    private final DeliveryModeRepository deliveryModeRepository;

    @Cacheable("deliveryModes")
    public List<DeliveryMode> getAllDeliveryModes() {
        return deliveryModeRepository.findAll();
    }

    @Cacheable(value = "deliveryMode", key = "#id")
    public Optional<DeliveryMode> getDeliveryModeById(Long id) {
        return deliveryModeRepository.findById(id);
    }

    @Cacheable(value = "deliveryMode", key = "#mode")
    public Optional<DeliveryMode> getDeliveryModeByType(DeliveryMode.DeliveryModeType mode) {
        return deliveryModeRepository.findByMode(mode);
    }

    @CacheEvict(value = "deliveryModes", allEntries = true)
    public DeliveryMode createDeliveryMode(DeliveryMode deliveryMode) {
        return deliveryModeRepository.save(deliveryMode);
    }

    @CacheEvict(value = {"deliveryMode", "deliveryModes"}, allEntries = true)
    public DeliveryMode updateDeliveryMode(Long id, DeliveryMode deliveryMode) {
        return deliveryModeRepository.findById(id)
                .map(existingMode -> {
                    existingMode.setDescription(deliveryMode.getDescription());
                    existingMode.setEstimatedDays(deliveryMode.getEstimatedDays());
                    return deliveryModeRepository.save(existingMode);
                })
                .orElseThrow(() -> new IllegalArgumentException("Delivery mode not found"));
    }

    @CacheEvict(value = {"deliveryMode", "deliveryModes"}, allEntries = true)
    public void deleteDeliveryMode(Long id) {
        deliveryModeRepository.deleteById(id);
    }
}

