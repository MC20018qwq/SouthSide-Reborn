package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.MovementInputEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.ItemUtil;
import dev.southside.utils.player.SlotUtils;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.potion.Potions;
import net.minecraft.screen.slot.SlotActionType;

public class AutoOffhand extends Module {
   private static final List<Item> THROWABLES = List.of(Items.SNOWBALL, Items.EGG);

   public final Slider minHealth = new Slider("Min Health", 8.0F, 1.0F, 24.0F, 0.5F);
   public final Dropdown healItem = new Dropdown("Heal Item", "Golden Apple", "Golden Apple", "Healing Potion");
   public final Switch bedwars = new Switch("Bedwars", false);

   private int swapCooldownTicks;
   private boolean sprintBlocked;

   public AutoOffhand() {
      super(Category.Player, "AutoOffhand", "自动副手");
   }

   @Override
   public void onDisable() {
      swapCooldownTicks = 0;
      sprintBlocked = false;
      super.onDisable();
   }

   @EventHandler
   public void onMovementInput(MovementInputEvent event) {
      if (sprintBlocked && mc.player != null && (!mc.options.jumpKey.isPressed() || !mc.player.isOnGround())) {
         mc.options.sprintKey.setPressed(false);
         mc.player.setSprinting(false);
         event.setSprint(false);
      }
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (event.getState() == Stage.POST) {
         sprintBlocked = false;
      }
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      if (event.getPhase() != Stage.PRE || mc.player == null || mc.world == null
         || mc.getNetworkHandler() == null || mc.player.isDead() || mc.currentScreen instanceof InventoryScreen) {
         return;
      }
      if (mc.player.isUsingItem() || mc.player.handSwinging || mc.options.useKey.isPressed()) {
         swapCooldownTicks = 4;
         return;
      }
      if (swapCooldownTicks > 0) {
         swapCooldownTicks--;
         return;
      }
      ItemStack offhand = mc.player.getOffHandStack();
      if (mc.player.getHealth() + mc.player.getAbsorptionAmount() <= minHealth.getValue().doubleValue()) {
         equipHealingItem(offhand);
         return;
      }
      if (bedwars.getValue()) {
         int blockSlot = findBuildingBlockSlot();
         if (blockSlot != -1) {
            if (!isBuildingBlock(offhand)) {
               swapToOffhand(blockSlot);
            }
            return;
         }
         if (isBuildingBlock(offhand)) {
            return;
         }
      }
      boolean holdingThrowable = isThrowable(offhand);
      int throwableSlot = findThrowableSlot();
      if (throwableSlot != -1) {
         if (!holdingThrowable) {
            swapToOffhand(throwableSlot);
         }
      } else if (!holdingThrowable) {
         equipHealingItem(offhand);
      }
   }

   private void equipHealingItem(ItemStack offhand) {
      int slot = findHealingItemSlot();
      if (slot != -1 && !isHealingItem(offhand)) {
         swapToOffhand(slot);
      }
   }

   private int findThrowableSlot() {
      ItemStack best = Stream.concat(mc.player.getInventory().main.stream(), mc.player.getInventory().armor.stream())
         .filter(ItemUtil::isUsableThrowable).max(Comparator.comparingInt(ItemStack::getCount)).orElse(null);
      if (best != null) {
         for (int slot = 0; slot < 9; slot++) {
            if (mc.player.getInventory().getStack(slot) == best) {
               return slot;
            }
         }
      }
      for (Item item : THROWABLES) {
         int slot = findItemSlot(item);
         if (slot != -1) {
            return slot;
         }
      }
      return -1;
   }

   private int findBuildingBlockSlot() {
      for (int slot = 8; slot >= 0; slot--) {
         if (isBuildingBlock(mc.player.getInventory().getStack(slot))) {
            return slot;
         }
      }
      return -1;
   }

   private int findItemSlot(Item item) {
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (!stack.isEmpty() && stack.getItem() == item) {
            return slot;
         }
      }
      return -1;
   }

   private int findHealingItemSlot() {
      if (!healItem.isMode("Healing Potion")) {
         int enchantedAppleSlot = findItemSlot(Items.ENCHANTED_GOLDEN_APPLE);
         return enchantedAppleSlot != -1 ? enchantedAppleSlot : findItemSlot(Items.GOLDEN_APPLE);
      }
      int bestSlot = -1;
      int bestScore = Integer.MIN_VALUE;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (isHealingPotion(stack)) {
            int score = potionPriority(stack);
            if (score > bestScore) {
               bestScore = score;
               bestSlot = slot;
            }
         }
      }
      return bestSlot;
   }

   private boolean isHealingItem(ItemStack stack) {
      return healItem.isMode("Healing Potion") ? isHealingPotion(stack)
         : !stack.isEmpty() && (stack.getItem() == Items.GOLDEN_APPLE || stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE);
   }

   private static boolean isHealingPotion(ItemStack stack) {
      Item item = stack.getItem();
      if (stack.isEmpty() || item != Items.POTION && item != Items.SPLASH_POTION && item != Items.LINGERING_POTION) {
         return false;
      }
      PotionContentsComponent contents = stack.getOrDefault(DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT);
      return contents.matches(Potions.HEALING) || contents.matches(Potions.STRONG_HEALING);
   }

   private static int potionPriority(ItemStack stack) {
      Item item = stack.getItem();
      int priority = item == Items.SPLASH_POTION ? 3000 : item == Items.POTION ? 2000 : item == Items.LINGERING_POTION ? 1000 : 0;
      return priority + stack.getCount();
   }

   private static boolean isBuildingBlock(ItemStack stack) {
      return !stack.isEmpty() && stack.getItem() instanceof BlockItem && SlotUtils.isGoodForBridging(stack.getItem());
   }

   private static boolean isThrowable(ItemStack stack) {
      return !stack.isEmpty() && THROWABLES.contains(stack.getItem());
   }

   private void swapToOffhand(int slot) {
      if (slot < 0 || slot >= 9 || mc.interactionManager == null || mc.player.networkHandler == null) {
         return;
      }
      if (!Southside.INSTANCE.getModuleManager().getModuleByClass(Scaffold.class).isEnabled()) {
         sprintBlocked = true;
      }
      if (mc.player.lastSprinting) {
         return;
      }
      ItemStack source = mc.player.getInventory().getStack(slot);
      if (!source.isEmpty() && ItemStack.areItemsEqual(source, mc.player.getOffHandStack())) {
         return;
      }
      int syncId = mc.player.playerScreenHandler.syncId;
      mc.interactionManager.clickSlot(syncId, slot + 36, 40, SlotActionType.SWAP, mc.player);
      mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(syncId));
      swapCooldownTicks = Math.max(swapCooldownTicks, 3);
   }
}
