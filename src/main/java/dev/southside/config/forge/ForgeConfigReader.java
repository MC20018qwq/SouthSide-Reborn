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

   public ForgeConfigReader(String filePath) {
      this.filePath = filePath;
      this.fileExists = new File(filePath).exists();
   }

   @NotNull
   public String stripQuotes(@NotNull String text) {
      return text.contains("\"") ? text.replaceAll("\"", "").replaceAll(" ", "") : text;
   }

   @Nullable
   @Override
   public Object readFieldValue(Field field, @NotNull short guard, @Nullable String key, @Nullable String section, String fallbackSection) {
      int[] markerArray = IniConfigSource.getIntValueArrayForge();
      if (!this.fileExists) {
         return null;
      } else {
         if (this.values == null) {
            this.stripQuotes();
         }

         if (field.isAnnotationPresent(ConfigFieldName.class)) {
            ConfigFieldName fieldName = field.getAnnotation(ConfigFieldName.class);
            key = fieldName.key();
            section = fieldName.description();
         }

         key = this.stripQuotes(key);
         if (section == null) {
            if (fallbackSection != null) {
               section = this.stripQuotes(fallbackSection);
               if (guard < 0) {
                  return ((HashMap)this.values).getOrDefault(key, null);
               }
            }
         } else {
            section = this.stripQuotes(section);
         }

         Object sectionValues = this.values.getOrDefault(section, new HashMap<>());
         return ((HashMap)sectionValues).getOrDefault(key, null);
      }
   }

   @SneakyThrows
   public void stripQuotes() {
      IniConfigSource.getIntValueArrayForge();
      if (this.values == null) {
         this.values = new HashMap<>();
      }

      try (BufferedReader bufferedReader = new BufferedReader(new FileReader(this.filePath))) {
         String section = null;

         while (true) {
            String line = bufferedReader.readLine();
            if (line == null) {
               break;
            }

            Matcher sectionMatcher = this.sectionPattern.matcher(line);
            boolean sectionMatched = sectionMatcher.find();
            if (sectionMatched) {
               String matchedSection = sectionMatcher.group("name");
               section = matchedSection;
               if (!this.values.containsKey(matchedSection)) {
                  this.values.put(matchedSection, new HashMap<>());
               }
            }

            if (section != null) {
               if (line.contains("\"")) {
                  String withoutQuotes = line.replaceAll("\"", "");
                  String spacePattern = " ";
                  line = withoutQuotes.replaceAll(spacePattern, "");
               }

               Matcher booleanMatcher = this.booleanPattern.matcher(line);
               if (booleanMatcher.find()) {
                  this.values.get(section).put(booleanMatcher.group("name"), Boolean.parseBoolean(booleanMatcher.group("value")));
               } else {
                  Matcher integerMatcher = this.intPattern.matcher(line);
                  if (integerMatcher.find()) {
                     this.values.get(section).put(integerMatcher.group("name"), Integer.parseInt(integerMatcher.group("value")));
                  } else {
                     Matcher doubleMatcher = this.doublePattern.matcher(line);
                     if (doubleMatcher.find()) {
                        this.values.get(section).put(doubleMatcher.group("name"), Double.parseDouble(doubleMatcher.group("value")));
                     } else {
                        Matcher stringMatcher = this.pattern.matcher(line.trim());
                        if (stringMatcher.matches()) {
                           if (line.contains(".")) {
                              try {
                                 this.values.get(section).put(stringMatcher.group("name"), Float.parseFloat(stringMatcher.group("value")));
                              } catch (Exception exception) {
                                 this.values.get(section).put(stringMatcher.group("name"), stringMatcher.group("value"));
                              }
                           }

                           this.values.get(section).put(stringMatcher.group("name"), stringMatcher.group("value"));
                        } else {
                           Matcher listMatcher = this.listPattern.matcher(line.trim());
                           if (listMatcher.matches()) {
                              String listName = listMatcher.group("name");
                              ArrayList listValues = new ArrayList();

                              while (true) {
                                 line = bufferedReader.readLine();
                                 if (line != null) {
                                    boolean listEnd = line.contains(">");
                                    if (!listEnd) {
                                       listValues.add(line.trim());
                                       continue;
                                    }
                                 }

                                 String[] listArray = new String[listValues.size()];
                                 listValues.toArray(listArray);
                                 this.values.get(section).put(listName, listArray);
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
