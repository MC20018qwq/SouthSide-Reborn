package dev.southside.module.impl.render;

import dev.southside.config.Configurable;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;

public class NoRender extends Module {
   public final BooleanSetting potions = new BooleanSetting("Potions", false);
   public final BooleanSetting explosions = new BooleanSetting("Explosions", false);
   public final BooleanSetting flowerRocket = new BooleanSetting("FlowerRocket", false);
   public final BooleanSetting hurtCam = new BooleanSetting("HurtCam", false);
   public final BooleanSetting armor = new BooleanSetting("Armor", false);
   public final BooleanSetting noArmorStands = new BooleanSetting("NoArmorStands", false);
   public final BooleanSetting breakParticles = new BooleanSetting("BreakParticles", false);
   public final BooleanSetting bossbar = new BooleanSetting("Bossbar", false);
   public final BooleanSetting nausea = new BooleanSetting("Nausea", false);
   public final BooleanSetting blindness = new BooleanSetting("Blindness", false);
   public final BooleanSetting vanillaEffects = new BooleanSetting("Vanilla Effects", false);
   public final BooleanSetting fishingHook = new BooleanSetting("Fishing Hook", true);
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
