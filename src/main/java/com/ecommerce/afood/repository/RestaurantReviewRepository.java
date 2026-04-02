package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.RestaurantReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RestaurantReviewRepository extends JpaRepository<RestaurantReview, UUID> {
    boolean existsByOrderId(UUID orderId);
    List<RestaurantReview> findByRestaurantId(UUID restaurantId);
}
