package com.ecommerce.afood.dto.review;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewCreateRequest {
    private UUID restaurantId;
    private UUID shipperId;
    private Integer rating;
    private String comment;
}
