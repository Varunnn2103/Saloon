package com.varun.saloon.upload.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class CloudinaryUploadServiceTest {

    @TempDir
    Path tempDir;

    private HttpServer mockServer;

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

    @AfterEach
    void tearDown() {
        if (mockServer != null) {
            mockServer.stop(0);
        }
    }

    @Test
    void parsesCloudinaryUrlAndComputesExpectedSha1Signature() {
        CloudinaryUploadService service = new CloudinaryUploadService(
                new ObjectMapper(),
                "cloudinary://123456789:my_secret_key@demo-cloud",
                "", "", "",
                "vela-salon",
                "https://api.cloudinary.com/v1_1"
        );

        assertTrue(service.isConfigured());

        // Known Cloudinary test vector: SHA-1("folder=vela-salon&timestamp=1700000000my_secret_key")
        TreeMap<String, String> params = new TreeMap<>();
        params.put("folder", "vela-salon");
        params.put("timestamp", "1700000000");

        String sig = service.signParameters(params, "my_secret_key");
        assertEquals(40, sig.length());
        assertEquals("aa4e0d248adb3fa5ff88a1b6af6a0d08ab7d5cd0", sig);
    }

    @Test
    void returnsNotConfiguredWhenCredentialsBlank() {
        CloudinaryUploadService service = new CloudinaryUploadService(
                new ObjectMapper(), "", "", "", "", "vela-salon", "https://api.cloudinary.com/v1_1"
        );
        assertFalse(service.isConfigured());
    }

    @Test
    void imageStorageServiceUploadsToCloudinaryWhenConfigured() throws IOException {
        AtomicReference<String> capturedPath = new AtomicReference<>();
        AtomicReference<String> capturedBody = new AtomicReference<>();

        mockServer = HttpServer.create(new InetSocketAddress(0), 0);
        mockServer.createContext("/", exchange -> {
            capturedPath.set(exchange.getRequestURI().getPath());
            capturedBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.ISO_8859_1));
            byte[] resp = "{\"secure_url\":\"https://res.cloudinary.com/demo-cloud/image/upload/v1/vela-salon/pic.png\"}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        });
        mockServer.start();

        String baseUrl = "http://localhost:" + mockServer.getAddress().getPort();
        CloudinaryUploadService cloudinary = new CloudinaryUploadService(
                new ObjectMapper(),
                "cloudinary://my_key:my_secret@demo-cloud",
                "", "", "",
                "vela-salon",
                baseUrl
        );
        ImageStorageService storage = new ImageStorageService(tempDir.toString(), cloudinary);

        MockMultipartFile file = new MockMultipartFile(
                "file", "salon.png", MediaType.IMAGE_PNG_VALUE, VALID_PNG_BYTES);
        String url = storage.store(file);

        assertEquals("https://res.cloudinary.com/demo-cloud/image/upload/v1/vela-salon/pic.png", url);
        assertEquals("/demo-cloud/image/upload", capturedPath.get());
        assertTrue(capturedBody.get().contains("name=\"api_key\""));
        assertTrue(capturedBody.get().contains("my_key"));
        assertTrue(capturedBody.get().contains("name=\"folder\""));
        assertTrue(capturedBody.get().contains("vela-salon"));
        assertTrue(capturedBody.get().contains("name=\"signature\""));
    }

    @Test
    void cloudinaryErrorThrowsBadGateway() throws IOException {
        mockServer = HttpServer.create(new InetSocketAddress(0), 0);
        mockServer.createContext("/", exchange -> {
            byte[] resp = "{\"error\":{\"message\":\"Invalid signature\"}}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(401, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        });
        mockServer.start();

        String baseUrl = "http://localhost:" + mockServer.getAddress().getPort();
        CloudinaryUploadService cloudinary = new CloudinaryUploadService(
                new ObjectMapper(),
                "cloudinary://my_key:bad_secret@demo-cloud",
                "", "", "",
                "vela-salon",
                baseUrl
        );
        ImageStorageService storage = new ImageStorageService(tempDir.toString(), cloudinary);
        MockMultipartFile file = new MockMultipartFile(
                "file", "salon.png", MediaType.IMAGE_PNG_VALUE, VALID_PNG_BYTES);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> storage.store(file));
        assertEquals(502, ex.getStatusCode().value());
        assertTrue(ex.getReason().contains("Invalid signature"));
    }
}
