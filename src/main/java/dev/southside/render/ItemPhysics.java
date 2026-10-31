package dev.southside.render;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.render.OldHitting;

public class ItemPhysics {
   public static boolean isItemPhysicsEnabled() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<OldHitting> clazz = OldHitting.class;
      Class clazz2 = clazz;
      Class clazz3 = clazz2;
      if (moduleManager.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz3, var1)).findFirst().orElseThrow().isEnabled()) {
         Class<KillAura> clazz4 = KillAura.class;
         clazz2 = clazz4;
         Class clazz5 = clazz2;
         if (moduleManager.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz5, var1)).findFirst().orElseThrow().isEnabled()
            && KillAura.isBlockingAnimationActive()) {
            return true;
         }
      }

      return false;
   }
}
