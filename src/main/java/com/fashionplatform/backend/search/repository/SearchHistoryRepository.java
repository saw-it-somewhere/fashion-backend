package com.fashionplatform.backend.search.repository;

import com.fashionplatform.backend.search.entity.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
}