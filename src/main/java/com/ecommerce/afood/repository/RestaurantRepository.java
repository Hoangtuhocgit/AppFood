package com.ecommerce.afood.repository;

import com.ecommerce.afood.enums.RestaurantStatus;
import com.ecommerce.afood.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {
    List<Restaurant> findByRestaurantStatus(RestaurantStatus status);
    Optional<Restaurant> findByEmail(String email);
}
