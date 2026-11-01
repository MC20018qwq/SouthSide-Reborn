package dev.southside.utils.net;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import dev.southside.utils.crypto.ApiTokenGenerator;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import lombok.AllArgsConstructor;
import lombok.Getter;

public class FreeCookieApiClient {
   public static final HttpClient httpClient = HttpClient.newHttpClient();
   public static final Gson gson = new GsonBuilder().create();

   public static FreeCookieCredentials fetchAccount() throws IOException, InterruptedException {
      String token = ApiTokenGenerator.generateToken();
      System.out.println("token" + token);
      String requestUrl = "https://freecookie.studio/api/v2/freecookie/heypassed?token=" + token;
      HttpRequest request = HttpRequest.newBuilder().uri(URI.create(requestUrl)).GET().build();
      HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
      if (response.statusCode() != 200) {
         throw new IOException("请求失败: " + response.statusCode());
      }

      String responseBody = response.body();
      System.out.println("JSON数据: " + responseBody);
      FreeCookieApiResponse accountResponse = gson.fromJson(responseBody, FreeCookieApiResponse.class);
      if (accountResponse.getCode() != 0) {
         throw new IOException("API返回错误码: " + accountResponse.getCode());
      }
      return new FreeCookieCredentials(accountResponse.getAccount(), accountResponse.getPassword(), accountResponse.getCookie());
   }

   public static void main(String[] args) throws IOException, InterruptedException {
      System.out.println(fetchAccount());
   }

   @Getter
   public static class FreeCookieApiResponse {
      @SerializedName("code")
      public int code;
      @SerializedName("account")
      public String account;
      @SerializedName("password")
      public String password;
      @SerializedName("cookie")
      public String cookie;
   }

   @Getter
   @AllArgsConstructor
   public static class FreeCookieCredentials {
      public final String account;
      public final String password;
      public final String cookie;
   }
}
