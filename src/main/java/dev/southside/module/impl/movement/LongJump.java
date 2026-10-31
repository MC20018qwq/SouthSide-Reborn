package dev.southside.module.impl.movement;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.util.ChatUtil;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.player.MovementUtil;
import dev.southside.util.player.RotationUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class LongJump extends Module {
   public boolean intercepting = false;
   public static Rotation rotation = null;
   public int queuedVelocityCount = 0;
   public int jumpTicks = 0;
   public int releasedCount = 0;
   public boolean checkIdle = false;
   public boolean noMovementInput = false;
   public boolean firstJumpTick;
   public boolean prevMouse5 = false;
   public boolean prevMouse4 = false;
   public boolean usingFirework = false;
   public int previousHotbarSlot = -1;
   public int fireworkStage = 0;
   public int fireworkCountAtUse = 0;
   public final List<Integer> releaseOffsets = new ArrayList<>();
   public final LinkedBlockingQueue<Packet<?>> linkedBlockingQueue = new LinkedBlockingQueue<>();
   public final List<Double> knockbackMagnitudes = new ArrayList<>();

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (this.isEnabled() && Module.minecraftClient.player != null) {
         if (this.intercepting && packetEvent.getDirection() == PacketDirection.RECEIVE) {
            Packet packet = packetEvent.getPacket();
            if (packet instanceof PlayerPositionLookS2CPacket) {
               packetEvent.setCancelled(true);
            } else {
               if (packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket && entityVelocityUpdateS2CPacket.getEntityId() == Module.minecraftClient.player.getId()) {
                  this.queuedVelocityCount++;
                  this.releaseOffsets.add(this.linkedBlockingQueue.size());
                  double d = Math.sqrt(
                     entityVelocityUpdateS2CPacket.getVelocityX() * entityVelocityUpdateS2CPacket.getVelocityX() + entityVelocityUpdateS2CPacket.getVelocityY() * entityVelocityUpdateS2CPacket.getVelocityY() + entityVelocityUpdateS2CPacket.getVelocityZ() * entityVelocityUpdateS2CPacket.getVelocityZ()
                  );
                  this.knockbackMagnitudes.add(d);
               }

               packetEvent.setCancelled(true);
               this.linkedBlockingQueue.add(packet);
            }
         } else {
            if (packetEvent.getPacket() instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket2
               && packetEvent.getDirection() == PacketDirection.RECEIVE
               && entityVelocityUpdateS2CPacket2.getEntityId() == Module.minecraftClient.player.getId()
               && this.jumpTicks > 0
               && !this.intercepting) {
               this.queuedVelocityCount++;
               this.releaseOffsets.add(this.linkedBlockingQueue.size());
               double d2 = Math.sqrt(
                  entityVelocityUpdateS2CPacket2.getVelocityX() * entityVelocityUpdateS2CPacket2.getVelocityX() + entityVelocityUpdateS2CPacket2.getVelocityY() * entityVelocityUpdateS2CPacket2.getVelocityY() + entityVelocityUpdateS2CPacket2.getVelocityZ() * entityVelocityUpdateS2CPacket2.getVelocityZ()
               );
               this.knockbackMagnitudes.add(d2);
               packetEvent.setCancelled(true);
               this.linkedBlockingQueue.add(packetEvent.getPacket());
               this.intercepting = true;
            }
         }
      } else {
         if (this.intercepting) {
            Module.minecraftClient.execute(this::flushAndStop);
         }
      }
   }

   public void flushQueue() {
      while (!this.linkedBlockingQueue.isEmpty()) {
         try {
            Packet packet = this.linkedBlockingQueue.poll();
            if (packet != null && Module.minecraftClient.getNetworkHandler() != null) {
               PacketDispatcher.sendOrApplyPacket(packet);
            }
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }
   }

   @Override
   public void onDisable() {
      this.flushQueue();
      this.aje$k();
      Module.minecraftClient.options.useKey.setPressed(false);
      Module.minecraftClient.options.jumpKey.setPressed(false);
      rotation = null;
      this.usingFirework = false;
      this.jumpTicks = 0;
      this.queuedVelocityCount = 0;
      this.releasedCount = 0;
      this.releaseOffsets.clear();
      this.prevMouse4 = false;
      this.prevMouse5 = false;
      super.onDisable();
   }

   public void flushAndStop() {
      this.flushQueue();
      this.intercepting = false;
   }

   public int countFireCharges() {
      int n = 0;

      for (int i = 0; i < 9; i++) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
         if (stack.getItem() == Items.FIRE_CHARGE) {
            n += stack.getCount();
         }
      }

      return n;
   }

   public LongJump() {
      super(Category.Movement, "LongJump", "Allows you to jump higher");
   }

   @Override
   public void onEnable$k() {
      Object[] objs = new Object[0];
      Object[] objs2 = objs;
      if (MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         ChatHud chatHud2 = chatHud;
         String str = "Press Mouse4 Start && Mouse5 to release";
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

         chatHud2.addMessage(mutableText.append(Text.literal(str2)));
      }

      this.intercepting = false;
      this.fireworkStage = 0;
      this.previousHotbarSlot = -1;
      this.usingFirework = false;
      this.checkIdle = true;
      this.noMovementInput = false;
      rotation = null;
      this.jumpTicks = 0;
      this.queuedVelocityCount = 0;
      this.releasedCount = 0;
      this.fireworkCountAtUse = 0;
      this.releaseOffsets.clear();
      this.knockbackMagnitudes.clear();
      this.prevMouse4 = false;
      this.prevMouse5 = false;
      this.firstJumpTick = true;
      super.onEnable$k();
   }

   public int findFireChargeSlot() {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
         if (!stack.isEmpty() && stack.getItem() == Items.FIRE_CHARGE) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public int getKeyIndex() {
      return 1;
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(74081765030516L, true, var2 -> this.renderKnockbackHud(instance, var2));
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (Module.minecraftClient.player != null) {
         if (this.isEnabled()) {
            if (motionEvent.getPhase() == EventPhase.PRE) {
               if (this.fireworkStage > 0) {
                  if (this.fireworkStage == 1) {
                     this.jumpTicks++;
                     Module.minecraftClient.options.jumpKey.setPressed(true);
                     float f;
                     float f2;
                     if (!this.noMovementInput) {
                        f = Module.minecraftClient.player.getYaw() - 180.0F;
                        f2 = 88.0F;
                     } else {
                        f = Module.minecraftClient.player.getYaw();
                        f2 = 90.0F;
                     }

                     rotation = new Rotation(f, f2);
                  }

                  if (this.fireworkStage >= 2) {
                     this.fireworkStage = 0;
                     int fireChargeSlotOrDisable = this.getFireChargeSlotOrDisable();
                     if (fireChargeSlotOrDisable != -1) {
                        Module.minecraftClient.player.getInventory().selectedSlot = fireChargeSlotOrDisable;
                        this.fireworkCountAtUse = this.countFireCharges();
                        Module.minecraftClient.options.useKey.setPressed(true);
                        this.usingFirework = true;
                     } else {
                        this.setEnabledSilently(false);
                     }
                  }

                  if (this.fireworkStage != 0) {
                     this.fireworkStage++;
                  }
               }
            } else if (this.usingFirework) {
               int n = this.countFireCharges();
               if (n < this.fireworkCountAtUse) {
                  Module.minecraftClient.options.useKey.setPressed(false);
                  Module.minecraftClient.options.jumpKey.setPressed(false);
                  rotation = null;
                  this.usingFirework = false;
               } else if (this.findFireChargeSlot() == -1) {
                  Module.minecraftClient.options.useKey.setPressed(false);
                  Module.minecraftClient.options.jumpKey.setPressed(false);
                  rotation = null;
                  this.usingFirework = false;
                  this.aje$k();
               }
            }
         }

         if (rotation != null) {
            long l = 77685064545388L;
            Rotation rotation2 = rotation;
            Rotation rotation3 = rotation2;
            Rotation rotation4 = rotation3;
            RotationUtil.rotationCandidates.add(new Pair<>(rotation4, 0));
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<StrafeFix> clazz = StrafeFix.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            RotationUtil.ddr$3 = ((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow())
               .resolveMoveFixMode();
         }
      }
   }

   public void aje$k() {
      if (this.previousHotbarSlot != -1 && Module.minecraftClient.player != null) {
         Module.minecraftClient.player.getInventory().selectedSlot = this.previousHotbarSlot;
         this.previousHotbarSlot = -1;
      }
   }

   public void renderKnockbackHud(NanoVGRenderer nanoVGRenderer, long l) {
      double d2 = this.knockbackMagnitudes.stream().skip((long)this.releasedCount).mapToDouble(Double::doubleValue).sum();
      double d3 = d2 / 1000.0;
      int n = this.knockbackMagnitudes.size();
      String str = String.format("Knockback strength: %.2f (%d)", d3, n);
      double d4 = Math.min(d3 / 50.0, 1.0);
      d4 = Math.sqrt(d4);
      float f = (float)((1.0 - d4) * 120.0 / 360.0);
      int n2 = Color.HSBtoRGB(f, 1.0F, 1.0F);
      int n3 = 0xFF000000 | n2 & 16777215;
      float textWidth = nanoVGRenderer.getTextWidth(l, str, 10.0F, FontRegistry.wqyMicrohei);
      float f2 = ((float)Module.minecraftClient.getWindow().getScaledWidth() - textWidth) / 2.0F;
      float f3 = (float)Module.minecraftClient.getWindow().getScaledHeight() / 2.0F + 50.0F;
      nanoVGRenderer.drawTextCenteredTop(l, str, f2, f3, n3, 10.0F, FontRegistry.wqyMicrohei);
   }

   public int getFireChargeSlotOrDisable() {
      NoSlowTest.getRotationContext();
      int fireChargeSlot = this.findFireChargeSlot();
      if (fireChargeSlot == -1) {
         this.setEnabledSilently(false);
      }

      return fireChargeSlot;
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      if (this.isEnabled()) {
         if (this.firstJumpTick) {
            this.jumpTicks++;
            this.firstJumpTick = false;
         }

         if (this.checkIdle) {
            boolean flag;
            if (MovementUtil.client.player == null) {
               flag = false;
            } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
               flag = false;
            } else {
               flag = true;
            }

            if (!flag) {
               this.noMovementInput = true;
            }

            this.checkIdle = false;
         }

         boolean flag2;
         if (GLFW.glfwGetMouseButton(Module.minecraftClient.getWindow().getHandle(), 3) == 1) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         if (flag2 && !this.prevMouse4) {
            this.prevMouse4 = true;
            if (!this.usingFirework && this.fireworkStage == 0) {
               int fireChargeSlotOrDisable = this.getFireChargeSlotOrDisable();
               if (fireChargeSlotOrDisable != -1) {
                  this.previousHotbarSlot = Module.minecraftClient.player.getInventory().selectedSlot;
                  Module.minecraftClient.player.getInventory().selectedSlot = fireChargeSlotOrDisable;
                  this.fireworkStage = 1;
               }
            }
         } else if (!flag2) {
            this.prevMouse4 = false;
         }

         boolean flag3;
         if (GLFW.glfwGetMouseButton(Module.minecraftClient.getWindow().getHandle(), 4) == 1) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         if (flag3 && !this.prevMouse5) {
            this.prevMouse5 = true;
            if (this.intercepting && this.releasedCount < this.queuedVelocityCount) {
               int releasedCount = this.releasedCount;
               LongJump longJump = this;
               if (releasedCount < this.releaseOffsets.size()) {
                  int n = this.releaseOffsets.get(releasedCount);
                  int n2 = 0;

                  while (!longJump.linkedBlockingQueue.isEmpty() && n2 <= n) {
                     try {
                        Packet packet = longJump.linkedBlockingQueue.poll();
                        if (packet != null && Module.minecraftClient.getNetworkHandler() != null) {
                           PacketDispatcher.sendOrApplyPacket(packet);
                        }

                        n2++;
                     } catch (Exception exception) {
                        exception.printStackTrace();
                     }
                  }

                  for (int i = releasedCount + 1; i < longJump.releaseOffsets.size(); i++) {
                     longJump.releaseOffsets.set(i, longJump.releaseOffsets.get(i) - (n + 1));
                  }
               }

               this.releasedCount++;
               if (this.releasedCount >= this.queuedVelocityCount) {
                  this.intercepting = false;
                  this.setEnabledSilently(false);
               }
            } else if (!this.intercepting) {
               this.setEnabledSilently(false);
            }
         } else if (!flag3) {
            this.prevMouse5 = false;
         }
      }
   }
}
