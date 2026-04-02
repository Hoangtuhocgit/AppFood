package com.ecommerce.afood.dto.restaurant;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class CustomerWithFoodsDto {
    private UUID orderId;
    private String status; // trạng thái đơn hàng
    private UUID customerId;
    private String fullName;
    private String email;
    private String phone;
    private Instant orderDate; // thời gian đặt hàng
    private BigDecimal subtotal; // tiền gốc
    private BigDecimal discountAmount; // tổng tiền giảm
    private BigDecimal totalAmount; // số phải trả
    private String note; // ghi chú đơn hàng

    private List<FoodSummaryDto> foods = new ArrayList<>();
}
