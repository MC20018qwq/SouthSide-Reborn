package dev.southside.module.impl.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.Event_zw;
import dev.southside.event.impl.SetScreenEvent;
import dev.southside.gui.ComponentScreen;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ButtonSetting;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import dev.southside.util.http.HttpRequestFactory;
import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import org.apache.http.HttpResponse;
import org.jetbrains.annotations.Nullable;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class Account extends Module {
   public BooleanSetting debug = new BooleanSetting("debug", false);
   public BooleanSetting autoGetWhenDisconnected = new BooleanSetting("AutoGetWhenDisconnected", false);
   public ButtonSetting buttonSetting = new ButtonSetting("豁免账号", "获取", (short)0, "不保证账号质量。", 2, 130991357, '⎃', this.getFetchRunnable());
   public boolean autoFetchTriggered = false;

   public void fetchAccountAsync(Consumer consumer, Consumer consumer2) {
      try {
         String str = "";

         try {
            label225: {
               if (Module.minecraftClient.player != null) {
                  UUID uuid = Module.minecraftClient.player.getUuid();
                  if (uuid != null) {
                     String str2 = Module.minecraftClient.player.getUuid().toString();
                     OnlineUser onlineUser = UserUUIDList.copyOnWriteArraySet.stream().filter(var1x -> matchesOnlineUser(str2, var1x)).findFirst().orElse(null);
                     if (onlineUser != null && onlineUser.getUsername() != null) {
                        String username = onlineUser.getUsername();
                        str = username;
                     }
                     break label225;
                  }
               }

               Object[] objs = new Object[]{"没有玩家信息", 98240409650106L};
               String str3 = "没有玩家信息";
               if (this.debug.getValue() && Module.minecraftClient.player != null) {
                  this.sendChatInfo(60676290860426L, str3, new Object[0]);
               }

               return;
            }
         } catch (Exception exception) {
         }

         String str4 = URLEncoder.encode(str, StandardCharsets.UTF_8);
         Object[] objs2 = new Object[]{
            "69eup3qrvihqwryjbgoxfnow4pxdp7nfdfq9zws92kb5ub9dxtk14rjm2tt89ecq2jqnxdvsldyuw7mutebmt9x4s6m5p2c9h8huoygvqf5u2468f1mycdwysho8k1o1",
            str,
            97076816889468L
         };
         Account account = this;
         String str5 = "69eup3qrvihqwryjbgoxfnow4pxdp7nfdfq9zws92kb5ub9dxtk14rjm2tt89ecq2jqnxdvsldyuw7mutebmt9x4s6m5p2c9h8huoygvqf5u2468f1mycdwysho8k1o1";
         String str6 = (String)objs2[1];

         String str7;
         label197: {
            String str8;
            try {
               long l = System.currentTimeMillis() / 1000L - 10L;
               String str9 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
               StringBuilder stringBuilder = new StringBuilder();
               SecureRandom secureRandom = new SecureRandom();

               for (int i = 0; i < 32; i++) {
                  stringBuilder.append(str9.charAt(secureRandom.nextInt(str9.length())));
               }

               String string = stringBuilder.toString();
               String str10 = String.valueOf(l);
               String str11 = str10;
               String str12 = string;
               String str13 = str6;
               String str14 = str11 + str12 + str13;
               long l2 = 6200350866400L;
               String str15 = str14;
               String str16 = str15;

               String str17;
               label173: {
                  String str18;
                  try {
                     MessageDigest instance = MessageDigest.getInstance("SHA-256");
                     byte[] bs = instance.digest(str16.getBytes("UTF-8"));
                     StringBuilder stringBuilder2 = new StringBuilder();

                     for (byte b : bs) {
                        String str19 = Integer.toHexString(255 & b);
                        if (str19.length() == 1) {
                           stringBuilder2.append('0');
                        }

                        stringBuilder2.append(str19);
                     }

                     str18 = stringBuilder2.toString();
                  } catch (Exception exception2) {
                     String message = "SHA256计算失败: " + exception2.getMessage();
                     String str20 = message;
                     if (account.debug.getValue() && Module.minecraftClient.player != null) {
                        account.sendChatInfo(60676290860426L, str20, new Object[0]);
                     }

                     str17 = "";
                     break label173;
                  }

                  str17 = str18;
               }

               int n = (int)(Long.parseLong(str17.substring(0, 8), 16) % 10L);
               String str21 = str10.substring(0, str10.length() - 1) + n;
               String str22 = "69eup3qrvihqwryjbgoxfnow4pxdp7nfdfq9zws92kb5ub9dxtk14rjm2tt89ecq2jqnxdvsldyuw7mutebmt9x4s6m5p2c9h8huoygvqf5u2468f1mycdwysho8k1o1"
                  + str21
                  + string
                  + str6;
               String str23 = str22;

               String str24;
               label188: {
                  String str25;
                  try {
                     MessageDigest instance2 = MessageDigest.getInstance("SHA-256");
                     byte[] bs2 = instance2.digest(str23.getBytes("UTF-8"));
                     StringBuilder stringBuilder3 = new StringBuilder();

                     for (byte b2 : bs2) {
                        String str26 = Integer.toHexString(255 & b2);
                        if (str26.length() == 1) {
                           stringBuilder3.append('0');
                        }

                        stringBuilder3.append(str26);
                     }

                     str25 = stringBuilder3.toString();
                  } catch (Exception exception3) {
                     String message2 = "SHA256计算失败: " + exception3.getMessage();
                     String str27 = message2;
                     if (account.debug.getValue() && Module.minecraftClient.player != null) {
                        account.sendChatInfo(60676290860426L, str27, new Object[0]);
                     }

                     str24 = "";
                     break label188;
                  }

                  str24 = str25;
               }

               String str28 = str21 + ":" + string + ":" + str6 + ":" + str24;
               str8 = Base64.getEncoder().encodeToString(str28.getBytes());
            } catch (Exception exception4) {
               String message3 = "生成Token时发生异常: " + exception4.getMessage();
               String str29 = message3;
               if (this.debug.getValue() && Module.minecraftClient.player != null) {
                  this.sendChatInfo(60676290860426L, str29, new Object[0]);
               }

               str7 = "";
               break label197;
            }

            str7 = str8;
         }

         String str30 = "生成的Token: " + str7;
         String str31 = str30;
         if (this.debug.getValue() && Module.minecraftClient.player != null) {
            this.sendChatInfo(60676290860426L, str31, new Object[0]);
         }

         String str32 = "https://freecookies.fisproxy.org/api/v2/freecookie/heypassed?token=" + str7 + "&ircuser=" + str4;
         String str33 = "请求URL: " + str32;
         str31 = str33;
         if (this.debug.getValue() && Module.minecraftClient.player != null) {
            this.sendChatInfo(60676290860426L, str31, new Object[0]);
         }

         HttpRequestFactory.createGet(str32)
            .setUserAgent("Minecraft-Southside-Client")
            .executeWithResponseMapper(var3 -> this.handleHttpResponse(consumer, consumer2, var3));
      } catch (Exception exception5) {
         this.sendChatInfo(60676290860426L, "未知错误", new Object[0]);
         String message4 = "异常信息: " + exception5.getMessage();
         String str34 = message4;
         if (this.debug.getValue() && Module.minecraftClient.player != null) {
            this.sendChatInfo(60676290860426L, str34, new Object[0]);
         }

         exception5.printStackTrace();
         String str35 = "未知错误";
         if (consumer != null) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            Runnable runnable = () -> acceptStringCallback(consumer, "未知错误");
            if (minecraftClient != null) {
               minecraftClient.execute(runnable);
            } else {
               runnable.run();
            }
         }
      }
   }

   public static void acceptStringCallback(Consumer consumer, String str) {
      consumer.accept(str);
   }

   @EventTarget
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      try {
         if (!this.autoGetWhenDisconnected.getValue()) {
            return;
         }

         if (setScreenEvent.screen instanceof DisconnectedScreen) {
            boolean autoFetchTriggered = this.autoFetchTriggered;
            if (!autoFetchTriggered) {
               this.autoFetchTriggered = true;
               Notification.NotificationType notificationType = Notification.NotificationType.INFO;
               Notification.NotificationType notificationType2 = notificationType;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  double d = Notification.notification.keepTime.getValue().doubleValue();
                  Notification.NotificationType notificationType3 = notificationType2;
                  if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                     System.currentTimeMillis();
                     EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
                     NotificationManager instance = NotificationManager.instance;
                     Notification.NotificationType notificationType4 = notificationType3;

                     instance.show("Powered BY FreeCookie", "检测到断开，正在自动获取账号...", switch (notificationType4) {
                        case INFO -> Notification.iconInfo;
                        case WARN -> Notification.iconWarn;
                        case ERROR -> Notification.iconError;
                        case ENABLED -> Notification.iconEnabled;
                        case DISABLED -> Notification.iconDisabled;
                     }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
                  }
               }

               this.getFetchRunnable().run();
            }
         }
      } catch (Exception exception) {
      }
   }

   public static boolean matchesOnlineUser(String str, OnlineUser onlineUser) {
      return onlineUser.N().contains(str);
   }

   public Object handleHttpResponse(Consumer consumer, Consumer consumer2, HttpResponse httpResponse) {
      try {
         BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpResponse.getEntity().getContent()));
         StringBuilder stringBuilder = new StringBuilder();

         while (true) {
            String line = bufferedReader.readLine();
            if (line == null) {
               bufferedReader.close();
               int statusCode = httpResponse.getStatusLine().getStatusCode();
               String str = "HTTP响应: " + statusCode;
               String str2 = str;
               if (this.debug.getValue() && Module.minecraftClient.player != null) {
                  this.sendChatInfo(60676290860426L, str2, new Object[0]);
               }

               String str3 = "原始响应: " + stringBuilder;
               str2 = str3;
               if (this.debug.getValue() && Module.minecraftClient.player != null) {
                  this.sendChatInfo(60676290860426L, str2, new Object[0]);
               }

               JsonObject jsonObject;
               try {
                  jsonObject = JsonParser.parseString(stringBuilder.toString()).getAsJsonObject();
               } catch (Exception exception) {
                  String message = "JSON解析失败: " + exception.getMessage();
                  str2 = message;
                  if (this.debug.getValue() && Module.minecraftClient.player != null) {
                     this.sendChatInfo(60676290860426L, str2, new Object[0]);
                  }

                  String str4 = "服务器错误: " + statusCode;
                  short s = 3095;
                  String str5 = str4;
                  if (consumer != null) {
                     MinecraftClient minecraftClient = MinecraftClient.getInstance();
                     Runnable runnable = () -> acceptStringCallback(consumer, str5);
                     if (minecraftClient != null) {
                        minecraftClient.execute(runnable);
                     } else {
                        runnable.run();
                     }
                  }

                  return null;
               }

               if (!jsonObject.has("code")) {
                  this.sendChatInfo(60676290860426L, "响应缺少code字段", new Object[0]);
                  String str6 = "完整响应: " + jsonObject;
                  str2 = str6;
                  if (this.debug.getValue() && Module.minecraftClient.player != null) {
                     this.sendChatInfo(60676290860426L, str2, new Object[0]);
                  }

                  String str7 = "响应缺少code字段";
                  if (consumer != null) {
                     MinecraftClient minecraftClient2 = MinecraftClient.getInstance();
                     Runnable runnable2 = () -> acceptStringCallback(consumer, "响应缺少code字段");
                     if (minecraftClient2 != null) {
                        minecraftClient2.execute(runnable2);
                     } else {
                        runnable2.run();
                     }
                  }

                  return null;
               }

               int asInt = jsonObject.get("code").getAsInt();
               String str8 = "响应code: " + asInt;
               str2 = str8;
               if (this.debug.getValue() && Module.minecraftClient.player != null) {
                  this.sendChatInfo(60676290860426L, str2, new Object[0]);
               }

               if (asInt == 0) {
                  boolean flag = jsonObject.has("account");
                  if (flag) {
                     String str9 = "password";
                     boolean flag2 = jsonObject.has(str9);
                     if (flag2) {
                        String asString = jsonObject.get("account").getAsString();
                        String asString2 = jsonObject.get("password").getAsString();
                        Account.AccountCredentials accountCredentials = new Account.AccountCredentials(asString, asString2);
                        if (consumer2 != null) {
                           MinecraftClient minecraftClient3 = MinecraftClient.getInstance();
                           Runnable runnable3 = () -> acceptCredentialsCallback(consumer2, accountCredentials);
                           if (minecraftClient3 != null) {
                              minecraftClient3.execute(runnable3);
                           } else {
                              runnable3.run();
                           }
                        }
                        break;
                     }
                  }

                  this.sendChatInfo(60676290860426L, "响应缺少账号或密码字段", new Object[0]);
                  String str10 = "完整响应: " + jsonObject;
                  str2 = str10;
                  if (this.debug.getValue() && Module.minecraftClient.player != null) {
                     this.sendChatInfo(60676290860426L, str2, new Object[0]);
                  }

                  String str11 = "响应缺少账号或密码字段";
                  if (consumer != null) {
                     MinecraftClient minecraftClient4 = MinecraftClient.getInstance();
                     Runnable runnable4 = () -> acceptStringCallback(consumer, "响应缺少账号或密码字段");
                     if (minecraftClient4 != null) {
                        minecraftClient4.execute(runnable4);
                     } else {
                        runnable4.run();
                     }
                  }

                  return null;
               } else {
                  boolean flag3 = jsonObject.has("msg");
                  String str12;
                  if (flag3) {
                     str12 = jsonObject.get("msg").getAsString();
                  } else {
                     str12 = "未知错误 (code=" + asInt + ")";
                  }

                  String str13 = str12;
                  if (consumer != null) {
                     MinecraftClient minecraftClient5 = MinecraftClient.getInstance();
                     Runnable runnable5 = () -> acceptStringCallback(consumer, str13);
                     if (minecraftClient5 != null) {
                        minecraftClient5.execute(runnable5);
                     } else {
                        runnable5.run();
                     }
                  }
                  break;
               }
            }

            stringBuilder.append(line);
         }
      } catch (Exception exception2) {
         this.sendChatInfo(60676290860426L, "未知错误", new Object[0]);
         String message2 = "异常信息: " + exception2.getMessage();
         String str14 = message2;
         if (this.debug.getValue() && Module.minecraftClient.player != null) {
            this.sendChatInfo(60676290860426L, str14, new Object[0]);
         }

         exception2.printStackTrace();
         String str15 = "未知错误";
         if (consumer != null) {
            MinecraftClient minecraftClient6 = MinecraftClient.getInstance();
            Runnable runnable6 = () -> acceptStringCallback(consumer, "未知错误");
            if (minecraftClient6 != null) {
               minecraftClient6.execute(runnable6);
            } else {
               runnable6.run();
            }
         }
      }

      return null;
   }

   public Runnable getFetchRunnable() {
      return this::onFetchButtonPressed;
   }

   public void onFetchButtonPressed() {
      Notification.NotificationType notificationType = Notification.NotificationType.INFO;
      Notification.NotificationType notificationType2 = notificationType;
      if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
         double d = Notification.notification.keepTime.getValue().doubleValue();
         Notification.NotificationType notificationType3 = notificationType2;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            System.currentTimeMillis();
            EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
            NotificationManager instance = NotificationManager.instance;
            Notification.NotificationType notificationType4 = notificationType3;

            instance.show("FreeCookie", "正在获取...", switch (notificationType4) {
               case INFO -> Notification.iconInfo;
               case WARN -> Notification.iconWarn;
               case ERROR -> Notification.iconError;
               case ENABLED -> Notification.iconEnabled;
               case DISABLED -> Notification.iconDisabled;
            }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
         }
      }

      Object[] objs = new Object[]{"正在发送请求...", 98240409650106L};
      String str = "正在发送请求...";
      if (this.debug.getValue() && Module.minecraftClient.player != null) {
         this.sendChatInfo(60676290860426L, str, new Object[0]);
      }

      this.startFetchThread(this::onCredentialsReceived, Account::notifyFreeCookie);
   }

   @Override
   public void queueConfigReload() {
      long l = 0L ^ 80285990539817L;
      super.queueConfigReload();
      Southside.INSTANCE.getEventBus().postArray(l, this);
   }

   public void startFetchThread(@Nullable Consumer<Account.AccountCredentials> consumer, @Nullable Consumer<String> consumer2) {
      new Thread(() -> this.fetchAccountAsync(consumer2, consumer), "Account-Fetch-Thread").start();
   }

   public boolean openUrl(String str) {
      try {
         String str2 = System.getProperty("os.name").toLowerCase();
         if (str2.contains("win")) {
            Runtime.getRuntime().exec(new String[]{"cmd", "/c", "start", str});
         } else {
            boolean flag = str2.contains("mac");
            if (flag) {
               Runtime.getRuntime().exec(new String[]{"open", str});
            } else {
               boolean flag2 = str2.contains("nix");
               if (!flag2) {
                  boolean flag3 = str2.contains("nux");
                  if (!flag3) {
                     Desktop.getDesktop().browse(new URI(str));
                     return true;
                  }
               }

               Runtime.getRuntime().exec(new String[]{"xdg-open", str});
            }
         }

         return true;
      } catch (Exception exception) {
         String message = "系统命令打开URL失败: " + exception.getMessage();
         String str3 = message;
         if (this.debug.getValue() && Module.minecraftClient.player != null) {
            this.sendChatInfo(60676290860426L, str3, new Object[0]);
         }

         try {
            Desktop.getDesktop().browse(new URI(str));
            return true;
         } catch (Exception exception2) {
            String message2 = "Desktop打开URL也失败: " + exception2.getMessage();
            str3 = message2;
            if (this.debug.getValue() && Module.minecraftClient.player != null) {
               this.sendChatInfo(60676290860426L, str3, new Object[0]);
            }

            return false;
         }
      }
   }

   public void onCredentialsReceived(Account.AccountCredentials accountCredentials) {
      String str = accountCredentials.account();
      String str2 = accountCredentials.password();
      String str3 = "https://freecookies.fisproxy.org/heypassed.html#" + str + ":" + str2;
      this.sendChatInfo(60676290860426L, "浏览器打开此链接查看您获取的账号: " + str3, new Object[0]);
      boolean flag = this.openUrl(str3);
      if (flag) {
         Notification.NotificationType notificationType = Notification.NotificationType.INFO;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("FreeCookie", "获取成功！请检查浏览器。", switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      } else {
         Notification.NotificationType notificationType5 = Notification.NotificationType.INFO;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("FreeCookie", "复制账号失败", switch (notificationType8) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
            }
         }
      }
   }

   public static void notifyFreeCookie(String str) {
      Notification.NotificationType notificationType = Notification.NotificationType.INFO;
      String str2 = str;
      Notification.NotificationType notificationType2 = notificationType;
      if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
         double d = Notification.notification.keepTime.getValue().doubleValue();
         String str3 = str2;
         Notification.NotificationType notificationType3 = notificationType2;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            System.currentTimeMillis();
            EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
            NotificationManager instance = NotificationManager.instance;
            Notification.NotificationType notificationType4 = notificationType3;

            instance.show("FreeCookie", str3, switch (notificationType4) {
               case INFO -> Notification.iconInfo;
               case WARN -> Notification.iconWarn;
               case ERROR -> Notification.iconError;
               case ENABLED -> Notification.iconEnabled;
               case DISABLED -> Notification.iconDisabled;
            }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
         }
      }
   }

   public Account() {
      super(Category.Client, "Account", "妈妈我不要哈维哈");
   }

   public static void acceptCredentialsCallback(Consumer consumer, Account.AccountCredentials accountCredentials) {
      consumer.accept(accountCredentials);
   }

   @EventTarget
   public void onEventzw(Event_zw event_zw) {
      this.autoFetchTriggered = false;
   }

   @Override
   public void onEnable$k() {
      this.setEnabledSilently(false);
   }

   public static record AccountCredentials(String account, String password) {
   }
}
