package com.fashionplatform.backend.outfit.dto;

import com.fashionplatform.backend.outfit.entity.Outfit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OutfitRequest(
        @NotBlank(message = "Outfit name is required")
        @Size(max = 150, message = "Outfit name must not exceed 150 characters")
        String name,

        @Size(max = 80, message = "Occasion must not exceed 80 characters")
        String occasion,

        @Size(max = 80, message = "Style must not exceed 80 characters")
        String style

        Boolean isPublic,
        List<Long> productIds
        ) {}
