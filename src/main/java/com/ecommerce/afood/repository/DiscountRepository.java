package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.Discount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DiscountRepository extends JpaRepository<Discount, UUID> {
    Optional<Discount> findByCode(String code);

    List<Discount> findByRestaurantId(UUID restaurantId);
}
