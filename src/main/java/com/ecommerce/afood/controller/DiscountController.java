package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.DiscountDto;
import com.ecommerce.afood.dto.discount.ApplyDiscountRequest;
import com.ecommerce.afood.dto.discount.ApplyDiscountResponse;
import com.ecommerce.afood.service.DiscountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/discounts")
@RequiredArgsConstructor
@CrossOrigin("*")
public class DiscountController {

    private final DiscountService discountService;

    // --------- CRUD (admin) ----------
    @GetMapping
    public ResponseEntity<List<DiscountDto>> getAll() {
        return ResponseEntity.ok(discountService.getAll());
    }

    /**
     * Tạo discount (cho admin)
     * 
     * Ví dụ 1: Giảm theo % (ví dụ: 10%)
     * {
     * "code": "FOOD10",
     * "type": "PERCENT",
     * "percent": 10,
     * "validDays": 30,
     * "active": true
     * }
     * 
     * Ví dụ 2: Giảm theo số tiền cố định (ví dụ: giảm 10.000 VND)
     * {
     * "code": "DISCOUNT10K",
     * "type": "AMOUNT",
     * "amount": 10000,
     * "validDays": 30,
     * "active": true
     * }
     */
    @PostMapping
    public ResponseEntity<DiscountDto> create(@RequestBody DiscountDto dto, Authentication auth) {
        // Nếu có auth (restaurant token) → dùng createForRestaurant
        if (auth != null && auth.isAuthenticated()) {
            String email = auth.getName();
            return ResponseEntity.ok(discountService.createForRestaurant(email, dto));
        }
        // Nếu không có auth (admin) → dùng create thường
        return ResponseEntity.ok(discountService.create(dto));
    }

    /**
     * Restaurant tạo discount của riêng mình
     * 
     * Ví dụ 1: Giảm theo % (ví dụ: 15%)
     * {
     * "code": "RESTO15",
     * "type": "PERCENT",
     * "percent": 15,
     * "validDays": 7,
     * "active": true
     * }
     * 
     * Ví dụ 2: Giảm theo số tiền cố định (ví dụ: giảm 50.000 VND)
     * {
     * "code": "RESTO50K",
     * "type": "AMOUNT",
     * "amount": 50000,
     * "validDays": 7,
     * "active": true
     * }
     */
    @PostMapping("/restaurant")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<DiscountDto> createForRestaurant(
            @RequestBody DiscountDto dto,
            Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(discountService.createForRestaurant(email, dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DiscountDto> update(@PathVariable UUID id, @RequestBody DiscountDto dto) {
        return ResponseEntity.ok(discountService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication auth) {
        // Nếu có auth (restaurant token) → kiểm tra ownership
        if (auth != null && auth.isAuthenticated()) {
            String email = auth.getName();
            discountService.deleteForRestaurant(email, id);
        } else {
            // Nếu không có auth (admin) → xóa luôn
            discountService.delete(id);
        }
        return ResponseEntity.noContent().build();
    }

    // --------- TEST nhanh (giữ lại của bạn) ----------
    // GET /api/v1/discounts/apply?code=FOOD10&total=100000
    // Kết quả: nếu FOOD10 là 10%, sẽ trả về 90000 (100000 - 10%)
    // nếu FOOD10 là AMOUNT 10000, sẽ trả về 90000 (100000 - 10000)
    @GetMapping("/apply")
    public ResponseEntity<BigDecimal> applyQuick(@RequestParam String code,
            @RequestParam BigDecimal total) {
        return ResponseEntity.ok(discountService.applyDiscount(code, total));
    }

    /**
     * Áp dụng discount (dùng cho FE)
     * 
     * Request:
     * {
     * "code": "DISCOUNT10K",
     * "originalAmount": 100000
     * }
     * 
     * Response:
     * {
     * "code": "DISCOUNT10K",
     * "originalAmount": 100000,
     * "discountedAmount": 90000 (nếu discount là 10000)
     * }
     */
    @PostMapping("/apply")
    public ResponseEntity<ApplyDiscountResponse> apply(@RequestBody ApplyDiscountRequest req) {
        BigDecimal discounted = discountService.applyDiscount(req.getCode(), req.getOriginalAmount());
        return ResponseEntity.ok(
                new ApplyDiscountResponse(
                        req.getCode(),
                        req.getOriginalAmount(),
                        discounted));
    }

    // --------- danh sách mã còn hiệu lực cho khách ----------
    @GetMapping("/available")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<DiscountDto>> getAvailable() {
        return ResponseEntity.ok(discountService.getAvailableDiscounts(Instant.now()));
    }

    // --------- lấy tất cả discount của 1 restaurant ----------
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<DiscountDto>> getByRestaurant(@PathVariable UUID restaurantId) {
        return ResponseEntity.ok(discountService.getByRestaurantId(restaurantId));
    }
}
