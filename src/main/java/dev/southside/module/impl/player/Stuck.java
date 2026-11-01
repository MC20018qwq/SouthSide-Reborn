package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.player.MovementUtils;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class Stuck extends Module {
   public final Switch disableScaffold = new Switch("Disable Scaffold", false);
   public final Switch infinite = new Switch("Infnite", false);

   public Stuck() {
      super(Category.Player, "Stuck", "你会被定住");
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (disableScaffold.getValue() && Southside.INSTANCE != null) {
         Scaffold scaffold = Southside.INSTANCE.getModuleManager().getModuleByClass(Scaffold.class);
         if (scaffold.isEnabled()) {
            scaffold.setEnabled(false);
         }
      }
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      if (mc.player == null || mc.world == null) {
         return;
      }
      int movementPackets = PacketUtils.movementPacketsSincePositionUpdate;
      if (infinite.getValue() && movementPackets % 60 == 0) {
         mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
      }
      if ((infinite.getValue() || movementPackets < 19)
         && !MovementUtils.externalOverride && mc.player.getVelocity() != null) {
         MovementUtils.cancelMove();
      }
   }
}
