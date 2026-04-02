package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.DiscountDto;
import com.ecommerce.afood.model.Discount;
import com.ecommerce.afood.model.Restaurant;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.DiscountRepository;
import com.ecommerce.afood.repository.RestaurantRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.DiscountService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DiscountServiceImpl implements DiscountService {

    private final DiscountRepository discountRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final ModelMapper mapper;

    private DiscountDto toDto(Discount d) {
        DiscountDto dto = mapper.map(d, DiscountDto.class);
        dto.setRestaurantId(d.getRestaurant() != null ? d.getRestaurant().getId() : null);
        return dto;
    }

    @Override
    public DiscountDto create(DiscountDto dto) {
        Discount d = mapper.map(dto, Discount.class);

        // mặc định type
        if (d.getType() == null) {
            d.setType(com.ecommerce.afood.enums.DiscountType.PERCENT);
        }

        // Set restaurant nếu có restaurantId trong DTO
        if (dto.getRestaurantId() != null) {
            Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
                    .orElseThrow(() -> new RuntimeException("Restaurant not found"));
            d.setRestaurant(restaurant);
        }

        Instant now = Instant.now();

        // ƯU TIÊN 1: nếu client gửi từ đến → dùng luôn
        if (d.getFromDate() == null && d.getToDate() == null) {

            // ƯU TIÊN 2: nếu client gửi validDays → dùng cái này
            if (dto.getValidDays() != null && dto.getValidDays() > 0) {
                d.setFromDate(now);
                long seconds = dto.getValidDays().longValue() * 24 * 60 * 60;
                d.setToDate(now.plusSeconds(seconds));
            } else {
                // ƯU TIÊN 3: không gửi gì → mặc định 30 ngày
                d.setFromDate(now);
                d.setToDate(now.plusSeconds(30L * 24 * 60 * 60));
            }
        }

        d = discountRepository.save(d);
        return toDto(d);
    }

    @Override
    public DiscountDto createForRestaurant(String email, DiscountDto dto) {
        // Lấy user từ email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Lấy restaurant từ user ID
        Restaurant restaurant = restaurantRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        // Tạo discount
        Discount d = mapper.map(dto, Discount.class);

        // mặc định type
        if (d.getType() == null) {
            d.setType(com.ecommerce.afood.enums.DiscountType.PERCENT);
        }

        // Set restaurant tự động từ token
        d.setRestaurant(restaurant);

        Instant now = Instant.now();

        // ƯU TIÊN 1: nếu client gửi từ đến → dùng luôn
        if (d.getFromDate() == null && d.getToDate() == null) {

            // ƯU TIÊN 2: nếu client gửi validDays → dùng cái này
            if (dto.getValidDays() != null && dto.getValidDays() > 0) {
                d.setFromDate(now);
                long seconds = dto.getValidDays().longValue() * 24 * 60 * 60;
                d.setToDate(now.plusSeconds(seconds));
            } else {
                // ƯU TIÊN 3: không gửi gì → mặc định 30 ngày
                d.setFromDate(now);
                d.setToDate(now.plusSeconds(30L * 24 * 60 * 60));
            }
        }

        d = discountRepository.save(d);
        return toDto(d);
    }

    @Override
    public DiscountDto update(UUID id, DiscountDto dto) {
        Discount d = discountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Discount not found"));
        d.setCode(dto.getCode());

        // Update type nếu có
        if (dto.getType() != null) {
            d.setType(dto.getType());
        }

        d.setPercent(dto.getPercent());
        d.setAmount(dto.getAmount());
        d.setFromDate(dto.getFromDate());
        d.setToDate(dto.getToDate());
        d.setActive(dto.isActive());

        // Update restaurant nếu có restaurantId trong DTO
        if (dto.getRestaurantId() != null) {
            Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
                    .orElseThrow(() -> new RuntimeException("Restaurant not found"));
            d.setRestaurant(restaurant);
        }

        d = discountRepository.save(d);
        return toDto(d);
    }

    @Override
    public void delete(UUID id) {
        discountRepository.deleteById(id);
    }

    @Override
    public void deleteForRestaurant(String email, UUID id) {
        // Lấy user từ email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Lấy restaurant từ user ID
        Restaurant restaurant = restaurantRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        // Lấy discount
        Discount d = discountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Discount not found"));

        // Kiểm tra quyền sở hữu
        if (d.getRestaurant() == null || !d.getRestaurant().getId().equals(restaurant.getId())) {
            throw new RuntimeException("You cannot delete discount from another restaurant");
        }

        // Xóa discount
        discountRepository.deleteById(id);
    }

    @Override
    public List<DiscountDto> getAll() {
        return discountRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public DiscountDto getById(UUID id) {
        Discount d = discountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Discount not found"));
        return toDto(d);
    }

    @Override
    public boolean validateCode(String code) {
        Discount d = discountRepository.findByCode(code)
                .orElse(null);
        if (d == null)
            return false;
        if (!d.isActive())
            return false;
        Instant now = Instant.now();
        if (d.getFromDate() != null && now.isBefore(d.getFromDate()))
            return false;
        if (d.getToDate() != null && now.isAfter(d.getToDate()))
            return false;
        return true;
    }

    @Override
    public BigDecimal applyDiscount(String code, BigDecimal originalTotal) {
        Discount d = discountRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Discount not found"));

        if (!validateCode(code)) {
            throw new RuntimeException("Discount not valid or expired");
        }

        BigDecimal result = originalTotal;

        switch (d.getType()) {
            case PERCENT -> {
                if (d.getPercent() == null)
                    throw new RuntimeException("Percent value not set for PERCENT type");
                BigDecimal discountAmount = originalTotal
                        .multiply(d.getPercent())
                        .divide(BigDecimal.valueOf(100));
                result = originalTotal.subtract(discountAmount);
            }
            case AMOUNT -> {
                if (d.getAmount() == null)
                    throw new RuntimeException("Amount value not set for AMOUNT type");
                result = originalTotal.subtract(d.getAmount());
            }
        }

        if (result.compareTo(BigDecimal.ZERO) < 0) {
            result = BigDecimal.ZERO;
        }

        return result;
    }

    // lấy các mã còn dùng được cho khách
    @Override
    public List<DiscountDto> getAvailableDiscounts(Instant now) {
        return discountRepository.findAll()
                .stream()
                // chỉ lấy mã đang active
                .filter(Discount::isActive)
                // từ ngày <= now
                .filter(d -> d.getFromDate() == null || !now.isBefore(d.getFromDate()))
                // đến ngày >= now
                .filter(d -> d.getToDate() == null || !now.isAfter(d.getToDate()))
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<DiscountDto> getByRestaurantId(UUID restaurantId) {
        return discountRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::toDto)
                .toList();
    }
}
