package com.overcode.service;

import com.overcode.dto.CreateProductRequest;
import com.overcode.dto.ProductResponse;
import com.overcode.dto.ProductResponseV2;
import com.overcode.entity.Category;
import com.overcode.entity.Product;
import com.overcode.repository.CategoryRepository;
import com.overcode.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @ConcurrencyLimit(10)
    @Retryable(
            includes = { TransientDataAccessException.class },
            maxRetries = 2
    )
    @Transactional
    public Product create(CreateProductRequest request) {

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Category not found with id: " + request.categoryId()));

        Product product = new Product(
                request.name(),
                request.price(),
                category
        );

        return productRepository.save(product);
    }


    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAll(pageable);

        return products.map(product ->
             new ProductResponse(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    product.getCategory().getName()
            )
        );
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cannot find product" + id));
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getCategory().getName());
    }

    public ProductResponseV2 getProductByIdV2(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cannot find product" + id));
        return new ProductResponseV2(product.getName(), "V2");
    }
}
