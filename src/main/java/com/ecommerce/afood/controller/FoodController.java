package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.FoodDto;
import com.ecommerce.afood.service.FoodService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/foods")
@RequiredArgsConstructor
public class FoodController {

    private final FoodService foodService;

    // PUBLIC: ai cũng xem được toàn bộ món đang bán
    @GetMapping
    public ResponseEntity<List<FoodDto>> getPublicFoods() {
        return ResponseEntity.ok(foodService.getAllPublic());
    }

    // Restaurant tạo món ăn
    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<FoodDto> createFood(@RequestBody FoodDto dto, Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(foodService.createForRestaurant(email, dto));
    }

    // Restaurant xem danh sách món của mình
    @GetMapping("/me")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<List<FoodDto>> getMyFoods(Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(foodService.getAllByRestaurant(email));
    }

    // Cập nhật món ăn
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<FoodDto> updateFood(
            @PathVariable UUID id,
            @RequestBody FoodDto dto,
            Authentication auth
    ) {
        String email = auth.getName();
        return ResponseEntity.ok(foodService.update(id, dto, email));
    }

    // Xóa món
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<Void> deleteFood(@PathVariable UUID id, Authentication auth) {
        String email = auth.getName();
        foodService.delete(id, email);
        return ResponseEntity.noContent().build();
    }

    // Public: xem món theo category
    @GetMapping("/public/by-category/{categoryId}")
    public ResponseEntity<List<FoodDto>> getFoodsByCategory(
            @PathVariable UUID categoryId,
            @RequestParam(required = false, defaultValue = "true") Boolean onlyAvailable
    ) {
        return ResponseEntity.ok(foodService.getByCategory(categoryId, onlyAvailable));
    }
}
