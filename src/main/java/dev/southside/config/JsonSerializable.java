package dev.southside.config;

import com.google.gson.JsonObject;

public interface JsonSerializable<T> {
   Object deserialize(JsonObject jsonObject);

   JsonObject deserialize();
}
