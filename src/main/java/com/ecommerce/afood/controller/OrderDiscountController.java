package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.OrderDiscountDto;
import com.ecommerce.afood.dto.order.OrderDiscountRequest;
import com.ecommerce.afood.service.OrderDiscountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/order-discounts")
@RequiredArgsConstructor
@CrossOrigin("*")
public class OrderDiscountController {

    private final OrderDiscountService orderDiscountService;

    /**
     * ✅ Customer áp mã giảm giá cho đơn
     * POST /api/v1/order-discounts
     */
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderDiscountDto> applyDiscount(
            @RequestBody OrderDiscountRequest req,
            Authentication authentication
    ) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderDiscountService.createForCustomer(email, req));
    }

    /**
     * ✅ Xem danh sách mã giảm giá của 1 đơn
     * GET /api/v1/order-discounts/order/{orderId}
     */
    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<OrderDiscountDto>> getByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderDiscountService.getByOrder(orderId));
    }

    /**
     * ✅ Xóa 1 mã giảm giá cụ thể
     * DELETE /api/v1/order-discounts/{orderDiscountId}
     */
    @DeleteMapping("/{orderDiscountId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> removeSingleDiscount(
            @PathVariable UUID orderDiscountId,
            Authentication authentication
    ) {
        String email = authentication.getName();
        orderDiscountService.removeSingleDiscount(email, orderDiscountId);
        return ResponseEntity.ok("Removed discount " + orderDiscountId + " successfully");
    }

    /**
     * ✅ Xóa tất cả mã giảm giá của 1 đơn
     * DELETE /api/v1/order-discounts/order/{orderId}
     */
    @DeleteMapping("/order/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> removeAllDiscounts(
            @PathVariable UUID orderId,
            Authentication authentication
    ) {
        String email = authentication.getName();
        orderDiscountService.removeAllDiscountsFromOrder(email, orderId);
        return ResponseEntity.ok("Removed all discounts from order " + orderId + " successfully");
    }
}
