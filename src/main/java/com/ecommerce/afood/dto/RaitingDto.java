package com.ecommerce.afood.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RaitingDto {
    // đơn hàng nào được đánh giá
    private UUID orderId;

    // ai đánh giá (customer) – nếu bạn lấy từ token thì có thể bỏ khi gửi request
    private UUID customerId;

    // đánh giá cho restaurant nào (nếu là rateRestaurant)
    private UUID restaurantId;

    // đánh giá cho shipper nào (nếu là rateShipper)
    private UUID shipperId;

    // số sao 1..5
    private Integer rating;

    // nhận xét
    private String comment;

    // thời điểm tạo (optional)
    private Instant createdAt;
}
