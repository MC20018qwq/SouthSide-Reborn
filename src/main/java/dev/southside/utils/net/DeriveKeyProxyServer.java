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

public class DeriveKeyProxyServer {
   public static boolean started;
   public static final HttpClient httpClient = HttpClient.newHttpClient();

   public static void start() throws Exception {
      if (started) {
         return;
      }
      started = true;
      HttpServer server = HttpServer.create(new InetSocketAddress(13337), 0);
      server.createContext("/third-party/heypixel/derive-key-v3", new DeriveKeyProxyHandler());
      server.setExecutor(Executors.newFixedThreadPool(2));
      server.start();
   }

   public static class DeriveKeyProxyHandler implements HttpHandler {
      DeriveKeyProxyHandler() {
      }

      @Override
      public void handle(HttpExchange exchange) throws IOException {
         String endpoint = "https://dxg-on-top.hecker.lol/api/heypixel/derive-key";
         String query = exchange.getRequestURI().getQuery();
         String requestUrl = endpoint + "?" + query;
         HttpRequest request = HttpRequest.newBuilder().uri(URI.create(requestUrl)).GET().build();
         OutputStream responseBody = exchange.getResponseBody();

         try {
            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
            byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(response.statusCode(), (long)body.length);
            responseBody.write(body);
            exchange.close();
         } catch (InterruptedException exception) {
            byte[] errorBody = exception.toString().getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(404, (long)errorBody.length);
            responseBody.write(errorBody);
            exchange.close();
         }
      }
   }
}
