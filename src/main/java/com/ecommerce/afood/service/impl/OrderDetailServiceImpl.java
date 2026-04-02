package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.OrderDetailDto;
import com.ecommerce.afood.model.OrderDetail;
import com.ecommerce.afood.repository.OrderDetailRepository;
import com.ecommerce.afood.service.OrderDetailService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderDetailServiceImpl implements OrderDetailService {

    private final OrderDetailRepository orderDetailRepository;
    private final ModelMapper mapper;

    @Override
    public OrderDetailDto getById(UUID id) {
        OrderDetail od = orderDetailRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order detail not found"));
        return mapper.map(od, OrderDetailDto.class);
    }

    @Override
    public List<OrderDetailDto> getByOrderId(UUID orderId) {
        return orderDetailRepository.findByOrderId(orderId)
                .stream()
                .map(od -> mapper.map(od, OrderDetailDto.class))
                .toList();
    }

    @Override
    public void delete(UUID id) {
        orderDetailRepository.deleteById(id);
    }
}
