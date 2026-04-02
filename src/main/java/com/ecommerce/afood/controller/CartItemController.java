package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.CartItemDto;
import com.ecommerce.afood.dto.cart.AddCartItemRequest;
import com.ecommerce.afood.dto.cart.UpdateCartItemRequest;
import com.ecommerce.afood.service.CartItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart-items")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CartItemController {

    private final CartItemService cartItemService;

    /**
     * CUSTOMER thêm 1 món vào giỏ
     * Không cần truyền cartId, backend tự tìm/tạo giỏ cho customer đang login
     */
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CartItemDto> addItem(@RequestBody AddCartItemRequest req) {
        CartItemDto dto = cartItemService.create(req);
        return ResponseEntity.ok(dto);
    }

    /**
     * CUSTOMER lấy các item trong 1 giỏ
     */
    @GetMapping("/cart/{cartId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<CartItemDto>> getByCart(@PathVariable UUID cartId) {
        return ResponseEntity.ok(cartItemService.getByCart(cartId));
    }

    /**
     * CUSTOMER cập nhật số lượng 1 item
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CartItemDto> update(
            @PathVariable UUID id,
            @RequestBody UpdateCartItemRequest req
    ) {
        return ResponseEntity.ok(cartItemService.updateQuantity(id, req.getQuantity()));
    }

    /**
     * CUSTOMER xóa 1 item khỏi giỏ
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        cartItemService.delete(id);
        return ResponseEntity.ok().build();
    }
}
