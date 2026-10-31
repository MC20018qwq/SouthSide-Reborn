package dev.southside.module.impl.render;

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
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.setting.BooleanSetting;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.math.MathHelper;

public class KillEffect extends Module {
   public final BooleanSetting all = new BooleanSetting("All", false);
   public final BooleanSetting mobs = new BooleanSetting("Mobs", false);
   public final Map<Integer, Long> attackedTimestamps = new ConcurrentHashMap<>();
   public final Map<Integer, Long> lightningTimestamps = new ConcurrentHashMap<>();

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.POST) {
         if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
            if (!this.attackedTimestamps.isEmpty()) {
               this.attackedTimestamps.forEach(this::pruneOldAttackRecords);
            }

            if (!this.lightningTimestamps.isEmpty()) {
               this.lightningTimestamps.forEach(this::pruneOldLightningRecords);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.attackedTimestamps.clear();
      this.lightningTimestamps.clear();
   }

   public KillEffect() {
      super(Category.Render, "KillEffect", "Kill special effects");
   }

   public void onSettingChanged() {
      String str;
      if (!this.all.getValue()) {
         str = "Attacked";
      } else {
         str = "All";
      }

      this.setInfoText(str);
   }

   public boolean isValidAttackTarget(Entity entity) {
      if (entity == null || Module.minecraftClient.world == null || Module.minecraftClient.player == null) {
         return false;
      } else if (!this.mobs.getValue() && !(entity instanceof PlayerEntity)) {
         return false;
      } else if (entity instanceof LivingEntity && entity != Module.minecraftClient.player) {
         if (entity instanceof PlayerEntity) {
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
                  label115: {
                     if (AntiBot.checkLatestBot.getValue()) {
                        if (AntiBot.latestBotList.contains(entity2)) {
                           flag = false;
                           break label115;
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
                              break label115;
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

            if (flag) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof EntityStatusS2CPacket entityStatusS2CPacket) {
         if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
            if (entityStatusS2CPacket.getStatus() == 3) {
               Entity entity = entityStatusS2CPacket.getEntity(Module.minecraftClient.world);
               if (this.shouldPlayKillEffect(entity)) {
                  if (!this.lightningTimestamps.containsKey(entity.getId())) {
                     this.spawnKillLightning(entity);
                  }
               }
            }
         }
      }
   }

   public boolean shouldPlayKillEffect(Entity entity) {
      if (entity == null || Module.minecraftClient.world == null || Module.minecraftClient.player == null) {
         return false;
      } else if (!this.mobs.getValue() && !(entity instanceof PlayerEntity)) {
         return false;
      } else if (entity instanceof LivingEntity && entity != Module.minecraftClient.player) {
         if (entity instanceof PlayerEntity) {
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
                  label122: {
                     if (AntiBot.checkLatestBot.getValue()) {
                        if (AntiBot.latestBotList.contains(entity2)) {
                           flag = false;
                           break label122;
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
                              break label122;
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

            if (flag) {
               return false;
            }
         }

         boolean flag5;
         if (!this.all.getValue() && !this.attackedTimestamps.containsKey(entity.getId())) {
            flag5 = false;
         } else {
            flag5 = true;
         }

         return flag5;
      } else {
         return false;
      }
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.attackedTimestamps.clear();
   }

   public void pruneOldAttackRecords(Integer integer, Long longValue) {
      if (System.currentTimeMillis() - longValue > 15000L) {
         this.attackedTimestamps.remove(integer);
      }
   }

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      if (attackEntityEvent.fmv$1 == EventPhase.POST) {
         if (this.isValidAttackTarget(attackEntityEvent.entity)) {
            this.attackedTimestamps.put(attackEntityEvent.entity.getId(), System.currentTimeMillis());
         }
      }
   }

   @EventTarget
   public void onRemoveEntity(RemoveEntityEvent removeEntityEvent) {
      if (this.shouldPlayKillEffect(removeEntityEvent.entity)) {
         if (!this.lightningTimestamps.containsKey(removeEntityEvent.entity.getId())) {
            this.spawnKillLightning(removeEntityEvent.entity);
         }
      }
   }

   public void pruneOldLightningRecords(Integer integer, Long longValue) {
      if (System.currentTimeMillis() - longValue > 5000L) {
         this.lightningTimestamps.remove(integer);
      }
   }

   public void spawnKillLightning(Entity entity) {
      LightningEntity lightningEntity = new LightningEntity(EntityType.LIGHTNING_BOLT, Module.minecraftClient.world);
      lightningEntity.refreshPositionAfterTeleport(entity.getX(), entity.getY(), entity.getZ());
      Module.minecraftClient.world.addEntity(lightningEntity);
      this.lightningTimestamps.put(entity.getId(), System.currentTimeMillis());
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      NoRender.getConfigurables();
      super.runCallbackAndRebuildOptions();
      this.addOptionChangeListener(this.all.getName(), this::onSettingChanged);
      String str;
      if (!this.all.getValue()) {
         str = "Attacked";
      } else {
         str = "All";
      }

      this.setInfoText(str);
   }
}
