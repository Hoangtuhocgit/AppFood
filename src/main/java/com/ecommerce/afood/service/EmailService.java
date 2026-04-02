package com.ecommerce.afood.service;

public interface EmailService {
    // Hàm gửi mail đơn giản: Người nhận, Tiêu đề, Nội dung (HTML)
    void sendHtmlEmail(String to, String subject, String htmlBody);
}