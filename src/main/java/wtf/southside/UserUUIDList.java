package wtf.southside;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.Southside;
import dev.southside.data.TextComponent;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.util.MinecraftInstance;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;

public class UserUUIDList implements MinecraftInstance {
   public static CopyOnWriteArraySet<OnlineUser> copyOnWriteArraySet;
   private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
   public static ConcurrentLinkedQueue<TextComponent> concurrentLinkedQueue;
   private static final long LONG_VALUE = 10186758518273L;
   private static long[] LONG_VALUE_ARRAY;
   private static Long[] LONG_ARRAY;
   private static Map<Object, Object[]> decoderCache;

   public static void parseOnlineUserList(String json) {
      try {
         JsonArray asJsonArray = JsonParser.parseString(json).getAsJsonArray();
         copyOnWriteArraySet.clear();

         for (JsonElement jsonElement : asJsonArray) {
            JsonObject asJsonObject = jsonElement.getAsJsonObject();
            String asString = asJsonObject.get("name").getAsString();
            boolean asBoolean = asJsonObject.get("pvp").getAsBoolean();
            JsonArray asJsonArray2 = asJsonObject.get("uuids").getAsJsonArray();
            OnlineUser onlineUser = new OnlineUser(asString, asBoolean, new ArrayList<>());

            for (JsonElement jsonElement2 : asJsonArray2) {
               String asString2 = jsonElement2.getAsString();
               onlineUser.N().add(asString2);
            }

            copyOnWriteArraySet.add(onlineUser);
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public static void enqueueChatMessage(String msg) {
      try {
         concurrentLinkedQueue.offer(TextComponent.fromJson(JsonParser.parseString(msg).getAsJsonObject()));
      } catch (Throwable throwable) {
         throwable.printStackTrace();
      }
   }

   public static void U() {
      Southside.INSTANCE.scheduler.scheduleAtFixedRate(UserUUIDList::lambda$startSyncUUID$1, 10L, 3L, TimeUnit.SECONDS);
   }

   private static void lambda$startSyncUUID$1() {
      try {
         if (client != null && client.player != null && client.world != null) {
            AtomicBoolean atomicBoolean = new AtomicBoolean(false);
            String str = client.player.getUuid().toString();
            copyOnWriteArraySet.forEach(var2x -> {
               if (var2x.N().contains(str)) {
                  atomicBoolean.set(true);
               }
            });
            if (!atomicBoolean.get()) {
               WebsocketClient.P.updateLocalPresence(str, ClientSettings.ircAllowPvp.getValue());
            }
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   static {
      clinit$body();
   }

   public static void setStringTable(String[] strs) {
   }

   @SneakyThrows
   private static void clinit$body() {
      setStringTable(null);
      decoderCache = new HashMap<>(13);
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(30686943079680L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      long[] ls = new long[2];
      int n2 = 0;
      String str = "-\u0016\u009b&92\fO7îV\u0086\u000b©þ¼";
      int n3 = str.length();
      byte b2 = 0;

      do {
         int n4 = b2;
         b2 += 8;
         byte[] bytes = str.substring(n4, b2).getBytes("ISO-8859-1");
         n4 = n2++;
         long l = ((long)bytes[0] & 255L) << 56
            | ((long)bytes[1] & 255L) << 48
            | ((long)bytes[2] & 255L) << 40
            | ((long)bytes[3] & 255L) << 32
            | ((long)bytes[4] & 255L) << 24
            | ((long)bytes[5] & 255L) << 16
            | ((long)bytes[6] & 255L) << 8
            | (long)bytes[7] & 255L;
         byte b3 = -1;
         long l2 = l;
         int n5 = n4;
         byte[] bs3 = instance.doFinal(
            new byte[]{
               (byte)((int)(l2 >>> 56)),
               (byte)((int)(l2 >>> 48)),
               (byte)((int)(l2 >>> 40)),
               (byte)((int)(l2 >>> 32)),
               (byte)((int)(l2 >>> 24)),
               (byte)((int)(l2 >>> 16)),
               (byte)((int)(l2 >>> 8)),
               (byte)((int)l2)
            }
         );
         long l3 = ((long)bs3[0] & 255L) << 56
            | ((long)bs3[1] & 255L) << 48
            | ((long)bs3[2] & 255L) << 40
            | ((long)bs3[3] & 255L) << 32
            | ((long)bs3[4] & 255L) << 24
            | ((long)bs3[5] & 255L) << 16
            | ((long)bs3[6] & 255L) << 8
            | (long)bs3[7] & 255L;
         ls[n5] = l3;
      } while (b2 < n3);

      LONG_VALUE_ARRAY = ls;
      LONG_ARRAY = new Long[2];
      copyOnWriteArraySet = new CopyOnWriteArraySet<>();
      concurrentLinkedQueue = new ConcurrentLinkedQueue<>();
   }
}
