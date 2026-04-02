package com.ecommerce.afood.enums;

public enum RestaurantStatus {
    PENDING,    // Chưa được duyệt
    ACTIVE,     // Đã được duyệt (được phép hoạt động)
    OPENED,     // Quán đang mở cửa (nhận đơn)
    CLOSED,     // Quán đang tạm đóng (ngưng nhận đơn)
    INACTIVE,   // Quán bị admin vô hiệu hóa
    BANNED      // Quán bị khóa vĩnh viễn
}
