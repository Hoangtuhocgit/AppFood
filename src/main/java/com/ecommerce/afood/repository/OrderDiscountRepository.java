package com.ecommerce.afood.repository;

import com.ecommerce.afood.model.OrderDiscount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderDiscountRepository extends JpaRepository<OrderDiscount, UUID> {
    List<OrderDiscount> findByOrderId(UUID orderId);

    boolean existsByOrderIdAndDiscountId(UUID orderId, UUID discountId);
}
