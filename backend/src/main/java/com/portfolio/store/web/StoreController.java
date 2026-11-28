package com.portfolio.store.web;

import com.portfolio.store.dto.PageResponse;
import com.portfolio.store.dto.StatsResponse;
import com.portfolio.store.dto.StoreRequest;
import com.portfolio.store.dto.StoreResponse;
import com.portfolio.store.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stores")
@Tag(name = "Stores", description = "Store directory, metrics and management")
public class StoreController {

    private final StoreService service;

    public StoreController(StoreService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List stores (paged, filterable by city and free-text query)")
    public PageResponse<StoreResponse> list(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return service.list(city, q, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single store by id")
    public StoreResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/stats")
    @Operation(summary = "Aggregate store statistics (totals, open count, revenue, stores by city)")
    public StatsResponse stats() {
        return service.stats();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a store")
    public StoreResponse create(@Valid @RequestBody StoreRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing store")
    public StoreResponse update(@PathVariable Long id, @Valid @RequestBody StoreRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a store")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
