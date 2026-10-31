package dev.southside.proxy;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import dev.southside.data.ApiResult;
import dev.southside.data.RemoteAccount;
import dev.southside.data.ServerEndpoint;
import dev.southside.data.ServerRole;
import dev.southside.netease.NelServerLauncher;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import lombok.Generated;

public class RelayProtocolClient {
   public final ExecutorService executorService;
   public final RelayProtocolClient.MessageChannel channel;
   public static final String[] STRING_ARRAY = new String[]{
      "message",
      "{\"ping\":\"ok\"}",
      "\"}",
      "items",
      "serverId",
      "4399 login failed: null response",
      "Success_login",
      "selected_account",
      "identifiers",
      "null response",
      "shutdown_ack",
      "accounts",
      "null response",
      "idk",
      "no accounts",
      "delete_account",
      "unknown error",
      "server_roles_error",
      "未知ID",
      "type handshake failed",
      "channels_updated",
      "not login",
      "sessionId",
      "\",\"version\":\"",
      "server_roles",
      "login_4399_error",
      "password",
      "captcha",
      "type",
      "entityId",
      "join_game",
      "create_role_named",
      "type",
      "id",
      "Cookie login failed: null response",
      "no accounts",
      "identifiers",
      "error json",
      "role",
      "新角色",
      "idk",
      "server_roles",
      "cookie",
      "login_error",
      "login_4399",
      "timed out",
      "status",
      "list_accounts",
      "accounts",
      "未知ID",
      "account",
      "start_error",
      "server_roles_error",
      "sessionId",
      "start_error",
      "name",
      "delete_error",
      "id",
      "error json",
      "新角色",
      "{\"ping\":\"ok\"}",
      "response -> error json",
      "channels_updated",
      "serverName",
      "captcha_required",
      "entityId",
      "guid",
      "items",
      "open_server",
      "shutdown_game",
      "ping handshake failed",
      "name",
      "{\"type\":\"noop\",\"crcSalt\":\"",
      "message",
      "select_account",
      "channel",
      "login",
      "address",
      "channel",
      "Success_login",
      "serverId",
      "timed out",
      "notlogin",
      "response -> error json"
   };

