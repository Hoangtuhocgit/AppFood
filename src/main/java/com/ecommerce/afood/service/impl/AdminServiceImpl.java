package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.RestaurantDto;
import com.ecommerce.afood.dto.ShipperDto;
import com.ecommerce.afood.dto.UserDto;
import com.ecommerce.afood.enums.RestaurantStatus;
import com.ecommerce.afood.enums.ShipperStatus;
import com.ecommerce.afood.enums.UserRole;
import com.ecommerce.afood.enums.UserStatus;
import com.ecommerce.afood.model.Restaurant;
import com.ecommerce.afood.model.Shipper;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.RestaurantRepository;
import com.ecommerce.afood.repository.ShipperRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final RestaurantRepository restaurantRepository;
    private final ShipperRepository shipperRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    // ===================== APPROVE RESTAURANT =====================
    @Override
    public void approveRestaurant(UUID restaurantId) {
        // bảng restaurant
        Restaurant r = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        r.setRestaurantStatus(RestaurantStatus.ACTIVE);
        restaurantRepository.save(r);

        // bảng user (cùng id)
        User u = userRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        u.setStatus(UserStatus.ACTIVE);
        userRepository.save(u);
    }

    // ===================== APPROVE SHIPPER =====================
    @Override
    public void approveShipper(UUID shipperId) {
        // bảng shipper
        Shipper s = shipperRepository.findById(shipperId)
                .orElseThrow(() -> new RuntimeException("Shipper not found"));
        s.setShipperStatus(ShipperStatus.ONLINE);   // cho online luôn
        shipperRepository.save(s);

        // bảng user
        User u = userRepository.findById(shipperId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        u.setStatus(UserStatus.ACTIVE);
        userRepository.save(u);
    }

    // ===================== LIST RESTAURANT PENDING =====================
    @Override
    public List<RestaurantDto> getPendingRestaurants() {
        return restaurantRepository.findByRestaurantStatus(RestaurantStatus.PENDING)
                .stream()
                .map(r -> {
                    RestaurantDto dto = new RestaurantDto();
                    dto.setId(r.getId());
                    dto.setFullName(r.getFullName());
                    dto.setEmail(r.getEmail());
                    dto.setPhone(r.getPhone());
                    dto.setAddress(r.getAddress());
                    // trong DTO của bạn field là "name" (không phải restaurantName)
                    dto.setRestaurantName(r.getRestaurantName());
                    dto.setStatus(r.getRestaurantStatus());
                    dto.setOpenTime(r.getOpenTime());
                    dto.setCloseTime(r.getCloseTime());
                    dto.setRating(r.getRating());
                    return dto;
                })
                .toList();
    }

    // ===================== LIST SHIPPER PENDING =====================
    @Override
    public List<ShipperDto> getPendingShippers() {
        return shipperRepository.findByShipperStatus(ShipperStatus.PENDING)
                .stream()
                .map(s -> {
                    ShipperDto dto = new ShipperDto();
                    dto.setId(s.getId());
                    dto.setFullName(s.getFullName());
                    dto.setEmail(s.getEmail());
                    dto.setPhone(s.getPhone());
                    dto.setAddress(s.getAddress());
                    dto.setLicensePlate(s.getLicensePlate());
//                    dto.setCurrentLocation(s.getCurrentLocation());
                    dto.setShipperStatus(s.getShipperStatus());
                    dto.setAvatar(s.getAvatar());
                    return dto;
                })
                .toList();
    }

    // ===================== LOCK / UNLOCK USER =====================
    @Override
    public void lockUser(UUID userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        u.setStatus(UserStatus.BANNED);
        userRepository.save(u);
    }

    @Override
    public void unlockUser(UUID userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        u.setStatus(UserStatus.ACTIVE);
        userRepository.save(u);
    }

    // ===================== GET USERS BY ROLE =====================
    @Override
    public List<UserDto> getUsersByRole(UserRole role) {
        List<User> users = userRepository.findByRole(role);

        return users.stream()
                .map(user -> modelMapper.map(user, UserDto.class))
                .toList();
    }
}
