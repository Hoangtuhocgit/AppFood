package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.OrderDto;
import com.ecommerce.afood.dto.ShipperDto;

import java.util.List;
import java.util.UUID;

public interface ShipperService {
    // Hồ sơ & trạng thái online
    ShipperDto getMyProfile(String email);
    ShipperDto changeOnlineStatus(String email, boolean online);

    // Dòng đời đơn hàng của shipper
    OrderDto acceptOrder(String shipperEmail, UUID orderId);     // xác nhận nhận đơn -> DELIVERING, shipper BUSY
    OrderDto completeDelivery(String shipperEmail, UUID orderId); // giao xong -> DELIVERED (+PAID nếu COD), shipper ONLINE

    // Vị trí & truy vấn
    void updateLocation(String email, Double latitude, Double longitude, String note);
    List<ShipperDto> getOnlineShippers();
    
    /**
     * Lấy danh sách các order đang chờ shipper xác nhận (status = WAITING_SHIPPER_CONFIRM)
     * cho shipper hiện tại
     */
    List<OrderDto> getWaitingOrders(String shipperEmail);

    /**
     * Lấy danh sách các order đang giao hàng (status = DELIVERING)
     * cho shipper hiện tại
     */
    List<OrderDto> getDeliveringOrders(String shipperEmail);
}
