package dev.veil.annotation;
import java.lang.annotation.*;
/** Class: preserve its name and all members; method/field: preserve that member. */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.FIELD})
public @interface Keep {}
