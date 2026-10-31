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
   public static final NelServerLauncher bfv = new NelServerLauncher();
   public static final boolean FLAG = false;
   public static final Logger logger;
   public static final List<String> list;
   public static final List<String> list2;
   public final ExecutorService executorService = Executors.newWorkStealingPool();
   public CompletableFuture<RelayServer.RelayConnection> completableFuture = new CompletableFuture<>();
   public boolean flag = false;
   public Process process;
   public Path path;
   public RelayServer aiv;
   public volatile RelayServer.RelayConnection aiv2;
   public static String string = "nN24c";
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

   public Future bfv6() {
      return this.executorService.submit(this::bfw2);
   }

   public RelayServer.RelayConnection bfv() {
      if (this.aiv2 != null && this.aiv2.isSocketConnected()) {
         return this.aiv2;
      } else {
         if (this.aiv == null) {
            this.aiv = new RelayServer(35234);
            this.aiv.start();
         }

         while (this.aiv.connections.isEmpty()) {
         }

         this.aiv2 = this.aiv.connections.getFirst();
         return this.aiv2;
      }
   }

   @Generated
   public ExecutorService bfv5() {
      return this.executorService;
   }

   public void bfw2() {
      if (this.process != null && this.process.isAlive()) {
         this.process.destroyForcibly();
      }

      if (this.aiv != null) {
         this.aiv.stop();
         this.aiv = null;
      }

      this.aiv2 = null;
      logger.info("nel process stopped;");
   }

   public static boolean bfv9(ProcessHandle processHandle) {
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

   public CompletableFuture<RelayServer.RelayConnection> bfv4() {
      return CompletableFuture.supplyAsync(this::bfv, this.executorService);
   }

   public void bfv(ProcessHandle processHandle) {
      try {
         processHandle.destroyForcibly();
         this.aiv2 = null;
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public static String bfv3() {
      return string;
   }

   static {
      String[] strs = STRING_ARRAY;
      logger = LogManager.getLogger(strs[21]);
      list = List.of(strs[16]);
      list2 = Arrays.asList(strs[11], strs[3]);
   }

   public CompletableFuture<RelayServer.RelayConnection> bfw() {
      try {
         this.bfy();
         this.completableFuture = new CompletableFuture<>();
         this.flag = false;
         this.bfv11();
      } catch (Throwable throwable) {
         logger.warn("error in restarting: ", throwable);
      }

      return this.completableFuture;
   }

   public Throwable bfv(Path path) {
      try {
         label38: {
            if (Files.exists(this.path)) {
               boolean flag = this.bfx2("/assets/nel/server/", this.path, list);
               if (!flag) {
                  break label38;
               }
            }

            this.bfx("/assets/nel/server/", this.path, list);
         }

         if (Files.exists(path)) {
            List list3 = list2;
            String str = "/assets/nel/server/plugins/";
            boolean flag2 = this.bfx2(str, path, list3);
            if (!flag2) {
               return null;
            }
         }

         List list4 = list2;
         String str2 = "/assets/nel/server/plugins/";
         this.bfx(str2, path, list4);
         return null;
      } catch (Throwable throwable) {
         return throwable;
      }
   }

   public void bfy() {
      ProcessHandle.allProcesses().filter(NelServerLauncher::bfv9).forEach(this::bfv);
      if (this.aiv != null) {
         this.aiv.stop();
         this.aiv = null;
      }
   }

   public boolean bfv8() {
      boolean flag;
      if (!this.flag) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public void bfv11() {
      File file = Southside.DIRECTORY;
      Path path = Objects.requireNonNull(file).toPath();
      String[] strs = STRING_ARRAY;
      path = Objects.requireNonNull(path).resolve(strs[4]);
      this.path = path;
      bfv3();
      Path path2 = Objects.requireNonNull(path).resolve(strs[14]);
      long l = System.currentTimeMillis();
      MethodHandles.lookup();
      Supplier<Throwable> supplier = () -> this.bfv(path2);
      CompletableFuture completableFuture = CompletableFuture.supplyAsync(supplier);
      MethodHandles.lookup();
      Consumer<Throwable> consumer = this::bfv10;
      completableFuture = Objects.requireNonNull(completableFuture).thenAccept(consumer);
      MethodHandles.lookup();
      Runnable runnable = () -> this.bfv(l);
      Objects.requireNonNull(completableFuture).thenRun(runnable);
   }

   @Generated
   public CompletableFuture<RelayServer.RelayConnection> bfx() {
      return this.completableFuture;
   }

   @SneakyThrows
   public boolean bfx2(String str, Path path, List<String> strings) throws IOException {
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

   public static NelServerLauncher bfv2() {
      return bfv;
   }

   public void bfv7() {
      try {
         this.flag = true;
         logger.info("nel process created - pid: {}", this.process.pid());
         int n = this.process.waitFor();
         this.flag = false;
         logger.info("nel process exit code: {}", n);
      } catch (Throwable throwable) {
      }
   }

   public void bfv10(Throwable throwable) {
      if (throwable == null) {
         Path path = this.path.resolve("OpenNEL_Lite.exe");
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
            if (this.aiv == null) {
               logger.info("Starting NEL Server...");
               this.aiv = new RelayServer(35234);
               RelayServer aiv = this.aiv;
               aiv.start();
            }
         } catch (Exception exception) {
            logger.error("NEL Server Start Failed.", (Throwable)exception);
            return;
         }

         logger.info("尝试启动外部客户端进程: {}", path);

         try {
            this.process = new ProcessBuilder(path.toAbsolutePath().toString())
               .directory(this.path.toFile())
               .redirectInput(Redirect.INHERIT)
               .redirectOutput(Redirect.INHERIT)
               .redirectError(Redirect.INHERIT)
               .start();
            this.executorService.submit(this::bfv7);
         } catch (Throwable throwable3) {
            logger.warn("error in creating process: ", throwable3);
         }
      } else {
         logger.warn("error in initializing: ", throwable);
      }
   }

   public boolean bfw3() {
      bfv3();
      boolean flag;
      if (this.bfv8() && this.aiv2 != null && this.aiv2.isSocketConnected() && this.aiv2.isHandshakeFailed()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void bfv(long l) {
      this.completableFuture.complete(null);
      logger.info("nel initialized: {}ms.", System.currentTimeMillis() - l);
   }

   @SneakyThrows
   public void bfx(String str, Path path, List<String> strings) throws IOException {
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

   public void bfw$p() {
      this.bfy();

      try {
         this.executorService.awaitTermination(1L, TimeUnit.MILLISECONDS);
         this.executorService.shutdownNow();
      } catch (Throwable throwable) {
      }
   }

   public static void bfv(String str) {
      string = str;
   }
}
