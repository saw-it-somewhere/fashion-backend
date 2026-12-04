package com.fashionplatform.backend.outfit.dto;

import com.fashionplatform.backend.outfit.entity.OutfitItem;
import com.fashionplatform.backend.product.dto.ProductResponse;

import java.time.LocalDateTime;

public record OutfitItemResponse(
        Long itemId,
        Long productId,
        String slot,
        Integer position,
        LocalDateTime addedAt,
        ProductResponse product
) {
    public static OutfitItemResponse fromEntity(OutfitItem item){
        return new OutfitItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getSlot(),
                item.getPosition(),
                item.getAddedAt(),
                ProductResponse.fromEntity(item.getProduct())
        );
    }
}
