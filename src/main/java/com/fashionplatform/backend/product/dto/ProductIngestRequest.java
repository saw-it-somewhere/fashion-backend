package com.fashionplatform.backend.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductIngestRequest(
        @NotBlank(message = "Brand is required")
        String brand,

        @NotBlank(message = "Product name is required")
        String name,

        @NotNull(message = "Price is required")
        @PositiveOrZero(message = "Price must be zero or positive")
        BigDecimal price,

        String currency,

        @NotBlank(message = "productUrl is required")
        String productUrl,

        @NotBlank(message = "imageUrl is required")
        String imageUrl,

        String description,
        String category,
        String slot,
        String gender,
        Boolean inStock,
        Map<String, Object> attributes,
        List<Float> embedding // Optional: if AI already generated it
) {}