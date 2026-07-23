package com.fx.api.repo;

import com.fx.api.model.Rate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
class RateRepositoryIT {

    @SuppressWarnings("resource")
    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("fxdb")
            .withUsername("appuser")
            .withPassword("apppass");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @Autowired
    RateRepository repository;

    @Test
    void findLatestReturnsTenPairsFromLiquibaseSeed() {
        assertEquals(10, repository.findLatest().size());
    }

    @Test
    void findLatestForPairReturnsExpectedEurUsdSeedRate() {
        Optional<Rate> row = repository.findLatestForPair("EUR", "USD");

        assertTrue(row.isPresent());
        assertEquals(1.0818, row.get().rate(), 1e-9);
    }
}
