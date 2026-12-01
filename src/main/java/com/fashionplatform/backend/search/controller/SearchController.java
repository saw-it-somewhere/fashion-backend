package com.fashionplatform.backend.search.controller;

import com.fashionplatform.backend.search.dto.SearchResponse;
import com.fashionplatform.backend.search.dto.TextSearchRequest;
import com.fashionplatform.backend.search.service.SearchService;
import com.fashionplatform.backend.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;

    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SearchResponse> searchByImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String slot,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "15") int limit,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(
                searchService.searchByImage(file, slot, gender, maxPrice, limit, currentUser)
        );
    }

    @PostMapping("/text")
    public ResponseEntity<SearchResponse> searchByText(
            @Valid @RequestBody TextSearchRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(searchService.searchByText(request, currentUser));
    }
}
