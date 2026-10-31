package dev.southside.module.impl.movement;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.PlayerMoveEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.player.FakePlayerEntity;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ChatUtil;
import dev.southside.util.ItemUseUtil;
import dev.southside.util.RandomUtil;
import dev.southside.util.TimerUtil;
import dev.southside.util.network.BlinkPacketQueue;
import dev.southside.util.player.MovementUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class Flight extends Module {
   public final ModeSetting mode = new ModeSetting("Mode", "Vanilla", "Vanilla", "Cubecraft", "CubeZoom");
   public NumberSetting horizontal = new NumberSetting("Horizontal", 1.0F, 80422696680799L, 0.0F, 10.0F);
   public NumberSetting vertical = new NumberSetting("Vertical", 0.78F, 80422696680799L, 0.0F, 5.0F);
   public final NumberSetting speed = new NumberSetting("Speed", 0.33, 0.1, 20288, 6821, 10986, 0.34, 0.01);
   public final NumberSetting releaseDelay = new NumberSetting("Release Delay", 300, 100, 2000, 50);
   public final BooleanSetting viewBobbing = new BooleanSetting("View Bobbing", true);
   public final TimerUtil releaseTimer = new TimerUtil();
   public final TimerUtil idleTimer = new TimerUtil();
   public boolean blinkStarted = false;
   public boolean blinkActive = false;
   public FakePlayerEntity fakePlayer;

   public Flight() {
      super(Category.Movement, "Flight");
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (Module.minecraftClient.player != null) {
         Packet packet = packetEvent.getPacket();
         String currentValue = this.mode.getCurrentValue();
         switch (currentValue) {
            case "CubeZoom":
               if (this.releaseTimer.hasElapsed((long)this.releaseDelay.getValue().intValue()) && this.fakePlayer != null) {
                  this.applyPacketToFakePlayer(packet);
               }
            case "Vanilla":
         }
      }
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      this.setInfoText(this.mode.getCurrentValue());
      if (Module.minecraftClient.player != null) {
         ModeSetting mode = this.mode;
         (new Object[1])[0] = "Vanilla";
         ModeSetting modeSetting = mode;
         String str = "Vanilla";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            boolean flag;
            if (MovementUtil.client.player == null) {
               flag = false;
            } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
               flag = false;
            } else {
               flag = true;
            }

            if (flag) {
               double[] ds = MovementUtil.getMovementVector((double)this.horizontal.getValue().floatValue());
               Module.minecraftClient.player.setVelocity(ds[0], 0.0, ds[1]);
            } else {
               Module.minecraftClient.player.setVelocity(0.0, 0.0, 0.0);
            }

            if (Module.minecraftClient.options.jumpKey.isPressed()) {
               Module.minecraftClient
                  .player
                  .setVelocity(Module.minecraftClient.player.getVelocity().add(0.0, (double)this.vertical.getValue().floatValue(), 0.0));
            }

            if (Module.minecraftClient.options.sneakKey.isPressed()) {
               Module.minecraftClient
                  .player
                  .setVelocity(Module.minecraftClient.player.getVelocity().add(0.0, (double)(-this.vertical.getValue().floatValue()), 0.0));
            }
         } else {
            mode = this.mode;
            (new Object[1])[0] = "CubeZoom";
            modeSetting = mode;
            str = "CubeZoom";
            if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
               boolean flag2;
               if (MovementUtil.client.player == null) {
                  flag2 = false;
               } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
                  flag2 = false;
               } else {
                  flag2 = true;
               }

               if (flag2) {
                  double[] ds2 = MovementUtil.getMovementVector((double)this.horizontal.getValue().floatValue());
                  Module.minecraftClient.player.setVelocity(ds2[0], 0.0, ds2[1]);
                  if (Module.minecraftClient.options.jumpKey.isPressed()) {
                     Module.minecraftClient
                        .player
                        .setVelocity(Module.minecraftClient.player.getVelocity().add(0.0, (double)this.vertical.getValue().floatValue(), 0.0));
                  }

                  if (Module.minecraftClient.options.sneakKey.isPressed()) {
                     Module.minecraftClient
                        .player
                        .setVelocity(Module.minecraftClient.player.getVelocity().add(0.0, (double)(-this.vertical.getValue().floatValue()), 0.0));
                  }

                  if (this.releaseTimer.hasElapsed((long)this.releaseDelay.getValue().intValue())) {
                     BlinkPacketQueue.flush();
                     BlinkPacketQueue.startLag();
                     this.releaseTimer.reset();
                     if (this.fakePlayer != null) {
                        this.fakePlayer
                           .setPosition(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getY(), Module.minecraftClient.player.getZ());
                        this.fakePlayer.setYaw(Module.minecraftClient.player.getYaw());
                        this.fakePlayer.setPitch(Module.minecraftClient.player.getPitch());
                     }
                  }
               } else {
                  BlinkPacketQueue.flush();
                  BlinkPacketQueue.reset();
                  this.blinkActive = false;
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.blinkStarted = false;
      if (this.blinkActive) {
         BlinkPacketQueue.reset();
         BlinkPacketQueue.flush();
         this.blinkActive = false;
      }

      if (this.fakePlayer != null) {
         if (Module.minecraftClient.world != null) {
            Module.minecraftClient.world.removeEntity(this.fakePlayer.getId(), RemovalReason.DISCARDED);
         }

         this.fakePlayer = null;
      }
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.blinkStarted = false;
      if (this.fakePlayer != null) {
         if (Module.minecraftClient.world != null) {
            Module.minecraftClient.world.removeEntity(this.fakePlayer.getId(), RemovalReason.DISCARDED);
         }

         this.fakePlayer = null;
      }
   }

   public Boolean isCubeZoomMode() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "CubeZoom";
      ModeSetting modeSetting = mode;
      String str = "CubeZoom";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isCubecraftMode() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Cubecraft";
      ModeSetting modeSetting = mode;
      String str = "Cubecraft";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   @Override
   public void onEnable$k() {
      long l = 0L ^ 89524600627006L;
      this.blinkStarted = false;
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "CubeZoom";
      ModeSetting modeSetting = mode;
      String str = "CubeZoom";
      if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
            this.fakePlayer = new FakePlayerEntity(Module.minecraftClient.player, l, Module.minecraftClient.player.getGameProfile().getName(), 20.0F, true);
            this.fakePlayer.spawned = true;
            this.fakePlayer.targeted = true;
            this.fakePlayer.spawn();
         }

         BlinkPacketQueue.startLag();
         this.blinkActive = true;
         this.releaseTimer.reset();
      }
   }

   public Boolean isCubeZoomMode2() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "CubeZoom";
      ModeSetting modeSetting = mode;
      String str = "CubeZoom";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.horizontal.getName(), this::isCubecraftMode2);
      this.addOptionVisibilitySupplier(24850799458744L, this.vertical.getName(), this::isCubecraftMode);
      this.addOptionVisibilitySupplier(24850799458744L, this.speed.getName(), this::isCubecraftMode3);
      this.addOptionVisibilitySupplier(24850799458744L, this.releaseDelay.getName(), this::isCubeZoomMode);
      this.addOptionVisibilitySupplier(24850799458744L, this.viewBobbing.getName(), this::isCubeZoomMode2);
   }

   public Boolean isCubecraftMode2() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Cubecraft";
      ModeSetting modeSetting = mode;
      String str = "Cubecraft";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.player != null) {
         String currentValue = this.mode.getCurrentValue();
         switch (currentValue) {
            case "CubeZoom":
               if (Module.minecraftClient.isInSingleplayer()) {
                  this.setEnabledSilently(false);
               }

               this.viewBobbing.getValue();
               if (!Module.minecraftClient.player.isOnGround()) {
                  boolean flag;
                  if (MovementUtil.client.player == null) {
                     flag = false;
                  } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
                     flag = false;
                  } else {
                     flag = true;
                  }

                  if (!flag) {
                     if (this.idleTimer.hasElapsed(3000L)) {
                        Object[] objs = new Object[]{68720743407206L, "想死号?!", new Object[0]};
                        String str = "想死号?!";
                        Object[] objs2 = (Object[])objs[2];
                        Object[] objs3 = new Object[]{12982386259513L, str, objs2};
                        String str2 = "想死号?!";
                        Object[] objs4 = (Object[])objs3[2];
                        if (MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                           Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
                           MutableText mutableText2 = mutableText;
                           ChatHud chatHud2 = chatHud;
                           String str3 = "想死号?!";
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

                        this.setEnabledSilently(false);
                     }
                     break;
                  }
               }

               this.idleTimer.reset();
               break;
            case "Cubecraft":
               if (Module.minecraftClient.player.isOnGround()) {
                  return;
               }

               if (Module.minecraftClient.player.isSneaking()) {
                  Module.minecraftClient.player.setVelocity(Module.minecraftClient.player.getVelocity().x, -0.4, Module.minecraftClient.player.getVelocity().z);
               } else if (Module.minecraftClient.player.input.playerInput.jump()) {
                  Module.minecraftClient.player.setVelocity(Module.minecraftClient.player.getVelocity().x, 0.42, Module.minecraftClient.player.getVelocity().z);
               } else {
                  Module.minecraftClient.player.setVelocity(Module.minecraftClient.player.getVelocity().x, 0.2, Module.minecraftClient.player.getVelocity().z);
               }

               ClientPlayerEntity player = Module.minecraftClient.player;
               Vec3d velocity = Module.minecraftClient.player.getVelocity();
               float max = this.speed.getMax();
               float min = this.speed.getMin();
               double d = (double)((float)(RandomUtil.random.nextDouble() * (double)(max - min) + (double)min));
               Vec3d vec3d = velocity;
               ClientPlayerEntity clientPlayerEntity = player;
               Vec3d vec3d2 = vec3d;
               double d2 = 1.0;
               Vec3d vec3d3 = vec3d2;
               MinecraftClient minecraftClient = MinecraftClient.getInstance();
               Vec3d vec3d4;
               if (minecraftClient != null && minecraftClient.player != null) {
                  boolean pressed = minecraftClient.options.forwardKey.isPressed();
                  boolean pressed2 = minecraftClient.options.backKey.isPressed();
                  boolean pressed3 = minecraftClient.options.leftKey.isPressed();
                  boolean pressed4 = minecraftClient.options.rightKey.isPressed();
                  boolean flag2;
                  if (!pressed && !pressed2 && !pressed3 && !pressed4) {
                     flag2 = false;
                  } else {
                     flag2 = true;
                  }

                  float yaw = minecraftClient.player.getYaw();
                  float f = yaw;
                  if (pressed) {
                     if (pressed3) {
                        f = yaw + 45.0F;
                     } else if (pressed4) {
                        f = yaw - 45.0F;
                     }
                  } else if (pressed2) {
                     f = yaw + 180.0F;
                     if (pressed3) {
                        f -= 45.0F;
                     } else if (pressed4) {
                        f += 45.0F;
                     }
                  } else if (pressed3) {
                     f = yaw + 90.0F;
                  } else if (pressed4) {
                     f = yaw - 90.0F;
                  }

                  vec3d4 = ItemUseUtil.applyHorizontalFriction(vec3d3, d, d2, flag2, f);
               } else {
                  vec3d4 = vec3d3;
               }

               clientPlayerEntity.setVelocity(vec3d4);
               if (!this.blinkStarted) {
                  MovementUtil.setJumpCooldown(6);
                  this.blinkStarted = true;
               }
         }
      }
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Cubecraft";
      ModeSetting modeSetting = mode;
      String str = "Cubecraft";
      if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         Vec3d vec3d = new Vec3d(playerMoveEvent.getX(), playerMoveEvent.getY(), playerMoveEvent.getZ());
         double d = 1.0;
         Vec3d vec3d2 = vec3d;
         Vec3d vec3d3 = vec3d2;
         double d2 = 1.0;
         Vec3d vec3d4 = vec3d3;
         MinecraftClient minecraftClient = MinecraftClient.getInstance();
         Vec3d vec3d5;
         if (minecraftClient != null && minecraftClient.player != null) {
            boolean pressed = minecraftClient.options.forwardKey.isPressed();
            boolean pressed2 = minecraftClient.options.backKey.isPressed();
            boolean pressed3 = minecraftClient.options.leftKey.isPressed();
            boolean pressed4 = minecraftClient.options.rightKey.isPressed();
            boolean flag;
            if (!pressed && !pressed2 && !pressed3 && !pressed4) {
               flag = false;
            } else {
               flag = true;
            }

            float yaw = minecraftClient.player.getYaw();
            float f = yaw;
            if (pressed) {
               if (pressed3) {
                  f = yaw + 45.0F;
               } else if (pressed4) {
                  f = yaw - 45.0F;
               }
            } else if (pressed2) {
               f = yaw + 180.0F;
               if (pressed3) {
                  f -= 45.0F;
               } else if (pressed4) {
                  f += 45.0F;
               }
            } else if (pressed3) {
               f = yaw + 90.0F;
            } else if (pressed4) {
               f = yaw - 90.0F;
            }

            vec3d5 = ItemUseUtil.applyHorizontalFriction(vec3d4, d, d2, flag, f);
         } else {
            vec3d5 = vec3d4;
         }

         playerMoveEvent.setX(vec3d5.x);
         playerMoveEvent.setY(vec3d5.y);
         playerMoveEvent.setZ(vec3d5.z);
      }
   }

   public Boolean isCubecraftMode3() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Cubecraft";
      ModeSetting modeSetting = mode;
      String str = "Cubecraft";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void applyPacketToFakePlayer(Packet packet) {
      if (packet instanceof PositionAndOnGround positionAndOnGround) {
         this.fakePlayer.setPosition(positionAndOnGround.x, positionAndOnGround.y, positionAndOnGround.z);
         this.fakePlayer.setYaw(this.fakePlayer.getYaw());
         this.fakePlayer.setPitch(this.fakePlayer.getPitch());
         this.fakePlayer.setOnGround(positionAndOnGround.isOnGround());
      } else if (packet instanceof LookAndOnGround lookAndOnGround) {
         this.fakePlayer.setPosition(this.fakePlayer.getX(), this.fakePlayer.getY(), this.fakePlayer.getZ());
         this.fakePlayer.setHeadYaw(lookAndOnGround.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setPitch(lookAndOnGround.getPitch(this.fakePlayer.getPitch()));
         this.fakePlayer.setOnGround(lookAndOnGround.isOnGround());
         this.fakePlayer.setHeadYaw(lookAndOnGround.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setYaw(lookAndOnGround.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setPitch(lookAndOnGround.pitch);
      } else if (packet instanceof Full full) {
         this.fakePlayer.setPosition(full.x, full.y, full.z);
         this.fakePlayer.setYaw(full.yaw);
         this.fakePlayer.setPitch(full.pitch);
         this.fakePlayer.setOnGround(full.isOnGround());
         this.fakePlayer.setHeadYaw(full.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setYaw(full.getYaw(this.fakePlayer.getYaw()));
         this.fakePlayer.setPitch(full.pitch);
      } else if (packet instanceof ClientCommandC2SPacket clientCommandC2SPacket) {
         if (clientCommandC2SPacket.getMode() == Mode.START_SPRINTING) {
            this.fakePlayer.setSprinting(true);
         } else if (clientCommandC2SPacket.getMode() == Mode.STOP_SPRINTING) {
            this.fakePlayer.setSprinting(false);
         } else if (clientCommandC2SPacket.getMode() == Mode.PRESS_SHIFT_KEY) {
            this.fakePlayer.setSneaking(true);
         } else if (clientCommandC2SPacket.getMode() == Mode.RELEASE_SHIFT_KEY) {
            this.fakePlayer.setSneaking(false);
         }
      } else if (packet instanceof HandSwingC2SPacket handSwingC2SPacket) {
         this.fakePlayer.swingHand(handSwingC2SPacket.getHand());
      }
   }
}
