package dev.southside.util;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

public class JsonUtil {
   public static final Gson gson = new GsonBuilder().setExclusionStrategies(new JsonUtil.AnnotationExclusionStrategy()).create();
   public static String string;

   public static void setString(String str) {
      string = str;
   }

   public static GsonBuilder createPrettyGson() {
      return new GsonBuilder().setExclusionStrategies(new JsonUtil.AnnotationExclusionStrategy()).setPrettyPrinting();
   }

   public static Object fromJson(String str, Class clazz) {
      return gson.fromJson(str, clazz);
   }

   static {
      setString("ZYQms");
   }

   public static String prettyPrint(String str) {
      Gson gson = new GsonBuilder().setPrettyPrinting().create();
      JsonParser jsonParser = new JsonParser();
      JsonElement jsonElement = jsonParser.parse(str);
      return gson.toJson(jsonElement);
   }

   public static String toJson(Object obj) {
      return gson.toJson(obj);
   }

   public static class AnnotationExclusionStrategy implements ExclusionStrategy {
      @Override
      public boolean shouldSkipField(FieldAttributes fieldAttributes) {
         boolean flag;
         if (fieldAttributes.getAnnotation(JsonExclude.class) != null) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }

      @Override
      public boolean shouldSkipClass(Class<?> clazz) {
         boolean flag;
         if (clazz.getAnnotation(JsonExclude.class) != null) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }
}
