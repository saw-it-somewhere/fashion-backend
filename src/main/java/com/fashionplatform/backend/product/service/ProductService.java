package com.fashionplatform.backend.product.service;

import com.fashionplatform.backend.product.client.AiClientService;
import com.fashionplatform.backend.product.dto.ProductIngestRequest;
import com.fashionplatform.backend.product.dto.ProductResponse;
import com.fashionplatform.backend.product.entity.Product;
import com.fashionplatform.backend.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final AiClientService aiClientService;

    @Transactional
    public ProductResponse ingestProduct(ProductIngestRequest req) {
        Product product = productRepository.findByProductUrl(req.productUrl())
                .orElseGet(Product::new);

        String resolvedSlot = (req.slot() != null && !req.slot().isBlank())
                ? req.slot().toUpperCase(Locale.ROOT)
                : detectSlot(req.name(), req.description(), req.category());

        String resolvedCategory = (req.category() != null && !req.category().isBlank())
                ? req.category()
                : detectCategory(req.name(), resolvedSlot);

        String resolvedGender = (req.gender() != null && !req.gender().isBlank())
                ? req.gender().toUpperCase(Locale.ROOT)
                : detectGender(req.name(), req.description());

        product.setBrand(req.brand().trim());
        product.setName(req.name().trim());
        product.setPrice(req.price());
        product.setCurrency(req.currency() != null && !req.currency().isBlank() ? req.currency().trim() : "EGP");
        product.setProductUrl(req.productUrl().trim());
        product.setImageUrl(req.imageUrl().trim());
        product.setDescription(req.description());
        product.setCategory(resolvedCategory);
        product.setSlot(resolvedSlot);
        product.setGender(resolvedGender);
        product.setInStock(req.inStock() != null ? req.inStock() : true);
        product.setAttributes(req.attributes() != null ? req.attributes() : new HashMap<>());

        Product saved = productRepository.save(product);

        // If embedding is provided directly or AI service is enabled, store the pgvector literal
        if (req.embedding() != null && !req.embedding().isEmpty()) {
            productRepository.updateEmbedding(saved.getId(), toPgVectorLiteral(req.embedding()));
        } else if (aiClientService.isEnabled()) {
            float[] vector = aiClientService.embedImageUrl(saved.getImageUrl());
            if (vector != null && vector.length > 0) {
                productRepository.updateEmbedding(saved.getId(), toPgVectorLiteral(vector));
            }
        }

        return ProductResponse.fromEntity(saved);
    }

    @Transactional
    public List<ProductResponse> ingestBatch(List<ProductIngestRequest> requests) {
        return requests.stream().map(this::ingestProduct).toList();
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(
            String brand,
            String slot,
            String category,
            String gender,
            Boolean inStock,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String search,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String validSortField = switch (sortBy == null ? "" : sortBy) {
            case "price" -> "price";
            case "name" -> "name";
            case "brand" -> "brand";
            default -> "createdAt";
        };
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(dir, validSortField));

        return productRepository.searchProducts(
                emptyToNull(brand),
                emptyToNull(slot),
                emptyToNull(category),
                emptyToNull(gender),
                inStock,
                minPrice,
                maxPrice,
                emptyToNull(search),
                pageable
        ).map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found with id: " + id));
        return ProductResponse.fromEntity(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getSimilarProducts(Long id, int limit) {
        Product target = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found with id: " + id));

        int safeLimit = Math.min(Math.max(limit, 1), 30);
        List<Product> vectorMatches = productRepository.findSimilarByEmbedding(id, safeLimit);
        if (!vectorMatches.isEmpty()) {
            return vectorMatches.stream().map(ProductResponse::fromEntity).toList();
        }

        // Fallback before AI embeddings are populated
        return productRepository.findFallbackSimilar(
                        id,
                        target.getSlot(),
                        target.getBrand(),
                        PageRequest.of(0, safeLimit)
                ).stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    private String detectSlot(String name, String description, String category) {
        String text = ((name != null ? name : "") + " " +
                (description != null ? description : "") + " " +
                (category != null ? category : "")).toLowerCase(Locale.ROOT);

        if (text.contains("jacket") || text.contains("coat") || text.contains("blazer") || text.contains("cardigan")) {
            return "OUTERWEAR";
        }
        if (text.contains("pant") || text.contains("trouser") || text.contains("jean") || text.contains("short") || text.contains("skirt")) {
            return "BOTTOM";
        }
        if (text.contains("shoe") || text.contains("sneaker") || text.contains("boot") || text.contains("loafer") || text.contains("sandal")) {
            return "FOOTWEAR";
        }
        if (text.contains("bag") || text.contains("belt") || text.contains("cap") || text.contains("hat") || text.contains("tie") || text.contains("watch") || text.contains("wallet")) {
            return "ACCESSORY";
        }
        return "TOP";
    }

    private String detectCategory(String name, String slot) {
        String lower = name != null ? name.toLowerCase(Locale.ROOT) : "";
        if (lower.contains("t-shirt") || lower.contains("tshirt")) return "T-Shirts";
        if (lower.contains("shirt")) return "Shirts";
        if (lower.contains("hoodie")) return "Hoodies";
        if (lower.contains("jean")) return "Jeans";
        if (lower.contains("pant") || lower.contains("trouser")) return "Trousers";
        if (lower.contains("jacket")) return "Jackets";
        if (lower.contains("sneaker") || lower.contains("shoe")) return "Shoes";
        return slot;
    }

    private String detectGender(String name, String description) {
        String text = ((name != null ? name : "") + " " + (description != null ? description : "")).toLowerCase(Locale.ROOT);
        if (text.contains("women") || text.contains("woman") || text.contains("dress") || text.contains("skirt")) {
            return "WOMEN";
        }
        if (text.contains("men") || text.contains("man")) {
            return "MEN";
        }
        return "UNISEX";
    }

    private String emptyToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }

    private String toPgVectorLiteral(List<Float> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(list.get(i));
        }
        return sb.append("]").toString();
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