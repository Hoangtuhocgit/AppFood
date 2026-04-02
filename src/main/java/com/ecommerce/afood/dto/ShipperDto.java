package com.ecommerce.afood.dto;

import com.ecommerce.afood.enums.ShipperStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShipperDto {
    private UUID id;
    private String fullName;
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String phone;
    private String address;
    private String avatar;
    private String licensePlate;
//    private String currentLocation;
//
//    // ✅ thêm 2 trường tracking
//    private Double currentLatitude;
//    private Double currentLongitude;

    private ShipperStatus shipperStatus; // PENDING, ONLINE, BUSY, OFFLINE, BANNED
}
