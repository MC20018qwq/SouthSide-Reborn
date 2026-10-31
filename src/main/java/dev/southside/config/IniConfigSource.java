package dev.southside.config;

import dev.southside.data.OneColor;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;

public class IniConfigSource implements ConfigSource {
   public static final Pattern sectionPattern = Pattern.compile("\\[\"?(?<category>[^.\\[\\]\"]+)\"?(\\.\"?(?<subcategory>[^.\\[\\]\"]+)\"?)?]");
   public static final Pattern booleanPattern = Pattern.compile("\"?(?<name>[^\\s\"]+)\"? = (?<value>true|false)");
   public static final Pattern numberPattern = Pattern.compile("\"?(?<name>[^\\s\"]+)\"? = (?<value>[\\d.]+)");
   public static final Pattern stringPattern = Pattern.compile("\"?(?<name>[^\\s\"]+)\"? = \"(?<value>.+)\"");
   public static final Pattern colorPattern = Pattern.compile("\"?(?<name>[^\\s\"]+)\"? = \"(?<value>(\\d{1,3},){3}\\d{1,3})\"");
   public final String filePath;
   public HashMap<String, HashMap<String, HashMap<String, Object>>> valuesByCategory = null;
   public final boolean fileExists;
   public static int[] intValueArray = null;

   public static int[] getIntValueArrayForge() {
      return intValueArray;
   }

   public IniConfigSource(String str) {
      this.filePath = str;
      this.fileExists = new File(str).exists();
   }

   @NotNull
   public String normalizeKey(@NotNull String str) {
      return str.toLowerCase().replace(" ", "_");
   }

   public static void setIntValueArrayForge(int[] ns) {
      intValueArray = ns;
   }

   @SneakyThrows
   public void parseFile() {
      getIntValueArrayForge();
      if (this.valuesByCategory == null) {
         this.valuesByCategory = new HashMap<>();
      }

      try (BufferedReader bufferedReader = new BufferedReader(new FileReader(this.filePath))) {
         String str = null;
         String str2 = null;

         while (true) {
            String line = bufferedReader.readLine();
            if (line == null) {
               break;
            }

            Matcher matcher = sectionPattern.matcher(line);
            boolean flag = matcher.find();
            if (flag) {
               str = matcher.group("category");
               str2 = matcher.group("subcategory");
               if (!this.valuesByCategory.containsKey(str)) {
                  this.valuesByCategory.put(str, new HashMap<>());
               }

               boolean flag2 = this.valuesByCategory.get(str).containsKey(str2);
               if (!flag2) {
                  this.valuesByCategory.get(str).put(str2, new HashMap<>());
               }
            } else if (str != null) {
               HashMap hashMap = this.valuesByCategory.get(str).get(str2);
               Matcher matcher2 = booleanPattern.matcher(line);
               if (matcher2.find()) {
                  hashMap.put(matcher2.group("name"), Boolean.parseBoolean(matcher2.group("value")));
               } else {
                  Matcher matcher3 = numberPattern.matcher(line);
                  if (matcher3.find()) {
                     String str3 = matcher3.group("value");
                     if (str3.contains(".")) {
                        hashMap.put(matcher3.group("name"), Float.parseFloat(str3));
                     } else {
                        hashMap.put(matcher3.group("name"), Integer.parseInt(str3));
                     }
                  } else {
                     Matcher matcher4 = colorPattern.matcher(line);
                     if (matcher4.find()) {
                        String[] strs = matcher4.group("value").split(",");
                        int[] ns = new int[4];

                        for (int i = 0; i < 4; i++) {
                           ns[i] = Integer.parseInt(strs[i]);
                        }

                        hashMap.put(matcher4.group("name"), new OneColor(ns[0], '\u0000', ns[1], ns[2], ns[3], 34923376148383L));
                     }

                     Matcher matcher5 = stringPattern.matcher(line);
                     if (matcher5.find()) {
                        Object obj = hashMap.put(matcher5.group("name"), matcher5.group("value"));
                     }
                  }
               }
            }
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public Object readFieldValue(Field field, @NotNull short s, @NotNull String str, @NotNull String str2, String str3) {
      if (!this.fileExists) {
         return null;
      } else {
         if (this.valuesByCategory == null) {
            this.parseFile();
         }

         if (field.isAnnotationPresent(ConfigPath.class)) {
            ConfigPath annotation = field.getAnnotation(ConfigPath.class);
            str = annotation.name();
            str2 = annotation.category();
            str3 = annotation.subcategory();
         }

         str = this.normalizeKey(str);
         str2 = this.normalizeKey(str2);
         str3 = this.normalizeKey(str3);
         return this.valuesByCategory.getOrDefault(str2, new HashMap<>()).getOrDefault(str3, new HashMap<>()).getOrDefault(str, null);
      }
   }
}
