package dev.southside.module.impl.render;

import dev.southside.config.Configurable;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;

public class NoRender extends Module {
   public final Switch potions = new Switch("Potions", false);
   public final Switch explosions = new Switch("Explosions", false);
   public final Switch flowerRocket = new Switch("FlowerRocket", false);
   public final Switch hurtCam = new Switch("HurtCam", false);
   public final Switch armor = new Switch("Armor", false);
   public final Switch noArmorStands = new Switch("NoArmorStands", false);
   public final Switch breakParticles = new Switch("BreakParticles", false);
   public final Switch bossbar = new Switch("Bossbar", false);
   public final Switch nausea = new Switch("Nausea", false);
   public final Switch blindness = new Switch("Blindness", false);
   public final Switch vanillaEffects = new Switch("Vanilla Effects", false);
   public final Switch fishingHook = new Switch("Fishing Hook", true);
   public static Configurable[] configurableArray = null;

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         for (Entity entity : Module.minecraftClient.world.getEntities()) {
            if (entity instanceof PotionEntity && this.potions.getValue()) {
               Module.minecraftClient.world.removeEntity(entity.getId(), RemovalReason.KILLED);
            }

            if (entity instanceof ArmorStandEntity && this.noArmorStands.getValue()) {
               Module.minecraftClient.world.removeEntity(entity.getId(), RemovalReason.KILLED);
            }
         }
      }
   }

   public static Configurable[] getConfigurables() {
      return configurableArray;
   }

   public NoRender() {
      super(Category.Render, "NoRender", "remove rendering");
   }
}
