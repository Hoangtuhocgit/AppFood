package com.ecommerce.afood.dto.order;

import com.ecommerce.afood.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request tạo đơn mới từ phía customer.
 * Bây giờ KHÔNG cần gửi restaurantId và cartId nữa.
 * Backend sẽ tự lấy cart của customer và tự suy ra restaurant từ các food trong
 * cart.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderRequest {

    // địa chỉ giao hàng
    private String deliveryAddress;

    // CASH, VNPAY, ...
    private PaymentMethod paymentMethod;

    // ghi chú đơn hàng
    private String note;

    // fallback: nếu bạn muốn tạo đơn mà không dùng cart
    // thì vẫn có thể gửi thẳng items lên
    private List<OrderItemRequest> items;
}
