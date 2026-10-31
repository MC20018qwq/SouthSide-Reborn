package dev.southside.util.net;

import java.awt.Desktop;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;

public final class HttpUtil {
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   static {
      clinit$body();
   }

   public static void openRickRollLink() {
      String str = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";

      try {
         Desktop.getDesktop().browse(URI.create(str));
      } catch (IOException ioException) {
      }
   }

   @SneakyThrows
   public static boolean downloadFile(Object[] objs) {
      String str = (String)objs[0];
      File file = (File)objs[1];
      String str2 = "OneConfig/1.0.0";
      int n = (Integer)objs[3];
      boolean flag = (Boolean)objs[4];
      str = str.replace(" ", "%20");

      try {
         try (
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            BufferedInputStream bufferedInputStream = new BufferedInputStream(openConnection(str, str2, n, flag));
         ) {
            IOUtils.copy(bufferedInputStream, fileOutputStream);
         }

         return true;
      } catch (Exception exception) {
         exception.printStackTrace();
         return false;
      }
   }

   @SneakyThrows
   public static InputStream openConnection(String str, String str2, int n, boolean flag) throws IOException {
      HttpURLConnection httpURLConnection = (HttpURLConnection)new URL(str).openConnection();
      httpURLConnection.setRequestMethod("GET");
      httpURLConnection.setUseCaches(flag);
      httpURLConnection.addRequestProperty("User-Agent", str2);
      httpURLConnection.setReadTimeout(n);
      httpURLConnection.setConnectTimeout(n);
      httpURLConnection.setDoOutput(true);
      return httpURLConnection.getInputStream();
   }

   @SneakyThrows
   public static String readString(Object[] objs) {
      String str = (String)objs[0];
      String str2 = "OneConfig/1.0.0";
      int n = (Integer)objs[2];
      boolean flag = (Boolean)objs[3];

      try {
         String str3;
         try (InputStreamReader inputStreamReader = new InputStreamReader(openConnection(str, str2, n, flag), StandardCharsets.UTF_8)) {
            str3 = IOUtils.toString(inputStreamReader);
         }

         return str3;
      } catch (Exception exception) {
         exception.printStackTrace();
         return null;
      }
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{-8880539668453088845L, -4158471064825533724L};
      INTEGER_ARRAY = new Integer[2];
   }
}
