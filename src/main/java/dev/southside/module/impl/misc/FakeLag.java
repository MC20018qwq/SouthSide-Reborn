package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.data.OneColor;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.hud.ProgressBarRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.player.Blink;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.player.FriendManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ChatUtil;
import dev.southside.util.IrcManager;
import dev.southside.util.TimerUtil;
import dev.southside.util.network.BlinkPacketQueue;
import dev.southside.util.render.MeshBuffers;
import java.awt.Color;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.GolemEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import wtf.southside.UserUUIDList;

public class FakeLag extends Module {
   public NumberSetting startRange = new NumberSetting("StartRange", 6.0, 1.0, 20288, 6821, 10986, 8.0, 0.01);
   public NumberSetting releaseRange = new NumberSetting("ReleaseRange", 6.0, 1.0, 20288, 6821, 10986, 8.0, 0.01);
   public NumberSetting delay = new NumberSetting("Delay", 300, 50, 1000, 10);
   public final BooleanSetting renderPos = new BooleanSetting("RenderPos", true);
   public final ColorSetting boxColor = new ColorSetting("Box Color", new OneColor(64, '\u0000', 176, 255, 80, 35638884458910L));
   public final BooleanSetting antiBow = new BooleanSetting("AntiBow", false);
   public final NumberSetting antiBowRange = new NumberSetting("AntiBow Range", 30.0, 5.0, 20288, 6821, 10986, 50.0, 1.0);
   public final BooleanSetting hitLog = new BooleanSetting("HitLog", false);
   public final BooleanSetting progressBar = new BooleanSetting("ProgressBar", true);
   public final TimerUtil inputTimer = new TimerUtil();
   public OtherClientPlayerEntity otherClientPlayerEntity = null;
   public Entity entity = null;
   public boolean heldLagActive = false;
   public boolean blinkLagActive = false;
   public Vec3d vec3d = null;
   public float startHealth = -1.0F;
   public Entity entity2 = null;
   public final TimerUtil lagTimer = new TimerUtil();
   public Vec3d vec3d2 = null;
   public Vec3d vec3d3 = null;
   public long lastPathPointTime = 0L;
   public ProgressBarRenderer.NotificationHandle progressBarHandle;
   public static final String[] STRING_ARRAY = new String[]{
      "FakeLag",
      "StartRange",
      "ProgressBar",
      "RenderPos",
      "Delay",
      "§amiss",
      "Unknown",
      "FakeLag",
      "AntiBow Range",
      "§etimeout",
      "Target: §f%s §7| Dmg: §f%.1f §7| Ping: §f%dms §7| Type: %s",
      "HitLog",
      "ReleaseRange",
      "§cfailed",
      "Box Color",
      "AntiBow"
   };

   @Override
   public void onDisable() {
      this.stopHeldLag();
      this.stopBlinkLag();
      this.dismissProgressBar();
   }

