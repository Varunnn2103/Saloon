package com.varun.saloon;

import com.varun.saloon.booking.service.BookingService;
import com.varun.saloon.category.service.CategoryService;
import com.varun.saloon.offering.service.ServiceOfferingService;
import com.varun.saloon.payment.service.PaymentService;
import com.varun.saloon.saloon.service.SaloonService;
import com.varun.saloon.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SaloonBookingApplicationTests extends BaseIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void startsAllFeatureModulesInMonolith() {
        assertNotNull(applicationContext.getBean(UserService.class));
        assertNotNull(applicationContext.getBean(SaloonService.class));
        assertNotNull(applicationContext.getBean(CategoryService.class));
        assertNotNull(applicationContext.getBean(ServiceOfferingService.class));
        assertNotNull(applicationContext.getBean(BookingService.class));
        assertNotNull(applicationContext.getBean(PaymentService.class));
    }

    @Test
    void landingEndpointReturnsGreeting() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void signupAndLoginWorkflow() throws Exception {
        String signupJson = """
                {
                    "username": "monolith.user",
                    "password": "Password123!",
                    "fullName": "Monolith Tester",
                    "email": "tester@monolith.com",
                    "phone": "+12345678901"
                }
                """;

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signupJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.username").value("monolith.user"));

        String loginJson = """
                {
                    "username": "monolith.user",
                    "password": "Password123!"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void unauthenticatedAdminAccessIsDenied() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());
    }
}
