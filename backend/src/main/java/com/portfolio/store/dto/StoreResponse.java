package com.portfolio.store.dto;

import com.portfolio.store.model.Store;

import java.math.BigDecimal;

/** Outgoing representation of a store. */
public record StoreResponse(
        Long id,
        String name,
        String city,
        String address,
        String manager,
        Store.Status status,
        int employees,
        BigDecimal monthlyRevenue
) {}
