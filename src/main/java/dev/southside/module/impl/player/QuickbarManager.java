package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.util.ItemUtil;
import dev.southside.util.TimerUtil;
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
   public static final int INT_VALUE = 5;
   public final Slider swordSlot;
   public final Slider pickaxeSlot;
   public final Slider axeSlot;
   public final Slider shearsSlot;
   public final Slider goldenAppleSlot;
   public final Slider fireballSlot;
   public final Slider swapDelayMs;
   public final TimerUtil swapCooldown;
   public int swapSuppressTicks;
   public AutoOffhand autoOffhand;

   public boolean shouldHoldSwap() {
      boolean flag = (Module.minecraftClient.player.isUsingItem() || Module.minecraftClient.player.handSwinging || Module.minecraftClient.options.useKey.isPressed());

      if (flag) {
         this.swapSuppressTicks = 5;
         return true;
      } else if (this.swapSuppressTicks > 0) {
         this.swapSuppressTicks--;
         return true;
      } else {
         return false;
      }
   }

   public int getSlotIndexFromSetting(Slider numberSetting) {
      return numberSetting.getValue().intValue() - 1;
   }

   public int findBestSlotIndex(Predicate predicate, ToDoubleFunction toDoubleFunction) {
      int n = -1;
      double d = Double.NEGATIVE_INFINITY;

      for (int i = 0; i < Module.minecraftClient.player.getInventory().main.size(); i++) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
         if (!stack.isEmpty() && predicate.test(stack)) {
            double d2 = toDoubleFunction.applyAsDouble(stack);
            if (d2 > d) {
               d = d2;
               n = i;
            }
         }
      }

      return n;
   }

   public boolean swapToBetterItem(Slider numberSetting, Predicate predicate, ToDoubleFunction toDoubleFunction) {
      StealerB.getObfuscatedState();
      int slotIndexFromSetting = this.getSlotIndexFromSetting(numberSetting);
      if (!this.isHotbarIndex(slotIndexFromSetting)) {
         return false;
      } else {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(slotIndexFromSetting);
         if (predicate.test(stack)) {
            return false;
         } else {
            int n = this.findBestSlotIndex(predicate, toDoubleFunction);
            return n == -1 ? false : this.swapSlots(n, slotIndexFromSetting);
         }
      }
   }

   @Override
   public void onDisable() {
      this.swapSuppressTicks = 0;
   }

   public boolean swapSlots(int n, int n2) {
      if (n == n2 || !this.isHotbarIndex(n2)) {
         return false;
      } else if (Module.minecraftClient.interactionManager != null && Module.minecraftClient.player.networkHandler != null) {
         if (!this.swapCooldown.hasElapsed(this.swapDelayMs.getValue().longValue())) {
            return true;
         } else if (Module.minecraftClient.player.lastSprinting) {
            return true;
         } else {
            int n3 = this.toHandlerSlotIndex(n);
            if (n3 == -1) {
               return false;
            } else {
               Module.minecraftClient
                  .interactionManager
                  .clickSlot(Module.minecraftClient.player.playerScreenHandler.syncId, n3, n2, SlotActionType.SWAP, Module.minecraftClient.player);
               Module.minecraftClient
                  .player
                  .networkHandler
                  .sendPacket(new CloseHandledScreenC2SPacket(Module.minecraftClient.player.playerScreenHandler.syncId));
               this.swapCooldown.reset();
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public int toHandlerSlotIndex(int n) {
      if (n >= 0 && n < Module.minecraftClient.player.getInventory().main.size()) {
         return n < 9 ? n + 36 : n;
      } else {
         return -1;
      }
   }

   public boolean swapToPickaxe() {
      Slider pickaxeSlot = this.pickaxeSlot;
      Predicate<ItemStack> predicate = QuickbarManager::lt;
      ToDoubleFunction<ItemStack> toDoubleFunction = ItemUtil::getToolMiningSpeed;
      return this.swapToBetterItem(pickaxeSlot, predicate, toDoubleFunction);
   }

   public boolean isHotbarIndex(int n) {
      return n >= 0 && n <= 8;
   }

   public boolean swapToGoldenApple() {
      Slider goldenAppleSlot = this.goldenAppleSlot;
      Predicate<ItemStack> predicate = QuickbarManager::isGoldenApple;
      ToDoubleFunction<ItemStack> toDoubleFunction = QuickbarManager::getStackPreferenceScore;
      return this.swapToBetterItem(goldenAppleSlot, predicate, toDoubleFunction);
   }

   public static double getDurabilityScore(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return 0.0;
      } else {
         return !itemStack.isDamageable() ? (double)itemStack.getCount() : (double)(itemStack.getMaxDamage() - itemStack.getDamage());
      }
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (motionEvent.getPhase() == Stage.PRE) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && Module.minecraftClient.getNetworkHandler() != null) {
            if (Module.minecraftClient.currentScreen == null) {
               if (!this.shouldHoldSwap()) {
                  if (!this.shouldForceGoldenApple()) {
                     if (!this.swapToSword()) {
                        if (!this.swapToPickaxe()) {
                           if (!this.lt()) {
                              if (!this.swapToShears()) {
                                 if (!this.swapToGoldenApple()) {
                                    this.swapToFireball();
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public boolean swapToShears() {
      Slider shearsSlot = this.shearsSlot;
      Predicate<ItemStack> predicate = QuickbarManager::isShears;
      ToDoubleFunction<ItemStack> toDoubleFunction = QuickbarManager::getDurabilityScore;
      return this.swapToBetterItem(shearsSlot, predicate, toDoubleFunction);
   }

   public static double getCountScore(ItemStack itemStack) {
      return (double)itemStack.getCount();
   }

   public static boolean isFireCharge(ItemStack itemStack) {
      return itemStack.getItem() == Items.FIRE_CHARGE;
   }

   public static boolean lt(ItemStack itemStack) {
      return itemStack.getItem() instanceof PickaxeItem;
   }

   public AutoOffhand getAutoOffhand() {
      if (this.autoOffhand == null && Southside.INSTANCE != null) {
         try {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<AutoOffhand> clazz = AutoOffhand.class;
            Class clazz2 = clazz;
            this.autoOffhand = (AutoOffhand)moduleManager.modules.stream().filter(var1 -> ModuleManager.hasExactClass(clazz2, var1)).findFirst().orElseThrow();
         } catch (Exception exception) {
         }
      }

      return this.autoOffhand;
   }

   public static boolean isAxe(ItemStack itemStack) {
      return itemStack.getItem() instanceof AxeItem;
   }

   public static boolean isGoldenApple(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else {
         return (itemStack.getItem() == Items.GOLDEN_APPLE || itemStack.getItem() == Items.ENCHANTED_GOLDEN_APPLE);
      }
   }

   public boolean lt() {
      Slider axeSlot = this.axeSlot;
      Predicate<ItemStack> predicate = QuickbarManager::isAxe;
      ToDoubleFunction<ItemStack> toDoubleFunction = ItemUtil::getToolMiningSpeed;
      return this.swapToBetterItem(axeSlot, predicate, toDoubleFunction);
   }

   public static boolean isShears(ItemStack itemStack) {
      return itemStack.getItem() instanceof ShearsItem;
   }

   public QuickbarManager() {
      super(Category.Player, "QuickbarManager", "无需打开背包的快捷栏管理");
      this.swordSlot = new Slider("Sword Slot", 1.0F, 1.0F, 9.0F, 1.0F);
      this.pickaxeSlot = new Slider("Pickaxe Slot", 2.0F, 1.0F, 9.0F, 1.0F);
      this.axeSlot = new Slider("Axe Slot", 3.0F, 1.0F, 9.0F, 1.0F);
      this.shearsSlot = new Slider("Shears Slot", 4.0F, 1.0F, 9.0F, 1.0F);
      this.goldenAppleSlot = new Slider("Golden Apple Slot", 5.0F, 1.0F, 9.0F, 1.0F);
      this.fireballSlot = new Slider("Fireball Slot", 6.0F, 1.0F, 9.0F, 1.0F);
      this.swapDelayMs = new Slider("Swap Delay (ms)", 120.0F, 0.0F, 500.0F, 10.0F);
      this.swapCooldown = new TimerUtil();
   }

   public static boolean isSword(ItemStack itemStack) {
      return itemStack.getItem() instanceof SwordItem;
   }

   public boolean shouldForceGoldenApple() {
      StealerB.getObfuscatedState();
      AutoOffhand autoOffhand = this.getAutoOffhand();
      return autoOffhand != null && autoOffhand.isEnabled() ? isGoldenApple(Module.minecraftClient.player.getOffHandStack()) : false;
   }

   public boolean swapToFireball() {
      Slider fireballSlot = this.fireballSlot;
      Predicate<ItemStack> predicate = QuickbarManager::isFireCharge;
      ToDoubleFunction<ItemStack> toDoubleFunction = QuickbarManager::getCountScore;
      return this.swapToBetterItem(fireballSlot, predicate, toDoubleFunction);
   }

   public boolean swapToSword() {
      Slider swordSlot = this.swordSlot;
      Predicate<ItemStack> predicate = QuickbarManager::isSword;
      ToDoubleFunction<ItemStack> toDoubleFunction = ItemUtil::getSwordAttackDamage;
      return this.swapToBetterItem(swordSlot, predicate, toDoubleFunction);
   }

   public static double getStackPreferenceScore(ItemStack itemStack) {
      return itemStack.getItem() == Items.ENCHANTED_GOLDEN_APPLE ? (double)(1000 + itemStack.getCount()) : (double)itemStack.getCount();
   }
}
