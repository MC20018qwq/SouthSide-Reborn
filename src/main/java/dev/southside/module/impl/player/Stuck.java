package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.setting.BooleanSetting;
import dev.southside.util.misc.FreecamBridge;
import dev.southside.util.network.PacketDispatcher;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class Stuck extends Module {
   public final BooleanSetting disableScaffold = new BooleanSetting("Disable Scaffold", false);
   public final BooleanSetting infnite = new BooleanSetting("Infnite", false);

   @Override
   public void onEnable$k() {
      StealerB.getObfuscatedState();
      super.onEnable$k();
      if (this.disableScaffold.getValue() && Southside.INSTANCE != null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Scaffold> clazz = Scaffold.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         Scaffold scaffold = (Scaffold)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
         if (scaffold.isEnabled()) {
            scaffold.setEnabledSilently(false);
         }
      }
   }

   public Stuck() {
      super(Category.Player, "Stuck", "你会被定住");
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (PacketDispatcher.positionOnlyPacketTicks < 19 && !this.infnite.getValue()) {
            boolean flag2;
            if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
               flag2 = false;
            } else {
               flag2 = true;
            }

            if (!flag2
               && FreecamBridge.minecraftClient.player.getVelocity() != null
               && !FreecamBridge.externalOverride
               && FreecamBridge.minecraftClient.player != null
               && !FreecamBridge.velocityHeld) {
               FreecamBridge.velocityHeld = true;
               FreecamBridge.cameraOffset = FreecamBridge.minecraftClient.player.getVelocity();
               FreecamBridge.savedFallDistance = FreecamBridge.minecraftClient.player.fallDistance;
            }
         }

         if (this.infnite.getValue()) {
            if (PacketDispatcher.positionOnlyPacketTicks % 60 == 0) {
               Module.minecraftClient.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(Module.minecraftClient.player, Mode.START_FALL_FLYING));
            }

            boolean flag3;
            if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
               flag3 = false;
            } else {
               flag3 = true;
            }

            if (!flag3
               && FreecamBridge.minecraftClient.player.getVelocity() != null
               && !FreecamBridge.externalOverride
               && FreecamBridge.minecraftClient.player != null
               && !FreecamBridge.velocityHeld) {
               FreecamBridge.velocityHeld = true;
               FreecamBridge.cameraOffset = FreecamBridge.minecraftClient.player.getVelocity();
               FreecamBridge.savedFallDistance = FreecamBridge.minecraftClient.player.fallDistance;
            }
         }
      }
   }
}
