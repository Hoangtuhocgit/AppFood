package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.ShipperReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ShipperReviewRepository extends JpaRepository<ShipperReview, UUID> {
    boolean existsByOrderId(UUID orderId);
    List<ShipperReview> findByShipperId(UUID shipperId);
}
