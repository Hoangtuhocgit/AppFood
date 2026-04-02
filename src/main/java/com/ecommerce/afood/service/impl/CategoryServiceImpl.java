package com.ecommerce.afood.service.impl;

import java.util.List;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.ecommerce.afood.dto.CategoryDto;
import com.ecommerce.afood.model.Category;
import com.ecommerce.afood.repository.CategoryRepository;
import com.ecommerce.afood.service.CategoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ModelMapper mapper;

    @Override
    public List<CategoryDto> getAll() {
        return categoryRepository.findAll()
                .stream()
                .map(c -> mapper.map(c, CategoryDto.class))
                .toList();
    }

    @Override
    public CategoryDto getById(UUID id) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        return mapper.map(c, CategoryDto.class);
    }

    @Override
    public CategoryDto create(CategoryDto dto) {
        Category c = mapper.map(dto, Category.class);
        c = categoryRepository.save(c);
        return mapper.map(c, CategoryDto.class);
    }

    @Override
    public CategoryDto update(UUID id, CategoryDto dto) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        c.setName(dto.getName());
        c.setDescription(dto.getDescription());
        c.setImageUrl(dto.getImageUrl());
        c = categoryRepository.save(c);
        return mapper.map(c, CategoryDto.class);
    }

    @Override
    public void delete(UUID id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found");
        }
        categoryRepository.deleteById(id);
    }
}
