package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.RateRequest;
import com.ecommerce.afood.dto.ReviewDto;
import com.ecommerce.afood.dto.review.ReviewCreateRequest;

import java.util.List;
import java.util.UUID;

public interface ReviewService {
    // CUSTOMER đánh giá nhà hàng
    ReviewDto reviewRestaurant(UUID customerId, UUID restaurantId, RateRequest request);

    // CUSTOMER đánh giá shipper
    ReviewDto reviewShipper(UUID orderId, RateRequest request);

    // Lấy danh sách review nhà hàng
    List<ReviewDto> getRestaurantReviews(UUID restaurantId);

    // Lấy danh sách review shipper
    List<ReviewDto> getShipperReviews(UUID shipperId);

    // Lấy customerId từ email (dựa vào token)
    UUID getCustomerIdByEmail(String email);

}
