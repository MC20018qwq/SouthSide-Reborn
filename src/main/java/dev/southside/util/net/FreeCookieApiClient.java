package dev.southside.util.net;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import dev.southside.util.crypto.ApiTokenGenerator;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import lombok.Generated;
import lombok.SneakyThrows;

public class FreeCookieApiClient {
   public static final HttpClient httpClient = HttpClient.newHttpClient();
   public static final Gson gson = new GsonBuilder().create();
   public static int[] intValueArray = new int[3];

   @SneakyThrows
   public static FreeCookieApiClient.FreeCookieCredentials fetchAccount() throws IOException, InterruptedException {
      String str = ApiTokenGenerator.generateToken();
      System.out.println("token" + str);
      String str2 = "https://freecookie.studio/api/v2/freecookie/heypassed?token=" + str;
      HttpRequest httpRequest = HttpRequest.newBuilder().uri(URI.create(str2)).GET().build();
      HttpResponse httpResponse = httpClient.send(httpRequest, BodyHandlers.ofString());
      if (httpResponse.statusCode() != 200) {
         throw new IOException("请求失败: " + httpResponse.statusCode());
      } else {
         String str3 = (String)httpResponse.body();
         System.out.println("JSON数据: " + str3);
         FreeCookieApiClient.FreeCookieApiResponse freeCookieApiResponse = gson.fromJson(str3, FreeCookieApiClient.FreeCookieApiResponse.class);
         if (freeCookieApiResponse.getCode() != 0) {
            throw new IOException("API返回错误码: " + freeCookieApiResponse.getCode());
         } else {
            return new FreeCookieApiClient.FreeCookieCredentials(freeCookieApiResponse.getAccount(), freeCookieApiResponse.getPassword(), freeCookieApiResponse.getCookie());
         }
      }
   }

   @SneakyThrows
   public static void main(String[] strs) throws IOException, InterruptedException {
      System.out.println(fetchAccount());
   }

   public static int[] getSharedIntArray() {
      return intValueArray;
   }

   public static class FreeCookieApiResponse {
      @SerializedName("code")
      public int code;
      @SerializedName("account")
      public String account;
      @SerializedName("password")
      public String password;
      @SerializedName("cookie")
      public String cookie;

      @Generated
      public int getCode() {
         return this.code;
      }

      @Generated
      public String getCookie() {
         return this.cookie;
      }

      @Generated
      public String getPassword() {
         return this.password;
      }

      @Generated
      public String getAccount() {
         return this.account;
      }
   }

   public static class FreeCookieCredentials {
      public final String account;
      public final String password;
      public final String cookie;

      @Generated
      public String getPassword() {
         return this.password;
      }

      @Generated
      public String getCookie() {
         return this.cookie;
      }

      @Generated
      public String getAccount() {
         return this.account;
      }

      public FreeCookieCredentials(String str, String str2, String str3) {
         this.account = str;
         this.password = str2;
         this.cookie = str3;
      }
   }
}
