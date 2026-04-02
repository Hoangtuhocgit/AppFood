package com.ecommerce.afood.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.afood.dto.OrderDto;
import com.ecommerce.afood.dto.ShipperTrackingDto;
import com.ecommerce.afood.dto.order.CreateOrderRequest;
import com.ecommerce.afood.dto.order.UpdateOrderRequest;
import com.ecommerce.afood.dto.restaurant.CustomerWithFoodsDto;
import com.ecommerce.afood.service.OrderService;
import com.ecommerce.afood.service.ShipperService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@CrossOrigin("*")
public class OrderController {

    private final OrderService orderService;
    private final ShipperService shipperService;

    // =========================================================
    // CUSTOMER
    // =========================================================

    /**
     * Customer tạo đơn trực tiếp
     * POST /api/v1/orders/my
     * KHÔNG cần restaurantId, KHÔNG cần cartId
     */
    @PostMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderDto> create(
            @RequestBody CreateOrderRequest req,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.createForCustomer(email, req));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<OrderDto>> getMyOrders(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.getOrdersByCustomer(email));
    }

    @GetMapping("/my/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderDto> getMyOrder(
            @PathVariable UUID id,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.getByCustomerAndId(email, id));
    }

    @PutMapping("/my/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderDto> updateMyOrder(
            @PathVariable UUID id,
            @RequestBody UpdateOrderRequest req,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.updateOrder(email, id, req));
    }

    @PutMapping("/my/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderDto> cancelMyOrder(
            @PathVariable UUID id,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.cancelOrder(email, id));
    }

    @DeleteMapping("/my/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> deleteMyOrder(
            @PathVariable UUID id,
            Authentication authentication) {
        String email = authentication.getName();
        orderService.deleteOrderAsCustomer(email, id);
        return ResponseEntity.ok().build();
    }

    // =========================================================
    // RESTAURANT / ADMIN
    // =========================================================

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('RESTAURANT','ADMIN')")
    public ResponseEntity<OrderDto> confirm(
            @PathVariable UUID id,
            Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(orderService.confirmOrder(email, id));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('RESTAURANT','ADMIN')")
    public ResponseEntity<OrderDto> reject(
            @PathVariable UUID id,
            Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(orderService.rejectOrder(email, id));
    }

    @PutMapping("/{id}/assign-shipper")
    @PreAuthorize("hasAnyRole('RESTAURANT','ADMIN')")
    public ResponseEntity<OrderDto> assignShipper(
            @PathVariable UUID id,
            @RequestParam UUID shipperId,
            Authentication auth) {
        String email = auth.getName(); // 👉 email của nhà hàng đang login
        return ResponseEntity.ok(
                orderService.assignShipper(email, id, shipperId) // 👉 gọi xuống service đã chỉnh logic
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOrderAsAdmin(@PathVariable UUID id) {
        orderService.deleteOrderAsAdmin(id);
        return ResponseEntity.ok().build();
    }

    // =========================================================
    // SHIPPER
    // =========================================================

    /**
     * Lấy danh sách các order đang chờ shipper xác nhận
     * GET /api/v1/orders/shipper/waiting
     */
    @GetMapping("/shipper/waiting")
    @PreAuthorize("hasRole('SHIPPER')")
    public ResponseEntity<List<OrderDto>> getWaitingOrders(Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(shipperService.getWaitingOrders(email));
    }

    /**
     * Lấy danh sách các order đang giao hàng
     * GET /api/v1/orders/shipper/delivering
     */
    @GetMapping("/shipper/delivering")
    @PreAuthorize("hasRole('SHIPPER')")
    public ResponseEntity<List<OrderDto>> getDeliveringOrders(Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(shipperService.getDeliveringOrders(email));
    }

    @PutMapping("/shipper/accept/{orderId}")
    @PreAuthorize("hasRole('SHIPPER')")
    public ResponseEntity<OrderDto> shipperAccept(@PathVariable UUID orderId, Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(shipperService.acceptOrder(email, orderId));
    }

    @PutMapping("/shipper/complete/{orderId}")
    @PreAuthorize("hasRole('SHIPPER')")
    public ResponseEntity<OrderDto> shipperComplete(@PathVariable UUID orderId, Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(shipperService.completeDelivery(email, orderId));
    }

    @GetMapping("/me/shipper-tracking")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ShipperTrackingDto> getMyActiveShipment(Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(orderService.getCustomerActiveShipment(email));
    }

    @GetMapping("/restaurant/customers-with-foods")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<List<CustomerWithFoodsDto>> getRestaurantCustomersWithFoods(Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(orderService.getCustomerFoodReport(email));
    }

}
