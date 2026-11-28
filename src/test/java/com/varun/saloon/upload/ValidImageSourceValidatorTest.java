package com.varun.saloon.upload;

import com.varun.saloon.upload.validation.ValidImageSource;
import com.varun.saloon.upload.validation.ValidImageSourceValidator;
import jakarta.validation.Payload;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidImageSourceValidatorTest {

    private ValidImageSourceValidator validator(boolean allowBlank) {
        ValidImageSourceValidator v = new ValidImageSourceValidator();
        v.initialize(new ValidImageSource() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ValidImageSource.class;
            }

            @Override
            public String message() {
                return "Invalid image source";
            }

            @Override
            public boolean allowBlank() {
                return allowBlank;
            }

            @Override
            public Class<?>[] groups() {
                return new Class<?>[0];
            }

            @Override
            @SuppressWarnings("unchecked")
            public Class<? extends Payload>[] payload() {
                return new Class[0];
            }
        });
        return v;
    }

    @Test
    void acceptsValidLocalUploadsHttpsAndRasterDataUrls() {
        ValidImageSourceValidator v = validator(true);
        assertTrue(v.isValid(null, null));
        assertTrue(v.isValid("", null));
        assertTrue(v.isValid("/api/uploads/550e8400-e29b-41d4-a716-446655440000.png", null));
        assertTrue(v.isValid("/api/uploads/photo_1.webp", null));
        assertTrue(v.isValid("https://example.com/salon.jpg", null));
        assertTrue(v.isValid("data:image/png;base64,iVBORw0KGgo=", null));
    }

    @Test
    void rejectsBlankWhenAllowBlankIsFalse() {
        ValidImageSourceValidator v = validator(false);
        assertFalse(v.isValid(null, null));
        assertFalse(v.isValid("", null));
        assertFalse(v.isValid("   ", null));
        assertTrue(v.isValid("/api/uploads/abc.png", null));
    }

    @Test
    void rejectsTrailingControlCharsAndLeadingOrTrailingWhitespace() {
        ValidImageSourceValidator v = validator(true);
        assertFalse(v.isValid("/api/uploads/abc.png\r\n", null));
        assertFalse(v.isValid("https://example.com/a.png\r\n", null));
        assertFalse(v.isValid("/api/uploads/abc.png\n", null));
        assertFalse(v.isValid("\thttps://example.com/a.png", null));
        assertFalse(v.isValid("   https://example.com/a.png   ", null));
        assertFalse(v.isValid(" /api/uploads/abc.png", null));
        assertFalse(v.isValid("/api/uploads/abc.png ", null));
    }

    @Test
    void rejectsInvalidLocalUploadFilenamesAndDangerousSchemes() {
        ValidImageSourceValidator v = validator(true);
        assertFalse(v.isValid("/api/uploads/evil.svg", null));
        assertFalse(v.isValid("/api/uploads/.", null));
        assertFalse(v.isValid("/api/uploads/..", null));
        assertFalse(v.isValid("/api/uploads/../secret.png", null));
        assertFalse(v.isValid("/api/uploads/abc.PNG", null));
        assertFalse(v.isValid("javascript:alert(1)", null));
        assertFalse(v.isValid("data:image/svg+xml;base64,PHN2Zz4=", null));
        assertFalse(v.isValid("data:text/html;base64,PGh0bWw+", null));
    }
}
