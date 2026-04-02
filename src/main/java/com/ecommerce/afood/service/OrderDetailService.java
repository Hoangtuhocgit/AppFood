package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.OrderDetailDto;

import java.util.List;
import java.util.UUID;

public interface OrderDetailService {
    OrderDetailDto getById(UUID id);
    List<OrderDetailDto> getByOrderId(UUID orderId);
    void delete(UUID id);
}
