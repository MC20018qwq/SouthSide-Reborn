package cc.polyfrost.oneconfig.config.migration;

import cc.polyfrost.oneconfig.config.core.OneColor;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.NotNull;

public class VigilanceMigrator implements Migrator {
   public static final Pattern sectionPattern = Pattern.compile("\\[\"?(?<category>[^.\\[\\]\"]+)\"?(\\.\"?(?<subcategory>[^.\\[\\]\"]+)\"?)?]");
   public static final Pattern booleanPattern = Pattern.compile("\"?(?<name>[^\\s\"]+)\"? = (?<value>true|false)");
   public static final Pattern numberPattern = Pattern.compile("\"?(?<name>[^\\s\"]+)\"? = (?<value>[\\d.]+)");
   public static final Pattern stringPattern = Pattern.compile("\"?(?<name>[^\\s\"]+)\"? = \"(?<value>.+)\"");
   public static final Pattern colorPattern = Pattern.compile("\"?(?<name>[^\\s\"]+)\"? = \"(?<value>(\\d{1,3},){3}\\d{1,3})\"");
   public final String filePath;
   public HashMap<String, HashMap<String, HashMap<String, Object>>> valuesByCategory = null;
   public final boolean fileExists;

   public VigilanceMigrator(String filePath) {
      this.filePath = filePath;
      this.fileExists = new File(filePath).exists();
   }

   @NotNull
   public String normalizeKey(@NotNull String key) {
      return key.toLowerCase().replace(" ", "_");
   }

   public void parseFile() {
      if (this.valuesByCategory == null) {
         this.valuesByCategory = new HashMap<>();
      }

      try (BufferedReader bufferedReader = new BufferedReader(new FileReader(this.filePath))) {
         String category = null;
         String subcategory = null;

         String line;
         while ((line = bufferedReader.readLine()) != null) {
            Matcher sectionMatcher = sectionPattern.matcher(line);
            if (sectionMatcher.find()) {
               category = sectionMatcher.group("category");
               subcategory = sectionMatcher.group("subcategory");
               if (!this.valuesByCategory.containsKey(category)) {
                  this.valuesByCategory.put(category, new HashMap<>());
               }

               if (!this.valuesByCategory.get(category).containsKey(subcategory)) {
                  this.valuesByCategory.get(category).put(subcategory, new HashMap<>());
               }
            } else if (category != null) {
               HashMap<String, Object> sectionValues = this.valuesByCategory.get(category).get(subcategory);
               Matcher booleanMatcher = booleanPattern.matcher(line);
               if (booleanMatcher.find()) {
                  sectionValues.put(booleanMatcher.group("name"), Boolean.parseBoolean(booleanMatcher.group("value")));
               } else {
                  Matcher numberMatcher = numberPattern.matcher(line);
                  if (numberMatcher.find()) {
                     String numberText = numberMatcher.group("value");
                     if (numberText.contains(".")) {
                        sectionValues.put(numberMatcher.group("name"), Float.parseFloat(numberText));
                     } else {
                        sectionValues.put(numberMatcher.group("name"), Integer.parseInt(numberText));
                     }
                  } else {
                     Matcher colorMatcher = colorPattern.matcher(line);
                     if (colorMatcher.find()) {
                        String[] channelTexts = colorMatcher.group("value").split(",");
                        int[] channels = new int[4];

                        for (int channelIndex = 0; channelIndex < 4; channelIndex++) {
                           channels[channelIndex] = Integer.parseInt(channelTexts[channelIndex]);
                        }

                        sectionValues.put(colorMatcher.group("name"), new OneColor(channels[0], channels[1], channels[2], channels[3]));
                     }

                     Matcher stringMatcher = stringPattern.matcher(line);
                     if (stringMatcher.find()) {
                        sectionValues.put(stringMatcher.group("name"), stringMatcher.group("value"));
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
   public Object getValue(Field field, @NotNull String name, @NotNull String category, String subcategory) {
      if (!this.fileExists) {
         return null;
      } else {
         if (this.valuesByCategory == null) {
            this.parseFile();
         }

         if (field.isAnnotationPresent(VigilanceName.class)) {
            VigilanceName migrationName = field.getAnnotation(VigilanceName.class);
            name = migrationName.name();
            category = migrationName.category();
            subcategory = migrationName.subcategory();
         }

         name = this.normalizeKey(name);
         category = this.normalizeKey(category);
         subcategory = this.normalizeKey(subcategory);
         return this.valuesByCategory.getOrDefault(category, new HashMap<>()).getOrDefault(subcategory, new HashMap<>()).getOrDefault(name, null);
      }
   }
}
