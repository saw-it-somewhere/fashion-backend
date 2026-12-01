package com.fashionplatform.backend.search.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record TextSearchRequest(
        @NotBlank(message = "Search query is required")
        String query,
        String slot,
        String brand,
        String category,
        String gender,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Integer limit
) {}
