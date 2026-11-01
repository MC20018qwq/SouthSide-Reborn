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

   public static void renameProfile(String currentName, String newName) {
      try {
         File destinationDirectory = new File(profilesDirectory, newName);
         FileUtils.moveDirectory(getProfileDirectory(currentName), destinationDirectory);
         if (((String)ConfigProfile.currentProfile.getValue()).equals(currentName)) {
            ConfigProfile.currentProfile.setValue(newName);
         }

         profiles.remove(currentName);
         profiles.add(newName);
      } catch (IOException ioException) {
         logger.error("Failed to rename profile");
      }
   }

   public static void deleteProfile(String profileName) {
      if (profileName.equals(getCurrentProfile())) {
         if (profiles.size() == 1) {
            logger.error("Cannot delete only profile!");
            return;
         }

         loadProfile(profiles.stream().filter(candidateName -> isDifferentName(profileName, candidateName)).findFirst().get());
      }

      try {
         FileUtils.deleteDirectory(getProfileDirectory(profileName));
         profiles.remove(profileName);
      } catch (IOException ioException) {
         logger.error("Failed to delete profile");
      }
   }

   public static File getProfileFile(String fileName) {
      return new File(getCurrentProfileDirectory(), fileName);
   }

   public static File getCurrentProfileDirectory() {
      return getProfileDirectory(getCurrentProfile());
   }

   public static void setState(int newState) {
      state = newState;
   }

   public static boolean isDifferentName(String excludedName, String candidateName) {
      return !candidateName.equals(excludedName);
   }

   public static boolean containsProfile(String profileName) {
      return profiles.contains(profileName);
   }

   public static String getCurrentProfile() {
      if (ConfigProfile.getInstance() == null) {
         ConfigProfile.getInstance();
      }

      if (!profilesDirectory.exists() && !profilesDirectory.mkdir()) {
         logger.fatal("Could not create profiles folder");
         return null;
      } else {
         if (profiles == null) {
            String[] listedNames = profilesDirectory.list(ProfileManager::isDirectory);
            if (listedNames != null) {
               profiles = new ArrayList<>(Arrays.asList(listedNames));
            }
         }

         if (!getProfileDirectory((String)ConfigProfile.currentProfile.getValue()).exists()) {
            createProfile((String)ConfigProfile.currentProfile.getValue());
         }

         return (String)ConfigProfile.currentProfile.getValue();
      }
   }

   public static boolean isDirectory(File directory, String entryName) {
      return directory.isDirectory();
   }

   public static File getProfileDirectory(String profileName) {
      return new File(profilesDirectory, profileName);
   }

   public static void createProfile(String profileName) {
      File profileDirectory = new File(profilesDirectory, profileName);
      if (!profileDirectory.exists() && !profileDirectory.mkdir()) {
         logger.fatal("Could not create profile folder");
      } else {
         profiles.add(profileName);
      }
   }

   public static void loadProfile(String profileName) {
      ConfigReloadScheduler.scheduledSave();
      ConfigProfile.currentProfile.setValue(profileName);
      ConfigProfile.getInstance().save();
      ConfigReloadScheduler.reloadConfigs();
   }
}
