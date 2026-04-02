// package com.ecommerce.afood.service.impl;

// import java.math.BigDecimal;
// import java.time.Instant;
// import java.util.*;

// import org.springframework.stereotype.Service;

// import com.ecommerce.afood.dto.OrderDto;
// import com.ecommerce.afood.dto.OrderItemDto;
// import com.ecommerce.afood.dto.ShipperTrackingDto;
// import com.ecommerce.afood.dto.discount.OrderDiscountInfoDto;
// import com.ecommerce.afood.dto.order.CreateOrderRequest;
// import com.ecommerce.afood.dto.order.OrderItemRequest;
// import com.ecommerce.afood.dto.order.UpdateOrderRequest;
// import com.ecommerce.afood.dto.restaurant.CustomerWithFoodsDto;
// import com.ecommerce.afood.dto.restaurant.FoodSummaryDto;
// import com.ecommerce.afood.dto.restaurant.FoodSummaryTemp;
// import com.ecommerce.afood.enums.*;
// import com.ecommerce.afood.model.*;
// import com.ecommerce.afood.repository.*;
// import com.ecommerce.afood.service.OrderService;

// import lombok.RequiredArgsConstructor;

// @Service
// @RequiredArgsConstructor
// public class OrderServiceImpl implements OrderService {

//     private final OrderRepository orderRepository;
//     private final OrderDetailRepository orderDetailRepository;
//     private final OrderDiscountRepository orderDiscountRepository;
//     private final CustomerRepository customerRepository;
//     private final RestaurantRepository restaurantRepository;
//     private final UserRepository userRepository;
//     private final ShipperRepository shipperRepository;
//     private final FoodRepository foodRepository;
//     private final CartRepository cartRepository;
//     private final CartItemRepository cartItemRepository;

//     // =========================================================
//     // CREATE ORDER (CÓ KIỂM TRA & TRỪ STOCK)
//     // =========================================================
//     @Override
//     public OrderDto createForCustomer(String customerEmail, CreateOrderRequest req) {

//         Customer customer = customerRepository.findByEmail(customerEmail)
//                 .orElseThrow(() -> new RuntimeException("Customer not found"));

//         // Lấy hoặc tạo mới giỏ hàng
//         Cart cart = cartRepository.findByCustomerId(customer.getId())
//                 .orElseGet(() -> {
//                     Cart c = new Cart();
//                     c.setCustomer(customer);
//                     return cartRepository.save(c);
//                 });

//         List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
//         boolean usingCartFlow = !cartItems.isEmpty();

//         List<OrderDetail> orderDetails = new ArrayList<>();
//         Restaurant restaurant = null;

//         // ================================
//         // CASE 1: ORDER TỪ CART
//         // ================================
//         if (usingCartFlow) {
//             CartItem first = cartItems.get(0);
//             restaurant = first.getFood().getRestaurant();

//             for (CartItem ci : cartItems) {
//                 Food food = ci.getFood();

//                 // ⭐ KIỂM TRA STOCK
//                 if (food.getStock() < ci.getQuantity()) {
//                     throw new RuntimeException("Not enough stock for " + food.getName());
//                 }

//                 // Tạo order detail
//                 OrderDetail d = new OrderDetail();
//                 d.setFood(food);
//                 d.setQuantity(ci.getQuantity());
//                 d.setPrice(food.getPrice());
//                 orderDetails.add(d);
//             }
//         }

//         // ================================
//         // CASE 2: ORDER TỪ REQUEST
//         // ================================
//         else if (req.getItems() != null && !req.getItems().isEmpty()) {

//             OrderItemRequest firstItem = req.getItems().get(0);
//             Food firstFood = foodRepository.findById(firstItem.getFoodId())
//                     .orElseThrow(() -> new RuntimeException("Food not found"));

//             restaurant = firstFood.getRestaurant();

//             for (OrderItemRequest item : req.getItems()) {
//                 Food food = foodRepository.findById(item.getFoodId())
//                         .orElseThrow(() -> new RuntimeException("Food not found"));

//                 // ⭐ STOCK CHECK
//                 if (food.getStock() < item.getQuantity()) {
//                     throw new RuntimeException("Not enough stock for " + food.getName());
//                 }

//                 OrderDetail d = new OrderDetail();
//                 d.setFood(food);
//                 d.setQuantity(item.getQuantity());
//                 d.setPrice(food.getPrice());
//                 orderDetails.add(d);
//             }
//         } else {
//             throw new RuntimeException("Empty order");
//         }

//         // ================================
//         // CREATE ORDER
//         // ================================
//         Order order = new Order();
//         order.setCustomer(customer);
//         order.setRestaurant(restaurant);
//         order.setDeliveryAddress(req.getDeliveryAddress());
//         order.setNote(req.getNote());
//         order.setOrderDate(Instant.now());
//         order.setStatus(OrderStatus.PENDING);
//         order.setPaymentStatus(PaymentStatus.UNPAID);
//         order.setPaymentMethod(req.getPaymentMethod() != null ? req.getPaymentMethod() : PaymentMethod.CASH);

//         order = orderRepository.save(order);

