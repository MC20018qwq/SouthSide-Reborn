package dev.southside.module.impl.client;

import cc.polyfrost.oneconfig.config.options.impl.Button;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.Southside;
import dev.southside.event.events.GameJoinPostEvent;
import dev.southside.event.events.SetScreenEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class Account extends Module {
   private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(15)).followRedirects(HttpClient.Redirect.NORMAL).build();
   private static final SecureRandom RANDOM = new SecureRandom();
   private static final String NONCE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
   private static final String SIGNING_PREFIX = "69eup3qrvihqwryjbgoxfnow4pxdp7nfdfq9zws92kb5ub9dxtk14rjm2tt89ecq2jqnxdvsldyuw7mutebmt9x4s6m5p2c9h8huoygvqf5u2468f1mycdwysho8k1o1";

   public final Switch debug = new Switch("debug", false);
   public final Switch autoGetWhenDisconnected = new Switch("AutoGetWhenDisconnected", false);
   public final Button fetchAccountButton = new Button("豁免账号", "获取", "不保证账号质量。", 2, this::onFetchButtonPressed);

   private final AtomicBoolean fetching = new AtomicBoolean();
   private boolean autoFetchTriggered;
   private UUID lastPlayerId;

   public Account() {
      super(Category.Client, "Account", "妈妈我不要哈维哈");
   }

   @Override
   public void queueConfigReload() {
      super.queueConfigReload();
      Southside.INSTANCE.getEventBus().subscribe(this);
   }

   @Override
   public void onEnable() {
      setEnabled(false);
      Southside.INSTANCE.getEventBus().subscribe(this);
   }

   @EventHandler
   public void onGameJoin(GameJoinPostEvent event) {
      autoFetchTriggered = false;
      if (mc.player != null) {
         lastPlayerId = mc.player.getUuid();
      }
   }

   @EventHandler
   public void onSetScreen(SetScreenEvent event) {
      if (autoGetWhenDisconnected.getValue() && !autoFetchTriggered && event.screen instanceof DisconnectedScreen) {
         autoFetchTriggered = true;
         Notification.show("Powered BY FreeCookie", "检测到断开，正在自动获取账号...", Notification.NotificationType.INFO);
         startFetch();
      }
   }

   private void onFetchButtonPressed() {
      Notification.show("FreeCookie", "正在获取...", Notification.NotificationType.INFO);
      debugMessage("正在发送请求...");
      startFetch();
   }

   private void startFetch() {
      if (fetching.get()) {
         return;
      }
      String username = resolveUsername();
      if (username == null) {
         notifyFailure("没有玩家信息");
         return;
      }
      if (!fetching.compareAndSet(false, true)) {
         return;
      }
      Thread worker = new Thread(() -> fetchAccount(username), "Account-Fetch-Thread");
      worker.setDaemon(true);
      worker.setPriority(Thread.MIN_PRIORITY);
      worker.start();
   }

   private String resolveUsername() {
      if (mc.player != null) {
         lastPlayerId = mc.player.getUuid();
      }
      if (lastPlayerId == null) {
         return null;
      }
      String playerId = lastPlayerId.toString();
      for (OnlineUser user : UserUUIDList.onlineUsers) {
         if (user != null && user.getUuids() != null && user.getUuids().contains(playerId) && user.getUsername() != null) {
            return user.getUsername();
         }
      }
      return "";
   }

   private void fetchAccount(String username) {
      try {
         String token = generateToken(username);
         String url = "https://freecookies.fisproxy.org/api/v2/freecookie/heypassed?token=" + encodeQueryValue(token) + "&ircuser=" + encodeQueryValue(username);
         HttpRequest request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(30)).header("User-Agent", "Minecraft-Southside-Client").GET().build();
         HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
         mc.execute(() -> {
            fetching.set(false);
            handleResponse(response.statusCode(), response.body());
         });
      } catch (InterruptedException exception) {
         Thread.currentThread().interrupt();
         finishFailure("未知错误");
      } catch (Exception exception) {
         debugMessage("异常信息: " + exception.getClass().getSimpleName());
         finishFailure("未知错误");
      }
   }

   private static String generateToken(String username) throws NoSuchAlgorithmException {
      String timestamp = Long.toString(System.currentTimeMillis() / 1000L - 10L);
      StringBuilder nonceBuilder = new StringBuilder(32);
      for (int index = 0; index < 32; index++) {
         nonceBuilder.append(NONCE_ALPHABET.charAt(RANDOM.nextInt(NONCE_ALPHABET.length())));
      }
      String nonce = nonceBuilder.toString();
      String timestampHash = digestHex("SHA-256", timestamp + nonce + username, Charset.forName("UTF-8"));
      long checkDigit = Long.parseLong(timestampHash.substring(0, 8), 16) % 10L;
      String signedTimestamp = timestamp.substring(0, timestamp.length() - 1) + checkDigit;
      String signature = digestHex("SHA-256", SIGNING_PREFIX + signedTimestamp + nonce + username, Charset.forName("UTF-8"));
      String payload = signedTimestamp + ":" + nonce + ":" + username + ":" + signature;
      return Base64.getEncoder().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
   }

   private static String digestHex(String algorithm, String value, Charset charset) throws NoSuchAlgorithmException {
      return HexFormat.of().formatHex(MessageDigest.getInstance(algorithm).digest(value.getBytes(charset)));
   }

   private void handleResponse(int statusCode, String body) {
      debugMessage("HTTP响应: " + statusCode);
      JsonObject response;
      try {
         response = JsonParser.parseString(body).getAsJsonObject();
      } catch (RuntimeException exception) {
         debugMessage("JSON解析失败: " + exception.getClass().getSimpleName());
         notifyFailure("服务器错误: " + statusCode);
         return;
      }

      try {
         if (!response.has("code")) {
            notifyFailure("响应缺少code字段");
            return;
         }
         int code = response.get("code").getAsInt();
         debugMessage("响应code: " + code);
         if (code != 0) {
            String message = response.has("msg") && !response.get("msg").isJsonNull()
               ? response.get("msg").getAsString() : "未知错误 (code=" + code + ")";
            notifyFailure(message);
            return;
         }
         if (!response.has("account") || response.get("account").isJsonNull()
            || !response.has("password") || response.get("password").isJsonNull()) {
            notifyFailure("响应缺少账号或密码字段");
            return;
         }
         onCredentialsReceived(new AccountCredentials(response.get("account").getAsString(), response.get("password").getAsString()));
      } catch (RuntimeException exception) {
         debugMessage("异常信息: " + exception.getClass().getSimpleName());
         notifyFailure("未知错误");
      }
   }

   private void finishFailure(String message) {
      mc.execute(() -> {
         fetching.set(false);
         notifyFailure(message);
      });
   }

   private static void notifyFailure(String message) {
      Notification.show("FreeCookie", message, Notification.NotificationType.INFO);
   }

   private void debugMessage(String message) {
      mc.execute(() -> {
         if (debug.getValue() && mc.player != null) {
            sendChatInfo(message);
         }
      });
   }

   private void onCredentialsReceived(AccountCredentials credentials) {
      String url = "https://freecookies.fisproxy.org/heypassed.html#" + encodeQueryValue(credentials.account()) + ":" + encodeQueryValue(credentials.password());
      sendChatInfo("浏览器打开此链接查看您获取的账号: " + url);
      if (openUrl(url)) {
         Notification.show("FreeCookie", "获取成功！请检查浏览器。", Notification.NotificationType.INFO);
      } else {
         Notification.show("FreeCookie", "复制账号失败", Notification.NotificationType.INFO);
      }
   }

   private boolean openUrl(String url) {
      URI uri = URI.create(url);
      try {
         if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(uri);
            return true;
         }
      } catch (Exception exception) {
         debugMessage("系统命令打开URL失败: " + exception.getClass().getSimpleName());
      }

      try {
         String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
         if (os.contains("win")) {
            new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", uri.toString()).start();
         } else if (os.contains("mac")) {
            new ProcessBuilder("open", uri.toString()).start();
         } else {
            new ProcessBuilder("xdg-open", uri.toString()).start();
         }
         return true;
      } catch (Exception exception) {
         debugMessage("Desktop打开URL也失败: " + exception.getClass().getSimpleName());
         return false;
      }
   }

   private static String encodeQueryValue(String value) {
      return URLEncoder.encode(value, StandardCharsets.UTF_8);
   }

   private record AccountCredentials(String account, String password) {
   }
}
