package dev.southside.util.discord;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.lang.management.ManagementFactory;
import java.util.function.BiConsumer;

public class DiscordIpcClient {
   public static final Gson gson = new Gson();
   public static BiConsumer<Integer, String> errorHandler = DiscordIpcClient::printError;
   public static DiscordIpcConnection pipe;
   public static Runnable onReady;
   public static boolean ready;
   public static JsonObject pendingActivity;
   public static DiscordUser user;

   public static boolean connect(Runnable runnable) {
      pipe = DiscordIpcConnection.openConnection(DiscordIpcClient::handlePayload);
      if (pipe == null) {
         return false;
      } else {
         onReady = runnable;
         JsonObject jsonObject = new JsonObject();
         jsonObject.addProperty("v", 1);
         jsonObject.addProperty("client_id", Long.toString(1407245483277287544L));
         pipe.send(DiscordOpcode.Handshake, jsonObject);
         return true;
      }
   }

   public static void pushActivity() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("pid", getProcessId());
      jsonObject.add("activity", pendingActivity);
      JsonObject jsonObject2 = new JsonObject();
      jsonObject2.addProperty("cmd", "SET_ACTIVITY");
      jsonObject2.add("args", jsonObject);
      pipe.send(DiscordOpcode.Frame, jsonObject2);
      pendingActivity = null;
   }

   public static void handlePayload(DiscordPayload discordPayload) {
      if (discordPayload.opcode() == DiscordOpcode.Close) {
         if (errorHandler != null) {
            errorHandler.accept(discordPayload.jsonObject().get("code").getAsInt(), discordPayload.jsonObject().get("message").getAsString());
         }

         disconnect();
      } else if (discordPayload.opcode() == DiscordOpcode.Frame) {
         if (discordPayload.jsonObject().has("evt") && discordPayload.jsonObject().get("evt").getAsString().equals("ERROR")) {
            JsonObject asJsonObject = discordPayload.jsonObject().getAsJsonObject("data");
            if (errorHandler != null) {
               errorHandler.accept(asJsonObject.get("code").getAsInt(), asJsonObject.get("message").getAsString());
            }
         } else if (discordPayload.jsonObject().has("cmd") && discordPayload.jsonObject().get("cmd").getAsString().equals("DISPATCH")) {
            ready = true;
            user = gson.fromJson(discordPayload.jsonObject().getAsJsonObject("data").getAsJsonObject("user"), DiscordUser.class);
            if (onReady != null) {
               onReady.run();
            }

            if (pendingActivity != null) {
               pushActivity();
            }
         }
      }
   }

   public static void printError(int n, String str) {
      System.err.println("Discord IPC error " + n + " with message: " + str);
   }

   public static boolean isConnected() {
      boolean flag;
      if (pipe != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static void disconnect() {
      if (pipe != null) {
         pipe.close();
         pipe = null;
         onReady = null;
         ready = false;
         pendingActivity = null;
         user = null;
      }
   }

   public static DiscordUser getUser() {
      return user;
   }

   public static void setActivity(DiscordActivity discordActivity) {
      if (pipe != null) {
         pendingActivity = discordActivity.toJson();
         if (ready) {
            pushActivity();
         }
      }
   }

   public static void setErrorHandler(BiConsumer biConsumer) {
      errorHandler = biConsumer;
   }

   public static int getProcessId() {
      String name = ManagementFactory.getRuntimeMXBean().getName();
      return Integer.parseInt(name.substring(0, name.indexOf(64)));
   }
}
