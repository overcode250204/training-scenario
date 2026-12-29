package com.overcode.controller;

import com.overcode.dto.CreateProductRequest;
import com.overcode.entity.Category;
import com.overcode.entity.Product;
import com.overcode.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @Test
    void createProduct_validPrice100_returns201() throws Exception {
        Category category = mock(Category.class);
        Product saved = new Product("shoe", new BigDecimal("100"), category);
        when(productService.create(any(CreateProductRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "shoe",
                                  "price": 100
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("shoe"));

        verify(productService).create(any(CreateProductRequest.class));
    }

    @Test
    void createProduct_priceZero_returns201IfAllowedByConstraint() throws Exception {
        Category category = mock(Category.class);
        Product saved = new Product("sample", BigDecimal.ZERO, category);
        when(productService.create(any(CreateProductRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "sample",
                                  "price": 0
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void createProduct_negativePrice_returns400AndSkipsService() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "shoe",
                                  "price": -100
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void createProduct_blankName_returns400AndSkipsService() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "   ",
                                  "price": 100
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void createProduct_missingPrice_returns400AndSkipsService() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "shoe"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void createProduct_malformedJson_returns400AndSkipsService() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ bad json"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }
}