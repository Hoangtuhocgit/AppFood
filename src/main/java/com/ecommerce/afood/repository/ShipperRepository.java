package com.ecommerce.afood.repository;

import com.ecommerce.afood.enums.ShipperStatus;
import com.ecommerce.afood.model.Shipper;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShipperRepository extends JpaRepository<Shipper, UUID> {
    Optional<Shipper> findByEmail(String email);

    List<Shipper> findByShipperStatus(ShipperStatus status);
}
