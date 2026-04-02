package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.RateRequest;
import com.ecommerce.afood.enums.OrderStatus;
import com.ecommerce.afood.model.*;
import com.ecommerce.afood.repository.*;
import com.ecommerce.afood.service.RatingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final OrderRepository orderRepository;
    private final RestaurantReviewRepository restaurantReviewRepository;
    private final ShipperReviewRepository shipperReviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final ShipperRepository shipperRepository;

    @Override
    @Transactional
    public void rateRestaurant(UUID orderId, RateRequest req) {
        // 1. lấy order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 2. chỉ cho rate khi đã giao xong
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new RuntimeException("Order is not completed yet");
        }

        Restaurant restaurant = order.getRestaurant();
        Customer customer = order.getCustomer();
        if (restaurant == null || customer == null) {
            throw new RuntimeException("Order missing restaurant or customer");
        }

        // 3. (optional) tránh đánh giá trùng
        boolean existed = restaurantReviewRepository
                .existsByOrderId(orderId);
        if (existed) {
            throw new RuntimeException("You already rated this restaurant for this order");
        }

        // 4. lưu review
        RestaurantReview review = new RestaurantReview();
        review.setOrder(order);
        review.setRestaurant(restaurant);
        review.setCustomer(customer);
        review.setRating(req.getRating());
        review.setComment(req.getComment());
        review.setCreatedAt(LocalDateTime.now());
        restaurantReviewRepository.save(review);

        // 5. cập nhật điểm trung bình của restaurant
        // giả sử Restaurant có: Double rating; Integer ratingCount;
        Double oldAvg = restaurant.getRating() == null ? 0.0 : restaurant.getRating();
        Integer oldCount = restaurant.getRatingCount() == null ? 0 : restaurant.getRatingCount();

        double newAvg = ((oldAvg * oldCount) + req.getRating()) / (oldCount + 1);

        restaurant.setRating(newAvg);
        restaurant.setRatingCount(oldCount + 1);
        restaurantRepository.save(restaurant);
    }

    @Override
    @Transactional
    public void rateShipper(UUID orderId, RateRequest req) {
        // 1. lấy order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new RuntimeException("Order is not completed yet");
        }

        Shipper shipper = order.getShipper();
        Customer customer = order.getCustomer();
        if (shipper == null || customer == null) {
            throw new RuntimeException("Order missing shipper or customer");
        }

        // 2. tránh đánh giá trùng
        boolean existed = shipperReviewRepository
                .existsByOrderId(orderId);
        if (existed) {
            throw new RuntimeException("You already rated this shipper for this order");
        }

        // 3. lưu review
        ShipperReview review = new ShipperReview();
        review.setOrder(order);
        review.setShipper(shipper);
        review.setCustomer(customer);
        review.setRating(req.getRating());
        review.setComment(req.getComment());
        review.setCreatedAt(LocalDateTime.now());
        shipperReviewRepository.save(review);

        // 4. cập nhật điểm shipper
        // giả sử Shipper có: Double rating; Integer ratingCount;
        Double oldAvg = shipper.getRating() == null ? 0.0 : shipper.getRating();
        Integer oldCount = shipper.getRatingCount() == null ? 0 : shipper.getRatingCount();

        double newAvg = ((oldAvg * oldCount) + req.getRating()) / (oldCount + 1);

        shipper.setRating(newAvg);
        shipper.setRatingCount(oldCount + 1);
        shipperRepository.save(shipper);
    }
}