   public CompletableFuture<String> login4399Async(String str, String str2, String str3, String str4, TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.login4399(str, str2, str3, str4, timeUnit, 5L), this.executorService);
   }

   public CompletableFuture<ApiResult> listAccountsAsync(TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.listAccounts(timeUnit, 5L), this.executorService);
   }

   @Generated
   public RelayProtocolClient(ExecutorService executorService, RelayProtocolClient.MessageChannel messageChannel) {
      this.executorService = executorService;
      this.channel = messageChannel;
   }

   public CompletableFuture<String> openServerAsync(String str, TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.loginWithCookie(str, timeUnit, 5L), this.executorService);
   }

   public CompletableFuture<ApiResult> joinGameAsync(String serverId, String roleId, String serverName, long timeout, TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.joinGame(serverId, roleId, serverName, timeUnit, timeout), this.executorService);
   }

   public CompletableFuture<ApiResult> shutdownGamesAsync(List list, long l, TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.shutdownGames(list, timeUnit, l), this.executorService);
   }

   public CompletableFuture<ApiResult> openServerAsync2(String str, TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.openServer(str, timeUnit, 5L), this.executorService);
   }

   public CompletableFuture<ApiResult> deleteAccountAsync(String str, TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.deleteAccount(str, timeUnit, 5L), this.executorService);
   }

   public ApiResult shutdownGames(List<String> strings, TimeUnit timeUnit, long l) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("type", "shutdown_game");
      JsonArray jsonArray = new JsonArray();

      for (String str : strings) {
         jsonArray.add(str);
      }

      jsonObject.add("identifiers", jsonArray);
      this.channel.sendLine(jsonObject);

      for (int i = 0; i < 10; i++) {
         String str2 = this.channel.receiveLine(timeUnit.toMillis(l));
         if (str2 == null) {
            return new ApiResult("null response", null);
         }

         try {
            JsonElement jsonElement = JsonParser.parseString(str2);
            if (jsonElement.isJsonObject()) {
               JsonObject asJsonObject = jsonElement.getAsJsonObject();
               String str3;
               if (asJsonObject.has("type")) {
                  String str4 = "type";
                  str3 = asJsonObject.get(str4).getAsString();
               } else {
                  str3 = "";
               }

               if ("shutdown_ack".equals(str3)) {
                  ArrayList arrayList = new ArrayList();
                  if (asJsonObject.has("identifiers")) {
                     JsonElement jsonElement2 = asJsonObject.get("identifiers");
                     boolean jsonArray2 = jsonElement2.isJsonArray();
                     if (jsonArray2) {
                        JsonElement jsonElement3 = asJsonObject.get("identifiers");

                        for (JsonElement jsonElement4 : jsonElement3.getAsJsonArray()) {
                           if (jsonElement4.isJsonPrimitive()) {
                              boolean flag = arrayList.add(jsonElement4.getAsString());
                           }
                        }
                     }
                  }

                  return new ApiResult<>(null, arrayList);
               }

               if ("channels_updated".equals(str3)) {
                  return new ApiResult<>(null, List.of());
               }

               if ("start_error".equals(str3)) {
                  return new ApiResult(":" + asJsonObject.get("message").getAsString(), null);
               }
            }
         } catch (JsonSyntaxException jsonSyntaxException) {
            return new ApiResult("error json", null);
         }
      }

      return new ApiResult("timed out", null);
   }

   public CompletableFuture<String> selectAccountAsync(String str, TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.selectAccount(str, timeUnit, 5L), this.executorService);
   }

   public CompletableFuture<String> handshakeAsync(String str, String str2, TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.handshake(str, str2, timeUnit, 5L), this.executorService);
   }

   public ApiResult joinGame(String serverId, String roleId, String serverName, TimeUnit timeUnit, long timeout) {
      JsonObject request = new JsonObject();
      request.addProperty("type", "join_game");
      request.addProperty("serverId", serverId);
      request.addProperty("role", roleId);
      request.addProperty("serverName", serverName);
      this.channel.sendLine(request);

      for (int i = 0; i < 10; i++) {
         String responseLine = this.channel.receiveLine(timeUnit.toMillis(timeout));
         if (responseLine == null) {
            return new ApiResult("null response", null);
         }

         try {
            JsonElement jsonElement = JsonParser.parseString(responseLine);
            if (jsonElement.isJsonObject()) {
               JsonObject asJsonObject = jsonElement.getAsJsonObject();
               String str5;
               if (asJsonObject.has("type")) {
                  String str6 = "type";
                  str5 = asJsonObject.get(str6).getAsString();
               } else {
                  str5 = "";
               }

               if ("start_error".equals(str5)) {
                  return new ApiResult(":" + asJsonObject.get("message").getAsString(), null);
               }

               boolean flag = "channels_updated".equals(str5);
               if (flag) {
                  String asString = asJsonObject.get("address").getAsString();
                  String asString2 = asJsonObject.get("guid").getAsString();
                  return new ApiResult<>(null, new ServerEndpoint(asString, asString2));
               }
            }
         } catch (JsonSyntaxException jsonSyntaxException) {
            return new ApiResult("error json", null);
         }
      }

      return new ApiResult("timed out", null);
   }

   public ApiResult openServer(String str, TimeUnit timeUnit, long l) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("type", "open_server");
      jsonObject.addProperty("serverId", str);
      this.channel.sendLine(jsonObject);

      for (int i = 0; i < 10; i++) {
         String str2 = this.channel.receiveLine(timeUnit.toMillis(l));
         if (str2 == null) {
            return new ApiResult("null response", null);
         }

         try {
            JsonElement jsonElement = JsonParser.parseString(str2);
            if (jsonElement.isJsonObject()) {
               JsonObject jsonObject2;
               String str3;
               label95: {
                  jsonObject2 = jsonElement.getAsJsonObject();
                  if (jsonObject2.has("type")) {
                     JsonElement jsonElement2 = jsonObject2.get("type");
                     boolean jsonPrimitive = jsonElement2.isJsonPrimitive();
                     if (jsonPrimitive) {
                        JsonElement jsonElement3 = jsonObject2.get("type");
                        str3 = jsonElement3.getAsString();
                        break label95;
                     }
                  }

                  str3 = "";
               }

               if ("server_roles".equals(str3)) {
                  ArrayList arrayList = new ArrayList();
                  if (jsonObject2.has("items")) {
                     JsonElement jsonElement4 = jsonObject2.get("items");
                     boolean jsonArray = jsonElement4.isJsonArray();
                     if (jsonArray) {
                        JsonElement jsonElement5 = jsonObject2.get("items");

                        for (JsonElement jsonElement6 : jsonElement5.getAsJsonArray()) {
                           if (jsonElement6.isJsonObject()) {
                              JsonObject asJsonObject = jsonElement6.getAsJsonObject();
                              String str4;
                              if (asJsonObject.has("id")) {
                                 String str5 = "id";
                                 str4 = asJsonObject.get(str5).getAsString();
                              } else {
                                 String[] strs = STRING_ARRAY;
                                 str4 = strs[49];
                              }

                              String str6;
                              if (asJsonObject.has("name")) {
                                 String str7 = "name";
                                 str6 = asJsonObject.get(str7).getAsString();
                              } else {
                                 String[] strs2 = STRING_ARRAY;
                                 str6 = strs2[39];
                              }

                              arrayList.add(new ServerRole(str4, str6));
                           }
                        }
                     }
                  }

                  return new ApiResult<>(null, arrayList);
               }

               if ("server_roles_error".equals(str3)) {
                  return new ApiResult(jsonObject2.get("message").getAsString(), null);
               }
            }
         } catch (JsonSyntaxException jsonSyntaxException) {
            return new ApiResult("error json", null);
         }
      }

      return new ApiResult("idk", null);
   }

   public String loginWithCookie(String str, TimeUnit timeUnit, long l) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("type", "login");
      jsonObject.addProperty("cookie", str);
      this.channel.sendLine(jsonObject);

      for (int i = 0; i < 10; i++) {
         String str2 = this.channel.receiveLine(timeUnit.toMillis(l));
         if (str2 == null) {
            return "Cookie login failed: null response";
         }

         try {
            JsonElement jsonElement = JsonParser.parseString(str2);
            if (jsonElement.isJsonObject()) {
               JsonObject jsonObject2;
               String str3;
               label53: {
                  jsonObject2 = jsonElement.getAsJsonObject();
                  if (jsonObject2.has("type")) {
                     JsonElement jsonElement2 = jsonObject2.get("type");
                     boolean jsonPrimitive = jsonElement2.isJsonPrimitive();
                     if (jsonPrimitive) {
                        JsonElement jsonElement3 = jsonObject2.get("type");
                        str3 = jsonElement3.getAsString();
                        break label53;
                     }
                  }

                  str3 = "";
               }

               if ("Success_login".equals(str3)) {
                  return null;
               }

               boolean flag = "login_error".equals(str3);
               if (flag) {
                  return ":" + jsonObject2.get("message").getAsString();
               }
            }
         } catch (JsonSyntaxException jsonSyntaxException) {
            return "response -> error json";
         }
      }

      return "no accounts";
   }

   public String login4399(String str, String str2, String str3, String str4, TimeUnit timeUnit, long l) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("type", "login_4399");
      jsonObject.addProperty("account", str);
      jsonObject.addProperty("password", str2);
      if (str3 != null) {
         jsonObject.addProperty("sessionId", str3);
      }

      if (str4 != null) {
         jsonObject.addProperty("captcha", str4);
      }

      this.channel.sendLine(jsonObject);

      for (int i = 0; i < 10; i++) {
         String str5 = this.channel.receiveLine(timeUnit.toMillis(l));
         if (str5 == null) {
            return "4399 login failed: null response";
         }

         try {
            JsonElement jsonElement = JsonParser.parseString(str5);
            if (jsonElement.isJsonObject()) {
               JsonObject jsonObject2;
               String str6;
               label90: {
                  jsonObject2 = jsonElement.getAsJsonObject();
                  if (jsonObject2.has("type")) {
                     JsonElement jsonElement2 = jsonObject2.get("type");
                     boolean jsonPrimitive = jsonElement2.isJsonPrimitive();
                     if (jsonPrimitive) {
                        JsonElement jsonElement3 = jsonObject2.get("type");
                        str6 = jsonElement3.getAsString();
                        break label90;
                     }
                  }

                  str6 = "";
               }

               if ("Success_login".equals(str6)) {
                  return null;
               }

               if ("captcha_required".equals(str6)) {
                  boolean flag = jsonObject2.has("sessionId");
                  if (flag) {
                     JsonElement jsonElement4 = jsonObject2.get("sessionId");
                     boolean jsonPrimitive2 = jsonElement4.isJsonPrimitive();
                     if (jsonPrimitive2) {
                        JsonElement jsonElement5 = jsonObject2.get("sessionId");
                        String asString = jsonElement5.getAsString();
                        return "@" + asString;
                     }
                  }

                  String str7 = "";
                  return "@" + str7;
               }

               boolean flag2 = "login_4399_error".equals(str6);
               if (flag2) {
                  return ":" + jsonObject2.get("message").getAsString();
               }
            }
         } catch (JsonSyntaxException jsonSyntaxException) {
            return "response -> error json";
         }
      }

      return "no accounts";
   }

   public ApiResult deleteAccount(String str, TimeUnit timeUnit, long l) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("type", "delete_account");
      jsonObject.addProperty("entityId", str);
      this.channel.sendLine(jsonObject);

      for (int i = 0; i < 10; i++) {
         String str2 = this.channel.receiveLine(timeUnit.toMillis(l));
         if (str2 == null) {
            return new ApiResult("null response", null);
         }

         try {
            JsonElement jsonElement = JsonParser.parseString(str2);
            if (jsonElement.isJsonObject()) {
               JsonObject asJsonObject = jsonElement.getAsJsonObject();
               String str3;
               if (asJsonObject.has("type")) {
                  String str4 = "type";
                  str3 = asJsonObject.get(str4).getAsString();
               } else {
                  str3 = "";
               }

               if ("delete_error".equals(str3)) {
                  String str5 = "message";
                  String str6;
                  if (asJsonObject.has(str5)) {
                     String str7 = "message";
                     str6 = asJsonObject.get(str7).getAsString();
                  } else {
                     String[] strs = STRING_ARRAY;
                     str6 = strs[16];
                  }

                  return new ApiResult(str6, null);
               }

               if ("accounts".equals(str3)) {
                  ArrayList arrayList = new ArrayList();
                  if (asJsonObject.has("items")) {
                     JsonElement jsonElement2 = asJsonObject.get("items");
                     boolean jsonArray = jsonElement2.isJsonArray();
                     if (jsonArray) {
                        JsonElement jsonElement3 = asJsonObject.get("items");

                        for (JsonElement jsonElement4 : jsonElement3.getAsJsonArray()) {
                           if (jsonElement4.isJsonObject()) {
                              JsonObject asJsonObject2 = jsonElement4.getAsJsonObject();
                              String str8;
                              if (asJsonObject2.has("entityId")) {
                                 String str9 = "entityId";
                                 str8 = asJsonObject2.get(str9).getAsString();
                              } else {
                                 str8 = "";
                              }

                              String str10;
                              if (asJsonObject2.has("channel")) {
                                 String str11 = "channel";
                                 str10 = asJsonObject2.get(str11).getAsString();
                              } else {
                                 str10 = "";
                              }

                              arrayList.add(new RemoteAccount(str8, str10, ""));
                           }
                        }
                     }
                  }

                  return new ApiResult<>(null, arrayList);
               }
            }
         } catch (JsonSyntaxException jsonSyntaxException) {
            return new ApiResult("error json", null);
         }
      }

      return new ApiResult("timed out", null);
   }

   public String selectAccount(String str, TimeUnit timeUnit, long l) {
      NelServerLauncher.getStateMarker();
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("type", "select_account");
      jsonObject.addProperty("entityId", str);
      this.channel.sendLine(jsonObject);

      for (int i = 0; i < 10; i++) {
         String str2 = this.channel.receiveLine(timeUnit.toMillis(l));

         try {
            JsonElement jsonElement = JsonParser.parseString(str2);
            if (jsonElement.isJsonObject()) {
               JsonObject asJsonObject = jsonElement.getAsJsonObject();
               String str3;
               if (asJsonObject.has("type")) {
                  String str4 = "type";
                  str3 = asJsonObject.get(str4).getAsString();
               } else {
                  str3 = "";
               }

               if ("notlogin".equals(str3)) {
                  return "not login";
               }

               if ("selected_account".equals(str3)) {
                  return null;
               }
            }
         } catch (JsonSyntaxException jsonSyntaxException) {
            return "error json";
         }
      }

      return null;
   }

   public CompletableFuture<ApiResult> createRoleAsync(String str, String str2, TimeUnit timeUnit) {
      return CompletableFuture.supplyAsync(() -> this.createRole(str, str2, timeUnit, 10L), this.executorService);
   }

   public ApiResult createRole(String str, String str2, TimeUnit timeUnit, long l) {
      JsonObject jsonObject = new JsonObject();
      NelServerLauncher.getStateMarker();
      jsonObject.addProperty("type", "create_role_named");
      jsonObject.addProperty("serverId", str);
      jsonObject.addProperty("name", str2);
      this.channel.sendLine(jsonObject);

      for (int i = 0; i < 10; i++) {
         String str3 = this.channel.receiveLine(timeUnit.toMillis(l));
         if (str3 == null) {
            return new ApiResult("null response", null);
         }

         try {
            JsonElement jsonElement = JsonParser.parseString(str3);
            if (jsonElement.isJsonObject()) {
               JsonObject jsonObject2;
               String str4;
               label95: {
                  jsonObject2 = jsonElement.getAsJsonObject();
                  if (jsonObject2.has("type")) {
                     JsonElement jsonElement2 = jsonObject2.get("type");
                     boolean jsonPrimitive = jsonElement2.isJsonPrimitive();
                     if (jsonPrimitive) {
                        JsonElement jsonElement3 = jsonObject2.get("type");
                        str4 = jsonElement3.getAsString();
                        break label95;
                     }
                  }

                  str4 = "";
               }

               if ("server_roles".equals(str4)) {
                  ArrayList arrayList = new ArrayList();
                  if (jsonObject2.has("items")) {
                     JsonElement jsonElement4 = jsonObject2.get("items");
                     boolean jsonArray = jsonElement4.isJsonArray();
                     if (jsonArray) {
                        JsonElement jsonElement5 = jsonObject2.get("items");

                        for (JsonElement jsonElement6 : jsonElement5.getAsJsonArray()) {
                           if (jsonElement6.isJsonObject()) {
                              JsonObject asJsonObject = jsonElement6.getAsJsonObject();
                              String str5;
                              if (asJsonObject.has("id")) {
                                 String str6 = "id";
                                 str5 = asJsonObject.get(str6).getAsString();
                              } else {
                                 String[] strs = STRING_ARRAY;
                                 str5 = strs[18];
                              }

                              String str7;
                              if (asJsonObject.has("name")) {
                                 String str8 = "name";
                                 str7 = asJsonObject.get(str8).getAsString();
                              } else {
                                 String[] strs2 = STRING_ARRAY;
                                 str7 = strs2[59];
                              }

                              arrayList.add(new ServerRole(str5, str7));
                           }
                        }
                     }
                  }

                  return new ApiResult<>(null, arrayList);
               }

               if ("server_roles_error".equals(str4)) {
                  return new ApiResult(jsonObject2.get("message").getAsString(), null);
               }
            }
         } catch (JsonSyntaxException jsonSyntaxException) {
            return new ApiResult("error json", null);
         }
      }

      return new ApiResult("idk", null);
   }

   public ApiResult listAccounts(TimeUnit timeUnit, long l) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("type", "list_accounts");
      this.channel.sendLine(jsonObject);

      for (int i = 0; i < 10; i++) {
         String str = this.channel.receiveLine(timeUnit.toMillis(l));
         if (str == null) {
            return new ApiResult("null response", null);
         }

         try {
            JsonElement jsonElement = JsonParser.parseString(str);
            if (jsonElement.isJsonObject()) {
               JsonObject asJsonObject = jsonElement.getAsJsonObject();
               String str2;
               if (asJsonObject.has("type")) {
                  String str3 = "type";
                  str2 = asJsonObject.get(str3).getAsString();
               } else {
                  str2 = "";
               }

               if ("accounts".equals(str2)) {
                  ArrayList arrayList = new ArrayList();
                  if (asJsonObject.has("items")) {
                     JsonElement jsonElement2 = asJsonObject.get("items");
                     boolean jsonArray = jsonElement2.isJsonArray();
                     if (jsonArray) {
                        JsonElement jsonElement3 = asJsonObject.get("items");

                        for (JsonElement jsonElement4 : jsonElement3.getAsJsonArray()) {
                           if (jsonElement4.isJsonObject()) {
                              JsonObject asJsonObject2 = jsonElement4.getAsJsonObject();
                              arrayList.add(
                                 new RemoteAccount(asJsonObject2.get("entityId").getAsString(), asJsonObject2.get("channel").getAsString(), asJsonObject2.get("status").getAsString())
                              );
                           }
                        }
                     }
                  }

                  return new ApiResult<>(null, arrayList);
               }
            }
         } catch (JsonSyntaxException jsonSyntaxException) {
            return new ApiResult("error json", null);
         }
      }

      return new ApiResult("idk", null);
   }

   public String handshake(String str, String str2, TimeUnit timeUnit, long l) {
      String str3 = "{\"type\":\"noop\",\"crcSalt\":\"" + str + "\",\"version\":\"" + str2 + "\"}";
      this.channel.sendLine("{\"ping\":\"ok\"}");
      NelServerLauncher.getStateMarker();
      String str4 = this.channel.receiveLine(timeUnit.toMillis(l));
      if ("{\"ping\":\"ok\"}".equals(str4)) {
         this.channel.sendLine(str3);
         String str5 = this.channel.receiveLine(timeUnit.toMillis(l));
         return str3.equals(str5) ? null : "type handshake failed";
      } else {
         return "ping handshake failed";
      }
   }

   public interface MessageChannel {
      String receiveLine(long l);

      void sendLine(Object obj);
   }
}
