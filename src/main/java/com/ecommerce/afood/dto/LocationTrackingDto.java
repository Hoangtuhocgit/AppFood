package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationTrackingDto {
    private UUID id;
    private UUID shipperId;
    private UUID orderId;
    private Double latitude;
    private Double longitude;
    private Instant updatedAt;
    private String status; // ACTIVE, DELIVERING, OFFLINE
}
