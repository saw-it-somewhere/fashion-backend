package com.fashionplatform.backend.favorite.dto;

import com.fashionplatform.backend.favorite.entity.Favorite;
import com.fashionplatform.backend.product.dto.ProductResponse;

import java.time.LocalDateTime;

public record FavoriteResponse(
        Long favoriteId,
        Long productId,
        LocalDateTime savedAt,
        ProductResponse product
) {
    public static FavoriteResponse fromEntity(Favorite favorite) {
        return new FavoriteResponse(
                favorite.getId(),
                favorite.getProduct().getId(),
                favorite.getCreatedAt(),
                ProductResponse.fromEntity(favorite.getProduct())
        );
    }
}