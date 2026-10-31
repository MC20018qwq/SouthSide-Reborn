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
   public void onEnable() {
      StealerB.getObfuscatedState();
      super.onEnable();
      if (this.disableScaffold.getValue() && Southside.INSTANCE != null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Scaffold> clazz = Scaffold.class;
         Class clazz2 = clazz;
         Scaffold scaffold = (Scaffold)moduleManager.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
         if (scaffold.isEnabled()) {
            scaffold.setEnabled(false);
         }
      }
   }

   public Stuck() {
      super(Category.Player, "Stuck", "你会被定住");
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      boolean flag = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

      if (!flag) {
         if (PacketDispatcher.positionOnlyPacketTicks < 19 && !this.infnite.getValue()) {
            boolean flag2 = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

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

            boolean flag3 = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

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
