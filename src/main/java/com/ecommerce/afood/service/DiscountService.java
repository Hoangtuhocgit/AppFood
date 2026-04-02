package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.DiscountDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface DiscountService {
    // Admin create (có thể không set restaurantId, mặc định null)
    DiscountDto create(DiscountDto dto);

    // Restaurant create (tự động set restaurant từ token)
    DiscountDto createForRestaurant(String email, DiscountDto dto);

    DiscountDto update(UUID id, DiscountDto dto);

    void delete(UUID id);

    // Restaurant delete (kiểm tra ownership)
    void deleteForRestaurant(String email, UUID id);

    List<DiscountDto> getAll();

    DiscountDto getById(UUID id);

    boolean validateCode(String code);

    BigDecimal applyDiscount(String code, BigDecimal originalTotal);

    List<DiscountDto> getAvailableDiscounts(Instant now);

    List<DiscountDto> getByRestaurantId(UUID restaurantId);
}
