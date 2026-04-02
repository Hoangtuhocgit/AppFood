package com.ecommerce.afood.repository;

import com.ecommerce.afood.enums.OrderStatus;
import com.ecommerce.afood.model.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, UUID> {
    List<OrderDetail> findByOrderId(UUID orderId);
    boolean existsByFoodIdAndOrder_CustomerIdAndOrder_Status(UUID foodId, UUID customerId, OrderStatus status);

}
