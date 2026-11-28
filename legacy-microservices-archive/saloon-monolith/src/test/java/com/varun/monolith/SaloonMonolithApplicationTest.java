package com.varun.monolith;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=none",
        "app.admin.password="
})
@AutoConfigureMockMvc
class SaloonMonolithApplicationTest {
    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        byte[] jwtKey = new byte[32];
        new SecureRandom().nextBytes(jwtKey);
        registry.add("spring.datasource.url",
                () -> "jdbc:h2:mem:saloon-monolith;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        registry.add("app.jwt.secret", () -> Base64.getEncoder().encodeToString(jwtKey));
    }

    @Test
    void startsAllFeatureModulesInOneApplication() throws Exception {
        assertNotNull(applicationContext.getBean("saloonServiceImpl"));
        assertNotNull(applicationContext.getBean("categoryServiceImpl"));
        assertNotNull(applicationContext.getBean("serviceOfferingImpl"));
        assertNotNull(applicationContext.getBean("bookingServiceImpl"));
        assertNotNull(applicationContext.getBean("paymentServiceImpl"));
        mockMvc.perform(get("/")).andExpect(status().isOk());
    }
}
