package dev.southside.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.function.Consumer;
import lombok.SneakyThrows;

public final class JsonElementParser {
   public static final JsonParser jsonParser = new JsonParser();

   public static boolean parseAndAccept(String str, Consumer consumer) {
      try {
         consumer.accept(jsonParser.parse(str));
         return true;
      } catch (Exception exception) {
         return false;
      }
   }

   @SneakyThrows
   public static JsonElement parseAndAccept(String str, boolean flag) {
      try {
         return jsonParser.parse(str);
      } catch (Exception exception) {
         if (flag) {
            return null;
         } else {
            throw exception;
         }
      }
   }

   public static boolean isValidJson(String str) {
      try {
         jsonParser.parse(str);
         return true;
      } catch (Exception exception) {
         return false;
      }
   }
}
