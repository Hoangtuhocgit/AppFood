package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.CartItemDto;
import com.ecommerce.afood.dto.cart.AddCartItemRequest;
import com.ecommerce.afood.model.*;
import com.ecommerce.afood.repository.*;
import com.ecommerce.afood.service.CartItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartItemServiceImpl implements CartItemService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final FoodRepository foodRepository;

    // ============================================
    // Helper convert entity --> DTO
    // ============================================
    private CartItemDto toDto(CartItem ci) {
        CartItemDto dto = new CartItemDto();
        dto.setCartItemId(ci.getId());   // cart_item.id
        dto.setFoodId(ci.getFood().getId());
        dto.setFoodName(ci.getFood().getName());
        dto.setQuantity(ci.getQuantity());
        dto.setSubtotal(ci.getSubtotal());
        return dto;
    }

    @Override
    public CartItemDto create(AddCartItemRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Customer currentCustomer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomerId(currentCustomer.getId())
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setCustomer(currentCustomer);
                    return cartRepository.save(c);
                });

        Food food = foodRepository.findById(request.getFoodId())
                .orElseThrow(() -> new RuntimeException("Food not found"));

        int quantity = request.getQuantity() != null ? request.getQuantity() : 1;

        CartItem ci = new CartItem();
        ci.setCart(cart);
        ci.setFood(food);
        ci.setQuantity(quantity);
        ci.setSubtotal(food.getPrice().multiply(BigDecimal.valueOf(quantity)));

        ci = cartItemRepository.save(ci);

        return toDto(ci);
    }

    @Override
    public List<CartItemDto> getByCart(UUID cartId) {
        return cartItemRepository.findByCartId(cartId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public CartItemDto updateQuantity(UUID cartItemId, Integer quantity) {
        CartItem ci = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        ci.setQuantity(quantity);
        ci.setSubtotal(ci.getFood().getPrice().multiply(BigDecimal.valueOf(quantity)));
        ci = cartItemRepository.save(ci);

        return toDto(ci);
    }

    @Override
    public CartItemDto changeQuantity(UUID cartItemId, int delta) {
        CartItem ci = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        int newQuantity = ci.getQuantity() + delta;

        if (newQuantity <= 0) {
            cartItemRepository.delete(ci);
            return null;
        }

        ci.setQuantity(newQuantity);
        ci.setSubtotal(ci.getFood().getPrice().multiply(BigDecimal.valueOf(newQuantity)));
        ci = cartItemRepository.save(ci);

        return toDto(ci);
    }

    @Override
    public void delete(UUID cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }
}

