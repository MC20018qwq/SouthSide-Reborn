package dev.southside.module.impl.misc;

import dev.southside.data.OneColor;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ColorSetting;
import dev.southside.util.ChatUtil;
import dev.southside.util.render.MeshBuffers;
import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class BlockHunter extends Module {
   public final Set<BlockPos> hiddenBlocks = new HashSet<>();
   public final ColorSetting sideColor = new ColorSetting("Side Color", true, new OneColor(255, '\u0000', 120, 40, 60, 35638884458910L));
   public final ColorSetting lineColor = new ColorSetting("Line Color", true, new OneColor(255, '\u0000', 120, 40, 160, 35638884458910L));

   public void onBlockUpdate(BlockPos blockPos, BlockState blockState) {
      if (blockPos != null && blockState != null && Module.minecraftClient.world != null) {
         if (blockState.isAir()) {
            this.hiddenBlocks.remove(blockPos);
         } else {
            if (!blockState.isAir() && Module.minecraftClient.world.getBlockState(blockPos).isAir()) {
               BlockPos immutable = blockPos.toImmutable();
               if (this.hiddenBlocks.add(immutable)) {
                  String str = "Detected a hider! " + this.formatPos(immutable);
                  long l = 68720743407206L;
                  Object[] objs = new Object[0];
                  String str2 = str;
                  String str3 = str2;
                  Object[] objs2 = objs;
                  String str4 = str3;
                  Object[] objs3 = objs2;
                  if (str4 != null && MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                     ChatHud chatHud2 = chatHud;
                     String str5 = str4;
                     Object[] objs4 = objs3;
                     String str6 = str5;

                     for (Object obj : objs4) {
                        String str7;
                        String str8;
                        String str9;
                        if (obj != null) {
                           String str10 = "\\{}";
                           str9 = obj.toString();
                           str8 = str10;
                           str7 = str6;
                        } else {
                           str9 = "null";
                           str8 = "\\{}";
                           str7 = str6;
                        }

                        str6 = str7.replaceFirst(str8, str9);
                     }

                     chatHud2.addMessage(mutableText.append(Text.literal(str6)));
                  }
               }
            }
         }
      }
   }

   public String formatPos(BlockPos blockPos) {
      int x = blockPos.getX();
      int z = blockPos.getZ();
      int y = blockPos.getY();
      int n = x;
      return "(" + n + ", " + y + ", " + z + ")";
   }

   @Override
   public void onDisable() {
      this.hiddenBlocks.clear();
      super.onDisable();
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getDirection() == PacketDirection.RECEIVE && Module.minecraftClient.world != null) {
         if (packetEvent.getPacket() instanceof BlockUpdateS2CPacket blockUpdateS2CPacket) {
            this.onBlockUpdate(blockUpdateS2CPacket.getPos(), blockUpdateS2CPacket.getState());
         } else if (packetEvent.getPacket() instanceof ChunkDeltaUpdateS2CPacket chunkDeltaUpdateS2CPacket) {
            chunkDeltaUpdateS2CPacket.visitUpdates(this::onBlockUpdate);
         }
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (Module.minecraftClient.world != null && !this.hiddenBlocks.isEmpty()) {
         for (BlockPos blockPos : this.hiddenBlocks) {
            Color color = this.sideColor.getValue().toAwtColor();
            int x = blockPos.getX();
            int z = blockPos.getZ();
            int y = blockPos.getY();
            int n = x;
            double d = (double)n;
            double d2 = (double)y;
            double d3 = (double)z;
            double d4 = (double)(n + 1);
            double d5 = (double)(y + 1);
            double d6 = (double)(z + 1);
            double d7 = d5;
            double d8 = d4;
            double d9 = d3;
            double d10 = d2;
            double d11 = d;
            int n2 = MeshBuffers.quadBatch.addVertex(d11, d10, d9).color(color).vertex();
            int n3 = MeshBuffers.quadBatch.addVertex(d11, d10, d6).color(color).vertex();
            int n4 = MeshBuffers.quadBatch.addVertex(d8, d10, d9).color(color).vertex();
            int n5 = MeshBuffers.quadBatch.addVertex(d8, d10, d6).color(color).vertex();
            int n6 = MeshBuffers.quadBatch.addVertex(d11, d7, d9).color(color).vertex();
            int n7 = MeshBuffers.quadBatch.addVertex(d11, d7, d6).color(color).vertex();
            int n8 = MeshBuffers.quadBatch.addVertex(d8, d7, d9).color(color).vertex();
            int n9 = MeshBuffers.quadBatch.addVertex(d8, d7, d6).color(color).vertex();
            MeshBuffers.quadBatch.addQuad(n2, n3, n7, n6);
            MeshBuffers.quadBatch.addQuad(n4, n8, n9, n5);
            MeshBuffers.quadBatch.addQuad(n2, n6, n8, n4);
            MeshBuffers.quadBatch.addQuad(n3, n5, n9, n7);
            MeshBuffers.quadBatch.addQuad(n2, n4, n5, n3);
            MeshBuffers.quadBatch.addQuad(n6, n7, n9, n8);
            color = this.lineColor.getValue().toAwtColor();
            x = blockPos.getX();
            z = blockPos.getZ();
            y = blockPos.getY();
            n = x;
            double d12 = (double)n;
            d2 = (double)y;
            d3 = (double)z;
            d4 = (double)(n + 1);
            d5 = (double)(y + 1);
            d6 = (double)(z + 1);
            d7 = d5;
            d8 = d4;
            d9 = d3;
            d10 = d2;
            d11 = d12;
            n2 = MeshBuffers.lineBatch.addVertex(d11, d10, d9).color(color).vertex();
            n3 = MeshBuffers.lineBatch.addVertex(d11, d10, d6).color(color).vertex();
            n4 = MeshBuffers.lineBatch.addVertex(d8, d10, d9).color(color).vertex();
            n5 = MeshBuffers.lineBatch.addVertex(d8, d10, d6).color(color).vertex();
            n6 = MeshBuffers.lineBatch.addVertex(d11, d7, d9).color(color).vertex();
            n7 = MeshBuffers.lineBatch.addVertex(d11, d7, d6).color(color).vertex();
            n8 = MeshBuffers.lineBatch.addVertex(d8, d7, d9).color(color).vertex();
            n9 = MeshBuffers.lineBatch.addVertex(d8, d7, d6).color(color).vertex();
            MeshBuffers.lineBatch.addLine(n2, n6);
            MeshBuffers.lineBatch.addLine(n3, n7);
            MeshBuffers.lineBatch.addLine(n4, n8);
            MeshBuffers.lineBatch.addLine(n5, n9);
            MeshBuffers.lineBatch.addLine(n2, n3);
            MeshBuffers.lineBatch.addLine(n4, n5);
            MeshBuffers.lineBatch.addLine(n2, n4);
            MeshBuffers.lineBatch.addLine(n3, n5);
            MeshBuffers.lineBatch.addLine(n6, n7);
            MeshBuffers.lineBatch.addLine(n8, n9);
            MeshBuffers.lineBatch.addLine(n6, n8);
            MeshBuffers.lineBatch.addLine(n7, n9);
         }
      }
   }

   public BlockHunter() {
      super(Category.Misc, "BlockHunter");
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.hiddenBlocks.clear();
   }
}
