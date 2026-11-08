package dev.veil.annotation;
import java.lang.annotation.*;
/** Require the JVM-hosted interpreter instead of automatic Swift selection. */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE,ElementType.METHOD})
public @interface JavaVirtualize {}
