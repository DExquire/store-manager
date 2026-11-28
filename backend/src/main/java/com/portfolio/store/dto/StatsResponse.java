package com.portfolio.store.dto;

import java.math.BigDecimal;
import java.util.Map;

/** Aggregate store statistics (mirrors the dashboard JSON shape). */
public record StatsResponse(
        long totalStores,
        long openStores,
        long employees,
        BigDecimal monthlyRevenue,
        Map<String, Long> byCity
) {}
