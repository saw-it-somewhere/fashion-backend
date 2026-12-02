package com.fashionplatform.backend.favorite.service;

import com.fashionplatform.backend.common.exception.ApiException;
import com.fashionplatform.backend.favorite.dto.FavoriteResponse;
import com.fashionplatform.backend.favorite.entity.Favorite;
import com.fashionplatform.backend.favorite.repository.FavoriteRepository;
import com.fashionplatform.backend.product.entity.Product;
import com.fashionplatform.backend.product.repository.ProductRepository;
import com.fashionplatform.backend.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public Page<FavoriteResponse> getMyFavorites(Long userId, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        return favoriteRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(safePage, safeSize))
                .map(FavoriteResponse::fromEntity);
    }

    @Transactional
    public FavoriteResponse addFavorite(User currentUser, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ApiException("Product not found", HttpStatus.NOT_FOUND));

        return favoriteRepository.findByUserIdAndProductId(currentUser.getId(), productId)
                .map(FavoriteResponse::fromEntity)
                .orElseGet(() -> {
                    Favorite favorite = Favorite.builder()
                            .user(currentUser)
                            .product(product)
                            .build();
                    return FavoriteResponse.fromEntity(favoriteRepository.save(favorite));
                });
    }

    @Transactional
    public void removeFavorite(Long userId, Long productId) {
        Favorite favorite = favoriteRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new ApiException("Favorite item not found", HttpStatus.NOT_FOUND));
        favoriteRepository.delete(favorite);
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(Long userId, Long productId) {
        return favoriteRepository.existsByUserIdAndProductId(userId, productId);
    }
}