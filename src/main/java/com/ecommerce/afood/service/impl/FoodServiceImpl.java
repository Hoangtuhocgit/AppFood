package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.FoodDto;
import com.ecommerce.afood.enums.FoodStatus;
import com.ecommerce.afood.model.Category;
import com.ecommerce.afood.model.Food;
import com.ecommerce.afood.model.Restaurant;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.CategoryRepository;
import com.ecommerce.afood.repository.FoodRepository;
import com.ecommerce.afood.repository.RestaurantRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.FoodService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FoodServiceImpl implements FoodService {

    private final FoodRepository foodRepository;
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ModelMapper mapper;

    private FoodDto toDto(Food f) {
        FoodDto dto = mapper.map(f, FoodDto.class);
        dto.setCategoryId(f.getCategory() != null ? f.getCategory().getId() : null);
        dto.setRestaurantId(f.getRestaurant() != null ? f.getRestaurant().getId() : null);
        dto.setStock(f.getStock());
        dto.setMaxStockPerDay(f.getMaxStockPerDay());
        return dto;
    }

    @Override
    public FoodDto createForRestaurant(String email, FoodDto dto) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Restaurant restaurant = restaurantRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Food food = new Food();
        food.setName(dto.getName());
        food.setDescription(dto.getDescription());
        food.setPrice(dto.getPrice());
        food.setImage(dto.getImage());
        food.setCategory(category);
        food.setRestaurant(restaurant);

        // ⭐ Set stock
        food.setStock(dto.getStock() != null ? dto.getStock() : 0);
        food.setMaxStockPerDay(dto.getMaxStockPerDay() != null ? dto.getMaxStockPerDay() : 0);

        // ⭐ Set status theo stock
        if (food.getStock() > 0) {
            food.setStatus(FoodStatus.AVAILABLE);
        } else {
            food.setStatus(FoodStatus.OUT_OF_STOCK);
        }

        food = foodRepository.save(food);
        return toDto(food);
    }

    @Override
    public List<FoodDto> getAllByRestaurant(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Restaurant restaurant = restaurantRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        return foodRepository.findByRestaurantId(restaurant.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public FoodDto getById(UUID id) {
        Food f = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found"));
        return toDto(f);
    }

    @Override
    public FoodDto update(UUID id, FoodDto dto, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Restaurant restaurant = restaurantRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        Food f = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        if (!f.getRestaurant().getId().equals(restaurant.getId())) {
            throw new RuntimeException("You cannot update another restaurant's food");
        }

        f.setName(dto.getName());
        f.setDescription(dto.getDescription());
        f.setPrice(dto.getPrice());
        f.setImage(dto.getImage());

        // ⭐ Update stock
        if (dto.getStock() != null) {
            f.setStock(dto.getStock());

            if (dto.getStock() == 0) {
                f.setStatus(FoodStatus.OUT_OF_STOCK);
            } else if (f.getStatus() == FoodStatus.OUT_OF_STOCK) {
                f.setStatus(FoodStatus.AVAILABLE);
            }
        }

        if (dto.getMaxStockPerDay() != null) {
            f.setMaxStockPerDay(dto.getMaxStockPerDay());
        }

        // ⭐ Update category nếu có
        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            f.setCategory(category);
        }

        f = foodRepository.save(f);
        return toDto(f);
    }

    @Override
    public void delete(UUID id, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Restaurant restaurant = restaurantRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        Food f = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        if (!f.getRestaurant().getId().equals(restaurant.getId())) {
            throw new RuntimeException("You cannot delete food from another restaurant");
        }

        foodRepository.delete(f);
    }

    @Override
    public List<FoodDto> getAllPublic() {
        return foodRepository.findByStatus(FoodStatus.AVAILABLE)
                .stream()
                .filter(f -> f.getStock() != null && f.getStock() > 0)
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<FoodDto> getByCategory(UUID categoryId, Boolean onlyAvailable) {
        List<Food> foods;

        if (Boolean.TRUE.equals(onlyAvailable)) {
            foods = foodRepository.findByCategoryIdAndStatus(categoryId, FoodStatus.AVAILABLE);
        } else {
            foods = foodRepository.findByCategoryId(categoryId);
        }

        return foods.stream()
                .filter(f -> f.getStock() != null && f.getStock() > 0)
                .map(this::toDto)
                .toList();
    }
}
