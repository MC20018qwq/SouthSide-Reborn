package dev.southside.module.impl.render;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;

public class CriticalParticle extends Module {
   public final ModeSetting mode = new ModeSetting("Mode", "Both", "Crit", "Enchant", "Both");
   public final NumberSetting multiplier = new NumberSetting("Multiplier", 1, 1, 10, 1);

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      if (attackEntityEvent.fmv$1 == EventPhase.POST) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
            if (attackEntityEvent.entity != null) {
               int n = this.multiplier.getValue().intValue();
               int mode = this.mode.getValue();
               boolean flag;
               if (mode != 0 && mode != 2) {
                  flag = false;
               } else {
                  flag = true;
               }

               boolean flag2 = flag;
               boolean flag3;
               if (mode != 1 && mode != 2) {
                  flag3 = false;
               } else {
                  flag3 = true;
               }

               boolean flag4 = flag3;

               for (int i = 0; i < n; i++) {
                  if (flag2) {
                     Module.minecraftClient.player.addCritParticles(attackEntityEvent.entity);
                  }

                  if (flag4) {
                     Module.minecraftClient.player.addEnchantedHitParticles(attackEntityEvent.entity);
                  }
               }
            }
         }
      }
   }

   public CriticalParticle() {
      super(Category.Render, "CriticalParticle", "每次攻击显示暴击/击打粒子");
   }
}
