package com.ecommerce.afood.enums;

public enum PaymentStatus {
    PENDING,   // Đang chờ thanh toán
    SUCCESS,   // Thanh toán thành công
    FAILED,
    PAID,
    UNPAID,
    CANCELLED, // Người dùng hoặc hệ thống hủy
    REFUNDED   // Đã hoàn tiền (nếu có xử lý hoàn)
}
