package com.delivery.repository;

import com.delivery.model.DeliveryMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DeliveryModeRepository extends JpaRepository<DeliveryMode, Long> {
    Optional<DeliveryMode> findByMode(DeliveryMode.DeliveryModeType mode);
}