//         for (OrderDetail d : orderDetails) {
//             d.setOrder(order);
//         }
//         orderDetailRepository.saveAll(orderDetails);

//         // Xóa cart nếu có
//         if (usingCartFlow)
//             cartItemRepository.deleteAll(cartItems);

//         // ================================
//         // ⭐ TRỪ STOCK
//         // ================================
//         for (OrderDetail d : orderDetails) {
//             Food food = d.getFood();
//             int newStock = food.getStock() - d.getQuantity();

//             if (newStock <= 0) {
//                 food.setStock(0);
//                 food.setStatus(FoodStatus.OUT_OF_STOCK);
//             } else {
//                 food.setStock(newStock);
//             }

//             foodRepository.save(food);
//         }

//         // Tính lại tổng tiền
//         recalculateTotal(order.getId());

//         return toDto(order);
//     }

//     // =========================================================
//     // CUSTOMER ORDER LIST
//     // =========================================================
//     @Override
//     public List<OrderDto> getOrdersByCustomer(String customerEmail) {
//         Customer customer = customerRepository.findByEmail(customerEmail)
//                 .orElseThrow(() -> new RuntimeException("Customer not found"));

//         return orderRepository.findByCustomerIdOrderByOrderDateDesc(customer.getId())
//                 .stream().map(this::toDto).toList();
//     }

//     @Override
//     public OrderDto getByCustomerAndId(String customerEmail, UUID orderId) {
//         Customer customer = customerRepository.findByEmail(customerEmail)
//                 .orElseThrow(() -> new RuntimeException("Customer not found"));

//         Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
//                 .orElseThrow(() -> new RuntimeException("Order not found"));

//         return toDto(order);
//     }

//     // =========================================================
//     // CUSTOMER CANCEL / DELETE
//     // =========================================================
//     @Override
//     public OrderDto cancelOrder(String customerEmail, UUID orderId) {

//         Customer customer = customerRepository.findByEmail(customerEmail)
//                 .orElseThrow();

//         Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
//                 .orElseThrow(() -> new RuntimeException("Order not found"));

//         if (order.getStatus() == OrderStatus.PENDING) {
//             order.setStatus(OrderStatus.CANCELLED);
//             orderRepository.save(order);

//             // Restore stock cho các sản phẩm trong đơn
//             restoreStockForOrder(orderId);
//         }

//         return toDto(order);
//     }

//     @Override
//     public OrderDto updateOrder(String customerEmail, UUID orderId, UpdateOrderRequest req) {

//         Customer customer = customerRepository.findByEmail(customerEmail)
//                 .orElseThrow();

//         Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
//                 .orElseThrow();

//         if (order.getStatus() != OrderStatus.PENDING)
//             throw new RuntimeException("Only PENDING orders can be updated");

//         if (req.getDeliveryAddress() != null)
//             order.setDeliveryAddress(req.getDeliveryAddress());

//         if (req.getPaymentMethod() != null)
//             order.setPaymentMethod(req.getPaymentMethod());

//         orderRepository.save(order);

//         return toDto(order);
//     }

//     // @Override
//     // public void deleteOrderAsCustomer(String customerEmail, UUID orderId) {

//     // Customer customer = customerRepository.findByEmail(customerEmail)
//     // .orElseThrow();

//     // Order order = orderRepository.findByIdAndCustomerId(orderId,
//     // customer.getId())
//     // .orElseThrow();

//     // if (order.getPaymentStatus() == PaymentStatus.PAID)
//     // throw new RuntimeException("Cannot delete paid order");

//     // orderDetailRepository.deleteAll(orderDetailRepository.findByOrderId(order.getId()));
//     // orderDiscountRepository.deleteAll(orderDiscountRepository.findByOrderId(order.getId()));

//     // orderRepository.delete(order);
//     // }

//     // Hàm mới 12/10
//     @Override
//     public void deleteOrderAsCustomer(String customerEmail, UUID orderId) {

//         Customer customer = customerRepository.findByEmail(customerEmail)
//                 .orElseThrow();

//         Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
//                 .orElseThrow();

//         if (order.getPaymentStatus() == PaymentStatus.PAID)
//             throw new RuntimeException("Cannot delete paid order");

//         // ⭐ HOÀN TRẢ STOCK TRƯỚC KHI XÓA ĐơN
//         List<OrderDetail> orderDetails = orderDetailRepository.findByOrderId(order.getId());
//         for (OrderDetail detail : orderDetails) {
//             Food food = detail.getFood();
//             int newStock = food.getStock() + detail.getQuantity();
//             food.setStock(newStock);

//             // Nếu món đang OUT_OF_STOCK, chuyển lại thành AVAILABLE
//             if (food.getStatus() == FoodStatus.OUT_OF_STOCK) {
//                 food.setStatus(FoodStatus.AVAILABLE);
//             }

//             foodRepository.save(food);
//         }

//         orderDetailRepository.deleteAll(orderDetails);
//         orderDiscountRepository.deleteAll(orderDiscountRepository.findByOrderId(order.getId()));

//         orderRepository.delete(order);
//     }

