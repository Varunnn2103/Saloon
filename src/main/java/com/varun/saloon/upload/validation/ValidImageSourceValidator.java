package com.varun.saloon.upload.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.net.URI;
import java.util.Locale;
import java.util.regex.Pattern;

public class ValidImageSourceValidator implements ConstraintValidator<ValidImageSource, String> {

    private static final int MAX_URL_LENGTH = 2048;
    private static final int MAX_DATA_URL_LENGTH = 6_000_000;

    private static final Pattern LOCAL_UPLOAD_PATTERN =
            Pattern.compile("^/api/uploads/[a-zA-Z0-9_-]+\\.(jpg|jpeg|png|webp|gif)$");

    private static final Pattern RASTER_BASE64_DATA_URL_PATTERN =
            Pattern.compile("^data:image/(jpeg|jpg|png|webp|gif);base64,[A-Za-z0-9+/=]+$");

    private boolean allowBlank = true;

    @Override
    public void initialize(ValidImageSource constraintAnnotation) {
        this.allowBlank = constraintAnnotation.allowBlank();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return allowBlank;
        }

        if (containsControlChars(value)) {
            return false;
        }

        String trimmed = value.trim();
        if (!value.equals(trimmed)) {
            return false;
        }

        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("javascript:")
                || lower.startsWith("vbscript:")
                || lower.startsWith("data:text/")
                || lower.startsWith("data:image/svg+xml")
                || lower.startsWith("data:application/")) {
            return false;
        }

        if (trimmed.startsWith("/api/uploads/")) {
            return trimmed.length() <= MAX_URL_LENGTH
                    && !trimmed.contains("..")
                    && LOCAL_UPLOAD_PATTERN.matcher(trimmed).matches();
        }

        if (lower.startsWith("data:")) {
            return trimmed.length() <= MAX_DATA_URL_LENGTH
                    && RASTER_BASE64_DATA_URL_PATTERN.matcher(trimmed).matches();
        }

        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            if (trimmed.length() > MAX_URL_LENGTH || hasWhitespace(trimmed)) {
                return false;
            }
            try {
                URI uri = URI.create(trimmed);
                String scheme = uri.getScheme();
                String host = uri.getHost();
                return scheme != null
                        && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                        && host != null
                        && !host.isBlank();
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }

        return false;
    }

    private boolean containsControlChars(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x20 || c == 0x7F) {
                return true;
            }
        }
        return false;
    }

    private boolean hasWhitespace(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isWhitespace(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
