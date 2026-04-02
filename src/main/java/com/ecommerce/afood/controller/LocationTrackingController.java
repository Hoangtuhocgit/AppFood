package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.LocationTrackingDto;
import com.ecommerce.afood.service.LocationTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tracking")
@RequiredArgsConstructor
@CrossOrigin("*")
public class LocationTrackingController {
    private final LocationTrackingService locationTrackingService;

    // shipper ping vị trí
    @PostMapping
    public ResponseEntity<LocationTrackingDto> createOrUpdate(@RequestBody LocationTrackingDto dto) {
        return ResponseEntity.ok(locationTrackingService.saveLocation(dto));
    }

    // lấy lịch sử / vị trí theo order
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<LocationTrackingDto>> getByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(locationTrackingService.getByOrder(orderId));
    }

    // lấy vị trí mới nhất của shipper
    @GetMapping("/shipper/{shipperId}/latest")
    public ResponseEntity<LocationTrackingDto> getLatest(@PathVariable UUID shipperId) {
        return ResponseEntity.ok(locationTrackingService.getLatestByShipper(shipperId));
    }
}
