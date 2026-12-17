package com.ecom.product_service.product.service.impl;

import com.ecom.product_service.common.exception.DuplicateProductException;
import com.ecom.product_service.product.dto.request.CategoryRequest;
import com.ecom.product_service.product.dto.response.CategoryResponse;
import com.ecom.product_service.product.enitty.Category;
import com.ecom.product_service.product.mapper.CategoryMapper;
import com.ecom.product_service.product.repository.CategoryRepository;
import com.ecom.product_service.product.repository.ProductRepository;
import com.ecom.product_service.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ProductRepository productRepository;

    @Override
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCaseAndDeletedFalse(request.getName())) {
            throw new DuplicateProductException("Category already exists: " + request.getName());
        }
        Category saved = categoryRepository.save(categoryMapper.toEntity(request));
        return categoryMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return categoryMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryResponse> getAll(Pageable pageable) {
        return categoryRepository.findByDeletedFalse(pageable)
                .map(categoryMapper::toResponse);
    }

    @Override
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findOrThrow(id);
       if(request.getName()!=null && categoryRepository.existsByNameIgnoreCaseAndDeletedFalse(request.getName())
       && ! category.getName().equalsIgnoreCase(request.getName())) {
           throw new DuplicateProductException("Category already exists: " + request.getName());

       }
        categoryMapper.updateEntity(category, request);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    public void delete(Long id) {
        Category category = findOrThrow(id);
        boolean hasActiveProducts = productRepository.existsByCategoryIdAndDeletedFalse(id);
        if (hasActiveProducts) {
            throw new IllegalStateException(
                    "Cannot delete category: it has active products. Delete/move products first.");
        }
        category.setDeleted(true);
        categoryRepository.save(category);
    }

    private Category findOrThrow(Long id) {
        return categoryRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
    }
}