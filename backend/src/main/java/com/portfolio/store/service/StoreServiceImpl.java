package com.portfolio.store.service;

import com.portfolio.store.dto.PageResponse;
import com.portfolio.store.dto.StatsResponse;
import com.portfolio.store.dto.StoreRequest;
import com.portfolio.store.dto.StoreResponse;
import com.portfolio.store.exception.ResourceNotFoundException;
import com.portfolio.store.mapper.StoreMapper;
import com.portfolio.store.model.Store;
import com.portfolio.store.repo.StoreRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class StoreServiceImpl implements StoreService {

    private final StoreRepository repo;

    public StoreServiceImpl(StoreRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StoreResponse> list(String city, String q, Pageable pageable) {
        return PageResponse.of(
                repo.search(emptyToNull(city), emptyToNull(q), pageable).map(StoreMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public StoreResponse get(Long id) {
        return repo.findById(id).map(StoreMapper::toResponse)
                .orElseThrow(() -> notFound(id));
    }

    @Override
    @Transactional(readOnly = true)
    public StatsResponse stats() {
        List<Store> all = repo.findAll();
        BigDecimal revenue = all.stream()
                .map(s -> s.getMonthlyRevenue() == null ? BigDecimal.ZERO : s.getMonthlyRevenue())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long employees = all.stream().mapToLong(Store::getEmployees).sum();
        long open = all.stream().filter(s -> s.getStatus() == Store.Status.OPEN).count();
        Map<String, Long> byCity = new LinkedHashMap<>();
        all.stream()
                .sorted((a, b) -> a.getCity().compareToIgnoreCase(b.getCity()))
                .forEach(s -> byCity.merge(s.getCity(), 1L, Long::sum));
        return new StatsResponse(all.size(), open, employees, revenue, byCity);
    }

    @Override
    public StoreResponse create(StoreRequest request) {
        Store saved = repo.save(StoreMapper.toEntity(request));
        return StoreMapper.toResponse(saved);
    }

    @Override
    public StoreResponse update(Long id, StoreRequest request) {
        Store store = repo.findById(id).orElseThrow(() -> notFound(id));
        StoreMapper.apply(store, request);
        return StoreMapper.toResponse(repo.save(store));
    }

    @Override
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw notFound(id);
        }
        repo.deleteById(id);
    }

    private static ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Store " + id + " not found");
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
