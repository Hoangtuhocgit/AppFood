package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.RestaurantDto;
import com.ecommerce.afood.dto.ShipperDto;
import com.ecommerce.afood.dto.UserDto;
import com.ecommerce.afood.enums.UserRole;

import java.util.List;
import java.util.UUID;

public interface AdminService {
    void approveRestaurant(UUID restaurantId);
    void approveShipper(UUID shipperId);
    void lockUser(UUID userId);
    void unlockUser(UUID userId);
    List<UserDto> getUsersByRole(UserRole role);

    // 👇 thêm mới
    List<RestaurantDto> getPendingRestaurants();
    List<ShipperDto> getPendingShippers();
}
