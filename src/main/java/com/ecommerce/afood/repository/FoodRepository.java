package com.ecommerce.afood.repository;

import com.ecommerce.afood.enums.FoodStatus;
import com.ecommerce.afood.model.Food;
import com.ecommerce.afood.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FoodRepository extends JpaRepository<Food, UUID> {
    // ✅ Lấy toàn bộ món của một restaurant
    List<Food> findByRestaurantId(UUID restaurantId);

    // ✅ Lấy tất cả món theo trạng thái (ví dụ AVAILABLE)
    List<Food> findByStatus(FoodStatus status);

    List<Food> findByCategoryId(UUID categoryId);
    List<Food> findByCategoryIdAndStatus(UUID categoryId, FoodStatus status);
}
