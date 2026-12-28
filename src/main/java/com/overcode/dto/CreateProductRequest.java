package com.overcode.dto;

import com.overcode.entity.Category;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateProductRequest(@NotBlank(message = "Product name is required")
                                       String name,
                                   @NotNull(message = "Price is required")
                                       @DecimalMin(
                                               value = "0.00",
                                               inclusive = true,
                                               message = "Price must be zero or greater"
                                       )
                                   BigDecimal price,
                                   @NotNull(message = "Category id is required")
                                   Long categoryId
) {
}
