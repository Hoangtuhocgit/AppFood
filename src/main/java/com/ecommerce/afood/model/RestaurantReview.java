package com.ecommerce.afood.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "restaurant_review")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantReview {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // nếu bạn muốn ràng đơn nào được đánh giá thì để thêm
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    private Double  rating;     // 1..5
    private String comment;

    private LocalDateTime createdAt = LocalDateTime.now();
}
