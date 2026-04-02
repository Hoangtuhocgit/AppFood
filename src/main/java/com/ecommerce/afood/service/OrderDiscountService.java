package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.OrderDiscountDto;
import com.ecommerce.afood.dto.order.OrderDiscountRequest;

import java.util.List;
import java.util.UUID;

public interface OrderDiscountService {
    OrderDiscountDto create(OrderDiscountDto dto);

    OrderDiscountDto createForCustomer(String email, OrderDiscountRequest req);

    List<OrderDiscountDto> getByOrder(UUID orderId);

    // ✅ Xóa 1 mã giảm giá cụ thể
    void removeSingleDiscount(String email, UUID orderDiscountId);

    // ✅ Xóa tất cả mã giảm giá của 1 đơn
    void removeAllDiscountsFromOrder(String email, UUID orderId);
}
