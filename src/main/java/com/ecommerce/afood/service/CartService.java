package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.CartDto;
import com.ecommerce.afood.model.Cart;
import com.ecommerce.afood.model.Customer;

import java.util.List;
import java.util.UUID;

public interface CartService {
    CartDto getCartByCustomer(UUID customerId);

    CartDto getOrCreateCartForCurrentCustomer();

    void clearCart(UUID cartId);
}
