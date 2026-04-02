package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.LocationTracking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LocationTrackingRepository extends JpaRepository<LocationTracking, UUID> {
    Optional<LocationTracking> findTopByShipperIdOrderByUpdatedAtDesc(UUID shipperId);
    List<LocationTracking> findByOrderIdOrderByUpdatedAtDesc(UUID orderId);
}
