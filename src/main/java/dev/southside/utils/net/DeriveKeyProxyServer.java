package dev.southside.utils.net;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import lombok.SneakyThrows;

public class DeriveKeyProxyServer {
   public static boolean started;
   public static final HttpClient httpClient = HttpClient.newHttpClient();

   @SneakyThrows
   public static void start() throws Exception {
      if (!started) {
         started = true;
         HttpServer httpServer = HttpServer.create(new InetSocketAddress(13337), 0);
         httpServer.createContext("/third-party/heypixel/derive-key-v3", new DeriveKeyProxyServer.DeriveKeyProxyHandler());
         httpServer.setExecutor(Executors.newFixedThreadPool(2));
         httpServer.start();
      }
   }

   public static class DeriveKeyProxyHandler implements HttpHandler {
      DeriveKeyProxyHandler() {
      }

      @SneakyThrows
      @Override
      public void handle(HttpExchange httpExchange) throws IOException {
         String str = "https://dxg-on-top.hecker.lol/api/heypixel/derive-key";
         String query = httpExchange.getRequestURI().getQuery();
         String str2 = str + "?" + query;
         HttpRequest httpRequest = HttpRequest.newBuilder().uri(URI.create(str2)).GET().build();
         OutputStream responseBody = httpExchange.getResponseBody();

         try {
            HttpResponse httpResponse = DeriveKeyProxyServer.httpClient.send(httpRequest, BodyHandlers.ofString());
            byte[] bytes = ((String)httpResponse.body()).getBytes(StandardCharsets.UTF_8);
            httpExchange.sendResponseHeaders(httpResponse.statusCode(), (long)bytes.length);
            responseBody.write(bytes);
            httpExchange.close();
         } catch (InterruptedException interruptedException) {
            byte[] bytes2 = interruptedException.toString().getBytes(StandardCharsets.UTF_8);
            httpExchange.sendResponseHeaders(404, (long)bytes2.length);
            responseBody.write(bytes2);
            httpExchange.close();
         }
      }
   }
}
