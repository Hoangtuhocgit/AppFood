package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.model.PasswordResetToken;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.PasswordResetTokenRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.EmailService;
import com.ecommerce.afood.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Override
    public void requestReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email không tồn tại trong hệ thống"));

        // 1. Tạo OTP 6 số ngẫu nhiên thay vì UUID
        String otp = String.format("%06d", new Random().nextInt(999999));

        // 2. Lưu OTP vào Database
        PasswordResetToken prt = new PasswordResetToken();
        prt.setEmail(user.getEmail());
        prt.setToken(otp); // Lưu mã 6 số này vào cột token
        prt.setExpiresAt(Instant.now().plus(5, ChronoUnit.MINUTES)); // OTP thường chỉ sống 5 phút
        tokenRepository.save(prt);

        // 3. Gửi email chứa OTP
        String htmlContent = "<div style='font-family: Arial; padding: 20px; border: 1px solid #ddd;'>"
                + "<h2 style='color: #2E86C1;'>Mã xác thực đặt lại mật khẩu</h2>"
                + "<p>Xin chào <b>" + user.getEmail() + "</b>,</p>"
                + "<p>Mã OTP của bạn là:</p>"
                + "<h1 style='color: #E74C3C; letter-spacing: 5px;'>" + otp + "</h1>"
                + "<p><i>Mã này sẽ hết hạn sau 5 phút. Vui lòng không chia sẻ mã này cho ai.</i></p>"
                + "</div>";

        emailService.sendHtmlEmail(user.getEmail(), "Mã OTP đặt lại mật khẩu - AFood", htmlContent);
    }

    @Override
    public void resetPassword(String otp, String newPassword) {
        // Tìm trong DB xem có mã OTP này không
        PasswordResetToken prt = tokenRepository.findByToken(otp)
                .orElseThrow(() -> new RuntimeException("Mã OTP không hợp lệ hoặc không tồn tại!"));

        if (prt.getExpiresAt().isBefore(Instant.now())) {
            throw new RuntimeException("Mã OTP đã hết hạn! Vui lòng yêu cầu lại.");
        }

        User user = userRepository.findByEmail(prt.getEmail())
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Xóa OTP sau khi dùng xong
        tokenRepository.delete(prt);
    }
}