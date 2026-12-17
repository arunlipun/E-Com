package com.ecom.product_service.product.service.impl;

import com.ecom.product_service.common.exception.ProductNotFoundException;
import com.ecom.product_service.product.dto.request.CreateProductRequest;
import com.ecom.product_service.product.dto.request.UpdateProductRequest;
import com.ecom.product_service.product.dto.response.ProductResponse;
import com.ecom.product_service.product.enitty.Category;
import com.ecom.product_service.product.enitty.Product;
import com.ecom.product_service.product.mapper.ProductMapper;
import com.ecom.product_service.product.repository.CategoryRepository;
import com.ecom.product_service.product.repository.ProductRepository;
import com.ecom.product_service.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse create(CreateProductRequest request) {
        Category category = findCategoryOrThrow(request.getCategoryId());
        Product product = productMapper.toEntity(request, category);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return productMapper.toResponse(findProductOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAll(Pageable pageable) {
        return productRepository.findByDeletedFalse(pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryIdAndDeletedFalse(categoryId, pageable)
                .map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String query, Pageable pageable) {
        return productRepository.search(query, pageable)
                .map(productMapper::toResponse);
    }

    @Override
    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = findProductOrThrow(id);
        Category category = request.getCategoryId() != null
                ? findCategoryOrThrow(request.getCategoryId())
                : null;
        productMapper.updateEntity(product, request, category);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    public void delete(Long id) {
        Product product = findProductOrThrow(id);
        product.setDeleted(true);
        productRepository.save(product);
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findByIdAndDeletedFalse(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryId));
    }
}
