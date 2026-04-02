package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;

    @Override
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            // true = multipart (cho phép đính kèm file), UTF-8 để gõ tiếng Việt
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true); // true = bật chế độ HTML

            javaMailSender.send(message);
            System.out.println("✅ Email đã được gửi thành công đến: " + to);
        } catch (MessagingException e) {
            System.err.println("❌ Lỗi gửi mail: " + e.getMessage());
            throw new RuntimeException("Không thể gửi email, vui lòng thử lại sau.");
        }
    }
}