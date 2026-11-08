package dev.veil.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Obfuscate { Strength value() default Strength.EXTREME; }
