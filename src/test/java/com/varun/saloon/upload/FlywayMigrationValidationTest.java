package com.varun.saloon.upload;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlywayMigrationValidationTest {

    @Test
    void allMigrationsHaveUniqueSequentialVersionsWithoutDuplicates() {
        Flyway flyway = Flyway.configure()
                .dataSource("jdbc:h2:mem:flyway_validation_check;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "")
                .locations("classpath:db/migration")
                .load();

        MigrationInfo[] migrations = flyway.info().all();
        List<String> versions = Arrays.stream(migrations)
                .map(info -> info.getVersion().getVersion())
                .toList();

        assertEquals(List.of("1", "2", "3", "4"), versions);
    }
}
