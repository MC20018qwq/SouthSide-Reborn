package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.setting.NumberSetting;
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
   public final NumberSetting swordSlot;
   public final NumberSetting pickaxeSlot;
   public final NumberSetting axeSlot;
   public final NumberSetting shearsSlot;
   public final NumberSetting goldenAppleSlot;
   public final NumberSetting fireballSlot;
   public final NumberSetting swapDelayMs;
   public final TimerUtil swapCooldown;
   public int swapSuppressTicks;
   public AutoOffhand autoOffhand;

   public boolean shouldHoldSwap() {
      boolean flag;
      if (!Module.minecraftClient.player.isUsingItem() && !Module.minecraftClient.player.handSwinging && !Module.minecraftClient.options.useKey.isPressed()) {
         flag = false;
      } else {
         flag = true;
      }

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

   public int getSlotIndexFromSetting(NumberSetting numberSetting) {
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

   public boolean swapToBetterItem(NumberSetting numberSetting, Predicate predicate, ToDoubleFunction toDoubleFunction) {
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
         int n2;
         if (n < 9) {
            n2 = n + 36;
         } else {
            n2 = n;
         }

         return n2;
      } else {
         return -1;
      }
   }

   public boolean swapToPickaxe() {
      NumberSetting pickaxeSlot = this.pickaxeSlot;
      long l = 60890276153020L;
      Predicate<ItemStack> predicate = QuickbarManager::lt;
      ToDoubleFunction<ItemStack> toDoubleFunction = ItemUtil::getToolMiningSpeed;
      Predicate<ItemStack> itemStacks = predicate;
      NumberSetting numberSetting = pickaxeSlot;
      return this.swapToBetterItem(numberSetting, itemStacks, toDoubleFunction);
   }

   public boolean isHotbarIndex(int n) {
      boolean flag;
      if (n >= 0 && n <= 8) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean swapToGoldenApple() {
      NumberSetting goldenAppleSlot = this.goldenAppleSlot;
      long l = 60890276153020L;
      Predicate<ItemStack> predicate = QuickbarManager::isGoldenApple;
      ToDoubleFunction<ItemStack> toDoubleFunction = QuickbarManager::getStackPreferenceScore;
      Predicate<ItemStack> itemStacks = predicate;
      NumberSetting numberSetting = goldenAppleSlot;
      return this.swapToBetterItem(numberSetting, itemStacks, toDoubleFunction);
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
      if (motionEvent.getPhase() == EventPhase.PRE) {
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
      NumberSetting shearsSlot = this.shearsSlot;
      long l = 60890276153020L;
      Predicate<ItemStack> predicate = QuickbarManager::isShears;
      ToDoubleFunction<ItemStack> toDoubleFunction = QuickbarManager::getDurabilityScore;
      Predicate<ItemStack> itemStacks = predicate;
      NumberSetting numberSetting = shearsSlot;
      return this.swapToBetterItem(numberSetting, itemStacks, toDoubleFunction);
   }

   public static double getCountScore(ItemStack itemStack) {
      return (double)itemStack.getCount();
   }

   public static boolean isFireCharge(ItemStack itemStack) {
      boolean flag;
      if (itemStack.getItem() == Items.FIRE_CHARGE) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean lt(ItemStack itemStack) {
      return itemStack.getItem() instanceof PickaxeItem;
   }

   public AutoOffhand getAutoOffhand() {
      if (this.autoOffhand == null && Southside.INSTANCE != null) {
         try {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<AutoOffhand> clazz = AutoOffhand.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            this.autoOffhand = (AutoOffhand)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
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
         boolean flag;
         if (itemStack.getItem() != Items.GOLDEN_APPLE && itemStack.getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   public boolean lt() {
      NumberSetting axeSlot = this.axeSlot;
      long l = 60890276153020L;
      Predicate<ItemStack> predicate = QuickbarManager::isAxe;
      ToDoubleFunction<ItemStack> toDoubleFunction = ItemUtil::getToolMiningSpeed;
      Predicate<ItemStack> itemStacks = predicate;
      NumberSetting numberSetting = axeSlot;
      return this.swapToBetterItem(numberSetting, itemStacks, toDoubleFunction);
   }

   public static boolean isShears(ItemStack itemStack) {
      return itemStack.getItem() instanceof ShearsItem;
   }

   public QuickbarManager() {
      super(Category.Player, "QuickbarManager", "无需打开背包的快捷栏管理");
      int n = (int)((0L ^ 65751587947150L) >>> 32);
      int n2 = (int)((0L ^ 65751587947150L) << 32 >>> 48);
      int n3 = (int)((0L ^ 65751587947150L) << 48 >>> 48);
      this.swordSlot = new NumberSetting("Sword Slot", 1.0F, 1.0F, n, n2, n3, 9.0F, 1.0F);
      this.pickaxeSlot = new NumberSetting("Pickaxe Slot", 2.0F, 1.0F, n, n2, n3, 9.0F, 1.0F);
      this.axeSlot = new NumberSetting("Axe Slot", 3.0F, 1.0F, n, n2, n3, 9.0F, 1.0F);
      this.shearsSlot = new NumberSetting("Shears Slot", 4.0F, 1.0F, n, n2, n3, 9.0F, 1.0F);
      this.goldenAppleSlot = new NumberSetting("Golden Apple Slot", 5.0F, 1.0F, n, n2, n3, 9.0F, 1.0F);
      this.fireballSlot = new NumberSetting("Fireball Slot", 6.0F, 1.0F, n, n2, n3, 9.0F, 1.0F);
      this.swapDelayMs = new NumberSetting("Swap Delay (ms)", 120.0F, 0.0F, n, n2, n3, 500.0F, 10.0F);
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
      NumberSetting fireballSlot = this.fireballSlot;
      long l = 60890276153020L;
      Predicate<ItemStack> predicate = QuickbarManager::isFireCharge;
      ToDoubleFunction<ItemStack> toDoubleFunction = QuickbarManager::getCountScore;
      Predicate<ItemStack> itemStacks = predicate;
      NumberSetting numberSetting = fireballSlot;
      return this.swapToBetterItem(numberSetting, itemStacks, toDoubleFunction);
   }

   public boolean swapToSword() {
      NumberSetting swordSlot = this.swordSlot;
      long l = 60890276153020L;
      Predicate<ItemStack> predicate = QuickbarManager::isSword;
      ToDoubleFunction<ItemStack> toDoubleFunction = ItemUtil::getSwordAttackDamage;
      Predicate<ItemStack> itemStacks = predicate;
      NumberSetting numberSetting = swordSlot;
      return this.swapToBetterItem(numberSetting, itemStacks, toDoubleFunction);
   }

   public static double getStackPreferenceScore(ItemStack itemStack) {
      return itemStack.getItem() == Items.ENCHANTED_GOLDEN_APPLE ? (double)(1000 + itemStack.getCount()) : (double)itemStack.getCount();
   }
}
