package dev.southside.config;

import java.lang.reflect.Field;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ConfigSource {
   @Nullable
   Object readFieldValue(Field field, @NotNull short s, String str, String str2, String str3);
}
