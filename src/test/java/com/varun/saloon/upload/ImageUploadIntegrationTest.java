package com.varun.saloon.upload;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.varun.saloon.BaseIntegrationTest;
import com.varun.saloon.category.model.Category;
import com.varun.saloon.category.repository.CategoryRepository;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.repository.SaloonRepository;
import com.varun.saloon.user.model.Role;
import com.varun.saloon.user.model.User;
import com.varun.saloon.user.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ImageUploadIntegrationTest extends BaseIntegrationTest {

    @TempDir
    static Path tempUploadDir;

    @DynamicPropertySource
    static void uploadProperties(DynamicPropertyRegistry registry) {
        registry.add("app.upload.dir", () -> tempUploadDir.toAbsolutePath().toString());
    }

    private static final String TEST_SECRET =
            "dGVzdC1zZWNyZXQta2V5LWZvci1pbnRlZ3JhdGlvbi10ZXN0czEyMzQ1Njc4OTA=";

    // Minimal valid 1x1 PNG bytes
    private static final byte[] VALID_PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
            0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
            0x08, 0x06, 0x00, 0x00, 0x00, 0x1F, 0x15, (byte) 0xC4,
            (byte) 0x89, 0x00, 0x00, 0x00, 0x0A, 0x49, 0x44, 0x41,
            0x54, 0x78, (byte) 0x9C, 0x63, 0x00, 0x01, 0x00, 0x00,
            0x05, 0x00, 0x01, 0x0D, 0x0A, 0x2D, (byte) 0xB4, 0x00,
            0x00, 0x00, 0x00, 0x49, 0x45, 0x4E, 0x44, (byte) 0xAE,
            0x42, 0x60, (byte) 0x82
    };

    // Minimal valid JPEG header + EOI bytes
    private static final byte[] VALID_JPEG_BYTES = new byte[]{
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0,
            0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01,
            (byte) 0xFF, (byte) 0xD9
    };

    // Minimal valid WebP RIFF....WEBP header bytes
    private static final byte[] VALID_WEBP_BYTES = new byte[]{
            'R', 'I', 'F', 'F',
            0x14, 0x00, 0x00, 0x00,
            'W', 'E', 'B', 'P',
            'V', 'P', '8', ' ',
            0x08, 0x00, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x00
    };

    // Minimal valid 1x1 GIF89a bytes
    private static final byte[] VALID_GIF_BYTES = new byte[]{
            'G', 'I', 'F', '8', '9', 'a',
            0x01, 0x00, 0x01, 0x00, (byte) 0x80, 0x00, 0x00,
            0x00, 0x00, 0x00, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
            0x2C, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00,
            0x02, 0x02, 0x44, 0x01, 0x00, 0x3B
    };

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SaloonRepository saloonRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User ownerUser;
    private User customerUser;
    private String ownerToken;
    private String customerToken;

    @BeforeEach
    void setUpUsers() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ownerUser = createUser("owner_" + suffix, Role.OWNER);
        customerUser = createUser("customer_" + suffix, Role.CUSTOMER);
        ownerToken = generateToken(ownerUser);
        customerToken = generateToken(customerUser);
    }

    private User createUser(String username, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("Password123!"));
        user.setFullName(username);
        user.setEmail(username + "@example.com");
        user.setPhone("+1234567890");
        user.setRole(role);
        user.setActive(true);
        return userRepository.save(user);
    }

    private String generateToken(User user) {
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("role", user.getRole().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3_600_000L))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET)))
                .compact();
    }

    @Test
    void ownerCanUploadPngAndServePubliclyWithSecurityHeaders() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "salon-cover.png", MediaType.IMAGE_PNG_VALUE, VALID_PNG_BYTES);

        MvcResult uploadResult = mockMvc.perform(multipart("/api/uploads/images")
                        .file(file)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value(startsWith("/api/uploads/")))
                .andExpect(jsonPath("$.url").value(containsString(".png")))
                .andReturn();

        JsonNode json = objectMapper.readTree(uploadResult.getResponse().getContentAsString());
        String imageUrl = json.get("url").asText();

        // Public GET without Authorization header
        mockMvc.perform(get(imageUrl))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", MediaType.IMAGE_PNG_VALUE))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Cache-Control", containsString("max-age=31536000")))
                .andExpect(content().bytes(VALID_PNG_BYTES));
    }

    @Test
    void ownerCanUploadJpegAndServeWithImageJpegContentType() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", MediaType.IMAGE_JPEG_VALUE, VALID_JPEG_BYTES);

        MvcResult uploadResult = mockMvc.perform(multipart("/api/uploads/images")
                        .file(file)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value(startsWith("/api/uploads/")))
                .andExpect(jsonPath("$.url").value(containsString(".jpg")))
                .andReturn();

        String imageUrl = objectMapper.readTree(uploadResult.getResponse().getContentAsString())
                .get("url").asText();

        mockMvc.perform(get(imageUrl))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", MediaType.IMAGE_JPEG_VALUE))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(VALID_JPEG_BYTES));
    }

    @Test
    void unauthenticatedAndCustomerUploadsAreRejected() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.png", MediaType.IMAGE_PNG_VALUE, VALID_PNG_BYTES);

        mockMvc.perform(multipart("/api/uploads/images").file(file))
                .andExpect(status().isForbidden());

        mockMvc.perform(multipart("/api/uploads/images")
                        .file(file)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidAndEmptyFileUploadsReturnBadRequest() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "empty.png", MediaType.IMAGE_PNG_VALUE, new byte[0]);

        mockMvc.perform(multipart("/api/uploads/images")
                        .file(emptyFile)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isBadRequest());

        MockMultipartFile svgMasquerading = new MockMultipartFile(
                "file", "evil.png", "image/svg+xml",
                "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>"
                        .getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/uploads/images")
                        .file(svgMasquerading)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isBadRequest());

        MockMultipartFile textMasqueradingAsPng = new MockMultipartFile(
                "file", "fake.png", MediaType.IMAGE_PNG_VALUE,
                "not a real png image".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/uploads/images")
                        .file(textMasqueradingAsPng)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pathTraversalAndMissingFileOnGetAreRejectedCleanly() throws Exception {
        mockMvc.perform(get("/api/uploads/..%2Fapplication.properties"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(get("/api/uploads/bad..name.png"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/uploads/" + UUID.randomUUID() + ".png"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAndUpdateSaloonAndServiceWithUploadedUrlAndLongBase64Succeeds() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "studio.png", MediaType.IMAGE_PNG_VALUE, VALID_PNG_BYTES);
        MvcResult uploadResult = mockMvc.perform(multipart("/api/uploads/images")
                        .file(file)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isCreated())
                .andReturn();
        String uploadedUrl = objectMapper.readTree(uploadResult.getResponse().getContentAsString())
                .get("url").asText();

        String longBase64Image = "data:image/png;base64," + "A".repeat(400);
        assertTrue(longBase64Image.length() > 255);

        String createSaloonJson = objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
            put("name", "Vela Test Studio");
            put("address", "123 High St");
            put("phoneNumber", "+1555000111");
            put("email", "studio@example.com");
            put("city", "Austin");
            put("openTime", "09:00:00");
            put("closeTime", "20:00:00");
            put("images", List.of(uploadedUrl, longBase64Image));
        }});

        MvcResult saloonRes = mockMvc.perform(post("/api/saloons")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createSaloonJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images[0]").value(uploadedUrl))
                .andExpect(jsonPath("$.images[1]").value(longBase64Image))
                .andReturn();

        Long saloonId = objectMapper.readTree(saloonRes.getResponse().getContentAsString())
                .get("id").asLong();

        // Update saloon images
        String updateSaloonJson = objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
            put("name", "Vela Test Studio");
            put("address", "123 High St");
            put("phoneNumber", "+1555000111");
            put("email", "studio@example.com");
            put("city", "Austin");
            put("openTime", "09:00:00");
            put("closeTime", "20:00:00");
            put("images", List.of(uploadedUrl));
        }});

        mockMvc.perform(patch("/api/saloons/" + saloonId)
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateSaloonJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images[0]").value(uploadedUrl));

        // Create category + service with uploaded URL and update with >255 char base64
        Category cat = new Category();
        cat.setName("Hair");
        cat.setSaloonId(saloonId);
        Category savedCategory = categoryRepository.save(cat);

        String createServiceJson = objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
            put("name", "Signature Cut");
            put("description", "Precision cut and finish");
            put("price", 800);
            put("duration", 45);
            put("saloonId", saloonId);
            put("category", savedCategory.getId());
            put("image", uploadedUrl);
        }});

        MvcResult svcRes = mockMvc.perform(post("/api/service-offering/saloon-owner")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createServiceJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.image").value(uploadedUrl))
                .andReturn();

        Long serviceId = objectMapper.readTree(svcRes.getResponse().getContentAsString())
                .get("id").asLong();

        String updateServiceJson = objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
            put("name", "Signature Cut");
            put("description", "Precision cut and finish");
            put("price", 850);
            put("duration", 45);
            put("categoryId", savedCategory.getId());
            put("image", longBase64Image);
        }});

        mockMvc.perform(post("/api/service-offering/saloon-owner/" + serviceId)
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateServiceJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.image").value(longBase64Image));
    }

    @Test
    void dangerousImageSchemesReturnBadRequestOnSaloonAndService() throws Exception {
        String badSaloonJson = objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
            put("name", "Unsafe Salon");
            put("address", "123 High St");
            put("phoneNumber", "+1555000111");
            put("email", "unsafe@example.com");
            put("city", "Austin");
            put("openTime", "09:00:00");
            put("closeTime", "20:00:00");
            put("images", List.of("javascript:alert(1)"));
        }});

        mockMvc.perform(post("/api/saloons")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badSaloonJson))
                .andExpect(status().isBadRequest());

        Saloon saloon = new Saloon();
        saloon.setName("Valid Salon");
        saloon.setAddress("123 Main St");
        saloon.setPhoneNumber("+1555000222");
        saloon.setEmail("valid@example.com");
        saloon.setCity("Austin");
        saloon.setOwnerId(ownerUser.getId());
        saloon.setOpenTime(LocalTime.of(9, 0));
        saloon.setCloseTime(LocalTime.of(20, 0));
        Saloon savedSaloon = saloonRepository.save(saloon);

        Category cat = new Category();
        cat.setName("Spa");
        cat.setSaloonId(savedSaloon.getId());
        Category savedCat = categoryRepository.save(cat);

        String badServiceSvgJson = objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
            put("name", "Unsafe Service");
            put("description", "Test description");
            put("price", 500);
            put("duration", 30);
            put("saloonId", savedSaloon.getId());
            put("category", savedCat.getId());
            put("image", "data:image/svg+xml;base64,PHN2Zz48L3N2Zz4=");
        }});

        mockMvc.perform(post("/api/service-offering/saloon-owner")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badServiceSvgJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ownerCanUploadWebpAndGifAndServeWithExactContentTypes() throws Exception {
        MockMultipartFile webpFile = new MockMultipartFile(
                "file", "banner.webp", "image/webp", VALID_WEBP_BYTES);

        MvcResult webpResult = mockMvc.perform(multipart("/api/uploads/images")
                        .file(webpFile)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value(startsWith("/api/uploads/")))
                .andExpect(jsonPath("$.url").value(containsString(".webp")))
                .andReturn();

        String webpUrl = objectMapper.readTree(webpResult.getResponse().getContentAsString())
                .get("url").asText();

        mockMvc.perform(get(webpUrl))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/webp"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(VALID_WEBP_BYTES));

        MockMultipartFile gifFile = new MockMultipartFile(
                "file", "anim.gif", MediaType.IMAGE_GIF_VALUE, VALID_GIF_BYTES);

        MvcResult gifResult = mockMvc.perform(multipart("/api/uploads/images")
                        .file(gifFile)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value(startsWith("/api/uploads/")))
                .andExpect(jsonPath("$.url").value(containsString(".gif")))
                .andReturn();

        String gifUrl = objectMapper.readTree(gifResult.getResponse().getContentAsString())
                .get("url").asText();

        mockMvc.perform(get(gifUrl))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", MediaType.IMAGE_GIF_VALUE))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(VALID_GIF_BYTES));
    }

    @Test
    void emptyAndOctetStreamContentTypesSucceedViaMagicBytes() throws Exception {
        MockMultipartFile emptyTypePng = new MockMultipartFile(
                "file", "unknown-type.png", "", VALID_PNG_BYTES);

        mockMvc.perform(multipart("/api/uploads/images")
                        .file(emptyTypePng)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value(containsString(".png")));

        MockMultipartFile octetWebp = new MockMultipartFile(
                "file", "photo.webp", MediaType.APPLICATION_OCTET_STREAM_VALUE, VALID_WEBP_BYTES);

        mockMvc.perform(multipart("/api/uploads/images")
                        .file(octetWebp)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value(containsString(".webp")));
    }

    @Test
    void oversizedUploadOver5MbReturnsPayloadTooLarge() throws Exception {
        byte[] oversized = new byte[(5 * 1024 * 1024) + 1];
        System.arraycopy(VALID_PNG_BYTES, 0, oversized, 0, VALID_PNG_BYTES.length);

        MockMultipartFile bigFile = new MockMultipartFile(
                "file", "huge.png", MediaType.IMAGE_PNG_VALUE, oversized);

        mockMvc.perform(multipart("/api/uploads/images")
                        .file(bigFile)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isPayloadTooLarge());
    }

    @Test
    void saloonRejectsBlankNullWhitespaceControlCharsAndInvalidLocalUploadPaths() throws Exception {
        List<List<String>> invalidImageLists = List.of(
                java.util.Collections.singletonList(null),
                List.of(""),
                List.of("   "),
                List.of("/api/uploads/abc.png\r\n"),
                List.of("https://example.com/a.png\r\n"),
                List.of("  https://example.com/a.png  "),
                List.of("/api/uploads/evil.svg"),
                List.of("/api/uploads/.")
        );

        for (List<String> invalidImages : invalidImageLists) {
            java.util.Map<String, Object> payload = new java.util.LinkedHashMap<>();
            payload.put("name", "Bad Image Salon");
            payload.put("address", "123 High St");
            payload.put("phoneNumber", "+1555000111");
            payload.put("email", "bad@example.com");
            payload.put("city", "Austin");
            payload.put("openTime", "09:00:00");
            payload.put("closeTime", "20:00:00");
            payload.put("images", invalidImages);

            mockMvc.perform(post("/api/saloons")
                            .header("Authorization", "Bearer " + ownerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void categoryControllerRejectsDangerousImageSchemes() throws Exception {
        Saloon saloon = new Saloon();
        saloon.setName("Category Validation Salon");
        saloon.setAddress("123 Main St");
        saloon.setPhoneNumber("+1555000333");
        saloon.setEmail("catval@example.com");
        saloon.setCity("Austin");
        saloon.setOwnerId(ownerUser.getId());
        saloon.setOpenTime(LocalTime.of(9, 0));
        saloon.setCloseTime(LocalTime.of(20, 0));
        Saloon savedSaloon = saloonRepository.save(saloon);

        for (String badImage : List.of("javascript:alert(1)", "data:image/svg+xml;base64,PHN2Zz4=", "/api/uploads/abc.png\r\n")) {
            String categoryJson = objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
                put("name", "Unsafe Category");
                put("saloonId", savedSaloon.getId());
                put("image", badImage);
            }});

            mockMvc.perform(post("/api/categories/saloon-owner")
                            .header("Authorization", "Bearer " + ownerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(categoryJson))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void healthEndpointIsPublicAndLightweight() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }
}