   public boolean isPlayerTargetValid(PlayerEntity playerEntity, boolean flag) {
      if (!flag) {
         return true;
      } else {
         Entity entity = playerEntity;
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<AntiBot> clazz = AntiBot.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         Class clazz3 = clazz2;
         boolean flag2;
         if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
            flag2 = false;
         } else if (entity instanceof PlayerEntity playerEntity2) {
            if (playerEntity2.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
               flag2 = true;
            } else {
               label155: {
                  if (AntiBot.checkLatestBot.getValue()) {
                     if (AntiBot.latestBotList.contains(entity)) {
                        flag2 = false;
                        break label155;
                     }

                     boolean flag3 = true;

                     for (ItemStack itemStack : playerEntity2.getInventory().armor) {
                        if (!itemStack.isEmpty()) {
                           flag3 = false;
                           break;
                        }
                     }

                     boolean flag4;
                     if (playerEntity2.getMainHandStack().isEmpty() && playerEntity2.getOffHandStack().isEmpty()) {
                        flag4 = true;
                     } else {
                        flag4 = false;
                     }

                     if (flag3 && flag4) {
                        float f = Math.abs(MathHelper.wrapDegrees(playerEntity2.getYaw()));
                        boolean flag5;
                        if (!(f <= 0.0F) && !(Math.abs(f - 90.0F) <= 0.0F) && !(Math.abs(f - 180.0F) <= 0.0F)) {
                           flag5 = false;
                        } else {
                           flag5 = true;
                        }

                        if (flag5) {
                           flag2 = true;
                           break label155;
                        }

                        AntiBot.latestBotList.add(entity);
                     }
                  }

                  if (playerEntity2.isAlive() && !playerEntity2.isInvisible() && playerEntity2.getHealth() != 0.0F) {
                     flag2 = false;
                  } else {
                     flag2 = true;
                  }
               }
            }
         } else {
            flag2 = true;
         }

         if (flag2) {
            return false;
         } else if (!playerEntity.isSpectator() && !playerEntity.isSleeping()) {
            String str = playerEntity.getUuid().toString();
            String str2 = str;
            if (UserUUIDList.copyOnWriteArraySet.stream().filter(var1x -> IrcManager.isUserUuid(str2, var1x)).findFirst().orElse(null) != null) {
               return false;
            } else {
               moduleManager = Southside.INSTANCE.getModuleManager();
               Class<Teams> clazz4 = Teams.class;
               ModuleManager moduleManager3 = moduleManager;
               Class clazz5 = clazz4;
               Teams teams = (Teams)moduleManager3.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz5, var1x)).findFirst().orElseThrow();
               FriendManager friendManager;
               if (Southside.INSTANCE != null) {
                  friendManager = Southside.INSTANCE.getFriendManager();
               } else {
                  friendManager = null;
               }

               if (teams != null && teams.isEnabled()) {
                  Entity entity2 = playerEntity;
                  boolean flag6;
                  if (!(entity2 instanceof PlayerEntity)) {
                     flag6 = false;
                  } else if (Module.minecraftClient.player == null) {
                     flag6 = false;
                  } else {
                     moduleManager = Southside.INSTANCE.getModuleManager();
                     Class<Teams> clazz6 = Teams.class;
                     moduleManager2 = moduleManager;
                     clazz2 = clazz6;
                     Class clazz7 = clazz2;
                     if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz7, var1x)).findFirst().orElseThrow().isEnabled()) {
                        flag6 = false;
                     } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                        int teamColorValue = entity2.getTeamColorValue();
                        int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                        boolean flag7;
                        if (teamColorValue == teamColorValue2) {
                           flag7 = true;
                        } else {
                           flag7 = false;
                        }

