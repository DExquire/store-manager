package com.portfolio.store.repo;

import com.portfolio.store.model.Store;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StoreRepository extends JpaRepository<Store, Long> {

    @Query("""
            select s from Store s
            where (:city is null or lower(s.city) = lower(:city))
              and (:q is null or (
                   lower(s.name) like lower(concat('%', :q, '%'))
                or lower(s.city) like lower(concat('%', :q, '%'))
                or lower(coalesce(s.manager, '')) like lower(concat('%', :q, '%'))
              ))
            """)
    Page<Store> search(@Param("city") String city, @Param("q") String q, Pageable pageable);
}
