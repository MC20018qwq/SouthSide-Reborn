package dev.veil.annotation;
import java.lang.annotation.*;
/** Strict conversion: unsupported methods fail the build, never silently fall back. */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Native {}
