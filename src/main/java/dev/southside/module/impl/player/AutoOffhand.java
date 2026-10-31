package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ContainerSlotMapper;
import dev.southside.util.ItemUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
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
   public static final List<Item> projectileItems = Arrays.asList(Items.SNOWBALL, Items.EGG);
   public final NumberSetting minHealth = new NumberSetting("Min Health", 8.0F, 1.0F, 20288, 6821, 10986, 24.0F, 0.5F);
   public final ModeSetting healItem = new ModeSetting("Heal Item", "Golden Apple", "Golden Apple", "Healing Potion");
   public final BooleanSetting bedwars = new BooleanSetting("Bedwars", false);
   public int swapCooldown;
   public boolean sprintBlocked;

   public boolean isHealingPotion(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else {
         Item item = itemStack.getItem();
         if (item != Items.POTION && item != Items.SPLASH_POTION && item != Items.LINGERING_POTION) {
            return false;
         } else {
            PotionContentsComponent orDefault = itemStack.getOrDefault(DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT);
            boolean flag;
            if (!orDefault.matches(Potions.HEALING) && !orDefault.matches(Potions.STRONG_HEALING)) {
               flag = false;
            } else {
               flag = true;
            }

            return flag;
         }
      }
   }

   public int findBlockItemSlot() {
      StealerB.getObfuscatedState();
      List<ItemStack> itemStacks = new ArrayList<>(40);
      itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().main);
      itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
      ItemStack itemStack = itemStacks.stream().filter(ItemUtil::isUsableThrowable).max(Comparator.comparingInt(ItemStack::getCount)).orElse(null);
      if (itemStack != null) {
         ItemStack itemStack2 = itemStack;
         int n;
         if (itemStack2 == null) {
            n = -1;
         } else {
            int n2 = 0;

            while (true) {
               if (n2 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                  n = -1;
                  break;
               }

               if (ItemUtil.minecraftClient.player.getInventory().main.get(n2) == itemStack2) {
                  n = n2;
                  break;
               }

               n2++;
            }
         }

         if (this.isHotbarSlot(n)) {
            return n;
         }
      }

      for (Item item : projectileItems) {
         int n3 = this.findSlotByItem(item);
         if (n3 != -1) {
            return n3;
         }
      }

      return -1;
   }

   public boolean isHealItem(ItemStack itemStack) {
      ModeSetting healItem = this.healItem;
      (new Object[1])[0] = "Healing Potion";
      ModeSetting modeSetting = healItem;
      String str = "Healing Potion";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str) ? this.isHealingPotion(itemStack) : this.isGoldenApple(itemStack);
   }

   @Override
   public void onDisable() {
      this.swapCooldown = 0;
      this.sprintBlocked = false;
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      if (this.sprintBlocked && Module.minecraftClient.player != null) {
         if (!Module.minecraftClient.options.jumpKey.isPressed() || !Module.minecraftClient.player.isOnGround()) {
            Module.minecraftClient.options.sprintKey.setPressed(false);
            Module.minecraftClient.player.setSprinting(false);
            keyboardInputTickEvent.setSprint(false);
         }
      }
   }

   public int findGoldenAppleSlot() {
      StealerB.getObfuscatedState();
      int n = this.findSlotByItem(Items.ENCHANTED_GOLDEN_APPLE);
      return n != -1 ? n : this.findSlotByItem(Items.GOLDEN_APPLE);
   }

   public int findProjectileSlot() {
      for (int i = 8; i >= 0; i--) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
         if (this.isProjectileItem(stack)) {
            return i;
         }
      }

      return -1;
   }

   public boolean isHotbarSlot(int n) {
      boolean flag;
      if (n >= 0 && n <= 8) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (motionEvent.getPhase() == EventPhase.PRE) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && Module.minecraftClient.getNetworkHandler() != null) {
            if (!Module.minecraftClient.player.isDead()) {
               if (!(Module.minecraftClient.currentScreen instanceof InventoryScreen)) {
                  if (Module.minecraftClient.player.isUsingItem()
                     || Module.minecraftClient.player.handSwinging
                     || Module.minecraftClient.options.useKey.isPressed()) {
                     this.swapCooldown = 4;
                  } else if (this.swapCooldown > 0) {
                     this.swapCooldown--;
                  } else {
                     ItemStack offHandStack = Module.minecraftClient.player.getOffHandStack();
                     double d = (double)(Module.minecraftClient.player.getHealth() + Module.minecraftClient.player.getAbsorptionAmount());
                     if (d <= this.minHealth.getValue().doubleValue()) {
                        int healItemSlot = this.findHealItemSlot();
                        if (healItemSlot != -1 && !this.isHealItem(offHandStack)) {
                           this.swapToOffhand(healItemSlot);
                        }
                     } else {
                        if (this.bedwars.getValue()) {
                           int projectileSlot = this.findProjectileSlot();
                           if (projectileSlot != -1) {
                              if (!this.isProjectileItem(offHandStack)) {
                                 this.swapToOffhand(projectileSlot);
                              }

                              return;
                           }

                           if (this.isProjectileItem(offHandStack)) {
                              return;
                           }
                        }

                        boolean flag = this.isListedItem(offHandStack);
                        int blockItemSlot = this.findBlockItemSlot();
                        if (blockItemSlot != -1) {
                           if (!flag) {
                              this.swapToOffhand(blockItemSlot);
                           }
                        } else if (!flag) {
                           int healItemSlot2 = this.findHealItemSlot();
                           if (healItemSlot2 != -1 && !this.isHealItem(offHandStack)) {
                              this.swapToOffhand(healItemSlot2);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.POST) {
         this.sprintBlocked = false;
      }
   }

   public int findSlotByItem(Item item) {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
         if (!stack.isEmpty() && stack.getItem() == item) {
            return i;
         }
      }

      return -1;
   }

   public int findHealItemSlot() {
      ModeSetting healItem = this.healItem;
      (new Object[1])[0] = "Healing Potion";
      ModeSetting modeSetting = healItem;
      String str = "Healing Potion";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str) ? this.findBestPotionSlot() : this.findGoldenAppleSlot();
   }

   public int findBestPotionSlot() {
      int n = -1;
      int n2 = Integer.MIN_VALUE;

      for (int i = 0; i < 9; i++) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
         if (this.isHealingPotion(stack)) {
            int potionPriority = this.getPotionPriority(stack);
            if (potionPriority > n2) {
               n2 = potionPriority;
               n = i;
            }
         }
      }

      return n;
   }

   public int getPotionPriority(ItemStack itemStack) {
      Item item = itemStack.getItem();
      short s;
      if (item == Items.SPLASH_POTION) {
         s = 3000;
      } else if (item == Items.POTION) {
         s = 2000;
      } else if (item == Items.LINGERING_POTION) {
         s = 1000;
      } else {
         s = 0;
      }

      return s + itemStack.getCount();
   }

   public boolean isProjectileItem(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else {
         Item item = itemStack.getItem();
         return !(item instanceof BlockItem) ? false : ContainerSlotMapper.isFullCubeBlockItem(item);
      }
   }

   public boolean isListedItem(ItemStack itemStack) {
      return itemStack.isEmpty() ? false : projectileItems.contains(itemStack.getItem());
   }

   public AutoOffhand() {
      super(Category.Player, "AutoOffhand", "自动副手");
   }

   public void swapToOffhand(int n) {
      if (this.isHotbarSlot(n)) {
         if (Module.minecraftClient.interactionManager != null && Module.minecraftClient.player.networkHandler != null) {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<Scaffold> clazz = Scaffold.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            Class clazz3 = clazz2;
            if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
               this.sprintBlocked = true;
            }

            if (!Module.minecraftClient.player.lastSprinting) {
               ItemStack stack = Module.minecraftClient.player.getInventory().getStack(n);
               ItemStack offHandStack = Module.minecraftClient.player.getOffHandStack();
               if (stack.isEmpty() || !ItemStack.areItemsEqual(stack, offHandStack)) {
                  int n2 = n + 36;
                  Module.minecraftClient
                     .interactionManager
                     .clickSlot(Module.minecraftClient.player.playerScreenHandler.syncId, n2, 40, SlotActionType.SWAP, Module.minecraftClient.player);
                  Module.minecraftClient
                     .player
                     .networkHandler
                     .sendPacket(new CloseHandledScreenC2SPacket(Module.minecraftClient.player.playerScreenHandler.syncId));
                  this.swapCooldown = Math.max(this.swapCooldown, 3);
               }
            }
         }
      }
   }

   public boolean isGoldenApple(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else {
         Item item = itemStack.getItem();
         boolean flag;
         if (item != Items.GOLDEN_APPLE && item != Items.ENCHANTED_GOLDEN_APPLE) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }
}
