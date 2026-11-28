package com.varun.saloon.upload.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = ValidImageSourceValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidImageSource {

    String message() default "Invalid image source. Must be an uploaded image path, http(s) URL, or raster base64 data URL.";

    boolean allowBlank() default true;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
