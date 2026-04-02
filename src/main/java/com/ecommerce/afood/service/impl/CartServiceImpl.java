package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.CartDto;
import com.ecommerce.afood.dto.CartItemDto;
import com.ecommerce.afood.model.Cart;
import com.ecommerce.afood.model.Customer;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.CartItemRepository;
import com.ecommerce.afood.repository.CartRepository;
import com.ecommerce.afood.repository.CustomerRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.CartService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final ModelMapper mapper;

    @Override
    public CartDto getCartByCustomer(UUID customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomerId(customer.getId())
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setCustomer(customer);
                    return cartRepository.save(c);
                });

        return toDto(cart);
    }

    @Override
    public CartDto getOrCreateCartForCurrentCustomer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomerId(customer.getId())
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setCustomer(customer);
                    return cartRepository.save(c);
                });

        return toDto(cart);
    }

    @Override
    public void clearCart(UUID cartId) {
        cartItemRepository.deleteByCartId(cartId);
    }

    // ================= MAPPING =================

    private CartDto toDto(Cart cart) {
        CartDto dto = new CartDto();
        dto.setId(cart.getId());
        dto.setCustomerId(cart.getCustomer().getId());

        // Build list item
        List<CartItemDto> items = cartItemRepository.findByCartId(cart.getId())
                .stream()
                .map(ci -> {
                    CartItemDto idto = new CartItemDto();
                    idto.setCartItemId(ci.getId());
                    idto.setFoodId(ci.getFood().getId());
                    idto.setFoodName(ci.getFood().getName());
                    idto.setQuantity(ci.getQuantity());
                    idto.setSubtotal(ci.getSubtotal());
                    return idto;
                })
                .toList();

        dto.setItems(items);

        // Tính tổng tiền
        BigDecimal total = items.stream()
                .map(i -> i.getSubtotal() == null ? BigDecimal.ZERO : i.getSubtotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dto.setTotal(total);

        return dto;
    }

    // ================= HELPER =================
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
