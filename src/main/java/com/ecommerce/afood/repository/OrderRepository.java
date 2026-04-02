package com.ecommerce.afood.repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.afood.dto.restaurant.FoodSummaryTemp;
import com.ecommerce.afood.enums.OrderStatus;
import com.ecommerce.afood.model.Order;

public interface OrderRepository extends JpaRepository<Order, UUID> {

  // lấy tất cả đơn của 1 customer, mới nhất trước
  List<Order> findByCustomerIdOrderByOrderDateDesc(UUID customerId);

  // lấy 1 đơn nhưng chắc chắn thuộc về customer đó
  Optional<Order> findByIdAndCustomerId(UUID id, UUID customerId);

  Optional<Order> findFirstByCustomerIdAndStatusInAndShipperIsNotNullOrderByOrderDateDesc(
      UUID customerId, Collection<OrderStatus> statuses);

  // ✅ NEW: gom customer + món đã đặt tại 1 nhà hàng, chỉ với các status hợp lệ
  @Query("""
      select new com.ecommerce.afood.dto.restaurant.FoodSummaryTemp(
          o.id,
          o.status,
          o.customer.id,
          o.customer.fullName,
          o.customer.email,
          o.customer.phone,
          d.food.id,
          d.food.name,
          sum(d.quantity),
          o.orderDate,
          d.price,
          d.price * sum(d.quantity)
      )
      from Order o
      join OrderDetail d on d.order = o
      where o.restaurant.id = :restaurantId
        and o.customer is not null
        and d.food is not null
      group by o.id,
               o.status,
               o.customer.id,
               o.customer.fullName,
               o.customer.email,
               o.customer.phone,
               d.food.id,
               d.food.name,
               o.orderDate,
               d.price
      order by o.customer.fullName asc
      """)
  List<FoodSummaryTemp> getCustomerFoodsByRestaurant(@Param("restaurantId") UUID restaurantId);

  // 📌 Tổng doanh thu theo khoảng thời gian
  @Query("""
          SELECT COALESCE(SUM(o.totalAmount), 0)
          FROM Order o
          WHERE o.restaurant.id = :restaurantId
            AND o.paymentStatus = 'PAID'
            AND o.status = 'DELIVERED'
            AND o.orderDate BETWEEN :start AND :end
      """)
  BigDecimal getRevenueBetween(
      @Param("restaurantId") UUID restaurantId,
      @Param("start") Instant start,
      @Param("end") Instant end);

  // 📌 Tổng số đơn theo khoảng thời gian
  @Query("""
          SELECT COUNT(o)
          FROM Order o
          WHERE o.restaurant.id = :restaurantId
            AND o.paymentStatus = 'PAID'
            AND o.status = 'DELIVERED'
            AND o.orderDate BETWEEN :start AND :end
      """)
  Long getOrderCountBetween(
      @Param("restaurantId") UUID restaurantId,
      @Param("start") Instant start,
      @Param("end") Instant end);

  // 📌 Lấy danh sách order với status cụ thể
  List<Order> findByStatus(OrderStatus status);

  // 📌 Lấy danh sách order cho shipper dựa vào status và shipper ID
  List<Order> findByShipperIdAndStatus(UUID shipperId, OrderStatus status);

}
