package com.portfolio.store.config;

import com.portfolio.store.model.Store;
import com.portfolio.store.repo.StoreRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;

/** Seeds demo data for the in-memory dev profile only.
 *  Under the "postgres" profile the data is seeded by Flyway (V2__seed.sql). */
@Configuration
@Profile("dev")
public class DataSeeder {
    @Bean
    CommandLineRunner seed(StoreRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(new Store("Central Flagship", "Berlin", "Alexanderplatz 1", "Anna Weber", Store.Status.OPEN, 42, new BigDecimal("385000")));
            repo.save(new Store("Westpark Mall", "Munich", "Hauptstr. 22", "Lukas Brandt", Store.Status.OPEN, 28, new BigDecimal("240000")));
            repo.save(new Store("Hafen City", "Hamburg", "Kaiserkai 10", "Mara Schulz", Store.Status.REMODELING, 15, new BigDecimal("90000")));
            repo.save(new Store("Altstadt", "Cologne", "Domkloster 4", "Jonas Keller", Store.Status.OPEN, 19, new BigDecimal("160000")));
            repo.save(new Store("Südkreuz Express", "Berlin", "Hildegardstr. 7", "Nina Vogel", Store.Status.OPEN, 11, new BigDecimal("120000")));
            repo.save(new Store("Messe Outlet", "Frankfurt", "Ludwig-Erhard 3", "Paul Hoffmann", Store.Status.CLOSED, 0, new BigDecimal("0")));
        };
    }
}
