package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.AdminDto;
import com.ecommerce.afood.dto.CustomerDto;
import com.ecommerce.afood.dto.RestaurantDto;
import com.ecommerce.afood.dto.ShipperDto;
import com.ecommerce.afood.dto.auth.AuthResponse;

public interface AuthService {

    AuthResponse registerAdmin(AdminDto dto);

    AuthResponse registerCustomer(CustomerDto dto);

    AuthResponse registerRestaurant(RestaurantDto dto);

    AuthResponse registerShipper(ShipperDto dto);

    AuthResponse login(String email, String password);

    AuthResponse refresh(String refreshToken);

    AuthResponse loginWithGoogle(String idToken);
}
