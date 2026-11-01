package dev.southside.config;

import java.lang.reflect.Field;
import org.jetbrains.annotations.Nullable;

public interface ConfigSource {
   @Nullable
   Object readFieldValue(Field field, String name, String category, String subcategory);
}
