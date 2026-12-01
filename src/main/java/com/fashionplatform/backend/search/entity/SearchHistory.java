package com.fashionplatform.backend.search.entity;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "search_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "search_type", nullable = false, length = 20)
    private String searchType;

    @Column(name = "query_text", columnDefinition = "TEXT")
    private String queryText;

    @Type(JsonBinaryType.class)
    @Column(name = "filters_json", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> filtersJson = new HashMap<>();

    @Column(name = "results_count", nullable = false)
    private Integer resultsCount;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}