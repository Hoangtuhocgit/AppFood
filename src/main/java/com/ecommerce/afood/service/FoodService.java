package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.FoodDto;

import java.util.List;
import java.util.UUID;

public interface FoodService {
    /**
     * Restaurant tạo món mới bằng chính token của mình
     */
    FoodDto createForRestaurant(String email, FoodDto dto);

    /**
     * Restaurant lấy tất cả món của chính mình
     */
    List<FoodDto> getAllByRestaurant(String email);

    /**
     * Lấy chi tiết 1 món (dùng chung, có thể cho admin / restaurant / customer)
     */
    FoodDto getById(UUID id);

    /**
     * Restaurant cập nhật món của mình
     */
    FoodDto update(UUID id, FoodDto dto, String email);

    /**
     * Restaurant xóa món của mình
     */
    void delete(UUID id, String email);


    // ✅ Public: mọi người (kể cả chưa đăng nhập) đều xem được
    List<FoodDto> getAllPublic();

    List<FoodDto> getByCategory(UUID categoryId, Boolean onlyAvailable);
}
