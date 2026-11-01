package dev.southside.module.impl.combat;

import dev.southside.orbit.EventHandler;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;

public class SuperKnockBack extends Module {
   private ForwardKeyState forwardKeyState = ForwardKeyState.IDLE;

   public SuperKnockBack() {
      super(Category.Combat, "SuperKnockBack", "More KnockBack");
   }

   @Override
   public void onEnable() {
      this.forwardKeyState = ForwardKeyState.IDLE;
   }

   @Override
   public void onDisable() {
      this.forwardKeyState = ForwardKeyState.IDLE;
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      this.forwardKeyState = ForwardKeyState.IDLE;
   }

   @EventHandler
   public void onAttackEntity(AttackEntityEvent event) {
      if (event.entity instanceof LivingEntity) {
         this.forwardKeyState = ForwardKeyState.RELEASE;
      }
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      switch (this.forwardKeyState) {
         case RELEASE -> {
            minecraftClient.options.forwardKey.setPressed(false);
            this.forwardKeyState = ForwardKeyState.RESTORE;
         }
         case RESTORE -> {
            minecraftClient.options.forwardKey.setPressed(
               InputUtil.isKeyPressed(minecraftClient.getWindow().getHandle(), minecraftClient.options.forwardKey.getDefaultKey().getCode())
            );
            this.forwardKeyState = ForwardKeyState.IDLE;
         }
         case IDLE -> { }
      }
   }

   private enum ForwardKeyState {
      IDLE,
      RELEASE,
      RESTORE
   }
}
