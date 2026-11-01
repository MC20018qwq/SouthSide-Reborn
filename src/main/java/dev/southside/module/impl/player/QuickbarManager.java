package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.ItemUtil;
import dev.southside.utils.TimerUtil;
import java.util.NoSuchElementException;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;

public class QuickbarManager extends Module {
   private static final int USE_COOLDOWN_TICKS = 5;

   public final Slider swordSlot = new Slider("Sword Slot", 1.0F, 1.0F, 9.0F, 1.0F);
   public final Slider pickaxeSlot = new Slider("Pickaxe Slot", 2.0F, 1.0F, 9.0F, 1.0F);
   public final Slider axeSlot = new Slider("Axe Slot", 3.0F, 1.0F, 9.0F, 1.0F);
   public final Slider shearsSlot = new Slider("Shears Slot", 4.0F, 1.0F, 9.0F, 1.0F);
   public final Slider goldenAppleSlot = new Slider("Golden Apple Slot", 5.0F, 1.0F, 9.0F, 1.0F);
   public final Slider fireballSlot = new Slider("Fireball Slot", 6.0F, 1.0F, 9.0F, 1.0F);
   public final Slider swapDelayMs = new Slider("Swap Delay (ms)", 120.0F, 0.0F, 500.0F, 10.0F);

   private final TimerUtil swapCooldown = new TimerUtil();
   private int useCooldownTicks;
   private AutoOffhand autoOffhand;

   public QuickbarManager() {
      super(Category.Player, "QuickbarManager", "无需打开背包的快捷栏管理");
   }

   @Override
   public void onDisable() {
      useCooldownTicks = 0;
      super.onDisable();
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      if (event.getPhase() != Stage.PRE || mc.player == null || mc.world == null
         || mc.getNetworkHandler() == null || mc.currentScreen != null
         || shouldWaitForItemUse() || isOffhandAppleManaged()) {
         return;
      }
      if (fillHotbarSlot(swordSlot, stack -> stack.getItem() instanceof SwordItem, ItemUtil::getSwordAttackDamage)
         || fillHotbarSlot(pickaxeSlot, stack -> stack.getItem() instanceof PickaxeItem, ItemUtil::getToolMiningSpeed)
         || fillHotbarSlot(axeSlot, stack -> stack.getItem() instanceof AxeItem, ItemUtil::getToolMiningSpeed)
         || fillHotbarSlot(shearsSlot, stack -> stack.getItem() instanceof ShearsItem, QuickbarManager::durabilityScore)
         || fillHotbarSlot(goldenAppleSlot, QuickbarManager::isGoldenApple, QuickbarManager::appleScore)) {
         return;
      }
      fillHotbarSlot(fireballSlot, stack -> stack.getItem() == Items.FIRE_CHARGE, ItemStack::getCount);
   }

   private boolean shouldWaitForItemUse() {
      if (mc.player.isUsingItem() || mc.player.handSwinging || mc.options.useKey.isPressed()) {
         useCooldownTicks = USE_COOLDOWN_TICKS;
         return true;
      }
      if (useCooldownTicks > 0) {
         useCooldownTicks--;
         return true;
      }
      return false;
   }

   private boolean fillHotbarSlot(Slider setting, Predicate<ItemStack> matches, ToDoubleFunction<ItemStack> score) {
      int targetSlot = setting.getValue().intValue() - 1;
      if (targetSlot < 0 || targetSlot >= 9 || matches.test(mc.player.getInventory().getStack(targetSlot))) {
         return false;
      }
      int sourceSlot = findBestSlot(matches, score);
      return sourceSlot != -1 && swapSlots(sourceSlot, targetSlot);
   }

   private int findBestSlot(Predicate<ItemStack> matches, ToDoubleFunction<ItemStack> score) {
      int bestSlot = -1;
      double bestScore = Double.NEGATIVE_INFINITY;
      for (int slot = 0; slot < mc.player.getInventory().main.size(); slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (!stack.isEmpty() && matches.test(stack)) {
            double candidateScore = score.applyAsDouble(stack);
            if (candidateScore > bestScore) {
               bestScore = candidateScore;
               bestSlot = slot;
            }
         }
      }
      return bestSlot;
   }

   private boolean swapSlots(int sourceSlot, int targetSlot) {
      if (sourceSlot == targetSlot || targetSlot < 0 || targetSlot >= 9
         || mc.interactionManager == null || mc.player.networkHandler == null) {
         return false;
      }
      if (!swapCooldown.hasElapsed(swapDelayMs.getValue().longValue()) || mc.player.lastSprinting) {
         return true;
      }
      if (sourceSlot < 0 || sourceSlot >= mc.player.getInventory().main.size()) {
         return false;
      }
      int handlerSlot = sourceSlot < 9 ? sourceSlot + 36 : sourceSlot;
      int syncId = mc.player.playerScreenHandler.syncId;
      mc.interactionManager.clickSlot(syncId, handlerSlot, targetSlot, SlotActionType.SWAP, mc.player);
      mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(syncId));
      swapCooldown.reset();
      return true;
   }

   private boolean isOffhandAppleManaged() {
      if (autoOffhand == null && Southside.INSTANCE != null) {
         try {
            autoOffhand = Southside.INSTANCE.getModuleManager().getModuleByClass(AutoOffhand.class);
         } catch (NoSuchElementException ignored) {
            return false;
         }
      }
      return autoOffhand != null && autoOffhand.isEnabled() && isGoldenApple(mc.player.getOffHandStack());
   }

   private static boolean isGoldenApple(ItemStack stack) {
      return !stack.isEmpty() && (stack.getItem() == Items.GOLDEN_APPLE || stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE);
   }

   private static double appleScore(ItemStack stack) {
      return stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE ? 1000 + stack.getCount() : stack.getCount();
   }

   private static double durabilityScore(ItemStack stack) {
      if (stack.isEmpty()) {
         return 0.0;
      }
      return stack.isDamageable() ? stack.getMaxDamage() - stack.getDamage() : stack.getCount();
   }
}