//     // =========================================================
//     // RESTAURANT OPERATIONS
//     // =========================================================
//     @Override
//     public OrderDto confirmOrder(String restaurantEmail, UUID orderId) {

//         Restaurant restaurant = getRestaurantByUserEmail(restaurantEmail);

//         Order order = orderRepository.findById(orderId)
//                 .orElseThrow(() -> new RuntimeException("Order not found"));

//         if (!order.getRestaurant().getId().equals(restaurant.getId()))
//             throw new RuntimeException("Order does not belong to this restaurant");

//         order.setStatus(OrderStatus.CONFIRMED);
//         orderRepository.save(order);

//         return toDto(order);
//     }

//     @Override
//     public OrderDto rejectOrder(String restaurantEmail, UUID orderId) {

//         Restaurant restaurant = getRestaurantByUserEmail(restaurantEmail);

//         Order order = orderRepository.findById(orderId)
//                 .orElseThrow();

//         if (!order.getRestaurant().getId().equals(restaurant.getId()))
//             throw new RuntimeException("Cannot reject order from another restaurant");

//         // Chỉ cho phép reject nếu đơn ở trạng thái PENDING (chưa bị trừ stock)
//         // hoặc CONFIRMED (đã trừ stock rồi, cần hoàn lại)
//         if (order.getStatus() == OrderStatus.PENDING || order.getStatus() == OrderStatus.CONFIRMED) {
//             restoreStockForOrder(orderId);
//         }

//         order.setStatus(OrderStatus.REJECTED);
//         orderRepository.save(order);

//         return toDto(order);
//     }

//     @Override
//     public OrderDto assignShipper(String restaurantEmail, UUID orderId, UUID shipperId) {

//         Restaurant currentRestaurant = getRestaurantByUserEmail(restaurantEmail);

//         Order order = orderRepository.findById(orderId)
//                 .orElseThrow();

//         if (!order.getRestaurant().getId().equals(currentRestaurant.getId()))
//             throw new RuntimeException("Order does not belong to this restaurant");

//         if (order.getStatus() != OrderStatus.CONFIRMED)
//             throw new RuntimeException("Only CONFIRMED orders can be assigned");

//         Shipper shipper = shipperRepository.findById(shipperId)
//                 .orElseThrow();

//         if (shipper.getShipperStatus() != ShipperStatus.ONLINE)
//             throw new RuntimeException("Shipper not available");

//         order.setShipper(shipper);
//         order.setStatus(OrderStatus.WAITING_SHIPPER_CONFIRM);

//         orderRepository.save(order);

//         return toDto(order);
//     }

//     @Override
//     public void deleteOrderAsAdmin(UUID orderId) {

//         Order order = orderRepository.findById(orderId)
//                 .orElseThrow();

//         if (order.getPaymentStatus() == PaymentStatus.PAID)
//             throw new RuntimeException("Cannot delete paid order");

//         orderDetailRepository.deleteAll(orderDetailRepository.findByOrderId(order.getId()));
//         orderDiscountRepository.deleteAll(orderDiscountRepository.findByOrderId(order.getId()));

//         orderRepository.delete(order);
//     }

//     // =========================================================
//     // REPORTING
//     // =========================================================
//     @Override
//     public List<CustomerWithFoodsDto> getCustomerFoodReport(String restaurantEmail) {

//         Restaurant restaurant = getRestaurantByUserEmail(restaurantEmail);

//         List<FoodSummaryTemp> raw = orderRepository.getCustomerFoodsByRestaurant(restaurant.getId());

//         Map<UUID, CustomerWithFoodsDto> map = new LinkedHashMap<>();

//         for (FoodSummaryTemp row : raw) {

//             CustomerWithFoodsDto dto = map.computeIfAbsent(row.getOrderId(), id -> {
//                 // Fetch order to get totals
//                 Order order = orderRepository.findById(id)
//                         .orElseThrow(() -> new RuntimeException("Order not found"));

//                 CustomerWithFoodsDto c = new CustomerWithFoodsDto();
//                 c.setOrderId(id);
//                 c.setStatus(row.getStatus().name());
//                 c.setCustomerId(row.getCustomerId());
//                 c.setFullName(row.getFullName());
//                 c.setEmail(row.getEmail());
//                 c.setPhone(row.getPhone());
//                 c.setOrderDate(row.getOrderDate());
//                 c.setSubtotal(order.getSubtotal());
//                 c.setDiscountAmount(order.getDiscountAmount());
//                 c.setTotalAmount(order.getTotalAmount());
//                 return c;
//             });

//             FoodSummaryDto foodDto = new FoodSummaryDto();
//             foodDto.setFoodId(row.getFoodId());
//             foodDto.setFoodName(row.getFoodName());
//             foodDto.setTotalQuantity(row.getTotalQuantity());
//             foodDto.setPrice(row.getPrice());
//             foodDto.setLineTotal(row.getLineTotal());

//             dto.getFoods().add(foodDto);
//         }

//         return new ArrayList<>(map.values());
//     }

//     // =========================================================
//     // UTILITY
//     // =========================================================
//     private Restaurant getRestaurantByUserEmail(String email) {

