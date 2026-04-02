package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.RestaurantDto;
import com.ecommerce.afood.enums.RestaurantStatus;
import com.ecommerce.afood.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
@CrossOrigin("*")
public class RestaurantController {

    private final RestaurantService restaurantService;

    // PUBLIC: khách xem danh sách quán đang hoạt động
    @GetMapping
    public ResponseEntity<List<RestaurantDto>> getPublicRestaurants() {
        return ResponseEntity.ok(restaurantService.getAllPublic());
    }

    // PUBLIC: khách xem chi tiết quán
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(restaurantService.getById(id));
    }

    // ADMIN: xem tất cả quán (kể cả pending, closed)
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RestaurantDto>> getAllForAdmin() {
        return ResponseEntity.ok(restaurantService.getAllForAdmin());
    }

    // RESTAURANT: lấy quán của chính mình
    @GetMapping("/me")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<RestaurantDto> getMyRestaurant(Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(restaurantService.getMyRestaurant(email));
    }

    // RESTAURANT: cập nhật thông tin quán
    @PutMapping("/me")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<RestaurantDto> updateMyRestaurant(
            @RequestBody RestaurantDto dto,
            Authentication auth
    ) {
        String email = auth.getName();
        return ResponseEntity.ok(restaurantService.updateMyRestaurant(dto, email));
    }

    // RESTAURANT: tự bật/tắt mở cửa
    // ví dụ: PUT /api/v1/restaurants/me/status?status=OPENED
    @PutMapping("/me/status")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<RestaurantDto> updateMyStatus(
            @RequestParam RestaurantStatus status,
            Authentication auth
    ) {
        String email = auth.getName();
        return ResponseEntity.ok(restaurantService.updateMyStatus(email, status));
    }

    // ADMIN: đổi trạng thái quán (ép bất kỳ trạng thái nào)
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RestaurantDto> changeStatus(@PathVariable UUID id,
                                                      @RequestParam String status) {
        return ResponseEntity.ok(restaurantService.changeStatus(id, status));
    }

    // ✅ ADMIN: xem tất cả nhà hàng đang ACTIVE
    @GetMapping("/admin/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RestaurantDto>> getActiveRestaurantsForAdmin() {
        return ResponseEntity.ok(restaurantService.getActiveForAdmin());
    }
}
