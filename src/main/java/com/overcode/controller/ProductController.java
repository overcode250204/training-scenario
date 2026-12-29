package com.overcode.controller;

import com.overcode.dto.CreateProductRequest;
import com.overcode.dto.ProductResponse;
import com.overcode.dto.ProductResponseV2;
import com.overcode.entity.Product;
import com.overcode.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        Product product = productService.create(request);

        ProductResponse response = new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCategory().getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getProducts(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getProducts(pageable));
    }

    @GetMapping(value = "/{id}", version = "1.0")
    public ResponseEntity<ProductResponse> getV1(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getProductById(id));
    }


    @GetMapping(value = "/{id}", version = "2.0")
    public ResponseEntity<ProductResponseV2> getV2(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(productService.getProductByIdV2(id));

    }

}
