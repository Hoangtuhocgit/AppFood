package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.RateRequest;
import com.ecommerce.afood.dto.ReviewDto;
import com.ecommerce.afood.dto.review.ReviewCreateRequest;
import com.ecommerce.afood.enums.OrderStatus;
import com.ecommerce.afood.model.*;
import com.ecommerce.afood.repository.*;
import com.ecommerce.afood.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final RestaurantReviewRepository restaurantReviewRepository;
    private final ShipperReviewRepository shipperReviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final ShipperRepository shipperRepository;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ModelMapper mapper;

    @Override
    public ReviewDto reviewRestaurant(UUID customerId, UUID restaurantId, RateRequest request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        RestaurantReview rr = new RestaurantReview();
        rr.setCustomer(customer);
        rr.setRestaurant(restaurant);
        rr.setRating(request.getRating());
        rr.setComment(request.getComment());
        rr.setCreatedAt(LocalDateTime.now());
        restaurantReviewRepository.save(rr);

        updateRestaurantRating(restaurant, request.getRating());
        return mapper.map(rr, ReviewDto.class);
    }

    private void updateRestaurantRating(Restaurant restaurant, double newRating) {
        double oldAvg = restaurant.getRating() == null ? 0.0 : restaurant.getRating();
        int oldCount = restaurant.getRatingCount() == null ? 0 : restaurant.getRatingCount();

        double newAvg = ((oldAvg * oldCount) + newRating) / (oldCount + 1);
        restaurant.setRating(newAvg);
        restaurant.setRatingCount(oldCount + 1);

        restaurantRepository.save(restaurant);
    }

    @Override
    public ReviewDto reviewShipper(UUID orderId, RateRequest request) {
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

        boolean existed = shipperReviewRepository.existsByOrderId(orderId);
        if (existed) {
            throw new RuntimeException("You already rated this shipper for this order");
        }

        ShipperReview sr = new ShipperReview();
        sr.setOrder(order);
        sr.setShipper(shipper);
        sr.setCustomer(customer);
        sr.setRating(request.getRating());
        sr.setComment(request.getComment());
        sr.setCreatedAt(LocalDateTime.now());
        shipperReviewRepository.save(sr);

        updateShipperRating(shipper, request.getRating());
        return mapper.map(sr, ReviewDto.class);
    }

    private void updateShipperRating(Shipper shipper, double newRating) {
        double oldAvg = shipper.getRating() == null ? 0.0 : shipper.getRating();
        int oldCount = shipper.getRatingCount() == null ? 0 : shipper.getRatingCount();

        double newAvg = ((oldAvg * oldCount) + newRating) / (oldCount + 1);
        shipper.setRating(newAvg);
        shipper.setRatingCount(oldCount + 1);

        shipperRepository.save(shipper);
    }

    @Override
    public List<ReviewDto> getRestaurantReviews(UUID restaurantId) {
        return restaurantReviewRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(r -> mapper.map(r, ReviewDto.class))
                .toList();
    }

    @Override
    public List<ReviewDto> getShipperReviews(UUID shipperId) {
        return shipperReviewRepository.findByShipperId(shipperId)
                .stream()
                .map(r -> mapper.map(r, ReviewDto.class))
                .toList();
    }

    @Override
    public UUID getCustomerIdByEmail(String email) {
        return customerRepository.findByEmail(email)
                .map(Customer::getId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }
}