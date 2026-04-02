package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.CartDto;
import com.ecommerce.afood.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/carts")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CartController {

    private final CartService cartService;

    /**
     * CUSTOMER: lấy hoặc tạo giỏ của chính mình
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CartDto> getMyCart() {
        return ResponseEntity.ok(cartService.getOrCreateCartForCurrentCustomer());
    }

    /**
     * ADMIN / RESTAURANT: xem giỏ của 1 customer cụ thể
     */
    @GetMapping("/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT')")
    public ResponseEntity<CartDto> getCartByCustomer(@PathVariable UUID customerId) {
        return ResponseEntity.ok(cartService.getCartByCustomer(customerId));
    }

    /**
     * CUSTOMER: xóa hết item trong giỏ
     */
    @DeleteMapping("/{cartId}/items")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> clearCart(@PathVariable UUID cartId) {
        cartService.clearCart(cartId);
        return ResponseEntity.ok().build();
    }
}
