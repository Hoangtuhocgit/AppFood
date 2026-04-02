package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.AdminDto;
import com.ecommerce.afood.dto.CustomerDto;
import com.ecommerce.afood.dto.RestaurantDto;
import com.ecommerce.afood.dto.ShipperDto;
import com.ecommerce.afood.dto.auth.*; // Import các DTO (Bao gồm ResetPasswordReq)
import com.ecommerce.afood.service.AuthService;
import com.ecommerce.afood.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@CrossOrigin("*")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService; // Service xử lý gửi mail & reset pass

    // --- Register ---
    @PostMapping("/register/admin")
    public ResponseEntity<AuthResponse> registerAdmin(@RequestBody AdminDto dto) {
        return ResponseEntity.ok(authService.registerAdmin(dto));
    }

    @PostMapping("/register/customer")
    public ResponseEntity<AuthResponse> registerCustomer(@RequestBody CustomerDto dto) {
        return ResponseEntity.ok(authService.registerCustomer(dto));
    }

    @PostMapping("/register/restaurant")
    public ResponseEntity<AuthResponse> registerRestaurant(@RequestBody RestaurantDto dto) {
        return ResponseEntity.ok(authService.registerRestaurant(dto));
    }

    @PostMapping("/register/shipper")
    public ResponseEntity<AuthResponse> registerShipper(@RequestBody ShipperDto dto) {
        return ResponseEntity.ok(authService.registerShipper(dto));
    }

    // --- Login ---
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req.getEmail(), req.getPassword()));
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(@RequestBody GoogleLoginRequest request) {
        return ResponseEntity.ok(authService.loginWithGoogle(request.getIdToken()));
    }

    // --- Refresh token ---
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest req) {
        return ResponseEntity.ok(authService.refresh(req.getRefreshToken()));
    }

    // ========================================================================
    // ✅ CHỨC NĂNG QUÊN MẬT KHẨU (FORGOT PASSWORD)
    // ========================================================================

    /**
     * BƯỚC 1: Gửi yêu cầu quên mật khẩu
     * API: POST /api/v1/auth/forgot-password?email=user@example.com
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody ForgotPasswordReq req) {
        try {
            passwordResetService.requestReset(req.getEmail());
            return ResponseEntity.ok("✅ Mã OTP đã được gửi đến email: " + req.getEmail());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("❌ Lỗi: " + e.getMessage());
        }
    }

    /**
     * BƯỚC 2: Xác thực OTP và Đổi mật khẩu
     * API: POST /api/v1/auth/reset-password
     * Body: { "otp": "123456", "newPassword": "mat_khau_moi" }
     */
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordReq req) {
        try {
            // Gọi service với OTP và mật khẩu mới từ Body
            passwordResetService.resetPassword(req.getOtp(), req.getNewPassword());
            return ResponseEntity.ok("✅ Đổi mật khẩu thành công! Vui lòng đăng nhập lại.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("❌ Lỗi: " + e.getMessage());
        }
    }
}