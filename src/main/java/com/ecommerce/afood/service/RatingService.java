package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.RateRequest;

import java.util.UUID;

public interface RatingService {
    /**
     * Customer đánh giá nhà hàng của 1 order
     */
    void rateRestaurant(UUID orderId, RateRequest req);

    /**
     * Customer đánh giá shipper của 1 order
     */
    void rateShipper(UUID orderId, RateRequest req);
}
