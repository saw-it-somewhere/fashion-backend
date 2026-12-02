package com.fashionplatform.backend.favorite.controller;

import com.fashionplatform.backend.common.response.ApiResponse;
import com.fashionplatform.backend.favorite.dto.FavoriteResponse;
import com.fashionplatform.backend.favorite.service.FavoriteService;
import com.fashionplatform.backend.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<FavoriteResponse>>> getMyFavorites(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                favoriteService.getMyFavorites(currentUser.getId(), page, size)
        ));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<ApiResponse<FavoriteResponse>> addFavorite(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long productId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                favoriteService.addFavorite(currentUser, productId)
        ));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<String>> removeFavorite(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long productId
    ) {
        favoriteService.removeFavorite(currentUser.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Removed from favorites"));
    }

    @GetMapping("/{productId}/status")
    public ResponseEntity<ApiResponse> checkFavoriteStatus(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long productId
    ) {
        boolean isFav = favoriteService.isFavorite(currentUser.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success(Map.of("isFavorite", isFav)));
    }
}