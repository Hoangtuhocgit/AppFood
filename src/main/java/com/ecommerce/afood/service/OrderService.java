package com.ecommerce.afood.service;

import java.util.List;
import java.util.UUID;

import com.ecommerce.afood.dto.OrderDto;
import com.ecommerce.afood.dto.ShipperTrackingDto;
import com.ecommerce.afood.dto.order.CreateOrderRequest;
import com.ecommerce.afood.dto.restaurant.CustomerWithFoodsDto;

public interface OrderService {

    // =========================================================
    // CUSTOMER
    // =========================================================

    /**
     * Customer tạo đơn hàng mới
     */
    OrderDto createForCustomer(String customerEmail, CreateOrderRequest req);

    /**
     * Lấy danh sách đơn hàng của chính customer đang đăng nhập
     */
    List<OrderDto> getOrdersByCustomer(String customerEmail);

    /**
     * Lấy chi tiết 1 đơn hàng của chính customer
     */
    OrderDto getByCustomerAndId(String customerEmail, UUID orderId);

    /**
     * Customer hủy đơn hàng của mình
     */
    OrderDto cancelOrder(String customerEmail, UUID orderId);

    OrderDto updateOrder(String customerEmail, java.util.UUID orderId,
            com.ecommerce.afood.dto.order.UpdateOrderRequest req);

    /**
     * Customer xóa hẳn đơn hàng của mình (chỉ cho phép với đơn chưa thanh toán)
     */
    void deleteOrderAsCustomer(String customerEmail, UUID orderId);

    // =========================================================
    // RESTAURANT / ADMIN
    // =========================================================

    /**
     * Nhà hàng hoặc admin xác nhận đơn
     */
    OrderDto confirmOrder(String restaurantEmail, UUID orderId);

    /**
     * Nhà hàng hoặc admin từ chối đơn
     */
    OrderDto rejectOrder(String restaurantEmail, UUID orderId);

    /**
     * Gán shipper cho đơn (do restaurant hoặc admin thực hiện)
     */
    OrderDto assignShipper(String restaurantEmail, UUID orderId, UUID shipperId);

    void deleteOrderAsAdmin(UUID orderId);

    List<CustomerWithFoodsDto> getCustomerFoodReport(String restaurantEmail);

    // =========================================================
    // SHIPPER
    // =========================================================

    /**
     * Lấy danh sách các order đang chờ shipper xác nhận (status = WAITING_SHIPPER_CONFIRM)
     * cho shipper cụ thể
     */
    List<OrderDto> getWaitingShipperOrders(UUID shipperId);

    /**
     * Lấy danh sách các order đang giao hàng (status = DELIVERING)
     * cho shipper cụ thể
     */
    List<OrderDto> getDeliveringOrders(UUID shipperId);

    // =========================================================
    // UTILITY / BUSINESS LOGIC
    // =========================================================

    /**
     * Tính lại tổng tiền đơn hàng (subtotal, discountAmount, totalAmount)
     * khi có thay đổi ở OrderDetail hoặc OrderDiscount
     */
    void recalculateTotal(UUID orderId);

    ShipperTrackingDto getCustomerActiveShipment(String customerEmail);
}
