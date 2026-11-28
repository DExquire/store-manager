package com.portfolio.store.mapper;

import com.portfolio.store.dto.StoreRequest;
import com.portfolio.store.dto.StoreResponse;
import com.portfolio.store.model.Store;

/** Maps between the Store entity and its API DTOs. */
public final class StoreMapper {

    private StoreMapper() {}

    public static StoreResponse toResponse(Store s) {
        return new StoreResponse(
                s.getId(), s.getName(), s.getCity(), s.getAddress(), s.getManager(),
                s.getStatus(), s.getEmployees(), s.getMonthlyRevenue()
        );
    }

    public static Store toEntity(StoreRequest r) {
        Store s = new Store();
        apply(s, r);
        return s;
    }

    public static void apply(Store s, StoreRequest r) {
        s.setName(r.name());
        s.setCity(r.city());
        s.setAddress(r.address());
        s.setManager(r.manager());
        s.setStatus(r.status());
        s.setEmployees(r.employees());
        s.setMonthlyRevenue(r.monthlyRevenue());
    }
}
