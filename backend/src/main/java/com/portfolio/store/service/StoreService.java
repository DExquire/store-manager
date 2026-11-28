package com.portfolio.store.service;

import com.portfolio.store.dto.PageResponse;
import com.portfolio.store.dto.StatsResponse;
import com.portfolio.store.dto.StoreRequest;
import com.portfolio.store.dto.StoreResponse;
import org.springframework.data.domain.Pageable;

public interface StoreService {
    PageResponse<StoreResponse> list(String city, String q, Pageable pageable);
    StoreResponse get(Long id);
    StatsResponse stats();
    StoreResponse create(StoreRequest request);
    StoreResponse update(Long id, StoreRequest request);
    void delete(Long id);
}
