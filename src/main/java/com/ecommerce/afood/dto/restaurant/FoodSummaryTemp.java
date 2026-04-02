package com.ecommerce.afood.dto.restaurant;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.ecommerce.afood.enums.OrderStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FoodSummaryTemp {
    private UUID orderId;
    private OrderStatus status; // trạng thái đơn (PENDING, CONFIRMED, ...)
    private UUID customerId;
    private String fullName;
    private String email;
    private String phone;
    private UUID foodId;
    private String foodName;
    private Long totalQuantity;
    private Instant orderDate; // thời gian đặt hàng
    private BigDecimal price; // giá tại thời điểm đặt
    private BigDecimal lineTotal; // price * quantity
}