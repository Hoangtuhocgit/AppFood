package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewDto {
    private UUID id;
    private UUID customerId;
    private UUID restaurantId;
    private UUID foodId;
    private Integer rating;
    private String comment;
    private Instant createdAt;
}
