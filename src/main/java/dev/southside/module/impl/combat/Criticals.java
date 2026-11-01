package dev.southside.module.impl.combat;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.Stage;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.utils.EnchantmentUtil;
import dev.southside.utils.player.MovementUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.PlayerScreenHandler;

public class Criticals extends Module {
   public static final Dropdown mode = new Dropdown("Mode", "Switch", "Switch", "Stuck", "Packet");
   private int previousSlot;
   private int attackCounter;
   private boolean fakeCritReady;

   public Criticals() {
      super(Category.Combat, "Criticals", "idk");
   }

   @EventHandler
   public void onAttackEntity(AttackEntityEvent event) {
      if (mode.getCurrentValue().equalsIgnoreCase("Stuck") && event.phase == Stage.PRE) {
         this.attackCounter++;
         if (this.attackCounter % 2 == 0) {
            this.fakeCritReady = true;
         }
      }
      if (mode.getCurrentValue().equalsIgnoreCase("Switch")) {
         if (event.phase == Stage.PRE) {
            this.switchToSharpnessItem();
         } else if (this.previousSlot != -1) {
            this.restoreSelectedSlot();
         }
      }
   }

   private void switchToSharpnessItem() {
      this.previousSlot = -1;
      PlayerScreenHandler screenHandler = minecraftClient.player.playerScreenHandler;
      double bestScore = 0.0;
      int bestSlot = -1;
      for (int screenSlot = 36; screenSlot < 45; screenSlot++) {
         ItemStack stack = screenHandler.getSlot(screenSlot).getStack();
         if (!stack.isEmpty() && minecraftClient.player.getInventory().selectedSlot != screenSlot - 36) {
            double score = 0.0;
            if (stack.hasEnchantments()) {
               score += (double)EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack) * 0.5;
            }
            if (score > bestScore) {
               bestScore = score;
               bestSlot = screenSlot - 36;
            }
         }
      }
      if (bestSlot != -1 && minecraftClient.player.getInventory().selectedSlot != bestSlot) {
         this.previousSlot = minecraftClient.player.getInventory().selectedSlot;
         minecraftClient.player.getInventory().selectedSlot = bestSlot;
      }
   }

   private void restoreSelectedSlot() {
      minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
      int selectedSlot = minecraftClient.player.getInventory().selectedSlot;
      if (selectedSlot != minecraftClient.interactionManager.lastSelectedSlot) {
         minecraftClient.interactionManager.lastSelectedSlot = selectedSlot;
         minecraftClient.interactionManager.networkHandler.sendPacket(
            new UpdateSelectedSlotC2SPacket(minecraftClient.interactionManager.lastSelectedSlot)
         );
      }
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      if (!mode.getCurrentValue().equalsIgnoreCase("Stuck")) {
         return;
      }
      if (KillAura.target != null && Southside.INSTANCE.getModuleManager().getModuleByClass(KillAura.class).canAttackThroughRaycast(KillAura.target)) {
         if (minecraftClient.player.fallDistance > 0.0F && !this.fakeCritReady && minecraftClient.player.getVelocity().y < 0.05) {
            this.holdFallingVelocity();
         } else if (this.fakeCritReady) {
            this.fakeCritReady = false;
         }
         return;
      }
      this.attackCounter = 0;
   }

   private void holdFallingVelocity() {
      if (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null) {
         return;
      }
      if (MovementUtils.minecraftClient.player.getVelocity() != null
         && !MovementUtils.externalOverride
         && MovementUtils.minecraftClient.player != null
         && !MovementUtils.cancelMove) {
         MovementUtils.cancelMove = true;
         MovementUtils.cameraOffset = MovementUtils.minecraftClient.player.getVelocity();
         MovementUtils.savedFallDistance = MovementUtils.minecraftClient.player.fallDistance;
      }
   }
}
