package dev.southside.module.impl.combat;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class SuperKnockBack extends Module {
   public int knockbackState = 0;

   public SuperKnockBack() {
      super(Category.Combat, "SuperKnockBack", "More KnockBack");
   }

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      Entity entity = attackEntityEvent.entity;
      if (entity instanceof LivingEntity) {
         this.knockbackState = 2;
      }
   }

   @Override
   public void onDisable() {
      this.knockbackState = 0;
   }

   @Override
   public void onEnable$k() {
      this.knockbackState = 0;
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.knockbackState = 0;
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      if (this.knockbackState == 2) {
         Module.minecraftClient.options.forwardKey.setPressed(false);
         this.knockbackState = 1;
      } else if (this.knockbackState == 1) {
         Module.minecraftClient
            .options
            .forwardKey
            .setPressed(
               InputUtil.isKeyPressed(Module.minecraftClient.getWindow().getHandle(), Module.minecraftClient.options.forwardKey.getDefaultKey().getCode())
            );
         this.knockbackState = 0;
      }
   }
}
