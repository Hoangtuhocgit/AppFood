package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.OrderDto;
import com.ecommerce.afood.dto.ShipperDto;
import com.ecommerce.afood.service.ShipperService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shippers")
@RequiredArgsConstructor
public class ShipperController {

    private final ShipperService shipperService;

    // ===== PROFILE =====
    @GetMapping("/me")
    @PreAuthorize("hasRole('SHIPPER')")
    public ResponseEntity<ShipperDto> getMyProfile(Authentication auth) {
        return ResponseEntity.ok(shipperService.getMyProfile(auth.getName()));
    }

    // Bật/tắt ONLINE
    @PutMapping("/me/online")
    @PreAuthorize("hasRole('SHIPPER')")
    public ResponseEntity<ShipperDto> changeOnlineStatus(
            Authentication auth,
            @RequestParam boolean online
    ) {
        return ResponseEntity.ok(shipperService.changeOnlineStatus(auth.getName(), online));
    }

    // ===== DÒNG ĐỜI ĐƠN HÀNG CỦA SHIPPER =====
    // Shipper xác nhận nhận đơn (chuyển WAITING_SHIPPER_CONFIRM -> DELIVERING, shipper BUSY)
    @PutMapping("/orders/{orderId}/accept")
    @PreAuthorize("hasRole('SHIPPER')")
    public ResponseEntity<OrderDto> acceptOrder(
            Authentication auth,
            @PathVariable UUID orderId
    ) {
        OrderDto dto = shipperService.acceptOrder(auth.getName(), orderId);
        return ResponseEntity.ok(dto);
    }

    // Shipper giao xong đơn (DELIVERING -> DELIVERED, set PAID nếu COD, shipper ONLINE)
    @PutMapping("/orders/{orderId}/complete")
    @PreAuthorize("hasRole('SHIPPER')")
    public ResponseEntity<OrderDto> completeDelivery(
            Authentication auth,
            @PathVariable UUID orderId
    ) {
        OrderDto dto = shipperService.completeDelivery(auth.getName(), orderId);
        return ResponseEntity.ok(dto);
    }

    // ===== VỊ TRÍ =====
    @PutMapping("/me/location")
    @PreAuthorize("hasRole('SHIPPER')")
    public ResponseEntity<Void> updateLocation(
            Authentication auth,
            @RequestBody UpdateLocationRequest req
    ) {
        shipperService.updateLocation(auth.getName(), req.getLatitude(), req.getLongitude(), req.getNote());
        return ResponseEntity.noContent().build();
    }

    // ===== TRA CỨU =====
    // DS shipper đang ONLINE (cho ADMIN/RESTAURANT xem để assign)
    @GetMapping("/online")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT')")
    public ResponseEntity<List<ShipperDto>> getOnlineShippers() {
        return ResponseEntity.ok(shipperService.getOnlineShippers());
    }

    // ====== request body nhỏ gọn cho cập nhật vị trí ======
    @Data
    public static class UpdateLocationRequest {
        private Double latitude;
        private Double longitude;
        private String note; // optional: "đang đến cửa hàng", ...
    }
}
