package dev.southside.module.impl.movement;

import dev.southside.Southside;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.util.EnchantmentUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.Enchantments;

public class KeepSprint extends Module {
   public KeepSprint() {
      super(Category.Movement, "KeepSprint");
   }

   public static boolean shouldKeepSprint() {
      NoSlowTest.getRotationContext();
      if (Module.minecraftClient.player != null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<KeepSprint> clazz = KeepSprint.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         if (((KeepSprint)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow()).isEnabled()
            && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, MinecraftClient.getInstance().player.getMainHandStack()) <= 0
            && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, MinecraftClient.getInstance().player.getOffHandStack()) <= 0) {
            return true;
         }
      }

      return false;
   }
}
