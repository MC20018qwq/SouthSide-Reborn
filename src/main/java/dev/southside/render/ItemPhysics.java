package dev.southside.render;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.render.OldHitting;

public class ItemPhysics {
   public static boolean isLegacyBlockingAnimationActive() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class oldHittingFilterClass = OldHitting.class;
      if (moduleManager.modules.stream().filter(module -> ModuleManager.hasExactClass(oldHittingFilterClass, module)).findFirst().orElseThrow().isEnabled()) {
         Class killAuraFilterClass = KillAura.class;
         if (moduleManager.modules.stream().filter(module -> ModuleManager.hasExactClass(killAuraFilterClass, module)).findFirst().orElseThrow().isEnabled()
            && KillAura.isBlockingAnimationActive()) {
            return true;
         }
      }

      return false;
   }
}
