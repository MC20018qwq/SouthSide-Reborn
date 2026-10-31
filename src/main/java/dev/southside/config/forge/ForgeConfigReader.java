package dev.southside.config.forge;

import dev.southside.config.ConfigFieldName;
import dev.southside.config.ConfigSource;
import dev.southside.config.IniConfigSource;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ForgeConfigReader implements ConfigSource {
   public final String filePath;
   public final boolean fileExists;
   public HashMap<String, HashMap<String, Object>> values;
   public final Pattern pattern = Pattern.compile("S:(?<name>\\S+)=(?<value>\\S+)");
   public final Pattern intPattern = Pattern.compile("I:(?<name>\\S+)=(?<value>\\S+)");
   public final Pattern doublePattern = Pattern.compile("D:(?<name>\\S+)=(?<value>\\S+)");
   public final Pattern booleanPattern = Pattern.compile("B:(?<name>\\S+)=(?<value>\\S+)");
   public final Pattern listPattern = Pattern.compile("S:(?<name>\\S+)\\s<");
   public final Pattern sectionPattern = Pattern.compile("(?<name>\\S+)\\s\\Q{");

   public ForgeConfigReader(String str) {
      this.filePath = str;
      this.fileExists = new File(str).exists();
   }

   @NotNull
   public String stripQuotes(@NotNull String str) {
      return str.contains("\"") ? str.replaceAll("\"", "").replaceAll(" ", "") : str;
   }

   @Nullable
   @Override
   public Object readFieldValue(Field field, @NotNull short s, @Nullable String str, @Nullable String str2, String str3) {
      int[] intValueArrayForge = IniConfigSource.getIntValueArrayForge();
      if (!this.fileExists) {
         return null;
      } else {
         if (this.values == null) {
            this.stripQuotes();
         }

         if (field.isAnnotationPresent(ConfigFieldName.class)) {
            ConfigFieldName annotation = field.getAnnotation(ConfigFieldName.class);
            str = annotation.key();
            str2 = annotation.description();
         }

         str = this.stripQuotes(str);
         if (str2 == null) {
            if (str3 != null) {
               str2 = this.stripQuotes(str3);
               if (s < 0) {
                  return ((HashMap)this.values).getOrDefault(str, null);
               }
            }
         } else {
            str2 = this.stripQuotes(str2);
         }

         Object obj = this.values.getOrDefault(str2, new HashMap<>());
         return ((HashMap)obj).getOrDefault(str, null);
      }
   }

   @SneakyThrows
   public void stripQuotes() {
      IniConfigSource.getIntValueArrayForge();
      if (this.values == null) {
         this.values = new HashMap<>();
      }

      try (BufferedReader bufferedReader = new BufferedReader(new FileReader(this.filePath))) {
         String str = null;

         while (true) {
            String line = bufferedReader.readLine();
            if (line == null) {
               break;
            }

            Matcher matcher = this.sectionPattern.matcher(line);
            boolean flag = matcher.find();
            if (flag) {
               String str2 = matcher.group("name");
               str = str2;
               if (!this.values.containsKey(str2)) {
                  this.values.put(str2, new HashMap<>());
               }
            }

            if (str != null) {
               if (line.contains("\"")) {
                  String str3 = line.replaceAll("\"", "");
                  String str4 = " ";
                  String str5 = str3;
                  line = str5.replaceAll(str4, "");
               }

               Matcher matcher2 = this.booleanPattern.matcher(line);
               if (matcher2.find()) {
                  this.values.get(str).put(matcher2.group("name"), Boolean.parseBoolean(matcher2.group("value")));
               } else {
                  Matcher matcher3 = this.intPattern.matcher(line);
                  if (matcher3.find()) {
                     this.values.get(str).put(matcher3.group("name"), Integer.parseInt(matcher3.group("value")));
                  } else {
                     Matcher matcher4 = this.doublePattern.matcher(line);
                     if (matcher4.find()) {
                        this.values.get(str).put(matcher4.group("name"), Double.parseDouble(matcher4.group("value")));
                     } else {
                        Matcher matcher5 = this.pattern.matcher(line.trim());
                        if (matcher5.matches()) {
                           if (line.contains(".")) {
                              try {
                                 this.values.get(str).put(matcher5.group("name"), Float.parseFloat(matcher5.group("value")));
                              } catch (Exception exception) {
                                 this.values.get(str).put(matcher5.group("name"), matcher5.group("value"));
                              }
                           }

                           this.values.get(str).put(matcher5.group("name"), matcher5.group("value"));
                        } else {
                           Matcher matcher6 = this.listPattern.matcher(line.trim());
                           if (matcher6.matches()) {
                              String str6 = matcher6.group("name");
                              ArrayList arrayList = new ArrayList();

                              while (true) {
                                 line = bufferedReader.readLine();
                                 if (line != null) {
                                    boolean flag2 = line.contains(">");
                                    if (!flag2) {
                                       arrayList.add(line.trim());
                                       continue;
                                    }
                                 }

                                 String[] strs = new String[arrayList.size()];
                                 arrayList.toArray(strs);
                                 this.values.get(str).put(str6, strs);
                                 break;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } catch (Exception exception2) {
         exception2.printStackTrace();
      }
   }
}
