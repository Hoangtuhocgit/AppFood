package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.RestaurantDto;
import com.ecommerce.afood.enums.RestaurantStatus;

import java.util.List;
import java.util.UUID;

public interface RestaurantService {
    RestaurantDto getById(UUID id);
    List<RestaurantDto> getAllPublic();
    List<RestaurantDto> getAllForAdmin();

    // mới thêm
    RestaurantDto getMyRestaurant(String ownerEmail);

    RestaurantDto updateMyRestaurant(RestaurantDto dto, String ownerEmail);
    RestaurantDto changeStatus(UUID restaurantId, String status);
    RestaurantDto updateMyStatus(String email, RestaurantStatus status);
    List<RestaurantDto> getActiveForAdmin();
}
