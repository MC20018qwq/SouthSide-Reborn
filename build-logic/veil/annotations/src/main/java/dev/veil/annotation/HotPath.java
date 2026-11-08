package dev.veil.annotation;
import java.lang.annotation.*;
/** Keep Java execution inexpensive while retaining name and native string protection. */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE,ElementType.METHOD})
public @interface HotPath {}
