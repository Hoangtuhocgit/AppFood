package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.RestaurantDto;
import com.ecommerce.afood.enums.RestaurantStatus;
import com.ecommerce.afood.model.Restaurant;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.RestaurantRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    private RestaurantDto toDto(Restaurant r) {
        RestaurantDto dto = new RestaurantDto();
        dto.setId(r.getId());
        dto.setFullName(r.getFullName());
        dto.setEmail(r.getEmail());
        dto.setPhone(r.getPhone());
        dto.setAddress(r.getAddress());
        dto.setRestaurantName(r.getRestaurantName());
        dto.setOpenTime(r.getOpenTime());
        dto.setCloseTime(r.getCloseTime());
        dto.setRating(r.getRating());
        dto.setStatus(r.getRestaurantStatus());
        dto.setAvatar(r.getAvatar());
        return dto;
    }

    @Override
    public RestaurantDto getById(UUID id) {
        Restaurant r = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        return toDto(r);
    }

    @Override
    public List<RestaurantDto> getAllPublic() {
        // khách chỉ nên thấy quán đang hoạt động
        // bạn có thể tùy chọn: ACTIVE và OPENED đều hiển thị
        return restaurantRepository.findAll()
                .stream()
                .filter(r -> r.getRestaurantStatus() == RestaurantStatus.ACTIVE
                        || r.getRestaurantStatus() == RestaurantStatus.OPENED)
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<RestaurantDto> getAllForAdmin() {
        return restaurantRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public RestaurantDto getMyRestaurant(String ownerEmail) {
        User u = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Restaurant r = restaurantRepository.findById(u.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        return toDto(r);
    }

    @Override
    public RestaurantDto updateMyRestaurant(RestaurantDto dto, String currentEmail) {
        User u = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Restaurant r = restaurantRepository.findById(u.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        r.setRestaurantName(dto.getRestaurantName());
        r.setAddress(dto.getAddress());
        r.setPhone(dto.getPhone());
        r.setOpenTime(dto.getOpenTime());
        r.setCloseTime(dto.getCloseTime());
        r.setAvatar(dto.getAvatar());

        r = restaurantRepository.save(r);
        return toDto(r);
    }

    @Override
    public RestaurantDto changeStatus(UUID restaurantId, String status) {
        Restaurant r = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        r.setRestaurantStatus(RestaurantStatus.valueOf(status));
        r = restaurantRepository.save(r);
        return toDto(r);
    }

    @Override
    public RestaurantDto updateMyStatus(String email, RestaurantStatus status) {
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Restaurant r = restaurantRepository.findById(u.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        // chỉ cho chủ quán tự chuyển OPENED <-> CLOSED
        if (status == RestaurantStatus.OPENED || status == RestaurantStatus.CLOSED) {
            r.setRestaurantStatus(status);
        } else {
            throw new RuntimeException("You can only change to OPENED or CLOSED");
        }

        r = restaurantRepository.save(r);
        return toDto(r);
    }

    @Override
    public List<RestaurantDto> getActiveForAdmin() {
        return restaurantRepository.findByRestaurantStatus(RestaurantStatus.ACTIVE)
                .stream()
                .map(this::toDto)
                .toList();
    }
}