//         User user = userRepository.findByEmail(email)
//                 .orElseThrow(() -> new RuntimeException("User not found"));

//         return restaurantRepository.findById(user.getId())
//                 .orElseThrow(() -> new RuntimeException("Restaurant not found"));
//     }

//     @Override
//     public void recalculateTotal(UUID orderId) {

//         Order order = orderRepository.findById(orderId)
//                 .orElseThrow();

//         List<OrderDetail> details = orderDetailRepository.findByOrderId(orderId);

//         BigDecimal subtotal = BigDecimal.ZERO;

//         for (OrderDetail d : details) {
//             subtotal = subtotal.add(d.getPrice().multiply(BigDecimal.valueOf(d.getQuantity())));
//         }

//         List<OrderDiscount> discounts = orderDiscountRepository.findByOrderId(orderId);

//         BigDecimal discountAmount = BigDecimal.ZERO;

//         for (OrderDiscount od : discounts) {

//             Discount discount = od.getDiscount();
//             if (discount == null)
//                 continue;

//             switch (discount.getType()) {
//                 case PERCENT ->
//                     discountAmount = discountAmount.add(subtotal
//                             .multiply(discount.getPercent())
//                             .divide(BigDecimal.valueOf(100)));
//                 case AMOUNT ->
//                     discountAmount = discountAmount.add(discount.getAmount());
//             }
//         }

//         BigDecimal total = subtotal.subtract(discountAmount);
//         if (total.compareTo(BigDecimal.ZERO) < 0)
//             total = BigDecimal.ZERO;

//         order.setSubtotal(subtotal);
//         order.setDiscountAmount(discountAmount);
//         order.setTotalAmount(total);

//         orderRepository.save(order);
//     }

//     // =========================================================
//     // SHIPPER
//     // =========================================================
//     @Override
//     public List<OrderDto> getWaitingShipperOrders(UUID shipperId) {
//         List<Order> orders = orderRepository.findByShipperIdAndStatus(shipperId, OrderStatus.WAITING_SHIPPER_CONFIRM);
//         return orders.stream().map(this::toDto).toList();
//     }

//     @Override
//     public List<OrderDto> getDeliveringOrders(UUID shipperId) {
//         List<Order> orders = orderRepository.findByShipperIdAndStatus(shipperId, OrderStatus.DELIVERING);
//         return orders.stream().map(this::toDto).toList();
//     }

//     // =========================================================
//     // SHIPPER TRACKING
//     // =========================================================
//     @Override
//     public ShipperTrackingDto getCustomerActiveShipment(String customerEmail) {

//         Customer customer = customerRepository.findByEmail(customerEmail)
//                 .orElseThrow(() -> new RuntimeException("Customer not found"));

//         List<OrderStatus> watching = List.of(
//                 OrderStatus.WAITING_SHIPPER_CONFIRM,
//                 OrderStatus.DELIVERING);

//         Order order = orderRepository.findFirstByCustomerIdAndStatusInAndShipperIsNotNullOrderByOrderDateDesc(
//                 customer.getId(), watching).orElseThrow(() -> new RuntimeException("No active shipment found"));

//         ShipperTrackingDto dto = new ShipperTrackingDto();
//         dto.setOrderId(order.getId());
//         dto.setOrderStatus(order.getStatus().name());

//         if (order.getShipper() != null) {
//             Shipper s = order.getShipper();
//             dto.setShipperId(s.getId());
//             dto.setShipperName(s.getFullName());
//             dto.setPhone(s.getPhone());
//             dto.setLicensePlate(s.getLicensePlate());
//             dto.setCurrentLocation(s.getCurrentLocation());
//             dto.setCurrentLatitude(s.getCurrentLatitude());
//             dto.setCurrentLongitude(s.getCurrentLongitude());
//         }

//         dto.setUpdatedAt(Instant.now());
//         return dto;
//     }

//     // =========================================================
//     // MAPPING
//     // =========================================================
//     private OrderDto toDto(Order order) {

//         OrderDto dto = new OrderDto();
//         dto.setId(order.getId());
//         dto.setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null);
//         dto.setRestaurantId(order.getRestaurant() != null ? order.getRestaurant().getId() : null);
//         dto.setShipperId(order.getShipper() != null ? order.getShipper().getId() : null);

//         dto.setSubtotal(order.getSubtotal());
//         dto.setDiscountAmount(order.getDiscountAmount());
//         dto.setTotalAmount(order.getTotalAmount());

//         dto.setPaymentMethod(order.getPaymentMethod() != null ? order.getPaymentMethod().name() : null);
//         dto.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
//         dto.setPaymentStatus(order.getPaymentStatus() != null ? order.getPaymentStatus().name() : null);

//         dto.setOrderDate(order.getOrderDate());
//         dto.setDeliveryAddress(order.getDeliveryAddress());

