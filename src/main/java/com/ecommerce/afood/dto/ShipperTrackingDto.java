package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShipperTrackingDto {
    private UUID orderId;
    private String orderStatus;

    private UUID shipperId;
    private String shipperName;
    private String phone;
    private String licensePlate;

    private String currentLocation;
    private Double currentLatitude;
    private Double currentLongitude;

    private Instant updatedAt;
}
