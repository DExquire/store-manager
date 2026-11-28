package com.portfolio.store.dto;

import com.portfolio.store.model.Store;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** Incoming payload for creating/updating a store (API-first, validated). */
public record StoreRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 120) String city,
        @Size(max = 200) String address,
        @Size(max = 120) String manager,
        @NotNull Store.Status status,
        @PositiveOrZero int employees,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal monthlyRevenue
) {}
