package com.fashionplatform.backend.product.dto;

import com.fashionplatform.backend.product.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record ProductResponse(
        Long id,
        String brand,
        String name,
        BigDecimal price,
        String currency,
        String productUrl,
        String imageUrl,
        String description,
        String category,
        String slot,
        String gender,
        Boolean inStock,
        Map<String, Object> attributes,
        boolean hasEmbedding,
        LocalDateTime createdAt
) {
    public static ProductResponse fromEntity(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getBrand(),
                p.getName(),
                p.getPrice(),
                p.getCurrency(),
                p.getProductUrl(),
                p.getImageUrl(),
                p.getDescription(),
                p.getCategory(),
                p.getSlot(),
                p.getGender(),
                p.getInStock(),
                p.getAttributes(),
                p.getImageEmbeddingRaw() != null,
                p.getCreatedAt()
        );
    }
}