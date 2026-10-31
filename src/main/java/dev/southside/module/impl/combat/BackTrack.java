package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.util.misc.FreecamBridge;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.render.MeshBuffers;
import java.awt.Color;
import java.util.concurrent.LinkedBlockingQueue;
import lombok.SneakyThrows;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.util.math.Box;

public class BackTrack extends Module {
   public boolean backtracking = false;

   @SneakyThrows
   public void flushQueuedPackets() {
      if (!Velocity.velocityHeld) {
         boolean flag = true;

         try {
            if (OutboundPacketQueue.client.getNetworkHandler() == null) {
               OutboundPacketQueue.releaseAll();
            } else {
               while (true) {
                  LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
                  Packet packet;
                  synchronized (packetQueue) {
                     Object obj = OutboundPacketQueue.packetQueue.poll();
                     if (obj instanceof Packet packet2) {
                        packet = packet2;
                     } else {
                        if (obj instanceof Runnable runnable) {
                           runnable.run();
                           continue;
                        }

                        packet = null;
                     }

                     if (packet == null) {
                        OutboundPacketQueue.holding = false;
                        OutboundPacketQueue.flushRequested = 0;
                        break;
                     }
                  }

                  if (!(packet instanceof KeepAliveC2SPacket)) {
                     if (flag) {
                        PacketEvent packetEvent = new PacketEvent(PacketDirection.RECEIVE, packet, OutboundPacketQueue.client.getNetworkHandler().getConnection());
                        Southside.INSTANCE.getEventBus().postCancellable(packetEvent);
                        if (packetEvent.isCancelled()) {
                           continue;
                        }
                     }

                     FreecamBridge.onPacketReceived(packet);

                     try {
                        packet.apply(OutboundPacketQueue.client.getNetworkHandler());
                     } catch (Exception exception) {
                        exception.printStackTrace();
                     }
                  }
               }
            }
         } catch (Exception exception2) {
         }
      }
   }

   public BackTrack() {
      super(Category.Combat, "BackTrack");
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (this.backtracking && OutboundPacketQueue.holding && KillAura.entity != null && Module.minecraftClient.player != null) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var1x -> renderTrackingHud(instance, var1x));
      }
   }

   @EventTarget
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (KillAura.entity instanceof OtherClientPlayerEntity otherClientPlayerEntity
         && Module.minecraftClient.player != null
         && Module.minecraftClient.player.getPos().distanceTo(otherClientPlayerEntity.getPos()) <= 4.7) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<KillAura> clazz = KillAura.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         if (((KillAura)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow())
            .canAttackThroughRaycast(KillAura.entity)) {
            if (!this.backtracking) {
               OutboundPacketQueue.startHolding();
               this.backtracking = true;
            }

            return;
         }
      }

      if (this.backtracking) {
         this.backtracking = false;
         this.flushQueuedPackets();
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.backtracking && OutboundPacketQueue.holding && KillAura.entity != null) {
         Box box = KillAura.entity.dimensions.getBoxAt(KillAura.entity.getPos());
         Color color = Color.BLUE;
         Box box2 = box;
         double maxZ = box2.maxZ;
         double maxY = box2.maxY;
         double maxX = box2.maxX;
         double minZ = box2.minZ;
         double minY = box2.minY;
         double minX = box2.minX;
         int n = MeshBuffers.lineBatch.addVertex(minX, minY, minZ).color(color).vertex();
         int n2 = MeshBuffers.lineBatch.addVertex(minX, minY, maxZ).color(color).vertex();
         int n3 = MeshBuffers.lineBatch.addVertex(maxX, minY, minZ).color(color).vertex();
         int n4 = MeshBuffers.lineBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
         int n5 = MeshBuffers.lineBatch.addVertex(minX, maxY, minZ).color(color).vertex();
         int n6 = MeshBuffers.lineBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
         int n7 = MeshBuffers.lineBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
         int n8 = MeshBuffers.lineBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
         MeshBuffers.lineBatch.addLine(n, n5);
         MeshBuffers.lineBatch.addLine(n2, n6);
         MeshBuffers.lineBatch.addLine(n3, n7);
         MeshBuffers.lineBatch.addLine(n4, n8);
         MeshBuffers.lineBatch.addLine(n, n2);
         MeshBuffers.lineBatch.addLine(n3, n4);
         MeshBuffers.lineBatch.addLine(n, n3);
         MeshBuffers.lineBatch.addLine(n2, n4);
         MeshBuffers.lineBatch.addLine(n5, n6);
         MeshBuffers.lineBatch.addLine(n7, n8);
         MeshBuffers.lineBatch.addLine(n5, n7);
         MeshBuffers.lineBatch.addLine(n6, n8);
      }
   }

   public static void renderTrackingHud(NanoVGRenderer nanoVGRenderer, long l) {
      double d = Module.minecraftClient.player.getPos().distanceTo(KillAura.entity.getPos());
      String str = "Tracking Ticks: " + 0 + " | dist: " + d;
      float textWidth = nanoVGRenderer.getTextWidth(l, str, 8.0F, FontRegistry.interRegular);
      float f = ((float)Module.minecraftClient.getWindow().getScaledWidth() - textWidth) / 2.0F;
      float f2 = (float)Module.minecraftClient.getWindow().getScaledHeight() / 2.0F + 50.0F;
      int rgb = Color.YELLOW.getRGB();
      long l2 = 3853538482880L;
      Font interRegular = FontRegistry.interRegular;
      float f3 = 8.0F;
      int n = rgb;
      nanoVGRenderer.drawTextCenteredTop(l, str, f, f2, n, f3, interRegular);
   }
}
