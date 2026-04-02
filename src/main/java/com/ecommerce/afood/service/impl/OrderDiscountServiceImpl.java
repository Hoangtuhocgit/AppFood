package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.OrderDiscountDto;
import com.ecommerce.afood.dto.order.OrderDiscountRequest;
import com.ecommerce.afood.model.Discount;
import com.ecommerce.afood.model.Order;
import com.ecommerce.afood.model.OrderDiscount;
import com.ecommerce.afood.repository.DiscountRepository;
import com.ecommerce.afood.repository.OrderDiscountRepository;
import com.ecommerce.afood.repository.OrderRepository;
import com.ecommerce.afood.service.OrderDiscountService;
import com.ecommerce.afood.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderDiscountServiceImpl implements OrderDiscountService {

    private final OrderDiscountRepository orderDiscountRepository;
    private final OrderRepository orderRepository;
    private final DiscountRepository discountRepository;
    private final OrderService orderService;
    private final ModelMapper mapper;

    @Override
    public OrderDiscountDto create(OrderDiscountDto dto) {
        Order order = orderRepository.findById(dto.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));
        Discount discount = discountRepository.findById(dto.getDiscountId())
                .orElseThrow(() -> new RuntimeException("Discount not found"));

        OrderDiscount od = new OrderDiscount();
        od.setOrder(order);
        od.setDiscount(discount);
        od = orderDiscountRepository.save(od);

        orderService.recalculateTotal(order.getId());
        return toDto(od);
    }

    @Override
    public OrderDiscountDto createForCustomer(String email, OrderDiscountRequest req) {
        Order order = orderRepository.findById(req.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getCustomer() == null ||
                order.getCustomer().getEmail() == null ||
                !order.getCustomer().getEmail().equalsIgnoreCase(email)) {
            throw new RuntimeException("You cannot apply discount to someone else's order");
        }

        Discount discount = discountRepository.findByCode(req.getDiscountCode())
                .orElseThrow(() -> new RuntimeException("Discount not found"));

        OrderDiscount od = new OrderDiscount();
        od.setOrder(order);
        od.setDiscount(discount);
        od = orderDiscountRepository.save(od);

        orderService.recalculateTotal(order.getId());
        return toDto(od);
    }

    @Override
    public List<OrderDiscountDto> getByOrder(UUID orderId) {
        return orderDiscountRepository.findByOrderId(orderId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * ✅ Xóa 1 mã giảm giá cụ thể
     */
    @Override
    public void removeSingleDiscount(String email, UUID orderDiscountId) {
        OrderDiscount od = orderDiscountRepository.findById(orderDiscountId)
                .orElseThrow(() -> new RuntimeException("OrderDiscount not found"));

        // Kiểm tra quyền sở hữu
        if (od.getOrder().getCustomer() == null ||
                od.getOrder().getCustomer().getEmail() == null ||
                !od.getOrder().getCustomer().getEmail().equalsIgnoreCase(email)) {
            throw new RuntimeException("You cannot delete discount from someone else's order");
        }

        UUID orderId = od.getOrder().getId();
        orderDiscountRepository.delete(od);
        orderService.recalculateTotal(orderId);
    }

    /**
     * ✅ Xóa tất cả mã giảm giá của 1 đơn hàng
     */
    @Override
    public void removeAllDiscountsFromOrder(String email, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getCustomer() == null ||
                order.getCustomer().getEmail() == null ||
                !order.getCustomer().getEmail().equalsIgnoreCase(email)) {
            throw new RuntimeException("You cannot remove discounts from someone else's order");
        }

        List<OrderDiscount> ods = orderDiscountRepository.findByOrderId(orderId);
        orderDiscountRepository.deleteAll(ods);
        orderService.recalculateTotal(orderId);
    }

    private OrderDiscountDto toDto(OrderDiscount od) {
        OrderDiscountDto dto = new OrderDiscountDto();
        dto.setId(od.getId());
        dto.setOrderId(od.getOrder() != null ? od.getOrder().getId() : null);
        dto.setDiscountId(od.getDiscount() != null ? od.getDiscount().getId() : null);
        dto.setOrderTotal(od.getOrder() != null ? od.getOrder().getTotalAmount() : null);
        return dto;
    }
}
