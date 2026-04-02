package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.CategoryDto;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    List<CategoryDto> getAll();

    CategoryDto getById(UUID id);

    CategoryDto create(CategoryDto dto);

    CategoryDto update(UUID id, CategoryDto dto);

    void delete(UUID id);
}
