package com.varun.saloon.upload.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Uploads validated image bytes to Cloudinary via its signed REST Upload API.
 * Configured either through {@code CLOUDINARY_URL} or individual {@code CLOUDINARY_*} properties.
 */
@Service
public class CloudinaryUploadService {

    private static final String DEFAULT_UPLOAD_BASE_URL = "https://api.cloudinary.com/v1_1";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(20);

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;
    private final String folder;
    private final String uploadBaseUrl;

    @Autowired
    public CloudinaryUploadService(
            ObjectMapper objectMapper,
            @Value("${cloudinary.url:}") String cloudinaryUrl,
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret,
            @Value("${cloudinary.folder:vela-salon}") String folder,
            @Value("${cloudinary.upload-base-url:" + DEFAULT_UPLOAD_BASE_URL + "}") String uploadBaseUrl
    ) {
        this(
                objectMapper,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(),
                cloudinaryUrl,
                cloudName,
                apiKey,
                apiSecret,
                folder,
                uploadBaseUrl
        );
    }

    CloudinaryUploadService(
            ObjectMapper objectMapper,
            HttpClient httpClient,
            String cloudinaryUrl,
            String cloudName,
            String apiKey,
            String apiSecret,
            String folder,
            String uploadBaseUrl
    ) {
        this.objectMapper = objectMapper;
        this.httpClient = httpClient;
        Credentials resolved = resolveCredentials(cloudinaryUrl, cloudName, apiKey, apiSecret);
        this.cloudName = resolved.cloudName();
        this.apiKey = resolved.apiKey();
        this.apiSecret = resolved.apiSecret();
        this.folder = folder == null ? "" : folder.trim();
        String base = (uploadBaseUrl == null || uploadBaseUrl.isBlank()) ? DEFAULT_UPLOAD_BASE_URL : uploadBaseUrl.trim();
        this.uploadBaseUrl = base.replaceAll("/+$", "");
    }

    /** Returns {@code true} when Cloudinary credentials are fully configured. */
    public boolean isConfigured() {
        return !cloudName.isBlank() && !apiKey.isBlank() && !apiSecret.isBlank();
    }

    /**
     * Uploads an image buffer to Cloudinary and returns its HTTPS {@code secure_url}.
     */
    public String upload(byte[] bytes, String filename, String contentType) {
        if (!isConfigured()) {
            throw new IllegalStateException("Cloudinary credentials are not configured");
        }

        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        TreeMap<String, String> signedParams = new TreeMap<>();
        if (!folder.isBlank()) {
            signedParams.put("folder", folder);
        }
        signedParams.put("timestamp", timestamp);

        String signature = signParameters(signedParams, apiSecret);
        String boundary = "----SaloonCloudinaryBoundary" + UUID.randomUUID().toString().replace("-", "");
        byte[] body = buildMultipartBody(boundary, signedParams, apiKey, signature, bytes, filename, contentType);

        String endpoint = uploadBaseUrl + "/" + cloudName + "/image/upload";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudinary upload was interrupted", ex);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to reach Cloudinary upload service", ex);
        }

        return parseUploadResponse(response.statusCode(), response.body());
    }

    String signParameters(Map<String, String> sortedParams, String secret) {
        StringBuilder payload = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isBlank()) {
                continue;
            }
            if (!first) {
                payload.append('&');
            }
            payload.append(entry.getKey()).append('=').append(entry.getValue());
            first = false;
        }
        payload.append(secret);

        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            byte[] digest = sha1.digest(payload.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-1 algorithm unavailable", ex);
        }
    }

    private String parseUploadResponse(int statusCode, String responseBody) {
        JsonNode json = null;
        if (responseBody != null && !responseBody.isBlank()) {
            try {
                json = objectMapper.readTree(responseBody);
            } catch (IOException ignored) {
                // Handled below via statusCode check
            }
        }

        if (statusCode < 200 || statusCode >= 300) {
            String errorDetail = (json != null && json.has("error") && json.get("error").has("message"))
                    ? json.get("error").get("message").asText()
                    : "HTTP " + statusCode;
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudinary upload failed: " + errorDetail);
        }

        if (json != null) {
            String secureUrl = json.path("secure_url").asText("");
            if (!secureUrl.isBlank()) {
                return secureUrl;
            }
            String fallbackUrl = json.path("url").asText("");
            if (!fallbackUrl.isBlank()) {
                return fallbackUrl;
            }
        }

        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudinary response did not include an image URL");
    }

    private byte[] buildMultipartBody(
            String boundary,
            Map<String, String> signedParams,
            String key,
            String signature,
            byte[] fileBytes,
            String filename,
            String contentType
    ) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            for (Map.Entry<String, String> entry : signedParams.entrySet()) {
                writeFormField(out, boundary, entry.getKey(), entry.getValue());
            }
            writeFormField(out, boundary, "api_key", key);
            writeFormField(out, boundary, "signature", signature);
            writeFilePart(out, boundary, filename, contentType, fileBytes);
            out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to serialize multipart Cloudinary payload", ex);
        }
    }

    private void writeFormField(ByteArrayOutputStream out, String boundary, String name, String value) throws IOException {
        String header = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n"
                + value + "\r\n";
        out.write(header.getBytes(StandardCharsets.UTF_8));
    }

    private void writeFilePart(
            ByteArrayOutputStream out,
            String boundary,
            String filename,
            String contentType,
            byte[] fileBytes
    ) throws IOException {
        String safeFilename = filename.replace("\"", "");
        String safeType = (contentType == null || contentType.isBlank()) ? "application/octet-stream" : contentType;
        String header = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"" + safeFilename + "\"\r\n"
                + "Content-Type: " + safeType + "\r\n\r\n";
        out.write(header.getBytes(StandardCharsets.UTF_8));
        out.write(fileBytes);
        out.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }

    static Credentials resolveCredentials(String cloudinaryUrl, String cloudName, String apiKey, String apiSecret) {
        String resolvedCloud = trimOrEmpty(cloudName);
        String resolvedKey = trimOrEmpty(apiKey);
        String resolvedSecret = trimOrEmpty(apiSecret);

        if (resolvedCloud.isEmpty() || resolvedKey.isEmpty() || resolvedSecret.isEmpty()) {
            String rawUrl = trimOrEmpty(cloudinaryUrl);
            if (!rawUrl.isEmpty()) {
                URI uri = URI.create(rawUrl);
                if (!"cloudinary".equalsIgnoreCase(uri.getScheme())) {
                    throw new IllegalArgumentException("CLOUDINARY_URL must start with cloudinary://");
                }
                if (resolvedCloud.isEmpty()) {
                    resolvedCloud = trimOrEmpty(uri.getHost());
                }
                String userInfo = trimOrEmpty(uri.getUserInfo());
                int colon = userInfo.indexOf(':');
                if (colon > 0 && colon < userInfo.length() - 1) {
                    if (resolvedKey.isEmpty()) {
                        resolvedKey = userInfo.substring(0, colon).trim();
                    }
                    if (resolvedSecret.isEmpty()) {
                        resolvedSecret = userInfo.substring(colon + 1).trim();
                    }
                }
            }
        }
        return new Credentials(resolvedCloud, resolvedKey, resolvedSecret);
    }

    private static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    record Credentials(String cloudName, String apiKey, String apiSecret) {
    }
}
