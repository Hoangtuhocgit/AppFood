package com.ecommerce.afood.dto;

import com.ecommerce.afood.enums.RestaurantStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantDto {
    private UUID id;      // id users
    private String fullName; // chủ quán
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String restaurantName;      // tên quán hiển thị
    private String avatar;
    private String address;
    private String phone;
    private String openTime;
    private String closeTime;
    private Double rating;
    private RestaurantStatus status;
}
