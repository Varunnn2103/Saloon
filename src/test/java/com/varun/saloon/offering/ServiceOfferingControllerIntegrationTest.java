package com.varun.saloon.offering;

import com.varun.saloon.category.model.Category;
import com.varun.saloon.category.repository.CategoryRepository;
import com.varun.saloon.offering.repository.ServiceOfferingRepository;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.repository.SaloonRepository;
import com.varun.saloon.user.model.Role;
import com.varun.saloon.user.model.User;
import com.varun.saloon.user.repository.UserRepository;
import com.varun.saloon.BaseIntegrationTest;
import com.varun.saloon.user.service.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ServiceOfferingControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServiceOfferingRepository serviceOfferingRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SaloonRepository saloonRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenService jwtTokenService;

    private String ownerToken;
    private Long saloonId;
    private Long hairCategoryId;
    private Long spaCategoryId;
    private Long otherSaloonCategoryId;

    @BeforeEach
    void setUp() {
        serviceOfferingRepository.deleteAll();
        categoryRepository.deleteAll();
        saloonRepository.deleteAll();
        userRepository.deleteAll();

        User owner = new User();
        owner.setUsername("owner.services");
        owner.setPassword("Password123!");
        owner.setFullName("Owner Services");
        owner.setEmail("owner.services@example.com");
        owner.setPhone("+1555000111");
        owner.setRole(Role.OWNER);
        owner.setActive(true);
        User savedOwner = userRepository.save(owner);
        ownerToken = "Bearer " + jwtTokenService.issueToken(savedOwner);

        Saloon saloon = new Saloon();
        saloon.setName("Atelier Noir");
        saloon.setAddress("142 Mercer St");
        saloon.setCity("New York");
        saloon.setEmail("atelier@example.com");
        saloon.setPhoneNumber("+1555000222");
        saloon.setOwnerId(savedOwner.getId());
        saloon.setOpenTime(LocalTime.of(9, 0));
        saloon.setCloseTime(LocalTime.of(20, 0));
        saloon.setActive(true);
        saloonId = saloonRepository.save(saloon).getId();

        Saloon otherSaloon = new Saloon();
        otherSaloon.setName("Other Studio");
        otherSaloon.setAddress("99 Broadway");
        otherSaloon.setCity("New York");
        otherSaloon.setEmail("other@example.com");
        otherSaloon.setPhoneNumber("+1555000333");
        otherSaloon.setOwnerId(savedOwner.getId());
        otherSaloon.setOpenTime(LocalTime.of(9, 0));
        otherSaloon.setCloseTime(LocalTime.of(19, 0));
        otherSaloon.setActive(true);
        Long otherSaloonId = saloonRepository.save(otherSaloon).getId();

        Category hair = new Category();
        hair.setName("Hair");
        hair.setSaloonId(saloonId);
        hairCategoryId = categoryRepository.save(hair).getId();

        Category spa = new Category();
        spa.setName("Spa");
        spa.setSaloonId(saloonId);
        spaCategoryId = categoryRepository.save(spa).getId();

        Category otherCat = new Category();
        otherCat.setName("Other");
        otherCat.setSaloonId(otherSaloonId);
        otherSaloonCategoryId = categoryRepository.save(otherCat).getId();
    }

    @Test
    void ownerCanCreateUpdateWithCategoryAndDeleteService() throws Exception {
        String createPayload = """
                {
                  "name": "Signature Haircut",
                  "description": "Precision cut and finish",
                  "price": 850,
                  "duration": 45,
                  "saloonId": %d,
                  "category": %d
                }
                """.formatted(saloonId, hairCategoryId);

        MvcResult createdResult = mockMvc.perform(post("/api/service-offering/saloon-owner")
                        .header("Authorization", ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Signature Haircut"))
                .andExpect(jsonPath("$.categoryId").value(hairCategoryId))
                .andReturn();

        String body = createdResult.getResponse().getContentAsString();
        long serviceId = Long.parseLong(body.replaceAll(".*\"id\":(\\d+).*", "$1"));

        String updatePayload = """
                {
                  "name": "Botanical Scalp Ritual",
                  "description": "Steam, exfoliation, and massage",
                  "price": 1200,
                  "duration": 60,
                  "categoryId": %d
                }
                """.formatted(spaCategoryId);

        mockMvc.perform(post("/api/service-offering/saloon-owner/{id}", serviceId)
                        .header("Authorization", ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Botanical Scalp Ritual"))
                .andExpect(jsonPath("$.price").value(1200))
                .andExpect(jsonPath("$.duration").value(60))
                .andExpect(jsonPath("$.categoryId").value(spaCategoryId));

        String invalidCategoryPayload = """
                {
                  "name": "Botanical Scalp Ritual",
                  "description": "Steam, exfoliation, and massage",
                  "price": 1200,
                  "duration": 60,
                  "categoryId": %d
                }
                """.formatted(otherSaloonCategoryId);

        mockMvc.perform(post("/api/service-offering/saloon-owner/{id}", serviceId)
                        .header("Authorization", ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidCategoryPayload))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/service-offering/saloon-owner/{id}", serviceId)
                        .header("Authorization", ownerToken))
                .andExpect(status().isOk());
    }
}
