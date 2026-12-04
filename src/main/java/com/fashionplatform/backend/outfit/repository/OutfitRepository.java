package com.fashionplatform.backend.outfit.repository;

import com.fashionplatform.backend.outfit.entity.Outfit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OutfitRepository extends JpaRepository<Outfit, Long> {

    Page<Outfit> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Optional<Outfit> findByIdAndUserId(Long id, Long userId);

    Optional<Outfit> findByShareTokenAndIsPublicTrue(String shareToken);
}
