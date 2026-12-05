package com.varun.saloon.upload.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class ImageStorageService {

    public static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final MediaType MEDIA_TYPE_WEBP = MediaType.parseMediaType("image/webp");
    private static final Pattern SAFE_FILENAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_-]+\\.(jpg|jpeg|png|webp|gif)$");

    private final Path rootLocation;
    private final CloudinaryUploadService cloudinaryUploadService;

    public ImageStorageService(String uploadDir) {
        this(uploadDir, null);
    }

    @Autowired
    public ImageStorageService(
            @Value("${app.upload.dir:uploads}") String uploadDir,
            CloudinaryUploadService cloudinaryUploadService
    ) {
        this.rootLocation = Path.of(uploadDir).toAbsolutePath().normalize();
        this.cloudinaryUploadService = cloudinaryUploadService;
        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize image upload directory: " + this.rootLocation, ex);
        }
    }

    /**
     * Validates an uploaded image and stores it on Cloudinary when configured,
     * falling back to local disk storage for local development and tests.
     *
     * @return the public URL path or remote HTTPS URL for the stored image
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file must not be empty");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new MaxUploadSizeExceededException(MAX_FILE_SIZE_BYTES);
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Failed to read uploaded image file", ex);
        }

        if (bytes.length == 0) {
            throw new IllegalArgumentException("Image file must not be empty");
        }
        if (bytes.length > MAX_FILE_SIZE_BYTES) {
            throw new MaxUploadSizeExceededException(MAX_FILE_SIZE_BYTES);
        }

        DetectedFormat format = detectFormat(bytes);
        if (format == null) {
            throw new IllegalArgumentException(
                    "Invalid or unsupported image file. Only JPEG, PNG, WebP, and GIF images are allowed.");
        }

        String declaredContentType = normalizeContentType(file.getContentType());
        if (declaredContentType != null
                && !declaredContentType.equals("application/octet-stream")
                && !format.allowedMimeTypes().contains(declaredContentType)) {
            throw new IllegalArgumentException(
                    "Image Content-Type '" + declaredContentType + "' does not match file signature.");
        }

        String filename = UUID.randomUUID() + "." + format.extension();

        if (cloudinaryUploadService != null && cloudinaryUploadService.isConfigured()) {
            return cloudinaryUploadService.upload(bytes, filename, mediaTypeForFilename(filename).toString());
        }

        Path destination = rootLocation.resolve(filename).normalize();
        if (!destination.startsWith(rootLocation)) {
            throw new IllegalArgumentException("Invalid storage path");
        }

        try {
            Files.createDirectories(rootLocation);
            Files.write(destination, bytes);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store uploaded image", ex);
        }

        return "/api/uploads/" + filename;
    }

    public StoredImage load(String filename) {
        if (filename == null || !SAFE_FILENAME_PATTERN.matcher(filename).matches()) {
            throw new IllegalArgumentException("Invalid image filename");
        }

        Path target = rootLocation.resolve(filename).normalize();
        if (!target.startsWith(rootLocation)) {
            throw new IllegalArgumentException("Invalid image path");
        }

        if (!Files.exists(target) || !Files.isRegularFile(target) || !Files.isReadable(target)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        }

        try {
            Resource resource = new UrlResource(target.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
            }
            return new StoredImage(resource, mediaTypeForFilename(filename));
        } catch (MalformedURLException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found", ex);
        }
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return null;
        }
        int semicolonIdx = contentType.indexOf(';');
        String base = semicolonIdx >= 0 ? contentType.substring(0, semicolonIdx) : contentType;
        String trimmed = base.trim().toLowerCase(Locale.ROOT);
        return trimmed.isEmpty() ? null : trimmed;
    }

    private DetectedFormat detectFormat(byte[] bytes) {
        // JPEG: FF D8 FF
        if (bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF) {
            return new DetectedFormat("jpg", Set.of("image/jpeg", "image/jpg"));
        }

        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 0x50
                && bytes[2] == 0x4E
                && bytes[3] == 0x47
                && bytes[4] == 0x0D
                && bytes[5] == 0x0A
                && bytes[6] == 0x1A
                && bytes[7] == 0x0A) {
            return new DetectedFormat("png", Set.of("image/png"));
        }

        // GIF: GIF87a or GIF89a
        if (bytes.length >= 6) {
            String header = new String(bytes, 0, 6, StandardCharsets.US_ASCII);
            if ("GIF87a".equals(header) || "GIF89a".equals(header)) {
                return new DetectedFormat("gif", Set.of("image/gif"));
            }
        }

        // WebP: RIFF....WEBP
        if (bytes.length >= 12) {
            String riff = new String(bytes, 0, 4, StandardCharsets.US_ASCII);
            String webp = new String(bytes, 8, 4, StandardCharsets.US_ASCII);
            if ("RIFF".equals(riff) && "WEBP".equals(webp)) {
                return new DetectedFormat("webp", Set.of("image/webp"));
            }
        }

        return null;
    }

    private MediaType mediaTypeForFilename(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG;
        }
        if (lower.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (lower.endsWith(".webp")) {
            return MEDIA_TYPE_WEBP;
        }
        if (lower.endsWith(".gif")) {
            return MediaType.IMAGE_GIF;
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    private record DetectedFormat(String extension, Set<String> allowedMimeTypes) {
    }

    public record StoredImage(Resource resource, MediaType mediaType) {
    }
}
