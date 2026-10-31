package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.module.impl.render.NameProtect;
import dev.southside.player.FriendManager;
import dev.southside.util.IrcManager;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

@Mixin({PlayerListHud.class})
public abstract class PlayerListHudMixin {
   @Redirect(
      method = {"Lnet/minecraft/client/gui/hud/PlayerListHud;render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/PlayerListHud;getPlayerName(Lnet/minecraft/client/network/PlayerListEntry;)Lnet/minecraft/text/Text;"
      )
   )
   private Text redirectRender(PlayerListHud playerListHud, PlayerListEntry playerListEntry) {
      Text playerName = playerListHud.getPlayerName(playerListEntry);
      Southside southside = Southside.INSTANCE;
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      if (southside != null && minecraftClient != null) {
         FriendManager friendManager = southside.getFriendManager();
         UUID uuid;
         if (playerListEntry.getProfile() != null) {
            uuid = playerListEntry.getProfile().getId();
         } else {
            uuid = null;
         }

         String str;
         if (playerListEntry.getProfile() != null) {
            str = playerListEntry.getProfile().getName();
         } else {
            str = null;
         }

         PlayerEntity playerEntity;
         if (minecraftClient.world != null && uuid != null) {
            playerEntity = minecraftClient.world.getPlayerByUuid(uuid);
         } else {
            playerEntity = null;
         }

         PlayerListEntry playerListEntry2 = playerListEntry;
         String str2 = playerListEntry2.getProfile().getId().toString();
         String str3 = str2;
         OnlineUser onlineUser = UserUUIDList.copyOnWriteArraySet.stream().filter(var1x -> IrcManager.isUserUuid(str3, var1x)).findFirst().orElse(null);
         boolean flag;
         if (onlineUser != null) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag2;
         label173: {
            if (playerEntity != null) {
               Entity entity = playerEntity;
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Class<AntiBot> clazz = AntiBot.class;
               ModuleManager moduleManager2 = moduleManager;
               Class clazz2 = clazz;
               Class clazz3 = clazz2;
               boolean flag3;
               if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
                  flag3 = false;
               } else if (entity instanceof PlayerEntity playerEntity2) {
                  if (playerEntity2.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                     flag3 = true;
                  } else {
                     label192: {
                        if (AntiBot.checkLatestBot.getValue()) {
                           if (AntiBot.latestBotList.contains(entity)) {
                              flag3 = false;
                              break label192;
                           }

                           boolean flag4 = true;

                           for (ItemStack itemStack : playerEntity2.getInventory().armor) {
                              if (!itemStack.isEmpty()) {
                                 flag4 = false;
                                 break;
                              }
                           }

                           boolean flag5;
                           if (playerEntity2.getMainHandStack().isEmpty() && playerEntity2.getOffHandStack().isEmpty()) {
                              flag5 = true;
                           } else {
                              flag5 = false;
                           }

                           if (flag4 && flag5) {
                              float f = Math.abs(MathHelper.wrapDegrees(playerEntity2.getYaw()));
                              boolean flag6;
                              if (!(f <= 0.0F) && !(Math.abs(f - 90.0F) <= 0.0F) && !(Math.abs(f - 180.0F) <= 0.0F)) {
                                 flag6 = false;
                              } else {
                                 flag6 = true;
                              }

                              if (flag6) {
                                 flag3 = true;
                                 break label192;
                              }

                              AntiBot.latestBotList.add(entity);
                           }
                        }

                        if (playerEntity2.isAlive() && !playerEntity2.isInvisible() && playerEntity2.getHealth() != 0.0F) {
                           flag3 = false;
                        } else {
                           flag3 = true;
                        }
                     }
                  }
               } else {
                  flag3 = true;
               }

               if (flag3) {
                  flag2 = true;
                  break label173;
               }
            }

            flag2 = false;
         }

         boolean flag7;
         label129: {
            if (friendManager != null && str != null) {
               String str4 = str;
               if (friendManager.friends.contains(str4)) {
                  flag7 = true;
                  break label129;
               }
            }

            flag7 = false;
         }

         boolean flag8;
         label123: {
            if (playerEntity != null) {
               Entity entity2 = playerEntity;
               boolean flag9;
               if (!(entity2 instanceof PlayerEntity)) {
                  flag9 = false;
               } else if (Module.minecraftClient.player == null) {
                  flag9 = false;
               } else {
                  ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                  Class<Teams> clazz4 = Teams.class;
                  ModuleManager moduleManager4 = moduleManager3;
                  Class clazz5 = clazz4;
                  Class clazz6 = clazz5;
                  if (!moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x)).findFirst().orElseThrow().isEnabled()) {
                     flag9 = false;
                  } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                     int teamColorValue = entity2.getTeamColorValue();
                     int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                     boolean flag10;
                     if (teamColorValue == teamColorValue2) {
                        flag10 = true;
                     } else {
                        flag10 = false;
                     }

                     flag9 = flag10;
                  } else {
                     String scoreboardTeamName = Teams.getScoreboardTeamName(entity2);
                     String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                     flag9 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                  }
               }

               if (flag9) {
                  flag8 = true;
                  break label123;
               }
            }

            flag8 = false;
         }

         if (!flag && !flag2 && !flag7 && !flag8) {
            return playerName;
         } else {
            MutableText mutableText = Text.empty();
            if (flag) {
               mutableText.append(Text.literal("[").formatted(Formatting.GRAY))
                  .append(Text.literal(onlineUser.getUsername()).formatted(Formatting.AQUA))
                  .append(Text.literal("] ").formatted(Formatting.GRAY));
               if (NameProtect.isIrcProtectionActive()) {
                  IrcManager.nameOverrides.put(onlineUser, playerListEntry.getProfile().getName());
               }
            }

            if (flag2) {
               mutableText.append(Text.literal("[Bot] ").formatted(Formatting.RED));
            }

            if (flag7) {
               mutableText.append(Text.literal("[Friend] ").formatted(Formatting.GREEN));
            }

            if (flag8) {
               mutableText.append(Text.literal("[Team] ").formatted(Formatting.GREEN));
            }

            return mutableText.append(playerName.copy());
         }
      } else {
         return playerName;
      }
   }
}
