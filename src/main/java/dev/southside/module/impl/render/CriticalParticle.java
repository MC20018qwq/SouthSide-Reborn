package dev.southside.module.impl.render;

import dev.southside.event.Stage;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;

public class CriticalParticle extends Module {
   public final Dropdown mode = new Dropdown("Mode", "Both", "Crit", "Enchant", "Both");
   public final Slider multiplier = new Slider("Multiplier", 1, 1, 10, 1);

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      if (attackEntityEvent.phase == Stage.POST) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
            if (attackEntityEvent.entity != null) {
               int n = this.multiplier.getValue().intValue();
               int mode = this.mode.getValue();
               boolean flag = (mode == 0 || mode == 2);

               boolean flag2 = flag;
               boolean flag3 = (mode == 1 || mode == 2);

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
