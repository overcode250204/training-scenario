package com.overcode.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductUpdateRequest(@NotBlank(message = "Product name must not be blank")
                                   @Size(max = 255)
                                   String name,

                                   @NotNull(message = "Price must not be null")
                                   @DecimalMin(value = "0.0", message = "Price must be greater than or equal to 0")
                                   BigDecimal price,

                                   @NotNull(message = "Category ID must not be null")
                                   Long categoryId) {
}
