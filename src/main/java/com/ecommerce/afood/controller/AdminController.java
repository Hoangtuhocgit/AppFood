package com.ecommerce.afood.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.afood.dto.RestaurantDto;
import com.ecommerce.afood.dto.ShipperDto;
import com.ecommerce.afood.dto.UserDto;
import com.ecommerce.afood.enums.UserRole;
import com.ecommerce.afood.service.AdminService;
import com.ecommerce.afood.service.ShipperService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
// @CrossOrigin("*")
@CrossOrigin(origins = { "http://127.0.0.1:5500", "http://localhost:5500" })
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final ShipperService shipperService;

    // =========================================================
    // 🏪 DUYỆT NHÀ HÀNG
    // =========================================================
    @PutMapping("/restaurants/{id}/approve")
    public ResponseEntity<String> approveRestaurant(@PathVariable UUID id) {
        adminService.approveRestaurant(id);
        return ResponseEntity.ok("✅ Restaurant approved successfully");
    }

    // =========================================================
    // 🚚 DUYỆT SHIPPER
    // =========================================================
    @PutMapping("/shippers/{id}/approve")
    public ResponseEntity<String> approveShipper(@PathVariable UUID id) {
        adminService.approveShipper(id);
        return ResponseEntity.ok("✅ Shipper approved and set ONLINE");
    }

    // ✅ ADMIN xem tất cả shipper đang online
    @GetMapping("/shippers/online")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ShipperDto>> getOnlineShippers() {
        return ResponseEntity.ok(shipperService.getOnlineShippers());
    }

    // =========================================================
    // 🔒 KHÓA / MỞ KHÓA USER
    // =========================================================
    @PutMapping("/users/{id}/lock")
    public ResponseEntity<String> lockUser(@PathVariable UUID id) {
        adminService.lockUser(id);
        return ResponseEntity.ok("🔒 User has been locked");
    }

    @PutMapping("/users/{id}/unlock")
    public ResponseEntity<String> unlockUser(@PathVariable UUID id) {
        adminService.unlockUser(id);
        return ResponseEntity.ok("🔓 User has been unlocked");
    }

    // =========================================================
    // 🔍 LỌC USER THEO ROLE
    // =========================================================
    @GetMapping("/users/by-role")
    public ResponseEntity<List<UserDto>> getUsersByRole(@RequestParam UserRole role) {
        return ResponseEntity.ok(adminService.getUsersByRole(role));
    }

    // =========================================================
    // 🕒 XEM DANH SÁCH ĐANG CHỜ DUYỆT
    // =========================================================

    // 🏪 Nhà hàng đang chờ duyệt
    @GetMapping("/restaurants/pending")
    public ResponseEntity<List<RestaurantDto>> getPendingRestaurants() {
        return ResponseEntity.ok(adminService.getPendingRestaurants());
    }

    // 🚚 Shipper đang chờ duyệt
    @GetMapping("/shippers/pending")
    public ResponseEntity<List<ShipperDto>> getPendingShippers() {
        return ResponseEntity.ok(adminService.getPendingShippers());
    }
}