                        flag6 = flag7;
                     } else {
                        String scoreboardTeamName = Teams.getScoreboardTeamName(entity2);
                        String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                        flag6 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                     }
                  }

                  if (flag6) {
                     return false;
                  }
               }

               if (friendManager != null) {
                  String str3;
                  if (playerEntity.getGameProfile() != null) {
                     str3 = playerEntity.getGameProfile().getName();
                  } else {
                     str3 = playerEntity.getName().getString();
                  }

                  if (str3 != null) {
                     String str4 = str3;
                     if (friendManager.friends.contains(str4)) {
                        return false;
                     }
                  }

                  return true;
               } else {
                  return true;
               }
            }
         } else {
            return false;
         }
      }
   }

   public void recordPathPoint(Vec3d vec3d) {
      Vec3d vec3d2;
      if (this.vec3d3 == null) {
         vec3d2 = vec3d;
      } else {
         vec3d2 = this.vec3d3;
      }

      this.vec3d2 = vec3d2;
      this.vec3d3 = vec3d;
      this.lastPathPointTime = System.currentTimeMillis();
   }

   public void updateProgressBar() {
      if (!this.progressBar.getValue()) {
         this.dismissProgressBar();
      } else if (!this.heldLagActive && !this.blinkLagActive) {
         this.dismissProgressBar();
      } else {
         ProgressBarRenderer progressBarRenderer = Southside.INSTANCE.getProgressBarRenderer();
         if (progressBarRenderer != null) {
            long l = this.delay.getValue().longValue();
            if (l <= 0L) {
               this.dismissProgressBar();
            } else {
               if (this.progressBarHandle == null || !this.progressBarHandle.isActive()) {
                  this.progressBarHandle = progressBarRenderer.createTask((int)l, "FakeLag");
               }

               long l2;
               if (this.blinkLagActive) {
                  l2 = this.lagTimer.getElapsedMillis();
               } else {
                  l2 = this.inputTimer.getElapsedMillis();
               }

               int n = (int)Math.min(l, Math.max(0L, l2));
               this.progressBarHandle.setProgress(n);
            }
         }
      }
   }

   public void startBlinkLag() {
      if (!this.blinkLagActive && !BlinkPacketQueue.lagging) {
         if (BlinkPacketQueue.startLag()) {
            this.blinkLagActive = true;
            this.lagTimer.reset();
            this.vec3d = new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ());
            this.startHealth = Module.minecraftClient.player.getHealth();
            this.vec3d2 = this.vec3d;
            this.vec3d3 = this.vec3d;
            this.lastPathPointTime = System.currentTimeMillis();
         }

         this.updateProgressBar();
      }
   }

   public void stopBlinkLag() {
      if (this.blinkLagActive) {
         this.blinkLagActive = false;
         this.vec3d = null;
         this.startHealth = -1.0F;
         this.entity2 = null;
         this.otherClientPlayerEntity = null;
         this.vec3d2 = null;
         this.vec3d3 = null;
         BlinkPacketQueue.reset();
         this.dismissProgressBar();
      }
   }

   public boolean shouldReleaseLag() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<KillAura> clazz = KillAura.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      Class clazz3 = clazz2;
      if (moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz3, var1)).findFirst().orElseThrow().isEnabled()) {
         moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Scaffold> clazz4 = Scaffold.class;
         moduleManager2 = moduleManager;
         clazz2 = clazz4;
         Class clazz5 = clazz2;
         if (!moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz5, var1)).findFirst().orElseThrow().isEnabled()) {
            if (this.otherClientPlayerEntity != null && this.entity != null) {
               boolean flag;
               if (this.entity.distanceTo(this.otherClientPlayerEntity) < this.entity.distanceTo(Module.minecraftClient.player)) {
                  flag = true;
               } else {
                  flag = false;
               }

               return flag;
            }

            moduleManager = Southside.INSTANCE.getModuleManager();
            Class<Blink> clazz6 = Blink.class;
            moduleManager2 = moduleManager;
            Class clazz7 = clazz6;
            Blink blink = (Blink)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz7, var1)).findFirst().orElseThrow();
            moduleManager = Southside.INSTANCE.getModuleManager();
            Class<Scaffold> clazz8 = Scaffold.class;
            moduleManager2 = moduleManager;
            Class clazz9 = clazz8;
            Scaffold scaffold = (Scaffold)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz9, var1)).findFirst().orElseThrow();
            boolean flag2;
            if ((blink == null || !blink.isEnabled()) && (scaffold == null || !scaffold.isEnabled())) {
               flag2 = false;
            } else {
               flag2 = true;
            }

            return flag2;
         }
      }

      return true;
   }

   public FakeLag() {
      super(Category.Misc, "FakeLag");
   }

   public void stopHeldLag() {
      if (this.heldLagActive) {
         this.stopLagAndClear();
         BlinkPacketQueue.reset();
      }
   }

   public final boolean isLagTarget(Entity entity, boolean flag) {
      if (entity != null && !(entity instanceof EndCrystalEntity)) {
         if (entity instanceof LivingEntity livingEntity && entity != Module.minecraftClient.player && livingEntity.isAlive() && !livingEntity.isInvisible()) {
            if (entity instanceof PlayerEntity) {
               return this.isPlayerTargetValid((PlayerEntity)entity, flag);
            }

            if (this.isHostileEntity(entity)) {
               return false;
            }

            if (this.isPassiveOrAmbient(entity)) {
               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      this.updateProgressBar();
      if (this.antiBow.getValue() && Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Blink> clazz = Blink.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         Blink blink = (Blink)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
         if (blink == null || !blink.isEnabled()) {
            moduleManager = Southside.INSTANCE.getModuleManager();
            Class<Scaffold> clazz3 = Scaffold.class;
            moduleManager2 = moduleManager;
            Class clazz4 = clazz3;
            Class clazz5 = clazz4;
            if (moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz5, var1x)).findFirst().orElseThrow().isEnabled()) {
               if (this.blinkLagActive) {
                  this.stopBlinkLag();
               }
            } else if (KillAura.entity != null) {
               if (this.blinkLagActive) {
                  this.stopBlinkLag();
               }
            } else {
               boolean flag = false;
               ArrowEntity arrowEntity = null;
               double d = Double.MAX_VALUE;

               for (Entity entity : Module.minecraftClient.world.getEntities()) {
                  if (entity instanceof ArrowEntity) {
                     ArrowEntity arrowEntity2 = (ArrowEntity)entity;
                     if (!arrowEntity2.isInGround() && arrowEntity2.getOwner() != Module.minecraftClient.player) {
                        double d2 = (double)Module.minecraftClient.player.distanceTo(arrowEntity2);
                        if (!(d2 > (double)this.antiBowRange.getValue().floatValue())) {
                           flag = true;
                           if (d2 < d) {
                              d = d2;
                              arrowEntity = arrowEntity2;
                           }
                        }
                     }
                  }
               }

               if (flag && !this.blinkLagActive) {
                  if (this.heldLagActive) {
                     this.stopHeldLag();
                  }

                  this.startBlinkLag();
               }

               if (this.blinkLagActive) {
                  if (this.lagTimer.hasElapsed(this.delay.getValue().longValue())) {
                     BlinkPacketQueue.flush();
                     if (this.hitLog.getValue()) {
                        this.logHitResult("§etimeout");
                     }

                     this.stopBlinkLag();
                     return;
                  }

                  if (arrowEntity != null) {
                     Entity owner = arrowEntity.getOwner();
                     if (owner != null) {
                        this.entity2 = owner;
                     }

                     boolean flag2 = false;
                     Vec3d pos = arrowEntity.getPos();
                     Vec3d velocity = arrowEntity.getVelocity();
                     Vec3d vec3d = this.vec3d.subtract(pos);
                     double d3 = velocity.dotProduct(vec3d);
                     if (d3 > 0.0) {
                        double d4 = velocity.length();
                        if (d4 > 0.01) {
                           double d5 = vec3d.length();
                           double d6 = d5 / d4;
                           if (d6 <= 3.0) {
                              flag2 = true;
                           }
                        }

                        if (d <= 3.0) {
                           flag2 = true;
                        }
                     }

                     if (flag2) {
                        Module.minecraftClient.player.getHealth();
                        BlinkPacketQueue.flush();
                        this.vec3d = new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ());
                        this.recordPathPoint(this.vec3d);
                     }
                  }

                  if (!flag) {
                     if (this.hitLog.getValue()) {
                        this.logHitResult(null);
                     }

                     this.stopBlinkLag();
                  }
               }
            }
         }
      }
   }

   public void resendPathAfterInput() {
      if (this.inputTimer.hasElapsed((long)this.delay.getValue().intValue())
         || Module.minecraftClient.options.attackKey.isPressed()
         || Module.minecraftClient.options.useKey.isPressed()) {
         this.recordPathPoint(new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ()));
         BlinkPacketQueue.flush();
         this.inputTimer.reset();
      }
   }

   public final boolean isHostileEntity(Entity entity) {
      boolean flag;
      if (!(entity instanceof HostileEntity) && !(entity instanceof SlimeEntity) && !(entity instanceof GhastEntity) && !(entity instanceof EnderDragonEntity)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public void dismissProgressBar() {
      if (this.progressBarHandle != null) {
         this.progressBarHandle.dismiss();
         this.progressBarHandle = null;
      }
   }

   @Override
   public void onEnable$k() {
      this.stopLagAndClear();
      this.blinkLagActive = false;
      this.vec3d = null;
      this.vec3d2 = null;
      this.vec3d3 = null;
      this.dismissProgressBar();
   }

   public boolean shouldRenderLagBox() {
      if (this.renderPos.getValue()
         && Module.minecraftClient.player != null
         && (this.otherClientPlayerEntity != null || this.vec3d3 != null)
         && this.isEnabled()) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Blink> clazz = Blink.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         if (!((Blink)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow()).isEnabled()) {
            return true;
         }
      }

      return false;
   }

   public void logHitResult(String str) {
      if (Module.minecraftClient.player != null) {
         String str2 = "Unknown";
         if (this.entity2 instanceof PlayerEntity playerEntity) {
            String str3;
            if (playerEntity.getGameProfile() != null) {
               str3 = playerEntity.getGameProfile().getName();
            } else {
               str3 = playerEntity.getName().getString();
            }

            str2 = str3;
         } else if (this.entity2 != null) {
            str2 = this.entity2.getName().getString();
         }

         float health = Module.minecraftClient.player.getHealth();
         float f2;
         if (this.startHealth > 0.0F) {
            f2 = this.startHealth - health;
         } else {
            f2 = 0.0F;
         }

         float f3 = f2;
         if (f2 < 0.0F) {
            f3 = 0.0F;
         }

         int n = 0;
         PlayerListEntry playerListEntry = Module.minecraftClient.player.networkHandler.getPlayerListEntry(Module.minecraftClient.player.getUuid());
         if (playerListEntry != null) {
            n = playerListEntry.getLatency();
         }

         String str4;
         if (str != null) {
            str4 = str;
         } else {
            String str5;
            if (f3 <= 0.0F) {
               str5 = "§amiss";
            } else {
               String[] strs = STRING_ARRAY;
               str5 = strs[13];
            }

            str4 = str5;
         }

         String str6 = String.format("Target: §f%s §7| Dmg: §f%.1f §7| Ping: §f%dms §7| Type: %s", str2, f3, n, str4);
         long l = 68720743407206L;
         Object[] objs = new Object[0];
         String str7 = str6;
         String str8 = str7;
         Object[] objs2 = objs;
         String str9 = str8;
         Object[] objs3 = objs2;
         if (str9 != null && MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud2 = chatHud;
            String str10 = str9;
            Object[] objs4 = objs3;
            String str11 = str10;

            for (Object obj : objs4) {
               String str12;
               String str13;
               String str14;
               if (obj != null) {
                  String str15 = "\\{}";
                  str14 = obj.toString();
                  str13 = str15;
                  str12 = str11;
               } else {
                  str14 = "null";
                  str13 = "\\{}";
                  str12 = str11;
               }

               str11 = str12.replaceFirst(str13, str14);
            }

            chatHud2.addMessage(mutableText.append(Text.literal(str11)));
         }
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.shouldRenderLagBox()) {
         Vec3d vec3d;
         if (this.vec3d2 != null && this.vec3d3 != null) {
            long l = System.currentTimeMillis();
            long lastPathPointTime = l - this.lastPathPointTime;
            float f;
            if (this.blinkLagActive) {
               f = 50.0F;
            } else {
               f = this.delay.getValue().floatValue();
            }

            float f2 = Math.min(1.0F, (float)lastPathPointTime / f);
            double d = this.vec3d2.x + (this.vec3d3.x - this.vec3d2.x) * (double)f2;
            double d2 = this.vec3d2.y + (this.vec3d3.y - this.vec3d2.y) * (double)f2;
            double d3 = this.vec3d2.z + (this.vec3d3.z - this.vec3d2.z) * (double)f2;
            vec3d = new Vec3d(d, d2, d3);
         } else {
            if (this.vec3d3 == null) {
               return;
            }

            vec3d = this.vec3d3;
         }

         float f3 = 0.3F;
         float f4 = 1.8F;
         Box box = new Box(vec3d.x - (double)f3, vec3d.y, vec3d.z - (double)f3, vec3d.x + (double)f3, vec3d.y + (double)f4, vec3d.z + (double)f3)
            .expand(0.2);
         Color color = this.boxColor.getValue().toAwtColor();
         double maxZ = box.maxZ;
         double maxY = box.maxY;
         double maxX = box.maxX;
         double minZ = box.minZ;
         double minY = box.minY;
         double minX = box.minX;
         int n = MeshBuffers.quadBatch.addVertex(minX, minY, minZ).color(color).vertex();
         int n2 = MeshBuffers.quadBatch.addVertex(minX, minY, maxZ).color(color).vertex();
         int n3 = MeshBuffers.quadBatch.addVertex(maxX, minY, minZ).color(color).vertex();
         int n4 = MeshBuffers.quadBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
         int n5 = MeshBuffers.quadBatch.addVertex(minX, maxY, minZ).color(color).vertex();
         int n6 = MeshBuffers.quadBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
         int n7 = MeshBuffers.quadBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
         int n8 = MeshBuffers.quadBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
         MeshBuffers.quadBatch.addQuad(n, n2, n6, n5);
         MeshBuffers.quadBatch.addQuad(n3, n7, n8, n4);
         MeshBuffers.quadBatch.addQuad(n, n5, n7, n3);
         MeshBuffers.quadBatch.addQuad(n2, n4, n8, n6);
         MeshBuffers.quadBatch.addQuad(n, n3, n4, n2);
         MeshBuffers.quadBatch.addQuad(n5, n6, n8, n7);
      }
   }

   public void spawnFakePlayer() {
      this.otherClientPlayerEntity = new OtherClientPlayerEntity(Module.minecraftClient.world, Module.minecraftClient.player.getGameProfile());
      this.otherClientPlayerEntity.copyPositionAndRotation(Module.minecraftClient.player);
      this.otherClientPlayerEntity.headYaw = Module.minecraftClient.player.headYaw;
   }

   public void stopLagAndClear() {
      this.otherClientPlayerEntity = null;
      this.inputTimer.reset();
      this.heldLagActive = false;
      this.entity = null;
      this.vec3d2 = null;
      this.vec3d3 = null;
      this.dismissProgressBar();
   }

   public final boolean isPassiveOrAmbient(Entity entity) {
      boolean flag;
      if (!(entity instanceof AnimalEntity)
         && !(entity instanceof SquidEntity)
         && !(entity instanceof GolemEntity)
         && !(entity instanceof VillagerEntity)
         && !(entity instanceof BatEntity)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public void beginHeldLag() {
      if (BlinkPacketQueue.startLag()) {
         this.heldLagActive = true;
         Vec3d vec3d = new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ());
         this.vec3d2 = vec3d;
         this.vec3d3 = vec3d;
         this.lastPathPointTime = System.currentTimeMillis();
      }
   }

   @EventTarget(
      priority = 100
   )
   public void onUpdate(UpdateEvent updateEvent) {
      if (!this.blinkLagActive) {
         if (this.shouldReleaseLag()) {
            this.stopHeldLag();
         } else if (KillAura.entity != null && Module.minecraftClient.player.distanceTo(KillAura.entity) <= this.releaseRange.getValue().floatValue()) {
            this.stopHeldLag();
         } else {
            if (this.hasLagTarget()) {
               if (!this.heldLagActive) {
                  this.beginHeldLag();
               }

               this.resendPathAfterInput();
            } else {
               this.stopHeldLag();
            }
         }
      }
   }

   public boolean hasLagTarget() {
      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         if (this.isLagTarget(entity, true) && Module.minecraftClient.player.distanceTo(entity) <= this.startRange.getValue().floatValue()) {
            this.entity = entity;
            return true;
         }
      }

      return false;
   }
}
