package dev.southside.config;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ProfileManager {
   public static final Logger logger = LogManager.getLogger("OneConfig Profiles");
   public static final File profilesDirectory = new File("Southside/configs");
   public static ArrayList<String> profiles;
   public static int state = 0;

   public static List getProfileNames() {
      return new ArrayList<>(profiles);
   }

   public static void renameProfile(String str, String str2) {
      try {
         File file = new File(profilesDirectory, str2);
         FileUtils.moveDirectory(getProfileDirectory(str), file);
         if (((String)ConfigProfile.currentProfile.getValue()).equals(str)) {
            ConfigProfile.currentProfile.setValue(str2);
         }

         profiles.remove(str);
         profiles.add(str2);
      } catch (IOException ioException) {
         logger.error("Failed to rename profile");
      }
   }

   public static void deleteProfile(String str) {
      if (str.equals(getCurrentProfile())) {
         if (profiles.size() == 1) {
            logger.error("Cannot delete only profile!");
            return;
         }

         loadProfile(profiles.stream().filter(var1x -> isDifferentName(str, var1x)).findFirst().get());
      }

      try {
         FileUtils.deleteDirectory(getProfileDirectory(str));
         profiles.remove(str);
      } catch (IOException ioException) {
         logger.error("Failed to delete profile");
      }
   }

   public static File getProfileFile(String str) {
      return new File(getCurrentProfileDirectory(), str);
   }

   public static File getCurrentProfileDirectory() {
      return getProfileDirectory(getCurrentProfile());
   }

   public static void setState(int n) {
      state = n;
   }

   public static boolean isDifferentName(String str, String str2) {
      boolean flag;
      if (!str2.equals(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean containsProfile(String str) {
      return profiles.contains(str);
   }

   public static String getCurrentProfile() {
      long l = 0L;
      l = 131315392614432L ^ l;
      long l2 = l ^ 4204540337737L;
      if (ConfigProfile.getInstance() == null) {
         ConfigProfile.getInstance();
      }

      if (!profilesDirectory.exists() && !profilesDirectory.mkdir()) {
         logger.fatal("Could not create profiles folder");
         return null;
      } else {
         if (profiles == null) {
            String[] strs = profilesDirectory.list(ProfileManager::isDirectory);
            if (strs != null) {
               profiles = new ArrayList<>(Arrays.asList(strs));
            }
         }

         if (!getProfileDirectory((String)ConfigProfile.currentProfile.getValue()).exists()) {
            createProfile(l2, (String)ConfigProfile.currentProfile.getValue());
         }

         return (String)ConfigProfile.currentProfile.getValue();
      }
   }

   public static boolean isDirectory(File file, String str) {
      return file.isDirectory();
   }

   public static File getProfileDirectory(String str) {
      return new File(profilesDirectory, str);
   }

   public static void createProfile(long l, String str) {
      File file = new File(profilesDirectory, str);
      if (!file.exists() && !file.mkdir()) {
         logger.fatal("Could not create profile folder");
      } else {
         profiles.add(str);
      }
   }

   public static void loadProfile(String str) {
      ConfigReloadScheduler.scheduledSave();
      ConfigProfile.currentProfile.setValue(str);
      ConfigProfile.getInstance().save();
      ConfigReloadScheduler.reloadConfigs();
   }
}
