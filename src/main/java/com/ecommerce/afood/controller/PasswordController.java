package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.auth.ChangePasswordRequest;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/password")
@CrossOrigin("*")
@RequiredArgsConstructor
public class PasswordController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * ✅ API: Đổi mật khẩu dựa trên token hiện tại
     * PUT /api/v1/password/change
     */
    @PutMapping("/change")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        String email = authentication.getName(); // lấy email từ token đăng nhập

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng!"));

        // ---- 1️⃣ kiểm tra mật khẩu cũ ----
        boolean matchBcrypt = passwordEncoder.matches(request.getOldPassword(), user.getPassword());
        boolean matchPlain = request.getOldPassword().equals(user.getPassword());
        if (!matchBcrypt && !matchPlain) {
            return ResponseEntity.badRequest().body("❌ Mật khẩu cũ không đúng!");
        }

        // ---- 2️⃣ mã hoá và lưu mật khẩu mới ----
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return ResponseEntity.ok("✅ Đổi mật khẩu thành công!");
    }
}
