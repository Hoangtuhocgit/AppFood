package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.CartItemDto;
import com.ecommerce.afood.dto.cart.AddCartItemRequest;

import java.util.List;
import java.util.UUID;

public interface CartItemService {
    // KHÔNG dùng cartId nữa
    CartItemDto create(AddCartItemRequest request);

    List<CartItemDto> getByCart(UUID cartId);

    CartItemDto updateQuantity(UUID cartItemId, Integer quantity);

    CartItemDto changeQuantity(UUID cartItemId, int delta);

    void delete(UUID cartItemId);
}
