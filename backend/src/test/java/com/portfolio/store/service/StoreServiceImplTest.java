package com.portfolio.store.service;

import com.portfolio.store.dto.StatsResponse;
import com.portfolio.store.dto.StoreRequest;
import com.portfolio.store.dto.StoreResponse;
import com.portfolio.store.exception.ResourceNotFoundException;
import com.portfolio.store.model.Store;
import com.portfolio.store.repo.StoreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreServiceImplTest {

    @Mock
    StoreRepository repo;

    @InjectMocks
    StoreServiceImpl service;

    @Test
    void getThrowsWhenMissing() {
        when(repo.findById(42L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.get(42L));
    }

    @Test
    void statsAggregateRevenueEmployeesOpenAndByCity() {
        Store a = new Store("Alpha", "Berlin", "a", "m1", Store.Status.OPEN, 10, new BigDecimal("1000"));
        Store b = new Store("Beta", "Berlin", "b", "m2", Store.Status.CLOSED, 5, new BigDecimal("500"));
        Store c = new Store("Gamma", "Munich", "c", "m3", Store.Status.OPEN, 7, new BigDecimal("700"));
        when(repo.findAll()).thenReturn(List.of(a, b, c));

        StatsResponse stats = service.stats();

        assertEquals(3, stats.totalStores());
        assertEquals(2, stats.openStores());
        assertEquals(22, stats.employees());
        assertEquals(new BigDecimal("2200"), stats.monthlyRevenue());
        assertEquals(2L, stats.byCity().get("Berlin").longValue());
        assertEquals(1L, stats.byCity().get("Munich").longValue());
    }

    @Test
    void createPersistsAndReturnsResponse() {
        StoreRequest req = new StoreRequest("New Store", "Hamburg", "addr", "Mgr", Store.Status.OPEN, 12, new BigDecimal("50000"));
        when(repo.save(any(Store.class))).thenAnswer(inv -> inv.getArgument(0));

        StoreResponse res = service.create(req);

        assertEquals("New Store", res.name());
        assertEquals("Hamburg", res.city());
        assertEquals(Store.Status.OPEN, res.status());
        assertEquals(12, res.employees());
        assertEquals(new BigDecimal("50000"), res.monthlyRevenue());
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(repo.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.delete(99L));
    }
}
