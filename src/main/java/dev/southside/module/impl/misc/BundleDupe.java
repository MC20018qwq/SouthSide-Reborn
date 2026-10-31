package dev.southside.module.impl.misc;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ChatUtil;
import dev.southside.util.misc.TimerSpeed;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class BundleDupe extends Module {
   public final NumberSetting APDelay = new NumberSetting("AP Delay", 30, 10, 100, 1);
   public final NumberSetting APBDelay = new NumberSetting("APB Delay", 20, 10, 100, 1);
   public final NumberSetting packetCount = new NumberSetting("Packet Count", 20, 5, 50, 1);
   public final BooleanSetting enableSounds = new BooleanSetting("Enable Sounds", false);
   public Thread thread;
   public final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
   public float dupePitch = 0.8F;
   public static Map cipherCache;

   @Override
   public void onDisable() {
      this.stopDupe();
   }

   public boolean validateDupePreconditions() {
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      if (minecraftClient.player == null) {
         Object[] objs = new Object[0];
         Object[] objs2 = objs;
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud2 = chatHud;
            String str = "Player is null";
            Object[] objs3 = objs2;
            String str2 = str;

            for (Object obj : objs3) {
               String str3;
               String str4;
               String str5;
               if (obj != null) {
                  String str6 = "\\{}";
                  str5 = obj.toString();
                  str4 = str6;
                  str3 = str2;
               } else {
                  str5 = "null";
                  str4 = "\\{}";
                  str3 = str2;
               }

               str2 = str3.replaceFirst(str4, str5);
            }

            chatHud2.addMessage(mutableText.append(Text.literal(str2).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }

         return false;
      } else if (minecraftClient.player.currentScreenHandler == null) {
         Object[] objs4 = new Object[0];
         Object[] objs5 = objs4;
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText2 = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud4 = chatHud3;
            String str7 = "Screen handler is null";
            Object[] objs6 = objs5;
            String str8 = str7;

            for (Object obj2 : objs6) {
               String str9;
               String str10;
               String str11;
               if (obj2 != null) {
                  String str12 = "\\{}";
                  str11 = obj2.toString();
                  str10 = str12;
                  str9 = str8;
               } else {
                  str11 = "null";
                  str10 = "\\{}";
                  str9 = str8;
               }

               str8 = str9.replaceFirst(str10, str11);
            }

            chatHud4.addMessage(mutableText2.append(Text.literal(str8).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }

         return false;
      } else {
         ItemStack stack = minecraftClient.player.getInventory().getStack(0);
         if (!stack.isOf(Items.BUNDLE)) {
            Object[] objs7 = new Object[0];
            Object[] objs8 = objs7;
            if (MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
               ChatHud chatHud6 = chatHud5;
               String str13 = "First item must be a bundle";
               Object[] objs9 = objs8;
               String str14 = str13;

               for (Object obj3 : objs9) {
                  String str15;
                  String str16;
                  String str17;
                  if (obj3 != null) {
                     String str18 = "\\{}";
                     str17 = obj3.toString();
                     str16 = str18;
                     str15 = str14;
                  } else {
                     str17 = "null";
                     str16 = "\\{}";
                     str15 = str14;
                  }

                  str14 = str15.replaceFirst(str16, str17);
               }

               chatHud6.addMessage(mutableText3.append(Text.literal(str14).setStyle(Style.EMPTY.withColor(Formatting.RED))));
            }

            return false;
         } else if (!stack.isEmpty()) {
            return true;
         } else {
            Object[] objs10 = new Object[0];
            Object[] objs11 = objs10;
            if (MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud7 = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText4 = Text.empty().append(ChatUtil.chatPrefix);
               ChatHud chatHud8 = chatHud7;
               String str19 = "Bundle is empty";
               Object[] objs12 = objs11;
               String str20 = str19;

               for (Object obj4 : objs12) {
                  String str21;
                  String str22;
                  String str23;
                  if (obj4 != null) {
                     String str24 = "\\{}";
                     str23 = obj4.toString();
                     str22 = str24;
                     str21 = str20;
                  } else {
                     str23 = "null";
                     str22 = "\\{}";
                     str21 = str20;
                  }

                  str20 = str21.replaceFirst(str22, str23);
               }

               chatHud8.addMessage(mutableText4.append(Text.literal(str20).setStyle(Style.EMPTY.withColor(Formatting.RED))));
            }

            return false;
         }
      }
   }

   public void stopDupe() {
      if (this.thread != null && this.thread.isAlive()) {
         this.atomicBoolean.set(false);

         try {
            this.thread.join(1000L);
         } catch (InterruptedException interruptedException) {
            this.thread.interrupt();
         }

         this.thread = null;
      }
   }

   public void startDupe() {
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      ClientPlayerEntity player = minecraftClient.player;
      ScreenHandler currentScreenHandler = player.currentScreenHandler;
      if (player != null && currentScreenHandler != null) {
         this.atomicBoolean.set(true);
         this.dupePitch = 0.8F;
         this.thread = new Thread(() -> this.runDupeLoop(minecraftClient, currentScreenHandler, player));
         this.thread.start();
      } else {
         Object[] objs = new Object[0];
         Object[] objs2 = objs;
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud2 = chatHud;
            String str = "Player or screen handler is null";
            Object[] objs3 = objs2;
            String str2 = str;

            for (Object obj : objs3) {
               String str3;
               String str4;
               String str5;
               if (obj != null) {
                  String str6 = "\\{}";
                  str5 = obj.toString();
                  str4 = str6;
                  str3 = str2;
               } else {
                  str5 = "null";
                  str4 = "\\{}";
                  str3 = str2;
               }

               str2 = str3.replaceFirst(str4, str5);
            }

            chatHud2.addMessage(mutableText.append(Text.literal(str2).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }

         this.setEnabledSilently(false);
      }
   }

   public static void playDupeSound(MinecraftClient minecraftClient) {
      if (minecraftClient.player != null) {
         minecraftClient.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
      }
   }

   public BundleDupe() {
      super(Category.Misc, "Bundle Dupe", "Duplicates items using bundles");
   }

   static {
      clinit$body();
   }

   public void runDupeLoop(MinecraftClient minecraftClient, ScreenHandler screenHandler, ClientPlayerEntity clientPlayerEntity) {
      Int2ObjectOpenHashMap int2ObjectOpenHashMap = new Int2ObjectOpenHashMap();
      Object[] objs = new Object[]{68720743407206L, "Bundle dupe started", new Object[0]};
      String str = "Bundle dupe started";
      Object[] objs2 = (Object[])objs[2];
      Object[] objs3 = new Object[]{12982386259513L, str, objs2};
      String str2 = "Bundle dupe started";
      Object[] objs4 = (Object[])objs3[2];
      TimerSpeed.getMarker();
      if (MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
         MutableText mutableText2 = mutableText;
         ChatHud chatHud2 = chatHud;
         String str3 = "Bundle dupe started";
         Object[] objs6 = (Object[])objs5[2];
         String str4 = str3;

         for (Object obj : objs6) {
            String str5;
            String str6;
            String str7;
            if (obj != null) {
               String str8 = "\\{}";
               str7 = obj.toString();
               str6 = str8;
               str5 = str4;
            } else {
               str7 = "null";
               str6 = "\\{}";
               str5 = str4;
            }

            str4 = str5.replaceFirst(str6, str7);
         }

         chatHud2.addMessage(mutableText2.append(Text.literal(str4)));
      }

      while (this.atomicBoolean.get() && minecraftClient.player != null) {
         try {
            minecraftClient.getNetworkHandler()
               .sendPacket(new ClickSlotC2SPacket(screenHandler.syncId, 0, 36, 1, SlotActionType.PICKUP, clientPlayerEntity.getInventory().getStack(0).copy(), int2ObjectOpenHashMap));

            for (int i = 0; i < this.packetCount.getValue().intValue(); i++) {
               minecraftClient.getNetworkHandler()
                  .sendPacket(new ClickSlotC2SPacket(screenHandler.syncId, screenHandler.getRevision(), 36, -1, SlotActionType.PICKUP, ItemStack.EMPTY, int2ObjectOpenHashMap));
            }

            Thread.sleep((long)this.APDelay.getValue().intValue());
            minecraftClient.getNetworkHandler()
               .sendPacket(new ClickSlotC2SPacket(screenHandler.syncId, 0, 36, 0, SlotActionType.PICKUP, clientPlayerEntity.getInventory().getStack(0).copy(), int2ObjectOpenHashMap));
            Thread.sleep((long)this.APBDelay.getValue().intValue());
            ItemStack stack = clientPlayerEntity.getInventory().getStack(0);
            if (!stack.isOf(Items.BUNDLE)) {
               boolean empty = stack.isEmpty();
               if (!empty) {
                  boolean enableSounds = this.enableSounds.getValue();
                  if (enableSounds) {
                     minecraftClient.execute(() -> playDupeSound(minecraftClient));
                     this.dupePitch = 0.8F;
                  }

                  objs = new Object[]{68720743407206L, "Duping items...", new Object[0]};
                  str = "Duping items...";
                  objs2 = (Object[])objs[2];
                  objs3 = new Object[]{12982386259513L, str, objs2};
                  str2 = "Duping items...";
                  objs4 = (Object[])objs3[2];
                  TimerSpeed.getMarker();
                  if (MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
                     Object[] objs7 = new Object[]{str2, 6303195427365L, objs4};
                     MutableText mutableText4 = mutableText3;
                     ChatHud chatHud4 = chatHud3;
                     String str9 = "Duping items...";
                     Object[] objs8 = (Object[])objs7[2];
                     String str10 = str9;

                     for (Object obj2 : objs8) {
                        String str11 = "\\{}";
                        String str12;
                        String str13;
                        String str14;
                        if (obj2 != null) {
                           str14 = obj2.toString();
                           str13 = str11;
                           str12 = str10;
                        } else {
                           str14 = "null";
                           str13 = str11;
                           str12 = str10;
                        }

                        str10 = str12.replaceFirst(str13, str14);
                     }

                     chatHud4.addMessage(mutableText4.append(Text.literal(str10)));
                  }

                  minecraftClient.getNetworkHandler()
                     .sendPacket(new ClickSlotC2SPacket(screenHandler.syncId, 0, 36, 1, SlotActionType.PICKUP, clientPlayerEntity.getInventory().getStack(0).copy(), int2ObjectOpenHashMap));
                  Thread.sleep(50L);
                  minecraftClient.getNetworkHandler()
                     .sendPacket(new ClickSlotC2SPacket(screenHandler.syncId, 0, -999, 0, SlotActionType.PICKUP, clientPlayerEntity.getInventory().getStack(0).copy(), int2ObjectOpenHashMap));
                  Thread.sleep(50L);
               }
            }
         } catch (InterruptedException interruptedException) {
            break;
         } catch (Exception exception) {
            String message = "Bundle dupe error: " + exception.getMessage();
            long l = 110596345490130L;
            Object[] objs9 = new Object[0];
            String str15 = message;
            String str16 = str15;
            Object[] objs10 = objs9;
            if (str16 != null && MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText5 = Text.empty().append(ChatUtil.chatPrefix);
               ChatHud chatHud6 = chatHud5;
               String str17 = str16;
               Object[] objs11 = objs10;
               String str18 = str17;

               for (Object obj3 : objs11) {
                  String str19;
                  String str20;
                  String str21;
                  if (obj3 != null) {
                     String str22 = "\\{}";
                     str21 = obj3.toString();
                     str20 = str22;
                     str19 = str18;
                  } else {
                     str21 = "null";
                     str20 = "\\{}";
                     str19 = str18;
                  }

                  str18 = str19.replaceFirst(str20, str21);
               }

               chatHud6.addMessage(mutableText5.append(Text.literal(str18).setStyle(Style.EMPTY.withColor(Formatting.RED))));
            }
            break;
         }
      }

      this.atomicBoolean.set(false);
      objs = new Object[]{68720743407206L, "Bundle dupe stopped", new Object[0]};
      str = "Bundle dupe stopped";
      objs2 = (Object[])objs[2];
      objs3 = new Object[]{12982386259513L, str, objs2};
      str2 = "Bundle dupe stopped";
      objs4 = (Object[])objs3[2];
      TimerSpeed.getMarker();
      if (MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud7 = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText6 = Text.empty().append(ChatUtil.chatPrefix);
         Object[] objs12 = new Object[]{str2, 6303195427365L, objs4};
         MutableText mutableText7 = mutableText6;
         ChatHud chatHud8 = chatHud7;
         String str23 = "Bundle dupe stopped";
         Object[] objs13 = (Object[])objs12[2];
         String str24 = str23;

         for (Object obj4 : objs13) {
            String str25;
            String str26;
            String str27;
            if (obj4 != null) {
               String str28 = "\\{}";
               str27 = obj4.toString();
               str26 = str28;
               str25 = str24;
            } else {
               str27 = "null";
               str26 = "\\{}";
               str25 = str24;
            }

            str24 = str25.replaceFirst(str26, str27);
         }

         chatHud8.addMessage(mutableText7.append(Text.literal(str24)));
      }
   }

   @Override
   public void onEnable$k() {
      if (!this.atomicBoolean.get()) {
         if (!this.validateDupePreconditions()) {
            this.setEnabledSilently(false);
         } else {
            this.startDupe();
         }
      } else {
         Object[] objs = new Object[0];
         Object[] objs2 = objs;
         Object[] objs3 = objs2;
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud2 = chatHud;
            String str = "Bundle dupe already started";
            Object[] objs4 = objs3;
            String str2 = str;

            for (Object obj : objs4) {
               String str3;
               String str4;
               String str5;
               if (obj != null) {
                  String str6 = "\\{}";
                  str5 = obj.toString();
                  str4 = str6;
                  str3 = str2;
               } else {
                  str5 = "null";
                  str4 = "\\{}";
                  str3 = str2;
               }

               str2 = str3.replaceFirst(str4, str5);
            }

            chatHud2.addMessage(mutableText.append(Text.literal(str2)));
         }

         this.setEnabledSilently(false);
      }
   }

   private static void clinit$body() {
      cipherCache = new HashMap(13);
   }
}
