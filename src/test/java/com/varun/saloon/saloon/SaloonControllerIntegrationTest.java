package com.varun.saloon.saloon;

import com.varun.saloon.BaseIntegrationTest;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.repository.SaloonRepository;
import com.varun.saloon.user.model.Role;
import com.varun.saloon.user.model.User;
import com.varun.saloon.user.repository.UserRepository;
import com.varun.saloon.user.service.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class SaloonControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SaloonRepository saloonRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenService jwtTokenService;

    private String ownerToken;
    private Long ownerId;

    @BeforeEach
    void setUp() {
        saloonRepository.deleteAll();
        userRepository.deleteAll();

        User owner = new User();
        owner.setUsername("owner.john");
        owner.setPassword("Password123!");
        owner.setFullName("John Owner");
        owner.setEmail("john@owner.com");
        owner.setPhone("+1987654321");
        owner.setRole(Role.OWNER);
        owner.setActive(true);
        User savedOwner = userRepository.save(owner);
        ownerId = savedOwner.getId();
        ownerToken = "Bearer " + jwtTokenService.issueToken(savedOwner);

        // Prepopulate 3 saloons
        for (int i = 1; i <= 3; i++) {
            Saloon s = new Saloon();
            s.setName("Saloon " + i);
            s.setAddress("Address " + i);
            s.setCity(i % 2 == 0 ? "Chicago" : "New York");
            s.setEmail("saloon" + i + "@example.com");
            s.setPhoneNumber("+123456789" + i);
            s.setOwnerId(ownerId);
            s.setOpenTime(LocalTime.of(9, 0));
            s.setCloseTime(LocalTime.of(18, 0));
            s.setActive(true);
            saloonRepository.save(s);
        }
    }

    @Test
    void supportsUnpaginatedList() throws Exception {
        mockMvc.perform(get("/api/saloons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void supportsScalablePagination() throws Exception {
        mockMvc.perform(get("/api/saloons")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void searchesSaloonsByCity() throws Exception {
        mockMvc.perform(get("/api/saloons/search")
                        .param("city", "Chicago"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Saloon 2"));
    }

    @Test
    void ownerCreatesNewSaloonSuccessfully() throws Exception {
        String createJson = """
                {
                    "name": "Elite Spa",
                    "address": "789 High Street",
                    "phoneNumber": "+1888999000",
                    "email": "elite@spa.com",
                    "city": "Boston",
                    "openTime": "09:00:00",
                    "closeTime": "21:00:00"
                }
                """;

        mockMvc.perform(post("/api/saloons")
                        .header("Authorization", ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Elite Spa"))
                .andExpect(jsonPath("$.ownerId").value(ownerId));
    }
}
