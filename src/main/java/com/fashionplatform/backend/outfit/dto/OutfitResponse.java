package com.fashionplatform.backend.outfit.dto;

import com.fashionplatform.backend.outfit.entity.Outfit;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OutfitResponse(
        Long id,
        String name,
        String occasion,
        String style,
        BigDecimal totalPrice,
        String currency,
        Boolean isPublic,
        String shareToken,
        int itemsCount,
        List<OutfitItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static OutfitResponse fromEntity(Outfit outfit) {
        List<OutfitItemResponse> itemDtos = outfit.getItems() == null
                ? List.of()
                : outfit.getItems().stream().map(OutfitItemResponse::fromEntity).toList();

        return new OutfitResponse(
                outfit.getId(),
                outfit.getName(),
                outfit.getOccasion(),
                outfit.getStyle(),
                outfit.getTotalPrice(),
                outfit.getCurrency(),
                outfit.getIsPublic(),
                outfit.getShareToken(),
                itemDtos.size(),
                itemDtos,
                outfit.getCreatedAt(),
                outfit.getUpdatedAt()
        );
    }
}