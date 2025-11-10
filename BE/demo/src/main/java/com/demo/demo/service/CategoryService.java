package com.demo.demo.service;

import com.demo.demo.dto.CategoryDto;
import com.demo.demo.entity.Category;
import com.demo.demo.exception.exceptions.BadRequestException;
import com.demo.demo.repository.CategoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // CREATE
    @Transactional
    public CategoryDto createCategory(CategoryDto categoryDto) {
        Category category = toEntity(categoryDto);
        Category savedCategory = categoryRepository.save(category);
        return toDto(savedCategory);
    }

    // READ (All)
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // READ (Single by ID)
    public CategoryDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Category not found with id: " + id));
        return toDto(category);
    }

    // UPDATE
    @Transactional
    public CategoryDto updateCategory(Long id, CategoryDto categoryDetails) {
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Category not found with id: " + id));

        existingCategory.setName(categoryDetails.getName());
        existingCategory.setDescription(categoryDetails.getDescription());

        Category updatedCategory = categoryRepository.save(existingCategory);
        return toDto(updatedCategory);
    }

    // DELETE (Physical)
    @Transactional
    public void deleteCategory(Long id) {
        // First, check if the resource exists to provide a clear 404 error if not found.
        if (!categoryRepository.existsById(id)) {
            throw new BadRequestException("Category not found with id: " + id);
        }
        // This performs a physical deletion from the database.
        categoryRepository.deleteById(id);
    }

    // --- Helper methods for mapping between Entity and DTO ---

    private CategoryDto toDto(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        return dto;
    }

    private Category toEntity(CategoryDto dto) {
        Category category = new Category();
        // We don't map the ID from DTO to entity for creation
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        return category;
    }
}
