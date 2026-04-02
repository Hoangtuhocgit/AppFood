package com.ecommerce.afood.service;

public interface PasswordResetService {

    /**
     * User nhập email -> tạo token reset và gửi mail (tạm thời in ra log)
     */
    void requestReset(String email);

    /**
     * FE gửi token + mật khẩu mới -> đổi mật khẩu user đó
     */
    void resetPassword(String token, String newPassword);
}
