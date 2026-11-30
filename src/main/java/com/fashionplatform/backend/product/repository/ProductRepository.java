package com.fashionplatform.backend.product.repository;

import com.fashionplatform.backend.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByProductUrl(String productUrl);

    @Query("""
            SELECT p FROM Product p
            WHERE (:brand IS NULL OR LOWER(p.brand) = LOWER(:brand))
              AND (:slot IS NULL OR UPPER(p.slot) = UPPER(:slot))
              AND (:category IS NULL OR LOWER(p.category) = LOWER(:category))
              AND (:gender IS NULL OR UPPER(p.gender) = UPPER(:gender))
              AND (:inStock IS NULL OR p.inStock = :inStock)
              AND (:minPrice IS NULL OR p.price >= :minPrice)
              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
              AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Product> searchProducts(
            @Param("brand") String brand,
            @Param("slot") String slot,
            @Param("category") String category,
            @Param("gender") String gender,
            @Param("inStock") Boolean inStock,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("search") String search,
            Pageable pageable
    );

    @Modifying
    @Query(value = """
            UPDATE products
            SET image_embedding = CAST(:vectorLiteral AS vector),
                updated_at = CURRENT_TIMESTAMP
            WHERE id = :productId
            """, nativeQuery = true)
    void updateEmbedding(@Param("productId") Long productId, @Param("vectorLiteral") String vectorLiteral);

    @Query(value = """
           SELECT p.*
           FROM products p
           JOIN products target ON target.id = :productId
           WHERE p.id <> :productId
                      AND target.immage_embedding IS NOT NULL
                      AND p.image_embedding IS NOT NULL
           ORDER BY p.image_embedding <=> target.image_embedding
           LIMIT :limit                                                                    
           """, nativeQuery = true)
    List<Product> findSimilarByEmbedding(@Param("productId") Long productId, @Param("limit") int limit);
    @Query("""
            SELECT p FROM Product p
            WHERE p.id <> :productId
              AND (:slot IS NULL OR p.slot = :slot)
              AND p.inStock = true
            ORDER BY CASE WHEN p.brand = :brand THEN 0 ELSE 1 END, p.createdAt DESC
            """)
    List<Product> findFallbackSimilar(
            @Param("productId") Long productId,
            @Param("slot") String slot,
            @Param("brand") String brand,
            Pageable pageable
    );
}