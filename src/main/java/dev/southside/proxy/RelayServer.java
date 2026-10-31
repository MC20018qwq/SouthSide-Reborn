package dev.southside.proxy;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import dev.southside.data.ApiResult;
import dev.southside.data.InterceptedGame;
import dev.southside.data.ServerEndpoint;
import dev.southside.netease.NelServerLauncher;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;
import lombok.SneakyThrows;
import org.apache.logging.log4j.Logger;

public class RelayServer {
   public static final Logger logger = NelServerLauncher.logger;
   public static final Gson gson = new Gson();
   public ServerSocket serverSocket;
   public boolean running = false;
   public final int port;
   public final List<RelayServer.RelayConnection> connections = new CopyOnWriteArrayList<>();

   public void addConnection(Socket socket) {
      try {
         logger.info("New connection from: " + socket.getInetAddress());
         RelayServer.RelayConnection relayConnection = new RelayServer.RelayConnection(socket, this);
         this.connections.add(relayConnection);
      } catch (Exception exception) {
         logger.error("Failed to initialize connection", (Throwable)exception);
      }
   }

   public void acceptLoop() {
      try {
         this.serverSocket = new ServerSocket(this.port);
         logger.info("GameServer started on port " + this.port + ", waiting for .NET client...");

         while (this.running) {
            ServerSocket serverSocket = this.serverSocket;
            if (serverSocket.isClosed()) {
               break;
            }

            try {
               Socket socket = this.serverSocket.accept();
               this.addConnection(socket);
            } catch (IOException ioException) {
               if (this.running) {
                  logger.warn("Accept error: " + ioException.getMessage());
               }
            }
         }
      } catch (IOException ioException2) {
         logger.error("Could not start server on port " + this.port, (Throwable)ioException2);
      }
   }

   public RelayServer(int n) {
      this.port = n;
   }

   public void stop() {
      this.running = false;

      try {
         for (RelayServer.RelayConnection relayConnection : this.connections) {
            relayConnection.close();
         }

         this.connections.clear();
         if (this.serverSocket != null) {
            ServerSocket serverSocket = this.serverSocket;
            if (!serverSocket.isClosed()) {
               ServerSocket serverSocket2 = this.serverSocket;
               serverSocket2.close();
            }
         }

         logger.info("GameServer stopped.");
      } catch (IOException ioException) {
         logger.error("Error stopping server", (Throwable)ioException);
      }
   }

   public void start() {
      if (!this.running) {
         this.running = true;
         new Thread(this::acceptLoop, "GameServer-Acceptor").start();
      }
   }

   public static class MessageChannelImpl implements RelayProtocolClient.MessageChannel {
      public final RelayServer.RelayConnection connection;

      @Override
      public synchronized void sendLine(Object obj) {
         String str = null;
         if (obj instanceof String str2) {
            str = str2;
         } else if (obj instanceof JsonElement jsonElement) {
            str = RelayServer.gson.toJson(jsonElement);
         }

         if (str != null) {
            this.connection.printWriter.println(str);
         }
      }

      MessageChannelImpl(RelayServer.RelayConnection relayConnection) {
         this.connection = relayConnection;
      }

      @Override
      public synchronized String receiveLine(long l) {
         try {
            int n = (int)(l / -1522227220613646330L);
            byte[] emptyBuffer = this.connection.emptyBuffer;
            Socket socket = this.connection.socket;
            RelayServer.MessageFrame messageFrame = RelayServer.RelayConnection.indexOfLineBreak(socket, emptyBuffer, n);
            return messageFrame.line;
         } catch (IOException ioException) {
            return null;
         }
      }
   }

   public static class MessageFrame {
      public final String line;
      public final byte[] remainingBytes;

      MessageFrame(String str, byte[] bs) {
         this.line = str;
         this.remainingBytes = bs;
      }
   }

   public static class RelayConnection {
      public static AtomicInteger atomicInteger;
      public final int connectionId;
      public final Socket socket;
      public final PrintWriter printWriter;
      public final RelayServer server;
      public final byte[] emptyBuffer = new byte[0];
      public RelayProtocolClient protocol;
      public boolean handshakeFailed = false;
      public final List<InterceptedGame> games = new ArrayList<>();
      public static int unspecifiedGameFlag;
      public static Map map;
      public static long LONG_VALUE;

      public void shutdownGamesOnPool(List list, long l, TimeUnit timeUnit, CompletableFuture completableFuture) {
         this.protocol.shutdownGamesAsync(list, l, timeUnit).thenAccept(var3 -> this.completeShutdown(list, completableFuture, var3));
      }

      static {
         clinit$body();
      }

      public boolean isSocketConnected() {
         NelServerLauncher.bfv3();
         boolean flag;
         if (this.socket != null && !this.socket.isClosed() && this.socket.isConnected()) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }

      public void close() {
         try {
            this.handshakeFailed = false;
            if (this.printWriter != null) {
               this.printWriter.close();
            }

            if (this.socket != null) {
               boolean closed2 = this.socket.isClosed();
               if (!closed2) {
                  this.socket.close();
               }
            }

            this.server.connections.remove(this);
            RelayServer.logger.info("'{}' connection closed", this.getConnectionName());
         } catch (IOException ioException) {
            RelayServer.logger.warn("Error closing '{}': ", this.getConnectionName(), ioException);
         }
      }

      public static void afk$k() {
         unspecifiedGameFlag = 0;
      }

