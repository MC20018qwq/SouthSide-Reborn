package dev.southside.netease;

import dev.southside.Southside;
import dev.southside.proxy.RelayServer;
import dev.southside.util.net.DeriveKeyProxyServer;
import dev.southside.util.render.FontAssetLoader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ProcessBuilder.Redirect;
import java.lang.ProcessHandle.Info;
import java.lang.invoke.MethodHandles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.Generated;
import lombok.SneakyThrows;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NelServerLauncher {
   public static final NelServerLauncher INSTANCE = new NelServerLauncher();
   public static final boolean FLAG = false;
   public static final Logger logger;
   public static final List<String> SERVER_FILES;
   public static final List<String> PLUGIN_FILES;
   public final ExecutorService executorService = Executors.newWorkStealingPool();
   public CompletableFuture<RelayServer.RelayConnection> initializationFuture = new CompletableFuture<>();
   public boolean processRunning = false;
   public Process process;
   public Path runtimeDirectory;
   public RelayServer relayServer;
   public volatile RelayServer.RelayConnection relayConnection;
   public static String stateMarker = "nN24c";
   public static final String[] STRING_ARRAY = new String[]{
      "/assets/nel/server/plugins/",
      "。请检查 Mod JAR 文件结构。",
      "/assets/nel/server/plugins/",
      "HeypixelProtocol.UG",
      "nel",
      "/assets/nel/server/",
      "Starting NEL Server...",
      "error in creating process: ",
      "error in initializing: ",
      "error in restarting: ",
      "/assets/nel/server/",
      "Base1200.UG",
      "nel process created - pid: {}",
      "无法在 Mod 资源中找到文件: ",
      "plugins",
      "OpenNEL_Lite.exe",
      "OpenNEL_Lite.exe",
      "nel process stopped;",
      "nel_server_runtime",
      "。请检查 Mod JAR 文件结构。",
      "资源未找到，无法提取: {}",
      "NeteaseLauncher",
      "NEL Server Start Failed.",
      "nel process exit code: {}",
      "尝试启动外部客户端进程: {}",
      "资源未找到，无法提取: {}",
      "正在创建或确保服务器运行时目录存在: {}",
      "无法在 Mod 资源中找到文件: ",
      "成功提取文件: {}",
      "Missing OpenNEL_Lite",
      "nel initialized: {}ms."
   };

   public Future stopAsync() {
      return this.executorService.submit(this::stop);
   }

   public RelayServer.RelayConnection awaitRelayConnection() {
      if (this.relayConnection != null && this.relayConnection.isSocketConnected()) {
         return this.relayConnection;
      } else {
         if (this.relayServer == null) {
            this.relayServer = new RelayServer(35234);
            this.relayServer.start();
         }

         while (this.relayServer.connections.isEmpty()) {
         }

         this.relayConnection = this.relayServer.connections.getFirst();
         return this.relayConnection;
      }
   }

   @Generated
   public ExecutorService getExecutorService() {
      return this.executorService;
   }

   public void stop() {
      if (this.process != null && this.process.isAlive()) {
         this.process.destroyForcibly();
      }

      if (this.relayServer != null) {
         this.relayServer.stop();
         this.relayServer = null;
      }

      this.relayConnection = null;
      logger.info("nel process stopped;");
   }

   public static boolean isNelProcess(ProcessHandle processHandle) {
      if (!processHandle.isAlive()) {
         return false;
      } else {
         Info info = processHandle.info();
         Optional optional = info.command();
         if (optional.isPresent()) {
            String str = (String)optional.get();
            return str.endsWith("OpenNEL_Lite.exe");
         } else {
            return false;
         }
      }
   }

   public CompletableFuture<RelayServer.RelayConnection> awaitRelayConnectionAsync() {
      return CompletableFuture.supplyAsync(this::awaitRelayConnection, this.executorService);
   }

   public void terminateProcess(ProcessHandle processHandle) {
      try {
         processHandle.destroyForcibly();
         this.relayConnection = null;
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public static String getStateMarker() {
      return stateMarker;
   }

   static {
      String[] strs = STRING_ARRAY;
      logger = LogManager.getLogger(strs[21]);
      SERVER_FILES = List.of(strs[16]);
      PLUGIN_FILES = Arrays.asList(strs[11], strs[3]);
   }

   public CompletableFuture<RelayServer.RelayConnection> restart() {
      try {
         this.stopAllNelProcesses();
         this.initializationFuture = new CompletableFuture<>();
         this.processRunning = false;
         this.initializeRuntimeAsync();
      } catch (Throwable throwable) {
         logger.warn("error in restarting: ", throwable);
      }

      return this.initializationFuture;
   }

   public Throwable prepareRuntimeFiles(Path path) {
      try {
         label38: {
            if (Files.exists(this.runtimeDirectory)) {
               boolean flag = this.resourcesDiffer("/assets/nel/server/", this.runtimeDirectory, SERVER_FILES);
               if (!flag) {
                  break label38;
               }
            }

            this.extractResources("/assets/nel/server/", this.runtimeDirectory, SERVER_FILES);
         }

         if (Files.exists(path)) {
            List list3 = PLUGIN_FILES;
            String str = "/assets/nel/server/plugins/";
            boolean flag2 = this.resourcesDiffer(str, path, list3);
            if (!flag2) {
               return null;
            }
         }

         List list4 = PLUGIN_FILES;
         String str2 = "/assets/nel/server/plugins/";
         this.extractResources(str2, path, list4);
         return null;
      } catch (Throwable throwable) {
         return throwable;
      }
   }

   public void stopAllNelProcesses() {
      ProcessHandle.allProcesses().filter(NelServerLauncher::isNelProcess).forEach(this::terminateProcess);
      if (this.relayServer != null) {
         this.relayServer.stop();
         this.relayServer = null;
      }
   }

   public boolean isProcessRunning() {
      return (this.processRunning);
   }

   public void initializeRuntimeAsync() {
      File file = Southside.DIRECTORY;
      Path path = Objects.requireNonNull(file).toPath();
      String[] strs = STRING_ARRAY;
      path = Objects.requireNonNull(path).resolve(strs[4]);
      this.runtimeDirectory = path;
      getStateMarker();
      Path path2 = Objects.requireNonNull(path).resolve(strs[14]);
      long l = System.currentTimeMillis();
      MethodHandles.lookup();
      Supplier<Throwable> supplier = () -> this.prepareRuntimeFiles(path2);
      CompletableFuture completableFuture = CompletableFuture.supplyAsync(supplier);
      MethodHandles.lookup();
      Consumer<Throwable> consumer = this::launchAfterInitialization;
      completableFuture = Objects.requireNonNull(completableFuture).thenAccept(consumer);
      MethodHandles.lookup();
      Runnable runnable = () -> this.completeInitialization(l);
      Objects.requireNonNull(completableFuture).thenRun(runnable);
   }

   @Generated
   public CompletableFuture<RelayServer.RelayConnection> getInitializationFuture() {
      return this.initializationFuture;
   }

   @SneakyThrows
   public boolean resourcesDiffer(String str, Path path, List<String> strings) throws IOException {
      for (String str2 : strings) {
         String str3 = str + str2;
         Path path2 = path.resolve(str2);

         try (InputStream resourceAsStream = FontAssetLoader.class.getResourceAsStream(str3)) {
            if (resourceAsStream == null) {
               logger.error("资源未找到，无法提取: {}", str3);
               throw new IOException("无法在 Mod 资源中找到文件: " + str2 + "。请检查 Mod JAR 文件结构。");
            }

            InputStream inputStream = Files.newInputStream(path2);
            if (DigestUtils.md5Hex(inputStream).equals(DigestUtils.md5Hex(resourceAsStream))) {
               inputStream.close();
               continue;
            }

            inputStream.close();
         }

         return true;
      }

      return false;
   }

   public static NelServerLauncher getInstance() {
      return INSTANCE;
   }

   public void monitorProcessExit() {
      try {
         this.processRunning = true;
         logger.info("nel process created - pid: {}", this.process.pid());
         int n = this.process.waitFor();
         this.processRunning = false;
         logger.info("nel process exit code: {}", n);
      } catch (Throwable throwable) {
      }
   }

   public void launchAfterInitialization(Throwable throwable) {
      if (throwable == null) {
         Path path = this.runtimeDirectory.resolve("OpenNEL_Lite.exe");
         if (!Files.exists(path)) {
            logger.warn("Missing OpenNEL_Lite");
            return;
         }

         try {
            DeriveKeyProxyServer.start();
         } catch (Throwable throwable2) {
            throwable2.printStackTrace();
         }

         try {
            if (this.relayServer == null) {
               logger.info("Starting NEL Server...");
               this.relayServer = new RelayServer(35234);
               RelayServer aiv = this.relayServer;
               aiv.start();
            }
         } catch (Exception exception) {
            logger.error("NEL Server Start Failed.", (Throwable)exception);
            return;
         }

         logger.info("尝试启动外部客户端进程: {}", path);

         try {
            this.process = new ProcessBuilder(path.toAbsolutePath().toString())
               .directory(this.runtimeDirectory.toFile())
               .redirectInput(Redirect.INHERIT)
               .redirectOutput(Redirect.INHERIT)
               .redirectError(Redirect.INHERIT)
               .start();
            this.executorService.submit(this::monitorProcessExit);
         } catch (Throwable throwable3) {
            logger.warn("error in creating process: ", throwable3);
         }
      } else {
         logger.warn("error in initializing: ", throwable);
      }
   }

   public boolean hasActiveHandshakeFailure() {
      getStateMarker();
      return this.isProcessRunning() && this.relayConnection != null && this.relayConnection.isSocketConnected() && this.relayConnection.isHandshakeFailed();
   }

   public void completeInitialization(long l) {
      this.initializationFuture.complete(null);
      logger.info("nel initialized: {}ms.", System.currentTimeMillis() - l);
   }

   @SneakyThrows
   public void extractResources(String str, Path path, List<String> strings) throws IOException {
      logger.info("正在创建或确保服务器运行时目录存在: {}", path);
      Files.createDirectories(path);

      for (String str2 : strings) {
         String str3 = str + str2;
         Path path2 = path.resolve(str2);

         try (InputStream resourceAsStream = FontAssetLoader.class.getResourceAsStream(str3)) {
            if (resourceAsStream == null) {
               logger.error("资源未找到，无法提取: {}", str3);
               throw new IOException("无法在 Mod 资源中找到文件: " + str2 + "。请检查 Mod JAR 文件结构。");
            }

            Files.copy(resourceAsStream, path2, StandardCopyOption.REPLACE_EXISTING);
            logger.debug("成功提取文件: {}", str2);
         }
      }
   }

   public void shutdown() {
      this.stopAllNelProcesses();

      try {
         this.executorService.awaitTermination(1L, TimeUnit.MILLISECONDS);
         this.executorService.shutdownNow();
      } catch (Throwable throwable) {
      }
   }

   public static void setStateMarker(String str) {
      stateMarker = str;
   }
}
