package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.RateRequest;
import com.ecommerce.afood.dto.ReviewDto;
import com.ecommerce.afood.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ReviewController {

    private final ReviewService reviewService;

    // ---------- Đánh giá nhà hàng ----------
    @PostMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewDto> reviewRestaurant(
            Authentication authentication,
            @PathVariable UUID restaurantId,
            @RequestBody RateRequest request
    ) {
        String email = authentication.getName();
        UUID customerId = reviewService.getCustomerIdByEmail(email);
        return ResponseEntity.ok(reviewService.reviewRestaurant(customerId, restaurantId, request));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReviewDto>> getRestaurantReviews(@PathVariable UUID restaurantId) {
        return ResponseEntity.ok(reviewService.getRestaurantReviews(restaurantId));
    }

    // ---------- Đánh giá shipper ----------
    @PostMapping("/shipper/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewDto> reviewShipper(
            @PathVariable UUID orderId,
            @RequestBody RateRequest request
    ) {
        return ResponseEntity.ok(reviewService.reviewShipper(orderId, request));
    }

    @GetMapping("/shipper/{shipperId}")
    public ResponseEntity<List<ReviewDto>> getShipperReviews(@PathVariable UUID shipperId) {
        return ResponseEntity.ok(reviewService.getShipperReviews(shipperId));
    }
}