      public CompletableFuture<ApiResult> loginAndJoin(Object[] objs) {
         String str = (String)objs[0];
         String str2 = (String)objs[1];
         String str3 = "布吉岛";
         long l = (Long)objs[3];
         TimeUnit timeUnit = (TimeUnit)objs[4];
         CompletableFuture<ApiResult> apiResultFuture = new CompletableFuture<>();
         NelServerLauncher.bfv2().bfv5().submit(() -> this.joinGameAndRecord(str, str2, apiResultFuture, str3, l, timeUnit));
         return apiResultFuture;
      }

      public String getConnectionName() {
         return "nel-conn-" + this.connectionId;
      }

      public static int getConnectFailDelayMillis() {
         int defaultGameFlags = getDefaultGameFlags();
         return defaultGameFlags == 0 ? 50 : 0;
      }

      public static int indexOfLineBreak(byte[] bs) {
         for (int i = 0; i < bs.length; i++) {
            if (bs[i] == 10) {
               return i;
            }
         }

         return -1;
      }

      public static boolean matchesIdentifier(String str, InterceptedGame interceptedGame) {
         return interceptedGame.getGuid().equals(str);
      }

      public void completeJoinDeduped(CompletableFuture completableFuture, String str, String str2, ApiResult apiResult) {
         completableFuture.complete(apiResult);
         if (apiResult.getValue() != null) {
            this.games.add(new InterceptedGame(str, str2, ((ServerEndpoint)apiResult.getValue()).getAddress(), ((ServerEndpoint)apiResult.getValue()).getGuid()));
         }
      }

      @Generated
      public boolean isHandshakeFailed() {
         return this.handshakeFailed;
      }

      public static int getDefaultGameFlags() {
         return unspecifiedGameFlag;
      }

      @SneakyThrows
      public static RelayServer.MessageFrame indexOfLineBreak(Socket socket, byte[] bs, int n) throws IOException {
         InputStream inputStream = socket.getInputStream();
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         byteArrayOutputStream.write(bs);
         long l = System.currentTimeMillis() + (long)n * 1000L;

         while (System.currentTimeMillis() < l) {
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            int n2 = indexOfLineBreak(byteArray);
            if (n2 >= 0) {
               String str = new String(byteArray, 0, n2, StandardCharsets.UTF_8);
               byte[] bs2 = Arrays.copyOfRange(byteArray, n2 + 1, byteArray.length);
               return new RelayServer.MessageFrame(str, bs2);
            }

            long l2 = l - System.currentTimeMillis();
            if (l2 <= 0L) {
               break;
            }

            try {
               byte[] bs3 = new byte[4096];
               int n3 = inputStream.read(bs3);
               if (n3 < 0) {
                  return new RelayServer.MessageFrame(null, new byte[0]);
               }

               byteArrayOutputStream.write(bs3, 0, n3);
            } catch (SocketTimeoutException socketTimeoutException) {
            }
         }

         return new RelayServer.MessageFrame(null, byteArrayOutputStream.toByteArray());
      }

      public CompletableFuture<String> skipHandshake(String str, String str2, TimeUnit timeUnit) {
         return this.protocol.handshakeAsync(str, str2, timeUnit).thenApply(this::normalizeHandshakeResult);
      }

      public void joinGameAndRecord(String str, String str2, CompletableFuture completableFuture, String str3, long l, TimeUnit timeUnit) {
         InterceptedGame interceptedGame = new InterceptedGame(str, str2, null, null);
         if (this.games.contains(interceptedGame)) {
            InterceptedGame interceptedGame2 = this.games.get(this.games.indexOf(interceptedGame));
            completableFuture.complete(new ApiResult<>(null, new ServerEndpoint(interceptedGame2.getAddress(), interceptedGame2.getGuid())));
         } else {
            this.protocol.joinGameAsync(str, str2, str3, l, timeUnit).thenAccept(var4x -> this.completeJoinDeduped(completableFuture, str, str2, var4x));
         }
      }

      public void completeShutdown(List<String> strings, CompletableFuture completableFuture, ApiResult apiResult) {
         if (apiResult.getError() == null) {
            for (String str : strings) {
               this.games.removeIf(var1x -> matchesIdentifier(str, var1x));
            }
         }

         completableFuture.complete(apiResult);
      }

      public String normalizeHandshakeResult(String str) {
         if (str != null) {
            return (String)str;
         } else {
            this.handshakeFailed = true;
            return null;
         }
      }

      @SneakyThrows
      public RelayConnection(Socket socket, RelayServer relayServer) throws IOException {
         this.connectionId = atomicInteger.getAndIncrement();
         this.socket = socket;
         this.server = relayServer;
         this.socket.setSoTimeout(0);
         this.printWriter = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
         this.protocol = new RelayProtocolClient(NelServerLauncher.bfv2().bfv5(), new RelayServer.MessageChannelImpl(this));
      }

      public CompletableFuture<ApiResult> shutdownGamesAsync(List list, TimeUnit timeUnit) {
         CompletableFuture<ApiResult> apiResultFuture = new CompletableFuture<>();
         NelServerLauncher.bfv2().bfv5().submit(() -> this.shutdownGamesOnPool(list, 5L, timeUnit, apiResultFuture));
         return apiResultFuture;
      }

      private static void clinit$body() {
         afk$k();
         map = new HashMap(13);
         LONG_VALUE = 1000L;
         atomicInteger = new AtomicInteger(0);
      }
   }
}
