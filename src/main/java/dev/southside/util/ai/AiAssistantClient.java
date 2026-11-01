package dev.southside.util.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.ai.DeepSeekChatClient;
import dev.southside.util.path.PathFinder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

public class AiAssistantClient {
   public static String apiKey;
   public static String systemPrompt;
   public static CloseableHttpClient closeableHttpClient;
   public static List<AiAssistantClient.AiChatMessage> history = new ArrayList<>();
   public static final int INT_VALUE = 10;
   public static final long[] encryptedIntConstants = new long[]{5744423884503129731L, -5182334552402354365L, -2497953827179142780L};
   public static final Integer[] decodedIntConstants = new Integer[3];
   public static final Map<Object, Object[]> cipherCache = new HashMap<>(13);

   public static void handleAction(JsonObject jsonObject) {
      String str = jsonObject.has("action") ? jsonObject.get("action").getAsString() : "";

      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      ClientPlayerEntity player = minecraftClient.player;
      if (player != null) {
         switch (str) {
            case "chat":
               String asString = jsonObject.get("message").getAsString();
               minecraftClient.execute(() -> sendChatMessage(minecraftClient, asString));
               break;
            case "move":
               String asString2 = jsonObject.get("direction").getAsString();
               double asDouble = jsonObject.get("distance").getAsDouble();
               minecraftClient.execute(() -> movePlayerByDirection(player, asString2, asDouble));
               break;
            default:
               minecraftClient.execute(() -> sendUnknownActionMessage(player, jsonObject));
         }
      }
   }

   public static void sendUnknownActionMessage(ClientPlayerEntity clientPlayerEntity, JsonObject jsonObject) {
      clientPlayerEntity.sendMessage(Text.of("[AI-Unknown Action] " + jsonObject.toString()), false);
   }

   public static void sendChatMessage(MinecraftClient minecraftClient, String str) {
      minecraftClient.getNetworkHandler().sendChatMessage(str);
   }

   public static void movePlayer(ClientPlayerEntity clientPlayerEntity, String str, double d) {
      double x = clientPlayerEntity.getX();
      double z = clientPlayerEntity.getZ();
      clientPlayerEntity.getYaw();
      String lowerCase = str.toLowerCase();
      switch (lowerCase) {
         case "north":
            z -= d;
            break;
         case "south":
            z += d;
            break;
         case "east":
            x += d;
            break;
         case "west":
            x -= d;
      }

      PathFinder.cia$k(new BlockPos((int)x, (int)clientPlayerEntity.getY(), (int)z));
      clientPlayerEntity.sendMessage(Text.of("[AI] Moved " + d + " blocks " + str), false);
   }

   public static void initialize(String str, String str2) {
      apiKey = str;
      systemPrompt = str2;
      closeableHttpClient = HttpClients.createDefault();
      history.clear();
   }

   public static void movePlayerByDirection(ClientPlayerEntity clientPlayerEntity, String str, double d) {
      movePlayer(clientPlayerEntity, str, d);
   }

   public static String requestChatCompletion(long l, String str) {
      long l2 = 51491481885582L ^ l;
      if (closeableHttpClient == null) {
         throw new IllegalStateException("GPT API not initialized. Call initialize() first.");
      } else {
         try {
            HttpPost httpPost = new HttpPost("https://api.openai.com/v1/chat/completions");
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + apiKey);
            JsonArray jsonArray = new JsonArray();
            if (systemPrompt != null && !systemPrompt.isEmpty()) {
               jsonArray.add(new AiAssistantClient.AiChatMessage("system", systemPrompt).toJson());
            }

            for (AiAssistantClient.AiChatMessage aiChatMessage : history) {
               jsonArray.add(aiChatMessage.toJson());
            }

            AiAssistantClient.AiChatMessage aiChatMessage2 = new AiAssistantClient.AiChatMessage("user", str);
            jsonArray.add(aiChatMessage2.toJson());
            history.add(aiChatMessage2);
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("model", "deepseek-chat");
            jsonObject.add("messages", jsonArray);
            httpPost.setEntity(new StringEntity(jsonObject.toString(), StandardCharsets.UTF_8));
            String str2 = EntityUtils.toString(closeableHttpClient.execute(httpPost).getEntity(), StandardCharsets.UTF_8);
            JsonObject asJsonObject = JsonParser.parseString(str2).getAsJsonObject();
            if (asJsonObject.has("choices")) {
               JsonArray asJsonArray = asJsonObject.getAsJsonArray("choices");
               if (!asJsonArray.isEmpty()) {
                  JsonObject asJsonObject2 = asJsonArray.get(0).getAsJsonObject();
                  if (asJsonObject2.has("message")) {
                     JsonObject asJsonObject3 = asJsonObject2.getAsJsonObject("message");
                     String asString = asJsonObject3.get("content").getAsString();
                     AiAssistantClient.AiChatMessage aiChatMessage3 = new AiAssistantClient.AiChatMessage("assistant", asString);
                     history.add(aiChatMessage3);
                     if (history.size() > decryptInt(23936, 5140162611381364294L ^ l2)) {
                        String str3 = systemPrompt;
                        byte b;
                        if (str3 != null && !systemPrompt.isEmpty()) {
                           b = 1;
                        } else {
                           b = 0;
                        }

                        history = new ArrayList<>(history.subList(history.size() - decryptInt(1458, 4032436722276679286L ^ l2) + b, history.size()));
                     }

                     return asString.trim();
                  }
               }
            }

            boolean flag = asJsonObject.has("error");
            if (flag) {
               JsonObject asJsonObject4 = asJsonObject.getAsJsonObject("error");
               String str4 = "message";
               return "API Error: " + asJsonObject4.get(str4).getAsString();
            } else {
               return "No valid response from API";
            }
         } catch (Exception exception) {
            exception.printStackTrace();
            return "Error calling API: " + exception.getMessage();
         }
      }
   }

   public static int decryptInt(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 3257;
      if (decodedIntConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedIntConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/_T", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   public static void sendAiMessage(String str) {
      MinecraftClient.getInstance().player.sendMessage(Text.of("[AI] " + str), false);
   }

   public static void executePrompt(String str, long l) {
      long l2 = 51491481885582L ^ l;
      long l3 = l2 ^ 31096494758192L;
      DeepSeekChatClient.getConfigurables();
      String str2 = requestChatCompletion(l3, str);
      if (str2 != null && !str2.isEmpty()) {
         try {
            JsonObject asJsonObject = JsonParser.parseString(str2).getAsJsonObject();
            handleAction(asJsonObject);
         } catch (Exception exception) {
            MinecraftClient.getInstance().execute(() -> sendAiMessage(str2));
         }
      }
   }

   public static class AiChatMessage {
      public final String role;
      public final String content;

      public AiChatMessage(String str, String str2) {
         this.role = str;
         this.content = str2;
      }

      public JsonObject toJson() {
         JsonObject jsonObject = new JsonObject();
         jsonObject.addProperty("role", this.role);
         jsonObject.addProperty("content", this.content);
         return jsonObject;
      }
   }
}
