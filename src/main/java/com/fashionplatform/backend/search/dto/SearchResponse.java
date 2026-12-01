package com.fashionplatform.backend.search.dto;

import com.fashionplatform.backend.product.dto.ProductResponse;

import java.util.List;

public record SearchResponse(
        String searchType,
        String mode, // "VECTOR_SIMILARITY" or "CATALOG_FALLBACK"
        int count,
        List<ProductResponse> results
) {}
