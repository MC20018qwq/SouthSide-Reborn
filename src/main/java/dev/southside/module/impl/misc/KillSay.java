package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.RemoveEntityEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.SneakyThrows;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.math.MathHelper;

public class KillSay extends Module {
   public static final File configFile;
   public static final Pattern pattern;
   public final Map<Integer, Long> lastAttackTimes = new ConcurrentHashMap<>();
   public final Random random = new Random();
   public List<String> killMessages = new ArrayList<>();
   public static final String[] STRING_ARRAY = new String[]{
      "{name} 五连！诛天灭地 你已被 southside 客户端击毙",
      "{name}",
      "# KillSay新建文本文档。{name} 是击杀玩家名称占位符, {random} 随机5个字符, {random:10} 随机10个字符",
      "Ｌ {name}!",
      "{name} 不要忘记每天朗读《欣欣茎》！",
      "{name} 一破！卧龙出山 你已被 southside 客户端击毙",
      "killsay.txt",
      "{name} 双连！一战成名 你已被 southside 客户端击毙",
      "Failed to create killsay.txt",
      "击杀玩家后发送自定义消息",
      "\\{random(?::(\\d+))?}",
      "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789",
      "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789",
      "{name} 三连！举世皆惊 你已被 southside 客户端击毙",
      "KillSay",
      "ＦＷ {name}",
      "Failed to load killsay.txt",
      "{name} 四连！天下无敌 你已被 southside 客户端击毙"
   };

   public void ensureConfigFileExists() {
      try {
         if (!configFile.exists()) {
            this.createDefaultConfigFile();
         }
      } catch (IOException ioException) {
         Southside.LOGGER.warn("Failed to create killsay.txt", (Throwable)ioException);
      }
   }

