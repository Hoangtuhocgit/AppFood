package com.ecommerce.afood.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {
    private String email;
    private String password;
    private String fullName;
    private String phone;
    private String address;
    private String restaurantName; // chỉ dùng cho restaurant
    private String licensePlate;   // chỉ dùng cho shipper
}
