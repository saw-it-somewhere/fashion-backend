package com.fashionplatform.backend.search.service;

import com.fashionplatform.backend.product.client.AiClientService;
import com.fashionplatform.backend.product.dto.ProductResponse;
import com.fashionplatform.backend.product.entity.Product;
import com.fashionplatform.backend.product.repository.ProductRepository;
import com.fashionplatform.backend.search.dto.SearchResponse;
import com.fashionplatform.backend.search.dto.TextSearchRequest;
import com.fashionplatform.backend.search.entity.SearchHistory;
import com.fashionplatform.backend.search.repository.SearchHistoryRepository;
import com.fashionplatform.backend.user.entity.User;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {
    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    private final AiClientService aiClientService;
    private final ProductRepository productRepository;
    private final SearchHistoryRepository searchHistoryRepository;

    @Transactional
    public SearchResponse searchByImage(
            MultipartFile file,
            String slot,
            String gender,
            BigDecimal maxPrice,
            int limit,
            User currentUser
    ) {
        validateImage(file);

        int safeLimit = Math.min(Math.max(limit, 1), 30);
        byte[] bytes;
        String originalFilename = file.getOriginalFilename();
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to read uploaded image");
        } finally {
            file = null;
        }

        float[] vector = aiClientService.embedImageBytes(bytes, originalFilename);
        bytes = null;

        List<ProductResponse> results;
        String mode;

        if (vector != null && vector.length > 0) {
            results = productRepository.findByVectorSimilarity(
                            toPgVectorLiteral(vector),
                            emptyToNull(slot),
                            emptyToNull(gender),
                            maxPrice,
                            safeLimit
                    ).stream()
                    .map(ProductResponse::fromEntity)
                    .toList();
            mode = "VECTOR_SIMILARITY";
        } else {
            results = productRepository.searchProducts(
                            null,
                            emptyToNull(slot),
                            null,
                            emptyToNull(gender),
                            true,
                            null,
                            maxPrice,
                            null,
                            PageRequest.of(0, safeLimit, Sort.by(Sort.Direction.DESC, "createdAt"))
                    ).getContent()
                    .stream()
                    .map(ProductResponse::fromEntity)
                    .toList();
            mode = "CATALOG_FALLBACK";
        }

        Map<String, Object> filters = new HashMap<>();
        if (emptyToNull(slot) != null) filters.put("slot", slot);
        if (emptyToNull(gender) != null) filters.put("gender", gender);
        if (maxPrice != null) filters.put("maxPrice", maxPrice);

        saveHistory(currentUser, "IMAGE", originalFilename, filters, results.size());
        return new SearchResponse("IMAGE", mode, results.size(), results);
    }

    @Transactional
    public SearchResponse searchByText(TextSearchRequest request, User currentUser) {
        int safeLimit = Math.min(Math.max(request.limit() != null ? request.limit() : 20, 1), 50);
        String cleanQuery = request.query().trim();

        aiClientService.embedText(cleanQuery);

        List<ProductResponse> results = productRepository.searchProducts(
                        emptyToNull(request.brand()),
                        emptyToNull(request.slot()),
                        emptyToNull(request.category()),
                        emptyToNull(request.gender()),
                        true,
                        request.minPrice(),
                        request.maxPrice(),
                        cleanQuery,
                        PageRequest.of(0, safeLimit, Sort.by(Sort.Direction.DESC, "createdAt"))
                ).getContent()
                .stream()
                .map(ProductResponse::fromEntity)
                .toList();

        Map<String, Object> filters = new HashMap<>();
        if (emptyToNull(request.brand()) != null) filters.put("brand", request.brand());
        if (emptyToNull(request.slot()) != null) filters.put("slot", request.slot());
        if (emptyToNull(request.category()) != null) filters.put("category", request.category());
        if (emptyToNull(request.gender()) != null) filters.put("gender", request.gender());
        if (request.minPrice() != null) filters.put("minPrice", request.minPrice());
        if (request.maxPrice() != null) filters.put("maxPrice", request.maxPrice());

        saveHistory(currentUser, "TEXT", cleanQuery, filters, results.size());
        return new SearchResponse("TEXT", "CATALOG_SEARCH", results.size(), results);
    }

    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("Image size must not exceed 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Only JPG, PNG, and WebP images are allowed");
        }
    }

    private void saveHistory(
            User currentUser,
            String searchType,
            String queryText,
            Map<String, Object> filters,
            int resultsCount
    ) {
        SearchHistory history = SearchHistory.builder()
                .userId(currentUser != null ? currentUser.getId() : null)
                .searchType(searchType)
                .queryText(queryText)
                .filtersJson(filters)
                .resultsCount(resultsCount)
                .build();
        searchHistoryRepository.save(history);
    }

    private String emptyToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }

    private String toPgVectorLiteral(float[] arr) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(arr[i]);
        }
        return sb.append("]").toString();
    }

}