package dev.southside.utils;

import java.io.File;

public class OneConfigBootstrap {
   public static boolean initialized = false;

   public static void setInitialized(boolean flag) {
      initialized = flag;
   }

   public static void createDirectories() {
      File file = new File("./OneConfig");
      file.mkdirs();
      new File(file, "configs").mkdirs();
   }
}
