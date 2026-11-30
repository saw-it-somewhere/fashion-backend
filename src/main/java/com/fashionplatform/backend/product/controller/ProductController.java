package com.fashionplatform.backend.product.controller;

import com.fashionplatform.backend.product.dto.ProductIngestRequest;
import com.fashionplatform.backend.product.dto.ProductResponse;
import com.fashionplatform.backend.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/ingest")
    public ResponseEntity<ProductResponse> ingestOne(@Valid @RequestBody ProductIngestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.ingestProduct(request));
    }

    @PostMapping("/ingest/batch")
    public ResponseEntity<List<ProductResponse>> ingestBatch(@Valid @RequestBody List<ProductIngestRequest> requests) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.ingestBatch(requests));
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getProducts(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String slot,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return ResponseEntity.ok(productService.getProducts(
                brand, slot, category, gender, inStock, minPrice, maxPrice, search, page, size, sortBy, direction
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    @GetMapping("/{id}/similar")
    public ResponseEntity<List<ProductResponse>> getSimilar(
            @PathVariable Long id,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(productService.getSimilarProducts(id, limit));
    }
}