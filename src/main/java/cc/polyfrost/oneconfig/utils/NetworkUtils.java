package cc.polyfrost.oneconfig.utils;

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
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;

public final class NetworkUtils {


   public static void openRickRollLink() {
      String str = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";

      try {
         Desktop.getDesktop().browse(URI.create(str));
      } catch (IOException ioException) {
      }
   }

   @SneakyThrows
   public static boolean downloadFile(String url, File destination, int timeoutMillis, boolean useCaches) {
      String userAgent = "OneConfig/1.0.0";
      url = url.replace(" ", "%20");

      try {
         try (
            FileOutputStream fileOutputStream = new FileOutputStream(destination);
            BufferedInputStream bufferedInputStream = new BufferedInputStream(openConnection(url, userAgent, timeoutMillis, useCaches));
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
   public static InputStream openConnection(String url, String userAgent, int timeoutMillis, boolean useCaches) throws IOException {
      HttpURLConnection connection = (HttpURLConnection)new URL(url).openConnection();
      connection.setRequestMethod("GET");
      connection.setUseCaches(useCaches);
      connection.addRequestProperty("User-Agent", userAgent);
      connection.setReadTimeout(timeoutMillis);
      connection.setConnectTimeout(timeoutMillis);
      connection.setDoOutput(true);
      return connection.getInputStream();
   }

   @SneakyThrows
   public static String readString(String url, int timeoutMillis, boolean useCaches) {
      String userAgent = "OneConfig/1.0.0";

      try {
         String responseBody;
         try (InputStreamReader inputStreamReader = new InputStreamReader(openConnection(url, userAgent, timeoutMillis, useCaches), StandardCharsets.UTF_8)) {
            responseBody = IOUtils.toString(inputStreamReader);
         }

         return responseBody;
      } catch (Exception exception) {
         exception.printStackTrace();
         return null;
      }
   }

}
