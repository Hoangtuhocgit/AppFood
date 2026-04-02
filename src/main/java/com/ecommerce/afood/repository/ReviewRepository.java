package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findByRestaurantId(UUID restaurantId);
    List<Review> findByFoodId(UUID foodId);
}
