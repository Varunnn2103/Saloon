package com.varun.saloon;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Shared base for all Spring Boot integration tests.
 *
 * <p>All subclasses share the same ApplicationContext because every
 * @DynamicPropertySource contributes identical values: a single in-memory
 * H2 database and a stable (non-random) JWT secret.  Spring's context-cache
 * key therefore matches across test classes, so the heavyweight context is
 * started only once per test-suite run.
 */
@SpringBootTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=update",
        "app.admin.password="
})
@AutoConfigureMockMvc
public abstract class BaseIntegrationTest {

    /** Fixed 32-byte key (Base64) reused by every test class. */
    static final String TEST_JWT_SECRET =
            "dGVzdC1zZWNyZXQta2V5LWZvci1pbnRlZ3JhdGlvbi10ZXN0czEyMzQ1Njc4OTA=";

    @DynamicPropertySource
    static void sharedProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:h2:mem:saloon_integration_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("app.jwt.secret", () -> TEST_JWT_SECRET);
    }
}