//         List<OrderDetail> details = orderDetailRepository.findByOrderId(order.getId());
//         List<OrderItemDto> itemDtos = details.stream().map(d -> {
//             OrderItemDto x = new OrderItemDto();
//             x.setId(d.getId());
//             x.setFoodId(d.getFood().getId());
//             x.setFoodName(d.getFood().getName());
//             x.setQuantity(d.getQuantity());
//             x.setPrice(d.getPrice());
//             x.setLineTotal(d.getPrice().multiply(BigDecimal.valueOf(d.getQuantity())));
//             return x;
//         }).toList();

//         dto.setItems(itemDtos);

//         List<OrderDiscount> ods = orderDiscountRepository.findByOrderId(order.getId());
//         List<OrderDiscountInfoDto> discountDtos = ods.stream().map(od -> {
//             Discount discount = od.getDiscount();
//             OrderDiscountInfoDto x = new OrderDiscountInfoDto();
//             x.setId(od.getId());
//             x.setDiscountId(discount != null ? discount.getId() : null);
//             x.setCode(discount != null ? discount.getCode() : null);
//             x.setType(discount != null ? discount.getType().name() : null);
//             x.setPercent(discount != null ? discount.getPercent() : null);
//             x.setAmount(discount != null ? discount.getAmount() : null);
//             x.setAppliedAt(od.getCreatedAt());
//             return x;
//         }).toList();

//         dto.setDiscounts(discountDtos);

//         return dto;
//     }

//     // =========================================================
//     // HELPER: RESTORE STOCK
//     // =========================================================
//     private void restoreStockForOrder(UUID orderId) {
//         List<OrderDetail> orderDetails = orderDetailRepository.findByOrderId(orderId);
//         for (OrderDetail detail : orderDetails) {
//             Food food = detail.getFood();
//             food.setStock(food.getStock() + detail.getQuantity());

//             // Nếu đang out of stock, set lại thành available
//             if (food.getStatus() == FoodStatus.OUT_OF_STOCK) {
//                 food.setStatus(FoodStatus.AVAILABLE);
//             }

//             foodRepository.save(food);
//         }
//     }
// }

package com.ecommerce.afood.service.impl;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import org.springframework.stereotype.Service;

