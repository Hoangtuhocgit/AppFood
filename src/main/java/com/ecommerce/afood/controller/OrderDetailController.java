package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.OrderDetailDto;
import com.ecommerce.afood.service.OrderDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/order-details")
@RequiredArgsConstructor
@CrossOrigin("*")
public class OrderDetailController {
    private final OrderDetailService orderDetailService;

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<OrderDetailDto>> getByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderDetailService.getByOrderId(orderId));
    }
}