   @SneakyThrows
   public void createDefaultConfigFile() throws IOException {
      if (!configFile.getParentFile().exists()) {
         configFile.getParentFile().mkdirs();
      }

      try (BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(configFile), StandardCharsets.UTF_8))) {
         bufferedWriter.write("# KillSay新建文本文档。{name} 是击杀玩家名称占位符, {random} 随机5个字符, {random:10} 随机10个字符");
         bufferedWriter.newLine();
         bufferedWriter.write("Ｌ {name}!");
         bufferedWriter.newLine();
         bufferedWriter.write("ＦＷ {name}");
         bufferedWriter.newLine();
         bufferedWriter.write("{name} 不要忘记每天朗读《欣欣茎》！");
         bufferedWriter.newLine();
         bufferedWriter.write("{name} 一破！卧龙出山 你已被 southside 客户端击毙");
         bufferedWriter.newLine();
         bufferedWriter.write("{name} 双连！一战成名 你已被 southside 客户端击毙");
         bufferedWriter.newLine();
         bufferedWriter.write("{name} 三连！举世皆惊 你已被 southside 客户端击毙");
         bufferedWriter.newLine();
         bufferedWriter.write("{name} 四连！天下无敌 你已被 southside 客户端击毙");
         bufferedWriter.newLine();
         bufferedWriter.write("{name} 五连！诛天灭地 你已被 southside 客户端击毙");
         bufferedWriter.newLine();
      }
   }

   @Override
   public void onEnable$k() {
      this.loadMessagesFromFile();
      this.lastAttackTimes.clear();
   }

   public KillSay() {
      super(Category.Misc, "KillSay", "击杀玩家后发送自定义消息");
      this.ensureConfigFileExists();
   }

   static {
      Path path = Southside.DIRECTORY.toPath();
      String[] strs = STRING_ARRAY;
      configFile = path.resolve(strs[6]).toFile();
      pattern = Pattern.compile(strs[10]);
   }

   public String replaceRandomPlaceholders(String str) {
      Matcher matcher = pattern.matcher(str);
      StringBuilder stringBuilder = new StringBuilder();

      while (matcher.find()) {
         String str2 = matcher.group(1);
         int n;
         if (str2 != null && !str2.isEmpty()) {
            n = Integer.parseInt(str2);
         } else {
            n = 5;
         }

         int n2 = Math.max(1, Math.min(n, 50));
         StringBuilder stringBuilder2 = new StringBuilder(n2);

         for (int i = 0; i < n2; i++) {
            stringBuilder2.append(
               "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
                  .charAt(this.random.nextInt("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".length()))
            );
         }

         matcher.appendReplacement(stringBuilder, stringBuilder2.toString());
      }

      matcher.appendTail(stringBuilder);
      return stringBuilder.toString();
   }

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      if (attackEntityEvent.fmv$1 == EventPhase.POST) {
         if (attackEntityEvent.entity != null && attackEntityEvent.entity instanceof PlayerEntity) {
            if (attackEntityEvent.entity != Module.minecraftClient.player) {
               Entity entity = attackEntityEvent.entity;
               Entity entity2 = entity;
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Class<AntiBot> clazz = AntiBot.class;
               ModuleManager moduleManager2 = moduleManager;
               Class clazz2 = clazz;
               Class clazz3 = clazz2;
               boolean flag;
               if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
                  flag = false;
               } else if (entity2 instanceof PlayerEntity playerEntity) {
                  if (playerEntity.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                     flag = true;
                  } else {
                     label103: {
                        if (AntiBot.checkLatestBot.getValue()) {
                           if (AntiBot.latestBotList.contains(entity2)) {
                              flag = false;
                              break label103;
                           }

                           boolean flag2 = true;

                           for (ItemStack itemStack : playerEntity.getInventory().armor) {
                              if (!itemStack.isEmpty()) {
                                 flag2 = false;
                                 break;
                              }
                           }

                           boolean flag3;
                           if (playerEntity.getMainHandStack().isEmpty() && playerEntity.getOffHandStack().isEmpty()) {
                              flag3 = true;
                           } else {
                              flag3 = false;
                           }

                           if (flag2 && flag3) {
                              float f = Math.abs(MathHelper.wrapDegrees(playerEntity.getYaw()));
                              boolean flag4;
                              if (!(f <= 0.0F) && !(Math.abs(f - 90.0F) <= 0.0F) && !(Math.abs(f - 180.0F) <= 0.0F)) {
                                 flag4 = false;
                              } else {
                                 flag4 = true;
                              }

                              if (flag4) {
                                 flag = true;
                                 break label103;
                              }

                              AntiBot.latestBotList.add(entity2);
                           }
                        }

                        if (playerEntity.isAlive() && !playerEntity.isInvisible() && playerEntity.getHealth() != 0.0F) {
                           flag = false;
                        } else {
                           flag = true;
                        }
                     }
                  }
               } else {
                  flag = true;
               }

               if (!flag) {
                  this.lastAttackTimes.put(attackEntityEvent.entity.getId(), System.currentTimeMillis());
               }
            }
         }
      }
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.lastAttackTimes.clear();
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof EntityStatusS2CPacket entityStatusS2CPacket) {
         if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
            if (entityStatusS2CPacket.getStatus() == 3) {
               Entity entity = entityStatusS2CPacket.getEntity(Module.minecraftClient.world);
               if (this.shouldSendKillMessage(entity)) {
                  this.sendKillMessage(entity);
               }
            }
         }
      }
   }

   public void sendKillMessage(Entity entity) {
      if (this.lastAttackTimes.containsKey(entity.getId())) {
         this.lastAttackTimes.remove(entity.getId());
         if (Module.minecraftClient.getNetworkHandler() != null) {
            if (!this.killMessages.isEmpty()) {
               String string = entity.getName().getString();
               if (entity instanceof PlayerEntity playerEntity && playerEntity.getGameProfile() != null) {
                  string = playerEntity.getGameProfile().getName();
               }

               String str = this.killMessages.get(this.random.nextInt(this.killMessages.size()));
               str = str.replace("{name}", string);
               str = this.replaceRandomPlaceholders(str);
               Module.minecraftClient.getNetworkHandler().sendChatMessage(str);
            }
         }
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.POST) {
         if (!this.lastAttackTimes.isEmpty()) {
            long l = System.currentTimeMillis();
            this.lastAttackTimes.entrySet().removeIf(var2 -> isEntryExpired(l, var2));
         }
      }
   }

   public void loadMessagesFromFile() {
      this.killMessages.clear();

      try {
         if (!configFile.exists()) {
            return;
         }

         for (String str : Files.readAllLines(configFile.toPath(), StandardCharsets.UTF_8)) {
            String str2 = str.trim();
            boolean empty = str2.isEmpty();
            if (!empty) {
               boolean flag = str2.startsWith("#");
               if (!flag) {
                  boolean flag2 = this.killMessages.add(str2);
               }
            }
         }
      } catch (IOException ioException) {
         Southside.LOGGER.warn("Failed to load killsay.txt", (Throwable)ioException);
      }
   }

   public boolean shouldSendKillMessage(Entity entity) {
      if (entity == null || Module.minecraftClient.world == null || Module.minecraftClient.player == null) {
         return false;
      } else if (!(entity instanceof PlayerEntity)) {
         return false;
      } else if (entity == Module.minecraftClient.player) {
         return false;
      } else {
         Entity entity2 = entity;
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<AntiBot> clazz = AntiBot.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         Class clazz3 = clazz2;
         boolean flag;
         if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
            flag = false;
         } else if (entity2 instanceof PlayerEntity playerEntity) {
            if (playerEntity.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
               flag = true;
            } else {
               if (AntiBot.checkLatestBot.getValue()) {
                  if (AntiBot.latestBotList.contains(entity2)) {
                     flag = false;
                     return flag ? false : this.lastAttackTimes.containsKey(entity.getId());
                  }

                  boolean flag2 = true;

                  for (ItemStack itemStack : playerEntity.getInventory().armor) {
                     if (!itemStack.isEmpty()) {
                        flag2 = false;
                        break;
                     }
                  }

                  boolean flag3;
                  if (playerEntity.getMainHandStack().isEmpty() && playerEntity.getOffHandStack().isEmpty()) {
                     flag3 = true;
                  } else {
                     flag3 = false;
                  }

                  if (flag2 && flag3) {
                     float f = Math.abs(MathHelper.wrapDegrees(playerEntity.getYaw()));
                     boolean flag4;
                     if (!(f <= 0.0F) && !(Math.abs(f - 90.0F) <= 0.0F) && !(Math.abs(f - 180.0F) <= 0.0F)) {
                        flag4 = false;
                     } else {
                        flag4 = true;
                     }

                     if (flag4) {
                        flag = true;
                        return flag ? false : this.lastAttackTimes.containsKey(entity.getId());
                     }

                     AntiBot.latestBotList.add(entity2);
                  }
               }

               if (playerEntity.isAlive() && !playerEntity.isInvisible() && playerEntity.getHealth() != 0.0F) {
                  flag = false;
               } else {
                  flag = true;
               }
            }
         } else {
            flag = true;
         }

         return flag ? false : this.lastAttackTimes.containsKey(entity.getId());
      }
   }

   @EventTarget
   public void onRemoveEntity(RemoveEntityEvent removeEntityEvent) {
      if (this.shouldSendKillMessage(removeEntityEvent.entity)) {
         this.sendKillMessage(removeEntityEvent.entity);
      }
   }

   @Override
   public void onDisable() {
      this.lastAttackTimes.clear();
   }

   public static boolean isEntryExpired(long l, Entry entry) {
      boolean flag;
      if (l - (Long)entry.getValue() > 15000L) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
