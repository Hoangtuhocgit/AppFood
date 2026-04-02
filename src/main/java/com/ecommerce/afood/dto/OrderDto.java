package com.ecommerce.afood.dto;

import com.ecommerce.afood.dto.discount.OrderDiscountInfoDto;
import com.ecommerce.afood.enums.OrderStatus;
import com.ecommerce.afood.enums.PaymentMethod;
import com.ecommerce.afood.enums.PaymentStatus;
import com.ecommerce.afood.model.OrderDetail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDto {
    private UUID id;

    private UUID customerId;
    private UUID restaurantId;
    private UUID shipperId;

    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;

    // các trường enum ở entity → string ở DTO
    private String paymentMethod;
    private String status;
    private String paymentStatus;

    private Instant orderDate;
    private String deliveryAddress;
    private String note;

    // chi tiết
    private List<OrderItemDto> items;
    private List<OrderDiscountInfoDto> discounts;
}
