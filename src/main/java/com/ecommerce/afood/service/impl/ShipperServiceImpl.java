package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.OrderDto;
import com.ecommerce.afood.dto.ShipperDto;
import com.ecommerce.afood.enums.OrderStatus;
import com.ecommerce.afood.enums.PaymentStatus;
import com.ecommerce.afood.enums.ShipperStatus;
import com.ecommerce.afood.model.Order;
import com.ecommerce.afood.model.Shipper;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.OrderRepository;
import com.ecommerce.afood.repository.ShipperRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.OrderService;
import com.ecommerce.afood.service.ShipperService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipperServiceImpl implements ShipperService {

    private final UserRepository userRepository;
    private final ShipperRepository shipperRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    // ================= Helper =================
    private ShipperDto toDto(Shipper s) {
        ShipperDto dto = new ShipperDto();
        dto.setId(s.getId());
        dto.setFullName(s.getFullName());
        dto.setEmail(s.getEmail());
        dto.setPhone(s.getPhone());
        dto.setAddress(s.getAddress());
        dto.setLicensePlate(s.getLicensePlate());
//        dto.setCurrentLocation(s.getCurrentLocation());
        dto.setShipperStatus(s.getShipperStatus());
        dto.setAvatar(s.getAvatar());
        return dto;
    }

    // ================= Profile =================
    @Override
    public ShipperDto getMyProfile(String email) {
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Shipper s = shipperRepository.findById(u.getId())
                .orElseThrow(() -> new RuntimeException("Shipper not found"));
        return toDto(s);
    }

    @Override
    public ShipperDto changeOnlineStatus(String email, boolean online) {
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Shipper s = shipperRepository.findById(u.getId())
                .orElseThrow(() -> new RuntimeException("Shipper not found"));

        // Không cho ONLINE khi đang BUSY
        if (s.getShipperStatus() == ShipperStatus.BUSY && online) {
            throw new RuntimeException("Cannot go ONLINE while delivering an order");
        }

        s.setShipperStatus(online ? ShipperStatus.ONLINE : ShipperStatus.OFFLINE);
        return toDto(shipperRepository.save(s));
    }

    // ================= Order flow =================
    @Override
    @Transactional
    public OrderDto acceptOrder(String shipperEmail, UUID orderId) {
        Shipper me = shipperRepository.findByEmail(shipperEmail)
                .orElseThrow(() -> new RuntimeException("Shipper not found"));

        if (me.getShipperStatus() == null || me.getShipperStatus() != ShipperStatus.ONLINE) {
            throw new RuntimeException("You must be ONLINE to accept an order");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getShipper() == null || !order.getShipper().getId().equals(me.getId())) {
            throw new RuntimeException("This order is not assigned to you");
        }
        if (order.getStatus() != OrderStatus.WAITING_SHIPPER_CONFIRM) {
            throw new RuntimeException("Order is not waiting for shipper confirmation");
        }

        // Shipper xác nhận → bắt đầu giao
        order.setStatus(OrderStatus.DELIVERING);
        orderRepository.save(order);

        // Shipper chuyển trạng thái bận
        me.setShipperStatus(ShipperStatus.BUSY);
        shipperRepository.save(me);

        // Trả DTO dùng mapper của OrderService
        return orderService.getByCustomerAndId(order.getCustomer().getEmail(), order.getId());
    }

    @Override
    @Transactional
    public OrderDto completeDelivery(String shipperEmail, UUID orderId) {
        Shipper me = shipperRepository.findByEmail(shipperEmail)
                .orElseThrow(() -> new RuntimeException("Shipper not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getShipper() == null || !order.getShipper().getId().equals(me.getId())) {
            throw new RuntimeException("This order is not assigned to you");
        }
        if (order.getStatus() != OrderStatus.DELIVERING) {
            throw new RuntimeException("Order is not in delivering state");
        }

        order.setStatus(OrderStatus.DELIVERED);
        // Nếu COD thì set PAID tại đây
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.PAID);
        }
        orderRepository.save(order);

        // Shipper rảnh
        me.setShipperStatus(ShipperStatus.ONLINE);
        shipperRepository.save(me);

        return orderService.getByCustomerAndId(order.getCustomer().getEmail(), order.getId());
    }

    // ================= Location =================
    @Override
    public void updateLocation(String email, Double latitude, Double longitude, String note) {
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Shipper s = shipperRepository.findById(u.getId())
                .orElseThrow(() -> new RuntimeException("Shipper not found"));

        s.setCurrentLatitude(latitude);
        s.setCurrentLongitude(longitude);
        if (note != null && !note.isBlank()) {
            s.setCurrentLocation(note);
        }
        shipperRepository.save(s);
    }

    // ================= Query =================
    @Override
    public List<ShipperDto> getOnlineShippers() {
        return shipperRepository.findByShipperStatus(ShipperStatus.ONLINE)
                .stream().map(this::toDto).toList();
    }

    @Override
    public List<OrderDto> getWaitingOrders(String shipperEmail) {
        User u = userRepository.findByEmail(shipperEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return orderService.getWaitingShipperOrders(u.getId());
    }

    @Override
    public List<OrderDto> getDeliveringOrders(String shipperEmail) {
        User u = userRepository.findByEmail(shipperEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return orderService.getDeliveringOrders(u.getId());
    }
}