import com.ecommerce.afood.dto.OrderDto;
import com.ecommerce.afood.dto.OrderItemDto;
import com.ecommerce.afood.dto.ShipperTrackingDto;
import com.ecommerce.afood.dto.discount.OrderDiscountInfoDto;
import com.ecommerce.afood.dto.order.CreateOrderRequest;
import com.ecommerce.afood.dto.order.OrderItemRequest;
import com.ecommerce.afood.dto.order.UpdateOrderRequest;
import com.ecommerce.afood.dto.restaurant.CustomerWithFoodsDto;
import com.ecommerce.afood.dto.restaurant.FoodSummaryDto;
import com.ecommerce.afood.dto.restaurant.FoodSummaryTemp;
import com.ecommerce.afood.enums.*;
import com.ecommerce.afood.model.*;
import com.ecommerce.afood.repository.*;
import com.ecommerce.afood.service.OrderService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final OrderDiscountRepository orderDiscountRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final ShipperRepository shipperRepository;
    private final FoodRepository foodRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    // =========================================================
    // CREATE ORDER (CÓ KIỂM TRA & TRỪ STOCK)
    // =========================================================
    @Override
    public OrderDto createForCustomer(String customerEmail, CreateOrderRequest req) {

        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Lấy hoặc tạo mới giỏ hàng
        Cart cart = cartRepository.findByCustomerId(customer.getId())
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setCustomer(customer);
                    return cartRepository.save(c);
                });

        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        boolean usingCartFlow = !cartItems.isEmpty();

        List<OrderDetail> orderDetails = new ArrayList<>();
        Restaurant restaurant = null;

        // ================================
        // CASE 1: ORDER TỪ CART
        // ================================
        if (usingCartFlow) {
            CartItem first = cartItems.get(0);
            restaurant = first.getFood().getRestaurant();

            for (CartItem ci : cartItems) {
                Food food = ci.getFood();

                // ⭐ KIỂM TRA STOCK
                if (food.getStock() < ci.getQuantity()) {
                    throw new RuntimeException("Not enough stock for " + food.getName());
                }

                // Tạo order detail
                OrderDetail d = new OrderDetail();
                d.setFood(food);
                d.setQuantity(ci.getQuantity());
                d.setPrice(food.getPrice());
                orderDetails.add(d);
            }
        }

        // ================================
        // CASE 2: ORDER TỪ REQUEST
        // ================================
        else if (req.getItems() != null && !req.getItems().isEmpty()) {

            OrderItemRequest firstItem = req.getItems().get(0);
            Food firstFood = foodRepository.findById(firstItem.getFoodId())
                    .orElseThrow(() -> new RuntimeException("Food not found"));

            restaurant = firstFood.getRestaurant();

            for (OrderItemRequest item : req.getItems()) {
                Food food = foodRepository.findById(item.getFoodId())
                        .orElseThrow(() -> new RuntimeException("Food not found"));

                // ⭐ STOCK CHECK
                if (food.getStock() < item.getQuantity()) {
                    throw new RuntimeException("Not enough stock for " + food.getName());
                }

                OrderDetail d = new OrderDetail();
                d.setFood(food);
                d.setQuantity(item.getQuantity());
                d.setPrice(food.getPrice());
                orderDetails.add(d);
            }
        } else {
            throw new RuntimeException("Empty order");
        }

        // ================================
        // CREATE ORDER
        // ================================
        Order order = new Order();
        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setDeliveryAddress(req.getDeliveryAddress());
        order.setNote(req.getNote());
        order.setOrderDate(Instant.now());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.UNPAID);
        order.setPaymentMethod(req.getPaymentMethod() != null ? req.getPaymentMethod() : PaymentMethod.CASH);

        order = orderRepository.save(order);

        for (OrderDetail d : orderDetails) {
            d.setOrder(order);
        }
        orderDetailRepository.saveAll(orderDetails);

        // Xóa cart nếu có
        if (usingCartFlow)
            cartItemRepository.deleteAll(cartItems);

        // ================================
        // ⭐ TRỪ STOCK
        // ================================
        for (OrderDetail d : orderDetails) {
            Food food = d.getFood();
            int newStock = food.getStock() - d.getQuantity();

            if (newStock <= 0) {
                food.setStock(0);
                food.setStatus(FoodStatus.OUT_OF_STOCK);
            } else {
                food.setStock(newStock);
            }

            foodRepository.save(food);
        }

        // Tính lại tổng tiền
        recalculateTotal(order.getId());

        return toDto(order);
    }

    // =========================================================
    // CUSTOMER ORDER LIST
    // =========================================================
    @Override
    public List<OrderDto> getOrdersByCustomer(String customerEmail) {
        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        return orderRepository.findByCustomerIdOrderByOrderDateDesc(customer.getId())
                .stream().map(this::toDto).toList();
    }

    @Override
    public OrderDto getByCustomerAndId(String customerEmail, UUID orderId) {
        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return toDto(order);
    }

    // =========================================================
    // CUSTOMER CANCEL / DELETE
    // =========================================================
    @Override
    public OrderDto cancelOrder(String customerEmail, UUID orderId) {

        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow();

        Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == OrderStatus.PENDING) {
            // ⭐ RESTORE STOCK TRƯỚC KHI THAY ĐỔI STATUS
            restoreStockForOrder(orderId);

            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
        }

        return toDto(order);
    }

    @Override
    public OrderDto updateOrder(String customerEmail, UUID orderId, UpdateOrderRequest req) {

        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow();

        Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
                .orElseThrow();

        if (order.getStatus() != OrderStatus.PENDING)
            throw new RuntimeException("Only PENDING orders can be updated");

        if (req.getDeliveryAddress() != null)
            order.setDeliveryAddress(req.getDeliveryAddress());

        if (req.getPaymentMethod() != null)
            order.setPaymentMethod(req.getPaymentMethod());

        orderRepository.save(order);

        return toDto(order);
    }

    // @Override
    // public void deleteOrderAsCustomer(String customerEmail, UUID orderId) {

    // Customer customer = customerRepository.findByEmail(customerEmail)
    // .orElseThrow();

    // Order order = orderRepository.findByIdAndCustomerId(orderId,
    // customer.getId())
    // .orElseThrow();

    // if (order.getPaymentStatus() == PaymentStatus.PAID)
    // throw new RuntimeException("Cannot delete paid order");

    // orderDetailRepository.deleteAll(orderDetailRepository.findByOrderId(order.getId()));
    // orderDiscountRepository.deleteAll(orderDiscountRepository.findByOrderId(order.getId()));

    // orderRepository.delete(order);
    // }

    // Hàm mới 12/10
    @Override
    public void deleteOrderAsCustomer(String customerEmail, UUID orderId) {

        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow();

        Order order = orderRepository.findByIdAndCustomerId(orderId, customer.getId())
                .orElseThrow();

        if (order.getPaymentStatus() == PaymentStatus.PAID)
            throw new RuntimeException("Cannot delete paid order");

        // ⭐ HOÀN TRẢ STOCK TRƯỚC KHI XÓA ĐơN
        List<OrderDetail> orderDetails = orderDetailRepository.findByOrderId(order.getId());
        for (OrderDetail detail : orderDetails) {
            Food food = detail.getFood();
            int newStock = food.getStock() + detail.getQuantity();
            food.setStock(newStock);

            // Nếu món đang OUT_OF_STOCK, chuyển lại thành AVAILABLE
            if (food.getStatus() == FoodStatus.OUT_OF_STOCK) {
                food.setStatus(FoodStatus.AVAILABLE);
            }

            foodRepository.save(food);
        }

        orderDetailRepository.deleteAll(orderDetails);
        orderDiscountRepository.deleteAll(orderDiscountRepository.findByOrderId(order.getId()));

        orderRepository.delete(order);
    }

    // =========================================================
    // RESTAURANT OPERATIONS
    // =========================================================
    @Override
    public OrderDto confirmOrder(String restaurantEmail, UUID orderId) {

        Restaurant restaurant = getRestaurantByUserEmail(restaurantEmail);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getRestaurant().getId().equals(restaurant.getId()))
            throw new RuntimeException("Order does not belong to this restaurant");

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        return toDto(order);
    }

    @Override
    public OrderDto rejectOrder(String restaurantEmail, UUID orderId) {

        Restaurant restaurant = getRestaurantByUserEmail(restaurantEmail);

        Order order = orderRepository.findById(orderId)
                .orElseThrow();

        if (!order.getRestaurant().getId().equals(restaurant.getId()))
            throw new RuntimeException("Cannot reject order from another restaurant");

        // ⭐ FIX: Chỉ restore stock nếu chưa ở trạng thái "đã hủy"
        // Điều này tránh việc restore stock 2 lần
        if (order.getStatus() != OrderStatus.REJECTED && order.getStatus() != OrderStatus.CANCELLED) {
            restoreStockForOrder(orderId);
        }

        order.setStatus(OrderStatus.REJECTED);
        orderRepository.save(order);

        return toDto(order);
    }

    @Override
    public OrderDto assignShipper(String restaurantEmail, UUID orderId, UUID shipperId) {

        Restaurant currentRestaurant = getRestaurantByUserEmail(restaurantEmail);

        Order order = orderRepository.findById(orderId)
                .orElseThrow();

        if (!order.getRestaurant().getId().equals(currentRestaurant.getId()))
            throw new RuntimeException("Order does not belong to this restaurant");

        if (order.getStatus() != OrderStatus.CONFIRMED)
            throw new RuntimeException("Only CONFIRMED orders can be assigned");

        Shipper shipper = shipperRepository.findById(shipperId)
                .orElseThrow();

        if (shipper.getShipperStatus() != ShipperStatus.ONLINE)
            throw new RuntimeException("Shipper not available");

        order.setShipper(shipper);
        order.setStatus(OrderStatus.WAITING_SHIPPER_CONFIRM);

        orderRepository.save(order);

        return toDto(order);
    }

    @Override
    public void deleteOrderAsAdmin(UUID orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow();

        if (order.getPaymentStatus() == PaymentStatus.PAID)
            throw new RuntimeException("Cannot delete paid order");

        orderDetailRepository.deleteAll(orderDetailRepository.findByOrderId(order.getId()));
        orderDiscountRepository.deleteAll(orderDiscountRepository.findByOrderId(order.getId()));

        orderRepository.delete(order);
    }

    // =========================================================
    // REPORTING
    // =========================================================
    @Override
    public List<CustomerWithFoodsDto> getCustomerFoodReport(String restaurantEmail) {

        Restaurant restaurant = getRestaurantByUserEmail(restaurantEmail);

        List<FoodSummaryTemp> raw = orderRepository.getCustomerFoodsByRestaurant(restaurant.getId());

        Map<UUID, CustomerWithFoodsDto> map = new LinkedHashMap<>();

        for (FoodSummaryTemp row : raw) {

            CustomerWithFoodsDto dto = map.computeIfAbsent(row.getOrderId(), id -> {
                // Fetch order to get totals
                Order order = orderRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Order not found"));

                CustomerWithFoodsDto c = new CustomerWithFoodsDto();
                c.setOrderId(id);
                c.setStatus(row.getStatus().name());
                c.setCustomerId(row.getCustomerId());
                c.setFullName(row.getFullName());
                c.setEmail(row.getEmail());
                c.setPhone(row.getPhone());
                c.setOrderDate(row.getOrderDate());
                c.setSubtotal(order.getSubtotal());
                c.setDiscountAmount(order.getDiscountAmount());
                c.setTotalAmount(order.getTotalAmount());
                c.setNote(order.getNote());
                return c;
            });

            FoodSummaryDto foodDto = new FoodSummaryDto();
            foodDto.setFoodId(row.getFoodId());
            foodDto.setFoodName(row.getFoodName());
            foodDto.setTotalQuantity(row.getTotalQuantity());
            foodDto.setPrice(row.getPrice());
            foodDto.setLineTotal(row.getLineTotal());

            dto.getFoods().add(foodDto);
        }

        return new ArrayList<>(map.values());
    }

    // =========================================================
    // UTILITY
    // =========================================================
    private Restaurant getRestaurantByUserEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return restaurantRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
    }

    @Override
    public void recalculateTotal(UUID orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow();

        List<OrderDetail> details = orderDetailRepository.findByOrderId(orderId);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderDetail d : details) {
            subtotal = subtotal.add(d.getPrice().multiply(BigDecimal.valueOf(d.getQuantity())));
        }

        List<OrderDiscount> discounts = orderDiscountRepository.findByOrderId(orderId);

        BigDecimal discountAmount = BigDecimal.ZERO;

        for (OrderDiscount od : discounts) {

            Discount discount = od.getDiscount();
            if (discount == null)
                continue;

            switch (discount.getType()) {
                case PERCENT ->
                    discountAmount = discountAmount.add(subtotal
                            .multiply(discount.getPercent())
                            .divide(BigDecimal.valueOf(100)));
                case AMOUNT ->
                    discountAmount = discountAmount.add(discount.getAmount());
            }
        }

        BigDecimal total = subtotal.subtract(discountAmount);
        if (total.compareTo(BigDecimal.ZERO) < 0)
            total = BigDecimal.ZERO;

        order.setSubtotal(subtotal);
        order.setDiscountAmount(discountAmount);
        order.setTotalAmount(total);

        orderRepository.save(order);
    }

    // =========================================================
    // SHIPPER
    // =========================================================
    @Override
    public List<OrderDto> getWaitingShipperOrders(UUID shipperId) {
        List<Order> orders = orderRepository.findByShipperIdAndStatus(shipperId, OrderStatus.WAITING_SHIPPER_CONFIRM);
        return orders.stream().map(this::toDto).toList();
    }

    @Override
    public List<OrderDto> getDeliveringOrders(UUID shipperId) {
        List<Order> orders = orderRepository.findByShipperIdAndStatus(shipperId, OrderStatus.DELIVERING);
        return orders.stream().map(this::toDto).toList();
    }

    // =========================================================
    // SHIPPER TRACKING
    // =========================================================
    @Override
    public ShipperTrackingDto getCustomerActiveShipment(String customerEmail) {

        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        List<OrderStatus> watching = List.of(
                OrderStatus.WAITING_SHIPPER_CONFIRM,
                OrderStatus.DELIVERING);

        Order order = orderRepository.findFirstByCustomerIdAndStatusInAndShipperIsNotNullOrderByOrderDateDesc(
                customer.getId(), watching).orElseThrow(() -> new RuntimeException("No active shipment found"));

        ShipperTrackingDto dto = new ShipperTrackingDto();
        dto.setOrderId(order.getId());
        dto.setOrderStatus(order.getStatus().name());

        if (order.getShipper() != null) {
            Shipper s = order.getShipper();
            dto.setShipperId(s.getId());
            dto.setShipperName(s.getFullName());
            dto.setPhone(s.getPhone());
            dto.setLicensePlate(s.getLicensePlate());
            dto.setCurrentLocation(s.getCurrentLocation());
            dto.setCurrentLatitude(s.getCurrentLatitude());
            dto.setCurrentLongitude(s.getCurrentLongitude());
        }

        dto.setUpdatedAt(Instant.now());
        return dto;
    }

    // =========================================================
    // MAPPING
    // =========================================================
    private OrderDto toDto(Order order) {

        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null);
        dto.setRestaurantId(order.getRestaurant() != null ? order.getRestaurant().getId() : null);
        dto.setShipperId(order.getShipper() != null ? order.getShipper().getId() : null);

        dto.setSubtotal(order.getSubtotal());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setTotalAmount(order.getTotalAmount());

        dto.setPaymentMethod(order.getPaymentMethod() != null ? order.getPaymentMethod().name() : null);
        dto.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
        dto.setPaymentStatus(order.getPaymentStatus() != null ? order.getPaymentStatus().name() : null);

        dto.setOrderDate(order.getOrderDate());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setNote(order.getNote()); // ⭐ THÊM NOTE

        List<OrderDetail> details = orderDetailRepository.findByOrderId(order.getId());
        List<OrderItemDto> itemDtos = details.stream().map(d -> {
            OrderItemDto x = new OrderItemDto();
            x.setId(d.getId());
            x.setFoodId(d.getFood().getId());
            x.setFoodName(d.getFood().getName());
            x.setQuantity(d.getQuantity());
            x.setPrice(d.getPrice());
            x.setLineTotal(d.getPrice().multiply(BigDecimal.valueOf(d.getQuantity())));
            return x;
        }).toList();

        dto.setItems(itemDtos);

        List<OrderDiscount> ods = orderDiscountRepository.findByOrderId(order.getId());
        List<OrderDiscountInfoDto> discountDtos = ods.stream().map(od -> {
            Discount discount = od.getDiscount();
            OrderDiscountInfoDto x = new OrderDiscountInfoDto();
            x.setId(od.getId());
            x.setDiscountId(discount != null ? discount.getId() : null);
            x.setCode(discount != null ? discount.getCode() : null);
            x.setType(discount != null ? discount.getType().name() : null);
            x.setPercent(discount != null ? discount.getPercent() : null);
            x.setAmount(discount != null ? discount.getAmount() : null);
            x.setAppliedAt(od.getCreatedAt());
            return x;
        }).toList();

        dto.setDiscounts(discountDtos);

        return dto;
    }

    // =========================================================
    // HELPER: RESTORE STOCK
    // =========================================================
    private void restoreStockForOrder(UUID orderId) {
        List<OrderDetail> orderDetails = orderDetailRepository.findByOrderId(orderId);

        for (OrderDetail detail : orderDetails) {
            Food food = detail.getFood();
            int oldStock = food.getStock();

            // ⭐ THÊM STOCK
            food.setStock(food.getStock() + detail.getQuantity());

            // Nếu đang out of stock, set lại thành available
            if (food.getStatus() == FoodStatus.OUT_OF_STOCK) {
                food.setStatus(FoodStatus.AVAILABLE);
            }

            foodRepository.save(food);

            // ⭐ LOG để debug
            System.out.println("✓ Restore stock: Food[" + food.getName() + "] " + oldStock + " -> " + food.getStock());
        }
    }
}