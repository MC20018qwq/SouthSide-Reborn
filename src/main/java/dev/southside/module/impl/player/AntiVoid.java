package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.config.ConfigurableHolder;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ChatUtil;
import dev.southside.util.ElapsedTimer;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.TimerSpeed;
import dev.southside.util.player.MovementPredictor;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.player.VoidUtil;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.entity.Entity;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class AntiVoid extends Module {
   public final NumberSetting fallDistance = new NumberSetting("Fall Distance", 3, 1, 10, 1);
   public final BooleanSetting debug = new BooleanSetting("Debug", false);
   public final NumberSetting maxAttemptTimes = new NumberSetting("Max Attempt Times", 1, 80422696680799L, 2, 5);
   public AntiVoid.AntiVoidCalculator currentCalculator;
   public int attemptCount;
   public boolean inputBlocked;
   public boolean stuckActivated;
   public boolean pearlThrown;
   public boolean scaffoldActivated;
   public boolean scaffoldAllowed;
   public boolean throwAttempted;

   public static MinecraftClient getClient() {
      return Module.minecraftClient;
   }

   @Override
   public void onDisable() {
      this.pearlThrown = false;
      this.throwAttempted = false;
      this.scaffoldAllowed = false;
      StealerB.getObfuscatedState();
      this.resetCalculator();
      if (this.scaffoldActivated) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Scaffold> clazz = Scaffold.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         ((Scaffold)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow()).setEnabledSilently(false);
         this.scaffoldActivated = false;
      }

      if (this.stuckActivated) {
         ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
         Class<Stuck> clazz3 = Stuck.class;
         ModuleManager moduleManager4 = moduleManager3;
         Class clazz4 = clazz3;
         ((Stuck)moduleManager4.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz4, var1)).findFirst().orElseThrow()).setEnabledSilently(false);
         this.stuckActivated = false;
      }

      super.onDisable();
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (Module.minecraftClient.player != null) {
         if (Module.minecraftClient.player.isOnGround()) {
            this.attemptCount = 0;
            this.throwAttempted = false;
            this.pearlThrown = false;
            this.scaffoldAllowed = false;
            this.resetCalculator();
            if (this.scaffoldActivated) {
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Class<Scaffold> clazz = Scaffold.class;
               ModuleManager moduleManager2 = moduleManager;
               Class clazz2 = clazz;
               ((Scaffold)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow())
                  .setEnabledSilently(false);
               this.scaffoldActivated = false;
            }

            if (!this.inputBlocked && !this.pearlThrown && this.stuckActivated) {
               ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
               Class<Stuck> clazz3 = Stuck.class;
               ModuleManager moduleManager4 = moduleManager3;
               Class clazz4 = clazz3;
               ((Stuck)moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow())
                  .setEnabledSilently(false);
               this.stuckActivated = false;
            }
         }

         if (motionEvent.getPhase() == EventPhase.POST) {
            if (this.currentCalculator != null && this.currentCalculator.hasResult) {
               Rotation rotation = this.currentCalculator.rotation;
               BlockPos landingBlockPos = this.currentCalculator.landingBlockPos;
               double score = this.currentCalculator.score;
               BlockPos blockPos = landingBlockPos;
               StealerB.getObfuscatedState();
               boolean flag;
               if (blockPos != null && Module.minecraftClient.world != null) {
                  BlockPos blockPos2 = blockPos.down();
                  if (!Module.minecraftClient.world.getBlockState(blockPos2).isSolidBlock(Module.minecraftClient.world, blockPos2)) {
                     flag = true;
                  } else {
                     flag = false;
                  }
               } else {
                  flag = false;
               }

               boolean flag2;
               if (rotation != null && score >= 0.15) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }

               if (this.debug.getValue() && rotation != null && score < 0.15) {
                  String str = String.format("§a[AntiVoid] §c分数过低 %.3f，放弃投掷（避免浪费珍珠）", score);
                  long l = 83476882149184L;
                  Object[] objs = new Object[0];
                  String str2 = str;
                  String str3 = str2;
                  Object[] objs2 = objs;
                  if (str3 != null && MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                     ChatHud chatHud2 = chatHud;
                     String str4 = str3;
                     Object[] objs3 = objs2;
                     String str5 = str4;

                     for (Object obj : objs3) {
                        String str6;
                        String str7;
                        String str8;
                        if (obj != null) {
                           String str9 = "\\{}";
                           str8 = obj.toString();
                           str7 = str9;
                           str6 = str5;
                        } else {
                           str8 = "null";
                           str7 = "\\{}";
                           str6 = str5;
                        }

                        str5 = str6.replaceFirst(str7, str8);
                     }

                     chatHud2.addMessage(mutableText.append(Text.literal(str5).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                  }
               }

               if (flag2 && !this.throwAttempted) {
                  this.pearlThrown = true;
                  this.scaffoldAllowed = flag;
               }

               this.resetCalculator();
               if (flag2 && !this.throwAttempted) {
                  Rotation rotation2 = rotation;
                  if (rotation2 != null && Module.minecraftClient.player != null && Module.minecraftClient.interactionManager != null) {
                     MinecraftInstance.client.player.setYaw(rotation2.yaw);
                     MinecraftInstance.client.player.setPitch(rotation2.pitch);
                     float f = Module.minecraftClient.options.getMouseSensitivity().getValue().floatValue();
                     float f2 = f * 0.6F + 0.2F;
                     float f3 = f2 * f2 * f2 * 1.2F;
                     rotation2.yaw = rotation2.yaw - rotation2.yaw % f3;
                     rotation2.pitch = rotation2.pitch - rotation2.pitch % f3;
                     Module.minecraftClient
                        .player
                        .networkHandler
                        .sendPacket(
                           new LookAndOnGround(
                              rotation2.yaw, rotation2.pitch, Module.minecraftClient.player.isOnGround(), Module.minecraftClient.player.horizontalCollision
                           )
                        );
                     Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
                     Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND);
                     if (this.debug.getValue()) {
                        String str10 = String.format("§a[AntiVoid] §f投掷珍珠 yaw=%.1f pitch=%.1f", rotation2.yaw, rotation2.pitch);
                        long l2 = 68720743407206L;
                        Object[] objs4 = new Object[0];
                        String str11 = str10;
                        String str12 = str11;
                        Object[] objs5 = objs4;
                        String str13 = str12;
                        Object[] objs6 = objs5;
                        if (str13 != null && MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText2 = Text.empty().append(ChatUtil.chatPrefix);
                           ChatHud chatHud4 = chatHud3;
                           String str14 = str13;
                           Object[] objs7 = objs6;
                           String str15 = str14;

                           for (Object obj2 : objs7) {
                              String str16;
                              String str17;
                              String str18;
                              if (obj2 != null) {
                                 String str19 = "\\{}";
                                 str18 = obj2.toString();
                                 str17 = str19;
                                 str16 = str15;
                              } else {
                                 str18 = "null";
                                 str17 = "\\{}";
                                 str16 = str15;
                              }

                              str15 = str16.replaceFirst(str17, str18);
                           }

                           chatHud4.addMessage(mutableText2.append(Text.literal(str15)));
                        }
                     }
                  }

                  this.throwAttempted = true;
               } else if (this.debug.getValue() && rotation == null) {
                  Object[] objs8 = new Object[]{83476882149184L, "AntiVoid: 未能找到可用的珍珠角度", new Object[0]};
                  String str20 = "AntiVoid: 未能找到可用的珍珠角度";
                  Object[] objs9 = (Object[])objs8[2];
                  if (MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
                     Object[] objs10 = new Object[]{str20, 6303195427365L, objs9};
                     MutableText mutableText4 = mutableText3;
                     ChatHud chatHud6 = chatHud5;
                     String str21 = "AntiVoid: 未能找到可用的珍珠角度";
                     Object[] objs11 = (Object[])objs10[2];
                     String str22 = str21;

                     for (Object obj3 : objs11) {
                        String str23;
                        String str24;
                        String str25;
                        if (obj3 != null) {
                           String str26 = "\\{}";
                           str25 = obj3.toString();
                           str24 = str26;
                           str23 = str22;
                        } else {
                           str25 = "null";
                           str24 = "\\{}";
                           str23 = str22;
                        }

                        str22 = str23.replaceFirst(str24, str25);
                     }

                     chatHud6.addMessage(mutableText4.append(Text.literal(str22).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                  }
               }
            }
         } else if (!this.inputBlocked && !this.pearlThrown && !this.throwAttempted) {
            boolean flag3;
            if (Module.minecraftClient.player.getVelocity().y < 0.1
               && new MovementPredictor(Module.minecraftClient.player).predictPlacementPos(60) == null
               && !VoidUtil.hasGroundBelow(
                  Module.minecraftClient.player.getY() + (double)Module.minecraftClient.player.getEyeHeight(Module.minecraftClient.player.getPose())
               )
               && Module.minecraftClient.player.fallDistance > this.fallDistance.getValue().floatValue()) {
               flag3 = true;
            } else {
               flag3 = false;
            }

            if (flag3) {
               if (!(Module.minecraftClient.player.getVelocity().y >= -1.0) && !Module.minecraftClient.player.isOnGround()) {
                  if (this.attemptCount < this.maxAttemptTimes.getValue().intValue()) {
                     int enderPearlSlot = this.findEnderPearlSlot();
                     if (enderPearlSlot != -1) {
                        this.attemptCount++;
                        Module.minecraftClient.player.getInventory().selectedSlot = enderPearlSlot;
                        this.startPearlCalculation();
                     } else {
                        if (this.debug.getValue()) {
                           Object[] objs12 = new Object[]{83476882149184L, "AntiVoid: 热键栏中没有珍珠", new Object[0]};
                           String str27 = "AntiVoid: 热键栏中没有珍珠";
                           Object[] objs13 = (Object[])objs12[2];
                           if (MinecraftClient.getInstance().inGameHud != null) {
                              ChatHud chatHud7 = MinecraftClient.getInstance().inGameHud.getChatHud();
                              MutableText mutableText5 = Text.empty().append(ChatUtil.chatPrefix);
                              Object[] objs14 = new Object[]{str27, 6303195427365L, objs13};
                              MutableText mutableText6 = mutableText5;
                              ChatHud chatHud8 = chatHud7;
                              String str28 = "AntiVoid: 热键栏中没有珍珠";
                              Object[] objs15 = (Object[])objs14[2];
                              String str29 = str28;

                              for (Object obj4 : objs15) {
                                 String str30;
                                 String str31;
                                 String str32;
                                 if (obj4 != null) {
                                    String str33 = "\\{}";
                                    str32 = obj4.toString();
                                    str31 = str33;
                                    str30 = str29;
                                 } else {
                                    str32 = "null";
                                    str31 = "\\{}";
                                    str30 = str29;
                                 }

                                 str29 = str30.replaceFirst(str31, str32);
                              }

                              chatHud8.addMessage(mutableText6.append(Text.literal(str29).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public int findEnderPearlSlot() {
      for (int i = 0; i < 9; i++) {
         if (Module.minecraftClient.player.getInventory().getStack(i).getItem() instanceof EnderPearlItem) {
            return i;
         }
      }

      return -1;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getDirection() == PacketDirection.RECEIVE) {
         if (packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
            this.pearlThrown = false;
            if (this.scaffoldAllowed && Module.minecraftClient.player != null && !Module.minecraftClient.player.isOnGround()) {
               StealerB.getObfuscatedState();
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Class<Scaffold> clazz = Scaffold.class;
               ModuleManager moduleManager2 = moduleManager;
               Class clazz2 = clazz;
               Scaffold scaffold = (Scaffold)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
               if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && scaffold.countBlockItemsInMainInventory() > 0) {
                  if (!scaffold.isEnabled()) {
                     scaffold.setEnabledSilently(true);
                     this.scaffoldActivated = true;
                  } else {
                     this.scaffoldActivated = false;
                  }
               }
            }

            this.scaffoldAllowed = false;
            if (!this.inputBlocked && !this.pearlThrown && this.stuckActivated) {
               ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
               Class<Stuck> clazz3 = Stuck.class;
               ModuleManager moduleManager4 = moduleManager3;
               Class clazz4 = clazz3;
               ((Stuck)moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow())
                  .setEnabledSilently(false);
               this.stuckActivated = false;
            }
         }
      }
   }

   public static MinecraftClient getClientInstance() {
      return Module.minecraftClient;
   }

   public void resetCalculator() {
      if (this.currentCalculator != null) {
         if (!this.currentCalculator.hasResult) {
            this.currentCalculator.cancel();
         }

         this.currentCalculator = null;
      }

      this.inputBlocked = false;
      if (!this.inputBlocked && !this.pearlThrown && this.stuckActivated) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Stuck> clazz = Stuck.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         ((Stuck)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow()).setEnabledSilently(false);
         this.stuckActivated = false;
      }
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      if (this.inputBlocked) {
         keyboardInputTickEvent.setCancelled(true);
      }
   }

   public void startPearlCalculation() {
      this.inputBlocked = true;
      double d = Module.minecraftClient.player.getVelocity().y;
      this.currentCalculator = new AntiVoid.AntiVoidCalculator(
         Module.minecraftClient.player.getX(),
         Module.minecraftClient.player.getY(),
         Module.minecraftClient.player.getZ(),
         d - 0.05,
         d + 0.05,
         Module.minecraftClient.player.getYaw(),
         Module.minecraftClient.player.getPitch(),
         this.debug.getValue()
      );
      this.currentCalculator.start();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<Stuck> clazz = Stuck.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      Stuck stuck = (Stuck)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
      if (!stuck.isEnabled()) {
         stuck.setEnabledSilently(true);
         this.stuckActivated = true;
      } else {
         this.stuckActivated = false;
      }
   }

   public static MinecraftClient getMinecraftClient() {
      return Module.minecraftClient;
   }

   public AntiVoid() {
      super(Category.Player, "AntiVoid", "Automatically throws ender pearls when falling into the void");
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (this.debug.getValue() && Module.minecraftClient.player != null) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         ConfigurableHolder.LandingAssessor landingAssessor = new ConfigurableHolder.LandingAssessor(
            Module.minecraftClient.player.getX(),
            Module.minecraftClient.player.getY(),
            Module.minecraftClient.player.getZ(),
            Module.minecraftClient.player.getVelocity().y - 0.01,
            Module.minecraftClient.player.getVelocity().y + 0.02
         );
         Rotation rotation = RotationUtil.client.player == null && RotationUtil.currentRotation != null
            ? RotationUtil.currentRotation
            : (
               RotationUtil.client.player == null && RotationUtil.currentRotation == null
                  ? new Rotation(0.0F, 0.0F)
                  : (
                     RotationUtil.currentRotation == null
                        ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                        : RotationUtil.currentRotation
                  )
            );
         String str = "assessment: " + landingAssessor.evaluateRotationGrid(rotation);
         String str2 = "(" + Module.minecraftClient.player.getYaw() + ", " + Module.minecraftClient.player.getPitch() + ")";
         instance.beginFrame(74081765030516L, true, var3 -> renderDebugText(instance, str, str2, var3));
      }
   }

   public static void renderDebugText(NanoVGRenderer nanoVGRenderer, String str, String str2, long l) {
      nanoVGRenderer.drawTextLeftTop(l, str, 20.0F, 20.0F, Color.WHITE.getRGB(), 12.0F, FontRegistry.interRegular);
      nanoVGRenderer.drawTextLeftTop(l, str2, 20.0F, 35.0F, Color.WHITE.getRGB(), 12.0F, FontRegistry.interRegular);
   }

   public static class AntiVoidCalculator extends Thread {
      public static final long cy = 30L;
      public final ConfigurableHolder.LandingAssessor assessor;
      public final float initialYaw;
      public final float pitch;
      public final boolean debug;
      public volatile boolean cancelled;
      public double score;
      public Rotation rotation;
      public BlockPos landingBlockPos;
      public boolean hasResult;
      public int evaluationCount;
      public static String[] STRING_ARRAY;
      public static Map dp4;
      public static Map dq2;

      public static float clampPitch(float f) {
         return MathHelper.clamp(f, -89.9F, 89.9F);
      }

      static {
         clinit$body();
      }

      public void cancel() {
         this.cancelled = true;
      }

      public BlockPos getLandingBlockPos(Rotation rotation) {
         StealerB.getObfuscatedState();
         ConfigurableHolder.ProjectileSimulationResult projectileSimulationResult = this.simulateProjectile(rotation);
         return projectileSimulationResult != null && projectileSimulationResult.getHitResult() != null ? projectileSimulationResult.getHitResult().getBlockPos() : null;
      }

      public ConfigurableHolder.ProjectileSimulationResult simulateProjectile(Rotation rotation) {
         if (rotation != null && AntiVoid.getClient().player != null) {
            Rotation rotation2;
            label66: {
               Rotation rotation3;
               label72: {
                  rotation2 = new Rotation(rotation.yaw, rotation.pitch, rotation.vec3d, rotation.vec3d2);
                  String marker = Rotation.getMarker();
                  float f;
                  int n = (f = rotation2.pitch - 90.0F) == 0.0F ? 0 : (f < 0.0F ? -1 : 1);
                  int n2;
                  if (marker == null) {
                     n2 = n;
                  } else {
                     if (n > 0) {
                        rotation2.pitch = 90.0F;
                     }

                     if (marker == null) {
                        rotation3 = rotation2;
                        break label72;
                     }

                     float f2;
                     n2 = (f2 = rotation2.pitch - -90.0F) == 0.0F ? 0 : (f2 < 0.0F ? -1 : 1);
                  }

                  if (n2 >= 0) {
                     break label66;
                  }

                  rotation3 = rotation2;
               }

               rotation3.pitch = -90.0F;
            }

            float f3 = 1.5F;
            f3 = 0.03F;
            f3 = 0.25F;
            f3 = 0.99F;
            double d = this.assessor.startX - (double)(MathHelper.cos(rotation2.yaw / 180.0F * (float) Math.PI) * 0.16F);
            double d2 = this.assessor.startY
               + (double)AntiVoid.getClientInstance().player.getEyeHeight(AntiVoid.getMinecraftClient().player.getPose())
               - 0.1F;
            double d3 = this.assessor.startZ - (double)(MathHelper.sin(rotation2.yaw / 180.0F * (float) Math.PI) * 0.16F);
            double d4 = (double)(-MathHelper.sin(rotation2.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(rotation2.pitch / 180.0F * (float) Math.PI)) * 0.4;
            double d5 = (double)(-MathHelper.sin(rotation2.pitch / 180.0F * (float) Math.PI)) * 0.4;
            double d6 = (double)(MathHelper.cos(rotation2.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(rotation2.pitch / 180.0F * (float) Math.PI)) * 0.4;
            float f4 = MathHelper.sqrt((float)(d4 * d4 + d5 * d5 + d6 * d6));
            d4 /= (double)f4;
            d5 /= (double)f4;
            d6 /= (double)f4;
            d4 *= 1.5;
            d5 *= 1.5;
            d6 *= 1.5;
            double d7 = (this.assessor.minVelocityY + this.assessor.maxVelocityY) * 0.5;
            d5 += d7;
            double d8 = 0.03F;
            double d9 = 0.25;
            double d10 = 0.99F;
            double d11 = d;
            double d12 = d2;
            double d13 = d3;
            double d14 = d4;
            double d15 = d5;
            double d16 = d6;
            double d17 = d10;
            double d18 = d9;
            double d19 = d8;
            boolean flag = false;
            BlockHitResult blockHitResult = null;
            boolean flag2 = false;
            boolean flag3 = false;
            int n3 = 0;

            while (!flag2 && d12 > -60.0) {
               n3++;
               Vec3d vec3d = new Vec3d(d11, d12, d13);
               Vec3d vec3d2 = new Vec3d(d11 + d14, d12 + d15, d13 + d16);
               BlockHitResult blockHitResult2 = MinecraftInstance.client
                  .world
                  .raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.ANY, MinecraftInstance.client.player));
               if (blockHitResult2 != null && blockHitResult2.getType() == Type.BLOCK) {
                  flag2 = true;
                  blockHitResult = blockHitResult2;
                  vec3d2 = blockHitResult2.getPos();
               }

               Box box = new Box(d11 - d18, d12 - d18, d13 - d18, d11 + d18, d12 + d18, d13 + d18);

               for (Entity entity : MinecraftInstance.client.world.getOtherEntities(null, box.expand(d14, d15, d16).expand(1.0, 1.0, 1.0))) {
                  if (entity.canHit() && entity != MinecraftInstance.client.player) {
                     Box box2 = entity.getBoundingBox().expand(d18, d18, d18);
                     Optional optional = box2.raycast(vec3d, vec3d2);
                     if (optional.isPresent()) {
                        flag3 = true;
                        flag2 = true;
                        blockHitResult = new BlockHitResult((Vec3d)optional.get(), null, BlockPos.ORIGIN, false);
                     }
                  }
               }

               d11 += d14;
               d12 += d15;
               d13 += d16;
               BlockPos blockPos = new BlockPos((int)Math.floor(d11), (int)Math.floor(d12), (int)Math.floor(d13));
               BlockState blockState = MinecraftInstance.client.world.getBlockState(blockPos);
               if (blockState.isOf(Blocks.WATER)) {
                  d14 *= 0.6;
                  d15 *= 0.6;
                  d16 *= 0.6;
               } else {
                  d14 *= d17;
                  d15 *= d17;
                  d16 *= d17;
               }

               d15 -= d19;
            }

            return new ConfigurableHolder.ProjectileSimulationResult(d11, d12, d13, flag3, flag2, blockHitResult, n3);
         } else {
            return null;
         }
      }

      // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      @SneakyThrows
      @Override
      public void run() {
         ElapsedTimer elapsedTimer = new ElapsedTimer();
         Rotation rotation = null;
         double d2 = -1.0;
         boolean flag = false /* VF: Semaphore variable */;

         try {
            flag = true;
            float[] fs = new float[9];

            for (int i = 0; i < 8; i++) {
               fs[i] = MathHelper.wrapDegrees((float)i * 45.0F);
            }

            fs[8] = this.initialYaw;
            float[] fs2 = new float[]{-40.0F, -20.0F, 0.0F, 20.0F, 45.0F};
            float[] fs3 = new float[3];
            float[] fs4 = new float[3];
            double[] ds = new double[]{-1.0, -1.0, -1.0};
            double d3 = (this.assessor.minVelocityY + this.assessor.maxVelocityY) * 0.5;

            for (float f2 : fs) {
               label783:
               for (float f3 : fs2) {
                  boolean cancelled = this.cancelled;
                  if (!cancelled && elapsedTimer.getElapsed() <= 30L) {
                     Rotation rotation2 = new Rotation(f2, clampPitch(f3));
                     double d4 = this.assessor.evaluate(rotation2, d3, this.debug);
                     this.evaluationCount++;
                     int n2 = 0;

                     while (true) {
                        if (n2 < 3) {
                           if (!(d4 > ds[n2])) {
                              n2++;
                              continue;
                           } else {
                              for (int j = 2; j > n2; j--) {
                                 fs3[j] = fs3[j - 1];
                                 fs4[j] = fs4[j - 1];
                                 ds[j] = ds[j - 1];
                              }

                              fs3[n2] = f2;
                              fs4[n2] = f3;
                              ds[n2] = d4;
                           }
                        }
                        continue label783;
                     }
                  }
               }
            }

            if (this.debug) {
               StringBuilder stringBuilder = new StringBuilder("§a[AntiVoid] §ePhase 0§f 候选筛选 (");
               stringBuilder.append(this.evaluationCount).append(" evals, ").append(elapsedTimer.getElapsed()).append("ms)");

               for (int k = 0; k < 3 && ds[k] > 0.0; k++) {
                  stringBuilder.append(String.format("\n  §7#%d§f yaw=%.0f pitch=%.0f score=%.3f", k + 1, fs3[k], fs4[k], ds[k]));
               }

               String string = stringBuilder.toString();
               long l = 68720743407206L;
               Object[] objs = new Object[0];
               String str = string;
               String str2 = str;
               Object[] objs2 = objs;
               String str3 = str2;
               Object[] objs3 = objs2;
               TimerSpeed.getMarker();
               if (str3 != null && MinecraftClient.getInstance().inGameHud != null) {
                  ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                  MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                  ChatHud chatHud2 = chatHud;
                  String str4 = str3;
                  Object[] objs4 = objs3;
                  String str5 = str4;

                  for (Object obj : objs4) {
                     String str6 = "\\{}";
                     String str7;
                     String str8;
                     String str9;
                     if (obj != null) {
                        str9 = obj.toString();
                        str8 = str6;
                        str7 = str5;
                     } else {
                        str9 = "null";
                        str8 = str6;
                        str7 = str5;
                     }

                     str5 = str7.replaceFirst(str8, str9);
                  }

                  chatHud2.addMessage(mutableText.append(Text.literal(str5)));
               }
            }

            double d5;
            int n3 = (d5 = ds[0] - d2) == 0.0 ? 0 : (d5 < 0.0 ? -1 : 1);
            if (n3 > 0) {
               double d6 = ds[0];
               d2 = d6;
               rotation = new Rotation(fs3[0], fs4[0]);
            }

            int n4 = 0;

            for (int m = 0; m < 3; m++) {
               double d7;
               int n5 = (d7 = ds[m] - 0.0) == 0.0 ? 0 : (d7 < 0.0 ? -1 : 1);
               if (n5 <= 0) {
                  break;
               }

               boolean cancelled2 = this.cancelled;
               if (cancelled2 || elapsedTimer.getElapsed() > 30L) {
                  break;
               }

               float f4 = fs3[m];
               float f5 = fs4[m];

               for (float f6 = f4 - 15.0F; f6 <= f4 + 15.0F; f6 += 3.0F) {
                  for (float f7 = f5 - 10.0F; f7 <= f5 + 10.0F; f7 += 3.0F) {
                     boolean cancelled3 = this.cancelled;
                     if (cancelled3 || elapsedTimer.getElapsed() > 30L) {
                        break;
                     }

                     Rotation rotation3 = new Rotation(MathHelper.wrapDegrees(f6), clampPitch(f7));

                     double d8;
                     try {
                        d8 = this.assessor.evaluateRotationGrid(rotation3);
                     } catch (Exception exception) {
                        continue;
                     }

                     this.evaluationCount++;
                     n4++;
                     if (d8 > d2) {
                        d2 = d8;
                        rotation = new Rotation(rotation3.yaw, rotation3.pitch, rotation3.vec3d, rotation3.vec3d2);
                     }

                     if (d2 >= 0.85) {
                        break;
                     }
                  }

                  if (d2 >= 0.85) {
                     break;
                  }
               }

               if (d2 >= 0.85) {
                  break;
               }
            }

            if (this.debug) {
               String str10;
               if (rotation != null) {
                  str10 = String.format("yaw=%.1f pitch=%.1f score=%.3f", rotation.yaw, rotation.pitch, d2);
               } else {
                  String[] strs = STRING_ARRAY;
                  str10 = strs[11];
               }

               String str11 = String.format("§a[AntiVoid] §ePhase 1§f 局部细化 (%d evals, %dms) best: %s", n4, elapsedTimer.getElapsed(), str10);
               long l2 = 68720743407206L;
               Object[] objs5 = new Object[0];
               String str12 = str11;
               String str13 = str12;
               Object[] objs6 = objs5;
               String str14 = str13;
               Object[] objs7 = objs6;
               TimerSpeed.getMarker();
               if (str14 != null && MinecraftClient.getInstance().inGameHud != null) {
                  ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
                  MutableText mutableText2 = Text.empty().append(ChatUtil.chatPrefix);
                  ChatHud chatHud4 = chatHud3;
                  String str15 = str14;
                  Object[] objs8 = objs7;
                  String str16 = str15;

                  for (Object obj2 : objs8) {
                     String str17 = "\\{}";
                     String str18;
                     String str19;
                     String str20;
                     if (obj2 != null) {
                        str20 = obj2.toString();
                        str19 = str17;
                        str18 = str16;
                     } else {
                        str20 = "null";
                        str19 = str17;
                        str18 = str16;
                     }

                     str16 = str18.replaceFirst(str19, str20);
                  }

                  chatHud4.addMessage(mutableText2.append(Text.literal(str16)));
               }
            }

            if (rotation != null) {
               double d9;
               int n6 = (d9 = d2 - 0.9) == 0.0 ? 0 : (d9 < 0.0 ? -1 : 1);
               if (n6 < 0) {
                  boolean cancelled4 = this.cancelled;
                  if (!cancelled4) {
                     long l3;
                     int n7 = (l3 = elapsedTimer.getElapsed() - 30L) == 0L ? 0 : (l3 < 0L ? -1 : 1);
                     if (n7 < 0) {
                        int n8 = 0;
                        float yaw2 = rotation.yaw;
                        float pitch2 = rotation.pitch;

                        for (float f8 = yaw2 - 4.0F; f8 <= yaw2 + 4.0F; f8++) {
                           for (float f9 = pitch2 - 4.0F; f9 <= pitch2 + 4.0F; f9++) {
                              boolean cancelled5 = this.cancelled;
                              if (cancelled5 || elapsedTimer.getElapsed() > 30L) {
                                 break;
                              }

                              Rotation rotation4 = new Rotation(MathHelper.wrapDegrees(f8), clampPitch(f9));

                              double d10;
                              try {
                                 d10 = this.assessor.evaluateRotationGrid(rotation4);
                              } catch (Exception exception2) {
                                 continue;
                              }

                              this.evaluationCount++;
                              n8++;
                              if (d10 > d2) {
                                 d2 = d10;
                                 rotation = new Rotation(rotation4.yaw, rotation4.pitch, rotation4.vec3d, rotation4.vec3d2);
                              }

                              if (d2 >= 0.95) {
                                 break;
                              }
                           }

                           if (d2 >= 0.95) {
                              break;
                           }
                        }

                        if (this.debug) {
                           String str21 = String.format("yaw=%.1f pitch=%.1f score=%.3f", rotation.yaw, rotation.pitch, d2);
                           String str22 = String.format("§a[AntiVoid] §ePhase 2§f 精细微调 (%d evals, %dms) best: %s", n8, elapsedTimer.getElapsed(), str21);
                           long l4 = 68720743407206L;
                           Object[] objs9 = new Object[0];
                           String str23 = str22;
                           String str24 = str23;
                           Object[] objs10 = objs9;
                           String str25 = str24;
                           Object[] objs11 = objs10;
                           TimerSpeed.getMarker();
                           if (str25 == null) {
                              flag = false;
                           } else if (MinecraftClient.getInstance().inGameHud == null) {
                              flag = false;
                           } else {
                              ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
                              MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
                              ChatHud chatHud6 = chatHud5;
                              String str26 = str25;
                              Object[] objs12 = objs11;
                              String str27 = str26;

                              for (Object obj3 : objs12) {
                                 String str28 = "\\{}";
                                 String str29;
                                 String str30;
                                 String str31;
                                 if (obj3 != null) {
                                    str31 = obj3.toString();
                                    str30 = str28;
                                    str29 = str27;
                                 } else {
                                    str31 = "null";
                                    str30 = str28;
                                    str29 = str27;
                                 }

                                 str27 = str29.replaceFirst(str30, str31);
                              }

                              chatHud6.addMessage(mutableText3.append(Text.literal(str27)));
                              flag = false;
                           }
                        } else {
                           flag = false;
                        }
                     } else {
                        flag = false;
                     }
                  } else {
                     flag = false;
                  }
               } else {
                  flag = false;
               }
            } else {
               flag = false;
            }
         } finally {
            if (flag) {
               this.rotation = rotation;
               this.landingBlockPos = this.getLandingBlockPos(rotation);
               this.score = d2;
               this.hasResult = true;
               if (this.debug && !this.cancelled) {
                  long elapsed = elapsedTimer.getElapsed();
                  if (rotation != null) {
                     String str32;
                     if (this.landingBlockPos != null) {
                        str32 = String.format("(%d, %d, %d)", this.landingBlockPos.getX(), this.landingBlockPos.getY(), this.landingBlockPos.getZ());
                     } else {
                        String[] strs2 = STRING_ARRAY;
                        str32 = strs2[15];
                     }

                     BlockPos landingBlockPos = this.landingBlockPos;
                     BlockPos blockPos = landingBlockPos;
                     StealerB.getObfuscatedState();
                     boolean flag2;
                     if (blockPos != null && Module.minecraftClient.world != null) {
                        BlockPos blockPos2 = blockPos.down();
                        if (!Module.minecraftClient.world.getBlockState(blockPos2).isSolidBlock(Module.minecraftClient.world, blockPos2)) {
                           flag2 = true;
                        } else {
                           flag2 = false;
                        }
                     } else {
                        flag2 = false;
                     }

                     String str33 = String.format(
                        "§a[AntiVoid] §b完成§f yaw=%.1f pitch=%.1f score=%.3f | %d evals %dms | 落点=%s scaffold=%b",
                        rotation.yaw,
                        rotation.pitch,
                        d2,
                        this.evaluationCount,
                        elapsed,
                        str32,
                        flag2
                     );
                     long l5 = 68720743407206L;
                     Object[] objs13 = new Object[0];
                     String str34 = str33;
                     String str35 = str34;
                     Object[] objs14 = objs13;
                     String str36 = str35;
                     Object[] objs15 = objs14;
                     TimerSpeed.getMarker();
                     if (str36 != null && MinecraftClient.getInstance().inGameHud != null) {
                        ChatHud chatHud7 = MinecraftClient.getInstance().inGameHud.getChatHud();
                        MutableText mutableText4 = Text.empty().append(ChatUtil.chatPrefix);
                        ChatHud chatHud8 = chatHud7;
                        String str37 = str36;
                        Object[] objs16 = objs15;
                        String str38 = str37;

                        for (Object obj4 : objs16) {
                           String str39;
                           String str40;
                           String str41;
                           if (obj4 != null) {
                              String str42 = "\\{}";
                              str41 = obj4.toString();
                              str40 = str42;
                              str39 = str38;
                           } else {
                              str41 = "null";
                              str40 = "\\{}";
                              str39 = str38;
                           }

                           str38 = str39.replaceFirst(str40, str41);
                        }

                        chatHud8.addMessage(mutableText4.append(Text.literal(str38)));
                     }
                  } else {
                     String str43 = String.format("§a[AntiVoid] §c失败§f 未找到可用角度 | %d evals %dms", this.evaluationCount, elapsed);
                     long l6 = 83476882149184L;
                     Object[] objs17 = new Object[0];
                     String str44 = str43;
                     String str45 = str44;
                     Object[] objs18 = objs17;
                     if (str45 != null && MinecraftClient.getInstance().inGameHud != null) {
                        ChatHud chatHud9 = MinecraftClient.getInstance().inGameHud.getChatHud();
                        MutableText mutableText5 = Text.empty().append(ChatUtil.chatPrefix);
                        ChatHud chatHud10 = chatHud9;
                        String str46 = str45;
                        Object[] objs19 = objs18;
                        String str47 = str46;

                        for (Object obj5 : objs19) {
                           String str48;
                           String str49;
                           String str50;
                           if (obj5 != null) {
                              String str51 = "\\{}";
                              str50 = obj5.toString();
                              str49 = str51;
                              str48 = str47;
                           } else {
                              str50 = "null";
                              str49 = "\\{}";
                              str48 = str47;
                           }

                           str47 = str48.replaceFirst(str49, str50);
                        }

                        chatHud10.addMessage(mutableText5.append(Text.literal(str47).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                     }
                  }
               }
            }
         }

         this.rotation = rotation;
         this.landingBlockPos = this.getLandingBlockPos(rotation);
         this.score = d2;
         this.hasResult = true;
         if (this.debug && !this.cancelled) {
            long elapsed2 = elapsedTimer.getElapsed();
            if (rotation != null) {
               String str52;
               if (this.landingBlockPos != null) {
                  str52 = String.format("(%d, %d, %d)", this.landingBlockPos.getX(), this.landingBlockPos.getY(), this.landingBlockPos.getZ());
               } else {
                  String[] strs3 = STRING_ARRAY;
                  str52 = strs3[4];
               }

               BlockPos landingBlockPos2 = this.landingBlockPos;
               BlockPos blockPos3 = landingBlockPos2;
               StealerB.getObfuscatedState();
               boolean flag3;
               if (blockPos3 != null && Module.minecraftClient.world != null) {
                  BlockPos blockPos4 = blockPos3.down();
                  if (!Module.minecraftClient.world.getBlockState(blockPos4).isSolidBlock(Module.minecraftClient.world, blockPos4)) {
                     flag3 = true;
                  } else {
                     flag3 = false;
                  }
               } else {
                  flag3 = false;
               }

               String str53 = String.format(
                  "§a[AntiVoid] §b完成§f yaw=%.1f pitch=%.1f score=%.3f | %d evals %dms | 落点=%s scaffold=%b",
                  rotation.yaw,
                  rotation.pitch,
                  d2,
                  this.evaluationCount,
                  elapsed2,
                  str52,
                  flag3
               );
               long l7 = 68720743407206L;
               Object[] objs20 = new Object[0];
               String str54 = str53;
               String str55 = str54;
               Object[] objs21 = objs20;
               String str56 = str55;
               Object[] objs22 = objs21;
               TimerSpeed.getMarker();
               if (str56 != null && MinecraftClient.getInstance().inGameHud != null) {
                  ChatHud chatHud11 = MinecraftClient.getInstance().inGameHud.getChatHud();
                  MutableText mutableText6 = Text.empty().append(ChatUtil.chatPrefix);
                  ChatHud chatHud12 = chatHud11;
                  String str57 = str56;
                  Object[] objs23 = objs22;
                  String str58 = str57;

                  for (Object obj6 : objs23) {
                     String str59;
                     String str60;
                     String str61;
                     if (obj6 != null) {
                        String str62 = "\\{}";
                        str61 = obj6.toString();
                        str60 = str62;
                        str59 = str58;
                     } else {
                        str61 = "null";
                        str60 = "\\{}";
                        str59 = str58;
                     }

                     str58 = str59.replaceFirst(str60, str61);
                  }

                  chatHud12.addMessage(mutableText6.append(Text.literal(str58)));
               }
            } else {
               String str63 = String.format("§a[AntiVoid] §c失败§f 未找到可用角度 | %d evals %dms", this.evaluationCount, elapsed2);
               long l8 = 83476882149184L;
               Object[] objs24 = new Object[0];
               String str64 = str63;
               String str65 = str64;
               Object[] objs25 = objs24;
               if (str65 != null && MinecraftClient.getInstance().inGameHud != null) {
                  ChatHud chatHud13 = MinecraftClient.getInstance().inGameHud.getChatHud();
                  MutableText mutableText7 = Text.empty().append(ChatUtil.chatPrefix);
                  ChatHud chatHud14 = chatHud13;
                  String str66 = str65;
                  Object[] objs26 = objs25;
                  String str67 = str66;

                  for (Object obj7 : objs26) {
                     String str68;
                     String str69;
                     String str70;
                     if (obj7 != null) {
                        String str71 = "\\{}";
                        str70 = obj7.toString();
                        str69 = str71;
                        str68 = str67;
                     } else {
                        str70 = "null";
                        str69 = "\\{}";
                        str68 = str67;
                     }

                     str67 = str68.replaceFirst(str69, str70);
                  }

                  chatHud14.addMessage(mutableText7.append(Text.literal(str67).setStyle(Style.EMPTY.withColor(Formatting.RED))));
               }
            }
         }
      }

      private AntiVoidCalculator(double d, double d2, double d3, double d4, double d5, float f, float f2, boolean flag) {
         this.assessor = new ConfigurableHolder.LandingAssessor(d, d2, d3, d4, d5);
         this.initialYaw = MathHelper.wrapDegrees(f);
         this.pitch = clampPitch(f2);
         this.debug = flag;
         this.hasResult = false;
         this.cancelled = false;
         this.evaluationCount = 0;
         this.setName("AntiVoid-Calculator");
      }

      @SneakyThrows
      private static void clinit$body() {
         STRING_ARRAY = new String[]{
            "(%d, %d, %d)",
            "§a[AntiVoid] §ePhase 1§f 局部细化 (%d evals, %dms) best: %s",
            "§a[AntiVoid] §c失败§f 未找到可用角度 | %d evals %dms",
            "§a[AntiVoid] §b完成§f yaw=%.1f pitch=%.1f score=%.3f | %d evals %dms | 落点=%s scaffold=%b",
            "unknown",
            "§a[AntiVoid] §ePhase 0§f 候选筛选 (",
            "ms)",
            "§a[AntiVoid] §b完成§f yaw=%.1f pitch=%.1f score=%.3f | %d evals %dms | 落点=%s scaffold=%b",
            "yaw=%.1f pitch=%.1f score=%.3f",
            "AntiVoid-Calculator",
            "§a[AntiVoid] §c失败§f 未找到可用角度 | %d evals %dms",
            "none",
            " evals, ",
            "(%d, %d, %d)",
            "yaw=%.1f pitch=%.1f score=%.3f",
            "unknown",
            "§a[AntiVoid] §ePhase 2§f 精细微调 (%d evals, %dms) best: %s",
            "\n  §7#%d§f yaw=%.0f pitch=%.0f score=%.3f"
         };
         dp4 = new HashMap(13);
         dq2 = new HashMap(13);
         Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
         SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
         byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
         int n2 = 1;
         byte[] bs2 = bs;
         SecretKeyFactory secretKeyFactory = instance2;
         byte b2 = 2;

         Cipher cipher;
         for (cipher = instance; n2 < 8; cipher = cipher) {
            bs2[n2] = (byte)((int)(103903625446799L << n2 * 8 >>> 56));
            n2++;
            bs2 = bs2;
            secretKeyFactory = secretKeyFactory;
            b2 = b2;
         }

         cipher.init(b2, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
         long[] ls = new long[3];
         int n3 = 0;
         String str = "\u0099%aMµ*X(æ +\u0006S)U\u0092|í¢_d½%¥";
         int n4 = str.length();
         byte b3 = 0;

         do {
            int n5 = b3;
            b3 += 8;
            byte[] bytes = str.substring(n5, b3).getBytes("ISO-8859-1");
            n5 = n3++;
            long l = ((long)bytes[0] & 255L) << 56
               | ((long)bytes[1] & 255L) << 48
               | ((long)bytes[2] & 255L) << 40
               | ((long)bytes[3] & 255L) << 32
               | ((long)bytes[4] & 255L) << 24
               | ((long)bytes[5] & 255L) << 16
               | ((long)bytes[6] & 255L) << 8
               | (long)bytes[7] & 255L;
            byte b4 = -1;
            long l2 = l;
            int n6 = n5;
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
            ls[n6] = l3;
         } while (b3 < n4);
      }
   }
}
