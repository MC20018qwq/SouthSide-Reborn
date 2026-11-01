package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

public class AntiBot extends Module {
   public static final Switch checkShop = new Switch("Check Shop", true);
   public static final Switch checkInvisible = new Switch("Check Invisible", true);
   public static final Switch checkLatestBot = new Switch("Check LatestBot", true);
   private static final List<PlayerEntity> acceptedPlayers = new ArrayList<>();

   @Override
   public void onDisable() {
      acceptedPlayers.clear();
   }

   public AntiBot() {
      super(Category.Misc, "AntiBot");
   }

   public static boolean isBot(Entity entity) {
      if (!Southside.INSTANCE.getModuleManager().getModuleByClass(AntiBot.class).isEnabled()) {
         return false;
      }
      if (!(entity instanceof PlayerEntity player)) {
         return true;
      }
      if (player.getGameProfile().getName().isEmpty() && checkShop.getValue()) {
         return true;
      }
      if (checkLatestBot.getValue()) {
         if (acceptedPlayers.contains(player)) {
            return false;
         }
         boolean armorEmpty = true;
         for (ItemStack armor : player.getInventory().armor) {
            if (!armor.isEmpty()) {
               armorEmpty = false;
               break;
            }
         }
         boolean handsEmpty = player.getMainHandStack().isEmpty() && player.getOffHandStack().isEmpty();
         if (armorEmpty && handsEmpty) {
            float yaw = Math.abs(MathHelper.wrapDegrees(player.getYaw()));
            if (yaw <= 0.0F || Math.abs(yaw - 90.0F) <= 0.0F || Math.abs(yaw - 180.0F) <= 0.0F) {
               return true;
            }
            acceptedPlayers.add(player);
         }
      }
      return !player.isAlive() || player.isInvisible() || player.getHealth() == 0.0F;
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      acceptedPlayers.clear();
   }
}
