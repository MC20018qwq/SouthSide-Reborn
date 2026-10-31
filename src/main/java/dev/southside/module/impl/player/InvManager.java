package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.movement.NoSlowTest;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.ItemUtil;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.TimerUtil;
import dev.southside.util.player.MovementUtil;
import dev.southside.util.player.StealerItemUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.PressurePlateBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.WritableBookItem;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.EmptyBlockView;
import org.apache.commons.lang3.tuple.Pair;

public class InvManager extends Module {
   public static final TimerUtil clickDelay = new TimerUtil();
   public final NumberSetting delay = new NumberSetting("Delay", 50.0F, 0.0F, 20288, 6821, 10986, 200.0F, 1.0F);
   public final ModeSetting offhandItems = new ModeSetting("Offhand Items", "None", "Golden Apple", "Projectile", "Fishing Rod", "Block", "None");
   public final BooleanSetting autoArmor;
   public final BooleanSetting inventoryOnly;
   public final BooleanSetting noMove;
   public final BooleanSetting switchSword;
   public final BooleanSetting switchBlock;
   public final BooleanSetting switchPickaxe;
   public final BooleanSetting switchAxe;
   public final BooleanSetting switchBowOrCrossbow;
   public final ModeSetting bowPriority;
   public final BooleanSetting switchWaterBucket;
   public final BooleanSetting switchEnderPearl;
   public final BooleanSetting switchFireball;
   public final BooleanSetting switchGoldenApple;
   public final BooleanSetting throwItems;
   public static final BooleanSetting booleanSetting;
   public final BooleanSetting switchEggsSnowballs;
   public final BooleanSetting switchRod;
   public final BooleanSetting autoDisable;
   public final NumberSetting swordSlot;
   public final NumberSetting blockSlot;
   public static final NumberSetting numberSetting;
   public final NumberSetting pickaxeSlot;
   public final NumberSetting axeSlot;
   public final NumberSetting bowSlot;
   public static final NumberSetting maxArrowSize;
   public final NumberSetting waterBucketSlot;
   public final NumberSetting enderPearlSlot;
   public final NumberSetting fireballSlot;
   public final NumberSetting goldenAppleSlot;
   public static final NumberSetting maxWaterBucketCount;
   public static final NumberSetting maxLavaBucketCount;
   public static final NumberSetting maxCobwebCount;
   public final NumberSetting eggsSnowballsSlot;
   public static final NumberSetting maxEggsSnowballsSize;
   public final NumberSetting rodSlot;
   public int idleTickCounter;
   public boolean hotbarGoldenApplePickupPending;
   public boolean inventoryChanged;
   public int useItemTickCounter;
   public boolean wasUsingItemRecently;
   public static boolean inventoryClickSent = false;
   public static boolean blockSprintWhileManaging;
   public static final String[] STRING_ARRAY = new String[]{
      "Crossbow",
      "AutoArmor",
      "Fishing Rod",
      "Bow Slot",
      "Pickaxe Slot",
      "Block",
      "Max Eggs & Snowballs Size",
      "Bow Priority",
      "欣欣哥！",
      "Switch Rod",
      "Golden Apple Slot",
      "Punch Bow",
      "Block Slot",
      "Delay",
      "Switch Water Bucket",
      "Fireball Slot",
      "点击使用",
      "Keep Cobweb",
      "Switch Bow or Crossbow",
      "Switch Fireball",
      "Projectile",
      "Golden Apple",
      "Auto Disable",
      "Axe Slot",
      "Keep Eggs & Snowballs",
      "Power Bow",
      "Power Bow",
      "Switch Eggs & Snowballs",
      "Rod Slot",
      "[Inv]配置错误请检查",
      "Eggs & Snowballs Slot",
      "None",
      "Switch Block",
      "Fishing Rod",
      "Max Arrow Size",
      "Sword Slot",
      "Water Bucket Slot",
      "No Move",
      "Offhand Items",
      "Switch Ender Pearl",
      "Block",
      "Switch Golden Apple",
      "Throw Items",
      "Switch Axe",
      "None",
      "Keep Lava Buckets",
      "Projectile",
      "Golden Apple",
      "Keep Water Buckets",
      "Switch Sword",
      "Switch Pickaxe",
      "InvManager",
      "Inventory Only",
      "Max Block Size",
      "Crossbow",
      "Ender Pearl Slot"
   };

   public void clickSlotGuarded(int n, int n2, int n3, SlotActionType slotActionType, PlayerEntity playerEntity) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<Scaffold> clazz = Scaffold.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      Class clazz3 = clazz2;
      if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()
         && !this.noMove.getValue()) {
         blockSprintWhileManaging = true;
      }

      if (clickDelay.hasElapsed(this.delay.getValue().longValue()) || this.delay.getValue().doubleValue() == 0.0) {
         if (!this.inventoryOnly.getValue() && Module.minecraftClient.player.lastSprinting) {
            return;
         }

         Module.minecraftClient.interactionManager.clickSlot(n, n2, n3, slotActionType, playerEntity);
         clickDelay.reset();
         inventoryClickSent = true;
         if (!this.inventoryOnly.getValue()) {
            Module.minecraftClient.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(Module.minecraftClient.player.playerScreenHandler.syncId));
         }
      }
   }

   public Boolean isCrossbowPriorityHidden() {
      boolean flag;
      if (!this.switchBowOrCrossbow.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isEggsSnowballsSlotVisible() {
      if (this.switchEggsSnowballs.getValue() && booleanSetting.getValue()) {
         ModeSetting offhandItems = this.offhandItems;
         (new Object[1])[0] = "Projectile";
         ModeSetting modeSetting = offhandItems;
         String str = "Projectile";
         if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            boolean flag = false;
            return flag;
         }
      }

      boolean flag2 = true;
      return flag2;
   }

   public Boolean isArrowSizeHidden() {
      boolean flag;
      if (!this.throwItems.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isWaterBucketSlotHidden() {
      boolean flag;
      if (!this.switchWaterBucket.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void swapToHotbarSlot(int n) {
      if (n < 9) {
         this.clickSlotGuarded(Module.minecraftClient.player.playerScreenHandler.syncId, n + 36, 40, SlotActionType.SWAP, Module.minecraftClient.player);
      } else {
         this.clickSlotGuarded(Module.minecraftClient.player.playerScreenHandler.syncId, n, 40, SlotActionType.SWAP, Module.minecraftClient.player);
      }

      this.inventoryChanged = true;
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      if (blockSprintWhileManaging) {
         if (Module.minecraftClient.options.jumpKey.isPressed() && Module.minecraftClient.player.isOnGround()) {
            return;
         }

         Module.minecraftClient.options.sprintKey.setPressed(false);
         Module.minecraftClient.player.setSprinting(false);
         keyboardInputTickEvent.setSprint(false);
      }
   }

   public static boolean isClickDelayActive() {
      boolean flag;
      if (!clickDelay.hasElapsed(200L)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int getMaxEggsSnowballsSize() {
      return maxEggsSnowballsSize.getValue().intValue();
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      packetEvent.getDirection();
   }

   public Boolean isLavaBucketLimitHidden() {
      boolean flag;
      if (!this.throwItems.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isRodSlotVisible() {
      if (this.switchRod.getValue()) {
         ModeSetting offhandItems = this.offhandItems;
         (new Object[1])[0] = "Fishing Rod";
         ModeSetting modeSetting = offhandItems;
         String str = "Fishing Rod";
         if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            boolean flag = false;
            return flag;
         }
      }

      boolean flag2 = true;
      return flag2;
   }

   public Boolean isBowSlotHidden() {
      boolean flag;
      if (!this.switchBowOrCrossbow.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      StealerB.getObfuscatedState();
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.noMove.getName(), this::isInventoryOnlyHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.switchBlock.getName(), this::isBlockOffhandSelected);
      this.addOptionVisibilitySupplier(24850799458744L, this.blockSlot.getName(), this::isBlockSlotVisible);
      this.addOptionVisibilitySupplier(24850799458744L, numberSetting.getName(), this::isMaxBlockSizeHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.pickaxeSlot.getName(), this::isPickaxeSlotHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.axeSlot.getName(), this::isAxeSlotHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.bowSlot.getName(), this::isBowSlotHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.bowPriority.getName(), this::isCrossbowPriorityHidden);
      this.addOptionVisibilitySupplier(24850799458744L, maxArrowSize.getName(), this::isArrowSizeSettingHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.waterBucketSlot.getName(), this::isWaterBucketSlotHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.enderPearlSlot.getName(), this::isEnderPearlSlotHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.fireballSlot.getName(), this::isFireballSlotHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.switchGoldenApple.getName(), this::isGoldenAppleOffhandSelected);
      this.addOptionVisibilitySupplier(24850799458744L, this.goldenAppleSlot.getName(), this::isGoldenAppleSlotVisible);
      this.addOptionVisibilitySupplier(24850799458744L, maxWaterBucketCount.getName(), this::isWaterBucketLimitHidden);
      this.addOptionVisibilitySupplier(24850799458744L, maxLavaBucketCount.getName(), this::isLavaBucketLimitHidden);
      this.addOptionVisibilitySupplier(24850799458744L, maxCobwebCount.getName(), this::isArrowSizeHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.switchEggsSnowballs.getName(), this::isEggsSnowballsModeVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.eggsSnowballsSlot.getName(), this::isEggsSnowballsSlotVisible);
      this.addOptionVisibilitySupplier(24850799458744L, maxEggsSnowballsSize.getName(), InvManager::isEggsSnowballsToggleDisabled);
      this.addOptionVisibilitySupplier(24850799458744L, this.switchRod.getName(), this::isRodOffhandSelected);
      this.addOptionVisibilitySupplier(24850799458744L, this.rodSlot.getName(), this::isRodSlotVisible);
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase().equals(EventPhase.POST)) {
         inventoryClickSent = false;
         blockSprintWhileManaging = false;
      }
   }

   public Boolean isGoldenAppleOffhandSelected() {
      ModeSetting offhandItems = this.offhandItems;
      (new Object[1])[0] = "Golden Apple";
      ModeSetting modeSetting = offhandItems;
      String str = "Golden Apple";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   public static Boolean isEggsSnowballsToggleDisabled() {
      boolean flag;
      if (!booleanSetting.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void moveItemToSlot(int n, Item item) {
      ItemStack itemStack;
      boolean flag;
      label74: {
         itemStack = Module.minecraftClient.player.getInventory().main.get(n);
         ItemStack itemStack2 = itemStack;
         if (!itemStack2.isEmpty()) {
            if (itemStack2.getItem() instanceof PlayerHeadItem) {
               flag = false;
               break label74;
            }

            String string = itemStack2.getName().getString();
            if (string.contains("Click")) {
               flag = false;
               break label74;
            }

            if (string.contains("Right")) {
               flag = false;
               break label74;
            }

            if (string.contains("点击")) {
               flag = false;
               break label74;
            }

            if (string.contains("Teleport")) {
               flag = false;
               break label74;
            }

            if (string.contains("使用")) {
               flag = false;
               break label74;
            }

            if (string.contains("传送")) {
               flag = false;
               break label74;
            }

            if (string.contains("再来")) {
               flag = false;
               break label74;
            }
         }

         flag = true;
      }

      if (flag) {
         Item item2 = item;
         int n2 = 0;

         int n3;
         while (true) {
            if (n2 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
               n3 = -1;
               break;
            }

            ItemStack itemStack3 = ItemUtil.minecraftClient.player.getInventory().main.get(n2);
            if (itemStack3.getItem() == item2) {
               n3 = n2;
               break;
            }

            n2++;
         }

         if (n3 != -1) {
            ItemStack itemStack4 = Module.minecraftClient.player.getInventory().main.get(n3);
            if (itemStack.getItem() != item || itemStack.getItem() == item && itemStack.getCount() < itemStack4.getCount()) {
               if (n3 < 9) {
                  this.clickSlotGuarded(
                     Module.minecraftClient.player.playerScreenHandler.syncId, n3 + 36, n, SlotActionType.SWAP, Module.minecraftClient.player
                  );
               } else {
                  this.clickSlotGuarded(
                     Module.minecraftClient.player.playerScreenHandler.syncId, n3, n, SlotActionType.SWAP, Module.minecraftClient.player
                  );
               }

               this.inventoryChanged = true;
            }
         }
      }
   }

   public InvManager() {
      super(Category.Player, "InvManager", "欣欣哥！");
      StealerB.getObfuscatedState();
      this.autoArmor = new BooleanSetting("AutoArmor", true);
      this.inventoryOnly = new BooleanSetting("Inventory Only", true);
      this.noMove = new BooleanSetting("No Move", false);
      this.switchSword = new BooleanSetting("Switch Sword", true);
      this.switchBlock = new BooleanSetting("Switch Block", true);
      this.switchPickaxe = new BooleanSetting("Switch Pickaxe", true);
      this.switchAxe = new BooleanSetting("Switch Axe", true);
      this.switchBowOrCrossbow = new BooleanSetting("Switch Bow or Crossbow", true);
      this.bowPriority = new ModeSetting("Bow Priority", "Crossbow", "Power Bow", "Punch Bow", "Crossbow");
      this.switchWaterBucket = new BooleanSetting("Switch Water Bucket", true);
      this.switchEnderPearl = new BooleanSetting("Switch Ender Pearl", true);
      this.switchFireball = new BooleanSetting("Switch Fireball", true);
      this.switchGoldenApple = new BooleanSetting("Switch Golden Apple", true);
      this.throwItems = new BooleanSetting("Throw Items", true);
      this.switchEggsSnowballs = new BooleanSetting("Switch Eggs & Snowballs", false);
      this.switchRod = new BooleanSetting("Switch Rod", false);
      this.autoDisable = new BooleanSetting("Auto Disable", false);
      this.swordSlot = new NumberSetting("Sword Slot", 1.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.blockSlot = new NumberSetting("Block Slot", 2.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.pickaxeSlot = new NumberSetting("Pickaxe Slot", 3.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.axeSlot = new NumberSetting("Axe Slot", 4.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.bowSlot = new NumberSetting("Bow Slot", 5.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.waterBucketSlot = new NumberSetting("Water Bucket Slot", 6.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.enderPearlSlot = new NumberSetting("Ender Pearl Slot", 7.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.fireballSlot = new NumberSetting("Fireball Slot", 8.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.goldenAppleSlot = new NumberSetting("Golden Apple Slot", 9.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.eggsSnowballsSlot = new NumberSetting("Eggs & Snowballs Slot", 9.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.rodSlot = new NumberSetting("Rod Slot", 9.0F, 1.0F, 20288, 6821, 10986, 9.0F, 1.0F);
      this.idleTickCounter = 0;
      this.hotbarGoldenApplePickupPending = false;
      this.inventoryChanged = false;
      this.useItemTickCounter = 0;
      this.wasUsingItemRecently = false;
   }

   public Boolean isWaterBucketLimitHidden() {
      boolean flag;
      if (!this.throwItems.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int getMaxLavaBucketCount() {
      return maxCobwebCount.getValue().intValue();
   }

   public Boolean isRodOffhandSelected() {
      ModeSetting offhandItems = this.offhandItems;
      (new Object[1])[0] = "Fishing Rod";
      ModeSetting modeSetting = offhandItems;
      String str = "Fishing Rod";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   public Boolean isBlockOffhandSelected() {
      ModeSetting offhandItems = this.offhandItems;
      (new Object[1])[0] = "Block";
      ModeSetting modeSetting = offhandItems;
      String str = "Block";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   public boolean areHotbarSlotsUnique() {
      ArrayList<Pair> pairs = new ArrayList<>();
      if (!booleanSetting.getValue()) {
         this.switchEggsSnowballs.setValue(Boolean.valueOf(false));
      }

      pairs.add(Pair.of(this.switchSword.getValue(), this.swordSlot.getValue().floatValue()));
      pairs.add(Pair.of(this.switchPickaxe.getValue(), this.pickaxeSlot.getValue().floatValue()));
      pairs.add(Pair.of(this.switchAxe.getValue(), this.axeSlot.getValue().floatValue()));
      pairs.add(Pair.of(this.switchBowOrCrossbow.getValue(), this.bowSlot.getValue().floatValue()));
      pairs.add(Pair.of(this.switchWaterBucket.getValue(), this.waterBucketSlot.getValue().floatValue()));
      pairs.add(Pair.of(this.switchEnderPearl.getValue(), this.enderPearlSlot.getValue().floatValue()));
      pairs.add(Pair.of(this.switchFireball.getValue(), this.fireballSlot.getValue().floatValue()));
      ModeSetting offhandItems = this.offhandItems;
      (new Object[1])[0] = "Golden Apple";
      ModeSetting modeSetting = offhandItems;
      String str = "Golden Apple";
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         pairs.add(Pair.of(this.switchGoldenApple.getValue(), this.goldenAppleSlot.getValue().floatValue()));
      }

      offhandItems = this.offhandItems;
      (new Object[1])[0] = "Projectile";
      modeSetting = offhandItems;
      str = "Projectile";
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         pairs.add(Pair.of(this.switchEggsSnowballs.getValue(), this.eggsSnowballsSlot.getValue().floatValue()));
      }

      offhandItems = this.offhandItems;
      (new Object[1])[0] = "Fishing Rod";
      modeSetting = offhandItems;
      str = "Fishing Rod";
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         pairs.add(Pair.of(this.switchRod.getValue(), this.rodSlot.getValue().floatValue()));
      }

      offhandItems = this.offhandItems;
      (new Object[1])[0] = "Block";
      modeSetting = offhandItems;
      str = "Block";
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         pairs.add(Pair.of(this.switchBlock.getValue(), this.blockSlot.getValue().floatValue()));
      }

      HashSet hashSet = new HashSet();

      for (Pair pair : pairs) {
         if ((Boolean)pair.getKey()) {
            int n = (int)((Float)pair.getValue() - 1.0F);
            if (hashSet.contains(n)) {
               return false;
            }

            hashSet.add(n);
         }
      }

      return true;
   }

   public Boolean isFireballSlotHidden() {
      boolean flag;
      if (!this.switchFireball.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isPickaxeSlotHidden() {
      boolean flag;
      if (!this.switchPickaxe.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isBlockSlotVisible() {
      if (this.switchBlock.getValue()) {
         ModeSetting offhandItems = this.offhandItems;
         (new Object[1])[0] = "Block";
         ModeSetting modeSetting = offhandItems;
         String str = "Block";
         if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            boolean flag = false;
            return flag;
         }
      }

      boolean flag2 = true;
      return flag2;
   }

   public static boolean isKeepEggsSnowballsEnabled() {
      return booleanSetting.getValue();
   }

   public Boolean isArrowSizeSettingHidden() {
      boolean flag;
      if (!this.switchBowOrCrossbow.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isEnderPearlSlotHidden() {
      boolean flag;
      if (!this.switchEnderPearl.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void dropItem(ItemStack itemStack) {
      boolean flag;
      label69: {
         ItemStack itemStack2 = itemStack;
         if (!itemStack2.isEmpty()) {
            if (itemStack2.getItem() instanceof PlayerHeadItem) {
               flag = false;
               break label69;
            }

            String string = itemStack2.getName().getString();
            if (string.contains("Click")) {
               flag = false;
               break label69;
            }

            if (string.contains("Right")) {
               flag = false;
               break label69;
            }

            if (string.contains("点击")) {
               flag = false;
               break label69;
            }

            if (string.contains("Teleport")) {
               flag = false;
               break label69;
            }

            if (string.contains("使用")) {
               flag = false;
               break label69;
            }

            if (string.contains("传送")) {
               flag = false;
               break label69;
            }

            if (string.contains("再来")) {
               flag = false;
               break label69;
            }
         }

         flag = true;
      }

      if (flag) {
         ItemStack itemStack3 = itemStack;
         int n;
         if (itemStack3 == null) {
            n = -1;
         } else {
            int n2 = 0;

            while (true) {
               if (n2 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                  n = -1;
                  break;
               }

               if (ItemUtil.minecraftClient.player.getInventory().main.get(n2) == itemStack3) {
                  n = n2;
                  break;
               }

               n2++;
            }
         }

         if (n != -1) {
            if (n < 9) {
               this.clickSlotGuarded(
                  Module.minecraftClient.player.playerScreenHandler.syncId, n + 36, 1, SlotActionType.THROW, Module.minecraftClient.player
               );
            } else {
               this.clickSlotGuarded(Module.minecraftClient.player.playerScreenHandler.syncId, n, 1, SlotActionType.THROW, Module.minecraftClient.player);
            }

            this.inventoryChanged = true;
         }
      }
   }

   @EventTarget(
      priority = 1
   )
   public void onMotion(MotionEvent motionEvent) {
      if (motionEvent.getPhase() == EventPhase.PRE && this.autoDisable.getValue() && Module.minecraftClient.world != null) {
         if (Module.minecraftClient.player != null && !Module.minecraftClient.player.isAlive()) {
            this.setEnabledSilently(false);
            return;
         }

         if (Module.minecraftClient.player.age <= 1) {
            this.setEnabledSilently(false);
         }
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (!(Module.minecraftClient.currentScreen instanceof ClickGuiScreen) && !this.areHotbarSlotsUnique()) {
         this.sendChatInfo(60676290860426L, "[Inv]配置错误请检查", new Object[0]);
         this.cja$p2();
      } else {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<AutoBucket> clazz = AutoBucket.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         AutoBucket autoBucket = (AutoBucket)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
         StealerB.getObfuscatedState();
         boolean flag;
         if (!autoBucket.mlgRotationPending && !autoBucket.bucketThrown) {
            autoBucket.unusedInt = 0;
            flag = false;
         } else {
            autoBucket.unusedInt++;
            if (autoBucket.unusedInt > 20) {
               autoBucket.bucketThrown = false;
               autoBucket.mlgRotationPending = false;
               autoBucket.unusedInt = 0;
               if (autoBucket.previousSlot != -1) {
                  Module.minecraftClient.player.getInventory().selectedSlot = autoBucket.previousSlot;
                  autoBucket.previousSlot = -1;
               }

               flag = false;
            } else {
               flag = true;
            }
         }

         boolean flag2;
         if (NoSlowTest.holding) {
            flag2 = true;
         } else {
            ArrayList<ItemStack> itemStacks17 = new ArrayList<>(40);
            itemStacks17.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks17.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            flag2 = itemStacks17.stream().anyMatch(ItemUtil::isGuiButtonItem);
         }

         if (!flag2 && !flag) {
            boolean flag3;
            if (MovementUtil.client.player == null) {
               flag3 = false;
            } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
               flag3 = false;
            } else {
               flag3 = true;
            }

            if (flag3) {
               this.idleTickCounter = 0;
            } else {
               this.idleTickCounter++;
            }

            if (Module.minecraftClient.player != null && Module.minecraftClient.player.isUsingItem()) {
               this.useItemTickCounter = 0;
               this.wasUsingItemRecently = true;
            } else if (this.wasUsingItemRecently) {
               this.useItemTickCounter++;
               if (this.useItemTickCounter >= 5) {
                  this.useItemTickCounter = 0;
                  this.wasUsingItemRecently = false;
               }
            }

            boolean flag4;
            if (!Module.minecraftClient.player.isUsingItem()
               && !this.wasUsingItemRecently
               && (KillAura.entity == null || this.delay.getValue().doubleValue() == 0.0 || Module.minecraftClient.currentScreen != null)) {
               flag4 = false;
            } else {
               flag4 = true;
            }

            if (!Stealer2.hasClickedRecently()) {
               moduleManager = Southside.INSTANCE.getModuleManager();
               Class<Scaffold> clazz3 = Scaffold.class;
               moduleManager2 = moduleManager;
               Class clazz4 = clazz3;
               Class clazz5 = clazz4;
               if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz5, var1x)).findFirst().orElseThrow().isEnabled()
                  && (this.inventoryOnly.getValue() ? Module.minecraftClient.currentScreen instanceof InventoryScreen : !flag4)) {
                  if (Module.minecraftClient.currentScreen instanceof HandledScreen handledScreen
                     && handledScreen.getScreenHandler().syncId != Module.minecraftClient.player.playerScreenHandler.syncId) {
                     return;
                  }

                  if (this.autoArmor.getValue()) {
                     for (int integers = 0; integers < Module.minecraftClient.player.getInventory().armor.size(); integers++) {
                        ItemStack itemStack = Module.minecraftClient.player.getInventory().armor.get(integers);
                        if (itemStack.getItem() instanceof ArmorItem) {
                           itemStack.getItem();
                           if (!itemStack.isEmpty()) {
                              ItemStack itemStack2 = itemStack;
                              EquipmentSlot equipmentSlot = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot();
                              EquipmentSlot equipmentSlot2 = equipmentSlot;
                              ArrayList<ItemStack> itemStacks3 = new ArrayList<>(40);
                              itemStacks3.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                              itemStacks3.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                              Float floatValue = itemStacks3.stream()
                                 .filter(var1x -> ItemUtil.isArmorForSlot(equipmentSlot2, var1x))
                                 .map(ItemUtil::getArmorScore)
                                 .max(Float::compareTo)
                                 .orElse(0.0F);
                              short s = 0;
                              float f;
                              if (itemStack == null) {
                                 f = 0.0F;
                              } else if (itemStack.isEmpty()) {
                                 f = 0.0F;
                              } else {
                                 if (itemStack.getItem() instanceof ArmorItem) {
                                    ItemStack itemStack3 = itemStack;
                                    EquippableComponent equippableComponent = itemStack3.get(DataComponentTypes.EQUIPPABLE);
                                    RegistryKey registryKey;
                                    if (equippableComponent != null) {
                                       registryKey = equippableComponent.assetId().orElse(null);
                                    } else {
                                       registryKey = null;
                                    }

                                    if (registryKey != null) {
                                       if (EquipmentAssetKeys.LEATHER.equals(registryKey)) {
                                          s += 100;
                                       } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey)) {
                                          s += 200;
                                       } else if (EquipmentAssetKeys.IRON.equals(registryKey)) {
                                          s += 400;
                                       } else if (EquipmentAssetKeys.GOLD.equals(registryKey)) {
                                          s += 300;
                                       } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey)) {
                                          s += 500;
                                       } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey)) {
                                          s += 600;
                                       }
                                    }
                                 }

                                 int level = s + EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack);
                                 f = (float)level;
                              }

                              Float floatValue2 = f;
                              if (floatValue > floatValue2) {
                                 this.clickSlotGuarded(
                                    Module.minecraftClient.player.playerScreenHandler.syncId,
                                    4 + (4 - integers),
                                    1,
                                    SlotActionType.THROW,
                                    Module.minecraftClient.player
                                 );
                                 this.inventoryChanged = true;
                              }
                           }
                        }
                     }

                     for (int i = 0; i < Module.minecraftClient.player.getInventory().main.size(); i++) {
                        ItemStack itemStack4 = Module.minecraftClient.player.getInventory().main.get(i);
                        if (!itemStack4.isEmpty() && itemStack4.getItem() instanceof ArmorItem) {
                           itemStack4.getItem();
                           int n = 0;
                           float f2;
                           if (itemStack4 == null) {
                              f2 = 0.0F;
                           } else if (itemStack4.isEmpty()) {
                              f2 = 0.0F;
                           } else {
                              if (itemStack4.getItem() instanceof ArmorItem) {
                                 ItemStack itemStack5 = itemStack4;
                                 EquippableComponent equippableComponent2 = itemStack5.get(DataComponentTypes.EQUIPPABLE);
                                 RegistryKey registryKey2;
                                 if (equippableComponent2 != null) {
                                    registryKey2 = equippableComponent2.assetId().orElse(null);
                                 } else {
                                    registryKey2 = null;
                                 }

                                 if (registryKey2 != null) {
                                    if (EquipmentAssetKeys.LEATHER.equals(registryKey2)) {
                                       n += 100;
                                    } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey2)) {
                                       n += 200;
                                    } else if (EquipmentAssetKeys.IRON.equals(registryKey2)) {
                                       n += 400;
                                    } else if (EquipmentAssetKeys.GOLD.equals(registryKey2)) {
                                       n += 300;
                                    } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey2)) {
                                       n += 500;
                                    } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey2)) {
                                       n += 600;
                                    }
                                 }
                              }

                              n += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack4);
                              f2 = (float)n;
                           }

                           ItemStack itemStack6 = itemStack4;
                           EquipmentSlot equipmentSlot3 = Objects.requireNonNull(itemStack6.get(DataComponentTypes.EQUIPPABLE)).slot();
                           EquipmentSlot equipmentSlot4 = equipmentSlot3;
                           ArrayList<ItemStack> itemStacks24 = new ArrayList<>(40);
                           itemStacks24.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                           itemStacks24.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                           boolean flag5;
                           if (itemStacks24.stream()
                                 .filter(var1x -> ItemUtil.isArmorForSlot(equipmentSlot4, var1x))
                                 .map(ItemUtil::getArmorScore)
                                 .max(Float::compareTo)
                                 .orElse(0.0F)
                              == f2) {
                              flag5 = true;
                           } else {
                              flag5 = false;
                           }

                           itemStack6 = itemStack4;
                           EquipmentSlot equipmentSlot5 = Objects.requireNonNull(itemStack6.get(DataComponentTypes.EQUIPPABLE)).slot();
                           EquipmentSlot equipmentSlot6 = equipmentSlot5;
                           float f3;
                           if (equipmentSlot6 == EquipmentSlot.HEAD) {
                              ItemStack itemStack7 = ItemUtil.minecraftClient.player.getInventory().armor.get(3);
                              int n2 = 0;
                              float f4;
                              if (itemStack7 == null) {
                                 f4 = 0.0F;
                              } else if (itemStack7.isEmpty()) {
                                 f4 = 0.0F;
                              } else {
                                 if (itemStack7.getItem() instanceof ArmorItem) {
                                    ItemStack itemStack8 = itemStack7;
                                    EquippableComponent equippableComponent3 = itemStack8.get(DataComponentTypes.EQUIPPABLE);
                                    RegistryKey registryKey3;
                                    if (equippableComponent3 != null) {
                                       registryKey3 = equippableComponent3.assetId().orElse(null);
                                    } else {
                                       registryKey3 = null;
                                    }

                                    if (registryKey3 != null) {
                                       if (EquipmentAssetKeys.LEATHER.equals(registryKey3)) {
                                          n2 += 100;
                                       } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey3)) {
                                          n2 += 200;
                                       } else if (EquipmentAssetKeys.IRON.equals(registryKey3)) {
                                          n2 += 400;
                                       } else if (EquipmentAssetKeys.GOLD.equals(registryKey3)) {
                                          n2 += 300;
                                       } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey3)) {
                                          n2 += 500;
                                       } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey3)) {
                                          n2 += 600;
                                       }
                                    }
                                 }

                                 n2 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack7);
                                 f4 = (float)n2;
                              }

                              f3 = f4;
                           } else if (equipmentSlot6 == EquipmentSlot.CHEST) {
                              ItemStack itemStack9 = ItemUtil.minecraftClient.player.getInventory().armor.get(2);
                              int n3 = 0;
                              float f5;
                              if (itemStack9 == null) {
                                 f5 = 0.0F;
                              } else if (itemStack9.isEmpty()) {
                                 f5 = 0.0F;
                              } else {
                                 if (itemStack9.getItem() instanceof ArmorItem) {
                                    ItemStack itemStack10 = itemStack9;
                                    EquippableComponent equippableComponent4 = itemStack10.get(DataComponentTypes.EQUIPPABLE);
                                    RegistryKey registryKey4;
                                    if (equippableComponent4 != null) {
                                       registryKey4 = equippableComponent4.assetId().orElse(null);
                                    } else {
                                       registryKey4 = null;
                                    }

                                    if (registryKey4 != null) {
                                       if (EquipmentAssetKeys.LEATHER.equals(registryKey4)) {
                                          n3 += 100;
                                       } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey4)) {
                                          n3 += 200;
                                       } else if (EquipmentAssetKeys.IRON.equals(registryKey4)) {
                                          n3 += 400;
                                       } else if (EquipmentAssetKeys.GOLD.equals(registryKey4)) {
                                          n3 += 300;
                                       } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey4)) {
                                          n3 += 500;
                                       } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey4)) {
                                          n3 += 600;
                                       }
                                    }
                                 }

                                 n3 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack9);
                                 f5 = (float)n3;
                              }

                              f3 = f5;
                           } else if (equipmentSlot6 == EquipmentSlot.LEGS) {
                              ItemStack itemStack11 = ItemUtil.minecraftClient.player.getInventory().armor.get(1);
                              int n4 = 0;
                              float f6;
                              if (itemStack11 == null) {
                                 f6 = 0.0F;
                              } else if (itemStack11.isEmpty()) {
                                 f6 = 0.0F;
                              } else {
                                 if (itemStack11.getItem() instanceof ArmorItem) {
                                    ItemStack itemStack12 = itemStack11;
                                    EquippableComponent equippableComponent5 = itemStack12.get(DataComponentTypes.EQUIPPABLE);
                                    RegistryKey registryKey5;
                                    if (equippableComponent5 != null) {
                                       registryKey5 = equippableComponent5.assetId().orElse(null);
                                    } else {
                                       registryKey5 = null;
                                    }

                                    if (registryKey5 != null) {
                                       if (EquipmentAssetKeys.LEATHER.equals(registryKey5)) {
                                          n4 += 100;
                                       } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey5)) {
                                          n4 += 200;
                                       } else if (EquipmentAssetKeys.IRON.equals(registryKey5)) {
                                          n4 += 400;
                                       } else if (EquipmentAssetKeys.GOLD.equals(registryKey5)) {
                                          n4 += 300;
                                       } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey5)) {
                                          n4 += 500;
                                       } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey5)) {
                                          n4 += 600;
                                       }
                                    }
                                 }

                                 n4 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack11);
                                 f6 = (float)n4;
                              }

                              f3 = f6;
                           } else if (equipmentSlot6 == EquipmentSlot.FEET) {
                              ItemStack itemStack13 = ItemUtil.minecraftClient.player.getInventory().armor.get(0);
                              int n5 = 0;
                              float f7;
                              if (itemStack13 == null) {
                                 f7 = 0.0F;
                              } else if (itemStack13.isEmpty()) {
                                 f7 = 0.0F;
                              } else {
                                 if (itemStack13.getItem() instanceof ArmorItem) {
                                    ItemStack itemStack14 = itemStack13;
                                    EquippableComponent equippableComponent6 = itemStack14.get(DataComponentTypes.EQUIPPABLE);
                                    RegistryKey registryKey6;
                                    if (equippableComponent6 != null) {
                                       registryKey6 = equippableComponent6.assetId().orElse(null);
                                    } else {
                                       registryKey6 = null;
                                    }

                                    if (registryKey6 != null) {
                                       if (EquipmentAssetKeys.LEATHER.equals(registryKey6)) {
                                          n5 += 100;
                                       } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey6)) {
                                          n5 += 200;
                                       } else if (EquipmentAssetKeys.IRON.equals(registryKey6)) {
                                          n5 += 400;
                                       } else if (EquipmentAssetKeys.GOLD.equals(registryKey6)) {
                                          n5 += 300;
                                       } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey6)) {
                                          n5 += 500;
                                       } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey6)) {
                                          n5 += 600;
                                       }
                                    }
                                 }

                                 n5 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack13);
                                 f7 = (float)n5;
                              }

                              f3 = f7;
                           } else {
                              f3 = 0.0F;
                           }

                           boolean flag6;
                           if (f3 < f2) {
                              flag6 = true;
                           } else {
                              flag6 = false;
                           }

                           if (flag5 && flag6) {
                              if (i < 9) {
                                 this.clickSlotGuarded(
                                    Module.minecraftClient.player.playerScreenHandler.syncId,
                                    i + 36,
                                    0,
                                    SlotActionType.QUICK_MOVE,
                                    Module.minecraftClient.player
                                 );
                              } else {
                                 this.clickSlotGuarded(
                                    Module.minecraftClient.player.playerScreenHandler.syncId,
                                    i,
                                    0,
                                    SlotActionType.QUICK_MOVE,
                                    Module.minecraftClient.player
                                 );
                              }

                              this.inventoryChanged = true;
                           }
                        }
                     }
                  }

                  if (this.hotbarGoldenApplePickupPending) {
                     this.clickSlotGuarded(
                        Module.minecraftClient.player.playerScreenHandler.syncId, 45, 0, SlotActionType.PICKUP, Module.minecraftClient.player
                     );
                     this.inventoryChanged = true;
                     this.hotbarGoldenApplePickupPending = false;
                  }

                  ModeSetting offhandItems = this.offhandItems;
                  (new Object[1])[0] = "Golden Apple";
                  ModeSetting modeSetting = offhandItems;
                  String str = "Golden Apple";
                  if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
                     ItemStack itemStack15 = Module.minecraftClient.player.getInventory().offHand.get(0);
                     Item item = Items.GOLDEN_APPLE;
                     Item item2 = item;
                     int n6 = 0;

                     int n7;
                     while (true) {
                        if (n6 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                           n7 = -1;
                           break;
                        }

                        ItemStack itemStack16 = ItemUtil.minecraftClient.player.getInventory().main.get(n6);
                        if (itemStack16.getItem() == item2) {
                           n7 = n6;
                           break;
                        }

                        n6++;
                     }

                     if (n7 != -1) {
                        if (itemStack15.getItem() == Items.GOLDEN_APPLE) {
                           ItemStack itemStack17 = Module.minecraftClient.player.getInventory().main.get(n7);
                           if (itemStack15.getCount() + itemStack17.getCount() <= 64) {
                              if (n7 < 9) {
                                 this.clickSlotGuarded(
                                    Module.minecraftClient.player.playerScreenHandler.syncId,
                                    n7 + 36,
                                    0,
                                    SlotActionType.PICKUP,
                                    Module.minecraftClient.player
                                 );
                              } else {
                                 this.clickSlotGuarded(
                                    Module.minecraftClient.player.playerScreenHandler.syncId, n7, 0, SlotActionType.PICKUP, Module.minecraftClient.player
                                 );
                              }

                              this.inventoryChanged = true;
                              this.hotbarGoldenApplePickupPending = true;
                           }
                        } else {
                           this.swapToHotbarSlot(n7);
                        }
                     }
                  } else {
                     ModeSetting offhandItems2 = this.offhandItems;
                     (new Object[1])[0] = "Projectile";
                     ModeSetting modeSetting2 = offhandItems2;
                     String str2 = "Projectile";
                     if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
                        ItemStack itemStack18 = Module.minecraftClient.player.getInventory().offHand.get(0);
                        ArrayList<ItemStack> itemStacks14 = new ArrayList<>(40);
                        itemStacks14.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks14.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        ItemStack itemStack19 = itemStacks14.stream()
                           .filter(ItemUtil::isUsableThrowable)
                           .max(Comparator.comparingInt(ItemStack::getCount))
                           .orElse(null);
                        if (itemStack19 != null) {
                           ItemStack itemStack20 = itemStack19;
                           int n8;
                           if (itemStack20 == null) {
                              n8 = -1;
                           } else {
                              int n9 = 0;

                              while (true) {
                                 if (n9 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                                    n8 = -1;
                                    break;
                                 }

                                 if (ItemUtil.minecraftClient.player.getInventory().main.get(n9) == itemStack20) {
                                    n8 = n9;
                                    break;
                                 }

                                 n9++;
                              }
                           }

                           boolean flag7 = false;
                           if (itemStack18.getItem() != Items.EGG && itemStack18.getItem() != Items.SNOWBALL) {
                              flag7 = true;
                           } else if (itemStack18.getCount() < itemStack19.getCount()) {
                              flag7 = true;
                           }

                           if (flag7 && n8 != -1) {
                              this.swapToHotbarSlot(n8);
                           }
                        }
                     } else {
                        ModeSetting offhandItems3 = this.offhandItems;
                        (new Object[1])[0] = "Fishing Rod";
                        ModeSetting modeSetting3 = offhandItems3;
                        String str3 = "Fishing Rod";
                        if (modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str3)) {
                           ItemStack itemStack21 = Module.minecraftClient.player.getInventory().offHand.get(0);
                           Item item3 = Items.FISHING_ROD;
                           Item item4 = item3;
                           int n10 = 0;

                           int n11;
                           while (true) {
                              if (n10 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                                 n11 = -1;
                                 break;
                              }

                              ItemStack itemStack22 = ItemUtil.minecraftClient.player.getInventory().main.get(n10);
                              if (itemStack22.getItem() == item4) {
                                 n11 = n10;
                                 break;
                              }

                              n10++;
                           }

                           if (n11 != -1 && itemStack21.getItem() != Items.FISHING_ROD) {
                              this.swapToHotbarSlot(n11);
                           }
                        } else {
                           ModeSetting offhandItems4 = this.offhandItems;
                           (new Object[1])[0] = "Block";
                           ModeSetting modeSetting4 = offhandItems4;
                           String str4 = "Block";
                           if (modeSetting4.options[modeSetting4.getValue()].equalsIgnoreCase(str4)) {
                              ItemStack itemStack23 = Module.minecraftClient.player.getInventory().offHand.get(0);
                              ArrayList<ItemStack> itemStacks19 = new ArrayList<>(40);
                              itemStacks19.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                              itemStacks19.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                              ItemStack itemStack24 = itemStacks19.stream()
                                 .filter(ItemUtil::isValidPlacementBlock)
                                 .max(Comparator.comparingInt(ItemStack::getCount))
                                 .orElse(null);
                              if (itemStack24 != null) {
                                 ItemStack itemStack25 = itemStack24;
                                 int n12;
                                 if (itemStack25 == null) {
                                    n12 = -1;
                                 } else {
                                    int n13 = 0;

                                    while (true) {
                                       if (n13 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                                          n12 = -1;
                                          break;
                                       }

                                       if (ItemUtil.minecraftClient.player.getInventory().main.get(n13) == itemStack25) {
                                          n12 = n13;
                                          break;
                                       }

                                       n13++;
                                    }
                                 }

                                 boolean flag8 = false;
                                 ItemStack itemStack26 = itemStack23;
                                 boolean flag9;
                                 if (itemStack26 != null && !itemStack26.isEmpty()) {
                                    if (itemStack26.getItem() instanceof BlockItem blockItem) {
                                       BlockState defaultState = blockItem.getBlock().getDefaultState();
                                       ClientWorld clientWorld = MinecraftClient.getInstance().world;
                                       Object obj;
                                       if (clientWorld != null) {
                                          obj = clientWorld;
                                       } else {
                                          obj = EmptyBlockView.INSTANCE;
                                       }

                                       boolean flag10;
                                       if (defaultState.isFullCube((BlockView)obj, BlockPos.ORIGIN) && !Scaffold.excludedBlocks.contains(blockItem.getBlock())) {
                                          flag10 = false;
                                       } else {
                                          flag10 = true;
                                       }

                                       flag9 = flag10;
                                    } else {
                                       flag9 = false;
                                    }
                                 } else {
                                    flag9 = false;
                                 }

                                 if (!flag9) {
                                    if (itemStack23.getCount() < itemStack24.getCount()) {
                                       flag8 = true;
                                    }
                                 } else {
                                    flag8 = true;
                                 }

                                 if (flag8 && n12 != -1) {
                                    this.swapToHotbarSlot(n12);
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (this.switchGoldenApple.getValue()) {
                     ModeSetting offhandItems5 = this.offhandItems;
                     (new Object[1])[0] = "Golden Apple";
                     ModeSetting modeSetting5 = offhandItems5;
                     String str5 = "Golden Apple";
                     if (!modeSetting5.options[modeSetting5.getValue()].equalsIgnoreCase(str5)) {
                        this.moveItemToSlot((int)(this.goldenAppleSlot.getValue().floatValue() - 1.0F), Items.GOLDEN_APPLE);
                     }
                  }

                  if (this.switchBlock.getValue()) {
                     int n14 = (int)(this.blockSlot.getValue().floatValue() - 1.0F);
                     ItemStack itemStack27 = Module.minecraftClient.player.getInventory().main.get(n14);
                     ArrayList<ItemStack> itemStacks23 = new ArrayList<>(40);
                     itemStacks23.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks23.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     ItemStack itemStack28 = itemStacks23.stream()
                        .filter(ItemUtil::isValidPlacementBlock)
                        .max(Comparator.comparingInt(ItemStack::getCount))
                        .orElse(null);
                     label1091:
                     if (itemStack28 != null) {
                        if (itemStack28.getCount() <= itemStack27.getCount()) {
                           ItemStack itemStack29 = itemStack27;
                           boolean flag11;
                           if (itemStack29 != null && !itemStack29.isEmpty()) {
                              if (itemStack29.getItem() instanceof BlockItem blockItem2) {
                                 BlockState defaultState2 = blockItem2.getBlock().getDefaultState();
                                 ClientWorld clientWorld2 = MinecraftClient.getInstance().world;
                                 Object obj2;
                                 if (clientWorld2 != null) {
                                    obj2 = clientWorld2;
                                 } else {
                                    obj2 = EmptyBlockView.INSTANCE;
                                 }

                                 boolean flag12;
                                 if (defaultState2.isFullCube((BlockView)obj2, BlockPos.ORIGIN) && !Scaffold.excludedBlocks.contains(blockItem2.getBlock())) {
                                    flag12 = false;
                                 } else {
                                    flag12 = true;
                                 }

                                 flag11 = flag12;
                              } else {
                                 flag11 = false;
                              }
                           } else {
                              flag11 = false;
                           }

                           if (!flag11) {
                              break label1091;
                           }
                        }

                        ModeSetting offhandItems6 = this.offhandItems;
                        (new Object[1])[0] = "Block";
                        ModeSetting modeSetting6 = offhandItems6;
                        String str6 = "Block";
                        if (!modeSetting6.options[modeSetting6.getValue()].equalsIgnoreCase(str6)) {
                           this.swapItemIntoSlot(n14, itemStack28);
                        }
                     }

                     itemStacks23 = new ArrayList<>(40);
                     itemStacks23.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks23.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     if (itemStacks23.stream().filter(ItemUtil::isValidScaffoldBlock).mapToInt(ItemStack::getCount).sum() > numberSetting.getValue().intValue()
                        )
                      {
                        itemStacks23 = new ArrayList<>(40);
                        itemStacks23.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks23.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        ItemStack itemStack30 = itemStacks23.stream()
                           .filter(ItemUtil::isPlaceableBlockItem)
                           .min(Comparator.comparingInt(ItemStack::getCount))
                           .orElse(null);
                        this.dropItem(itemStack30);
                     }
                  }

                  if (this.switchSword.getValue()) {
                     int n15 = (int)(this.swordSlot.getValue().floatValue() - 1.0F);
                     ItemStack itemStack31 = Module.minecraftClient.player.getInventory().main.get(n15);
                     ArrayList<ItemStack> itemStacks22 = new ArrayList<>(40);
                     itemStacks22.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks22.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     ItemStack itemStack32 = itemStacks22.stream()
                        .filter(ItemUtil::isSword)
                        .max(Comparator.comparingInt(ItemUtil::getSwordAttackScore))
                        .orElse(null);
                     itemStacks22 = new ArrayList<>(40);
                     itemStacks22.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks22.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     ItemStack itemStack33 = itemStacks22.stream()
                        .filter(ItemUtil::isNormalAxe)
                        .max(Comparator.comparingInt(ItemUtil::getGoldenAxeAttackScore))
                        .orElse(null);
                     ItemStack itemStack34 = itemStack33;
                     float f8 = 0.0F;
                     float f9;
                     if (itemStack34 == null) {
                        f9 = 0.0F;
                     } else if (itemStack34.isEmpty()) {
                        f9 = 0.0F;
                     } else {
                        if (itemStack34.getItem() instanceof AxeItem && ItemUtil.afp$p(itemStack34)) {
                           Hand hand = Hand.MAIN_HAND;
                           RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
                           Float floatValue3 = f8;
                           ItemStack itemStack35 = itemStack34;
                           RegistryEntry registryEntry2 = registryEntry;
                           Hand hand2 = hand;
                           EquipmentSlot equipmentSlot7;
                           if (hand2.equals(Hand.MAIN_HAND)) {
                              equipmentSlot7 = EquipmentSlot.MAINHAND;
                           } else {
                              equipmentSlot7 = EquipmentSlot.OFFHAND;
                           }

                           double d;
                           if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
                              d = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
                           } else {
                              d = 0.0;
                           }

                           AttributeModifiersComponent orDefault = itemStack35.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                           Double doubleValue = orDefault.applyOperations(d, equipmentSlot7);
                           f8 = floatValue3 + (float)doubleValue.doubleValue();
                        }

                        int level2 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack34);
                        if (level2 > 0) {
                           f8 += 1.25F * (float)level2;
                        }

                        f9 = f8;
                     }

                     Float floatValue4 = f9;
                     float f10 = 0.0F;
                     float f11;
                     if (itemStack32 == null) {
                        f11 = 0.0F;
                     } else if (itemStack32.isEmpty()) {
                        f11 = 0.0F;
                     } else {
                        if (itemStack32.getItem() instanceof SwordItem) {
                           Hand hand3 = Hand.MAIN_HAND;
                           RegistryEntry registryEntry3 = EntityAttributes.ATTACK_DAMAGE;
                           Float floatValue5 = f10;
                           ItemStack itemStack36 = itemStack32;
                           RegistryEntry registryEntry4 = registryEntry3;
                           Hand hand4 = hand3;
                           EquipmentSlot equipmentSlot8;
                           if (hand4.equals(Hand.MAIN_HAND)) {
                              equipmentSlot8 = EquipmentSlot.MAINHAND;
                           } else {
                              equipmentSlot8 = EquipmentSlot.OFFHAND;
                           }

                           double d2;
                           if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry4)) {
                              d2 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry4);
                           } else {
                              d2 = 0.0;
                           }

                           AttributeModifiersComponent orDefault2 = itemStack36.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                           Double doubleValue2 = orDefault2.applyOperations(d2, equipmentSlot8);
                           f10 = floatValue5 + (float)doubleValue2.doubleValue();
                        }

                        int level3 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack32);
                        if (level3 > 0) {
                           f10 += 1.25F * (float)level3;
                        }

                        f11 = f10;
                     }

                     Float floatValue6 = f11;
                     if (floatValue4 > floatValue6) {
                        itemStack32 = itemStack33;
                     }

                     if (itemStack32 != null) {
                        float f12;
                        if (itemStack31.getItem() instanceof SwordItem) {
                           f10 = 0.0F;
                           float f13;
                           if (itemStack31 == null) {
                              f13 = 0.0F;
                           } else if (itemStack31.isEmpty()) {
                              f13 = 0.0F;
                           } else {
                              if (itemStack31.getItem() instanceof SwordItem) {
                                 Hand hand5 = Hand.MAIN_HAND;
                                 RegistryEntry registryEntry5 = EntityAttributes.ATTACK_DAMAGE;
                                 Float floatValue7 = f10;
                                 ItemStack itemStack37 = itemStack31;
                                 RegistryEntry registryEntry6 = registryEntry5;
                                 Hand hand6 = hand5;
                                 EquipmentSlot equipmentSlot9;
                                 if (hand6.equals(Hand.MAIN_HAND)) {
                                    equipmentSlot9 = EquipmentSlot.MAINHAND;
                                 } else {
                                    equipmentSlot9 = EquipmentSlot.OFFHAND;
                                 }

                                 double d3;
                                 if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry6)) {
                                    d3 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry6);
                                 } else {
                                    d3 = 0.0;
                                 }

                                 AttributeModifiersComponent orDefault3 = itemStack37.getOrDefault(
                                    DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                 );
                                 Double doubleValue3 = orDefault3.applyOperations(d3, equipmentSlot9);
                                 f10 = floatValue7 + (float)doubleValue3.doubleValue();
                              }

                              int level4 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack31);
                              if (level4 > 0) {
                                 f10 += 1.25F * (float)level4;
                              }

                              f13 = f10;
                           }

                           f12 = f13;
                        } else {
                           itemStack34 = itemStack31;
                           f8 = 0.0F;
                           if (itemStack34 == null) {
                              f12 = 0.0F;
                           } else if (itemStack34.isEmpty()) {
                              f12 = 0.0F;
                           } else {
                              if (itemStack34.getItem() instanceof AxeItem && ItemUtil.afp$p(itemStack34)) {
                                 Hand hand7 = Hand.MAIN_HAND;
                                 RegistryEntry registryEntry7 = EntityAttributes.ATTACK_DAMAGE;
                                 Float floatValue8 = f8;
                                 ItemStack itemStack38 = itemStack34;
                                 RegistryEntry registryEntry8 = registryEntry7;
                                 Hand hand8 = hand7;
                                 EquipmentSlot equipmentSlot10;
                                 if (hand8.equals(Hand.MAIN_HAND)) {
                                    equipmentSlot10 = EquipmentSlot.MAINHAND;
                                 } else {
                                    equipmentSlot10 = EquipmentSlot.OFFHAND;
                                 }

                                 double d4;
                                 if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry8)) {
                                    d4 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry8);
                                 } else {
                                    d4 = 0.0;
                                 }

                                 AttributeModifiersComponent orDefault4 = itemStack38.getOrDefault(
                                    DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                 );
                                 Double doubleValue4 = orDefault4.applyOperations(d4, equipmentSlot10);
                                 f8 = floatValue8 + (float)doubleValue4.doubleValue();
                              }

                              int level5 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack34);
                              if (level5 > 0) {
                                 f8 += 1.25F * (float)level5;
                              }

                              f12 = f8;
                           }
                        }

                        float f14;
                        if (itemStack32.getItem() instanceof SwordItem) {
                           f10 = 0.0F;
                           float f15;
                           if (itemStack32 == null) {
                              f15 = 0.0F;
                           } else if (itemStack32.isEmpty()) {
                              f15 = 0.0F;
                           } else {
                              if (itemStack32.getItem() instanceof SwordItem) {
                                 Hand hand9 = Hand.MAIN_HAND;
                                 RegistryEntry registryEntry9 = EntityAttributes.ATTACK_DAMAGE;
                                 Float floatValue9 = f10;
                                 ItemStack itemStack39 = itemStack32;
                                 RegistryEntry registryEntry10 = registryEntry9;
                                 Hand hand10 = hand9;
                                 EquipmentSlot equipmentSlot11;
                                 if (hand10.equals(Hand.MAIN_HAND)) {
                                    equipmentSlot11 = EquipmentSlot.MAINHAND;
                                 } else {
                                    equipmentSlot11 = EquipmentSlot.OFFHAND;
                                 }

                                 double d5;
                                 if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry10)) {
                                    d5 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry10);
                                 } else {
                                    d5 = 0.0;
                                 }

                                 AttributeModifiersComponent orDefault5 = itemStack39.getOrDefault(
                                    DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                 );
                                 Double doubleValue5 = orDefault5.applyOperations(d5, equipmentSlot11);
                                 f10 = floatValue9 + (float)doubleValue5.doubleValue();
                              }

                              int level6 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack32);
                              if (level6 > 0) {
                                 f10 += 1.25F * (float)level6;
                              }

                              f15 = f10;
                           }

                           f14 = f15;
                        } else {
                           itemStack34 = itemStack32;
                           f8 = 0.0F;
                           if (itemStack34 == null) {
                              f14 = 0.0F;
                           } else if (itemStack34.isEmpty()) {
                              f14 = 0.0F;
                           } else {
                              if (itemStack34.getItem() instanceof AxeItem && ItemUtil.afp$p(itemStack34)) {
                                 Hand hand11 = Hand.MAIN_HAND;
                                 RegistryEntry registryEntry11 = EntityAttributes.ATTACK_DAMAGE;
                                 Float floatValue10 = f8;
                                 ItemStack itemStack40 = itemStack34;
                                 RegistryEntry registryEntry12 = registryEntry11;
                                 Hand hand12 = hand11;
                                 EquipmentSlot equipmentSlot12;
                                 if (hand12.equals(Hand.MAIN_HAND)) {
                                    equipmentSlot12 = EquipmentSlot.MAINHAND;
                                 } else {
                                    equipmentSlot12 = EquipmentSlot.OFFHAND;
                                 }

                                 double d6;
                                 if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry12)) {
                                    d6 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry12);
                                 } else {
                                    d6 = 0.0;
                                 }

                                 AttributeModifiersComponent orDefault6 = itemStack40.getOrDefault(
                                    DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
                                 );
                                 Double doubleValue6 = orDefault6.applyOperations(d6, equipmentSlot12);
                                 f8 = floatValue10 + (float)doubleValue6.doubleValue();
                              }

                              int level7 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack34);
                              if (level7 > 0) {
                                 f8 += 1.25F * (float)level7;
                              }

                              f14 = f8;
                           }
                        }

                        if (f14 > f12) {
                           this.swapItemIntoSlot(n15, itemStack32);
                        }
                     }
                  }

                  if (this.switchPickaxe.getValue()) {
                     int n16 = (int)(this.pickaxeSlot.getValue().floatValue() - 1.0F);
                     ArrayList<ItemStack> itemStacks8 = new ArrayList<>(40);
                     itemStacks8.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks8.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     ItemStack itemStack41 = itemStacks8.stream()
                        .filter(ItemUtil::isUsablePickaxe)
                        .max(Comparator.comparingInt(ItemUtil::getToolScoreInt))
                        .orElse(null);
                     ItemStack itemStack42 = Module.minecraftClient.player.getInventory().main.get(n16);
                     if (itemStack41 != null && itemStack41.getItem() instanceof PickaxeItem) {
                        float f16 = 0.0F;
                        float f17;
                        if (itemStack41 == null) {
                           f17 = 0.0F;
                        } else if (itemStack41.isEmpty()) {
                           f17 = 0.0F;
                        } else {
                           ItemStack itemStack43 = itemStack41;
                           boolean flag13;
                           if (itemStack43.isEmpty()) {
                              flag13 = false;
                           } else if (itemStack43.getItem() instanceof AxeItem
                              && itemStack43.getItem() == Items.GOLDEN_AXE
                              && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack43) > 100) {
                              flag13 = true;
                           } else if (itemStack43.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack43) > 1) {
                              flag13 = true;
                           } else if (itemStack43.getItem() == Items.TOTEM_OF_UNDYING) {
                              flag13 = true;
                           } else if (itemStack43.getItem() == Items.END_CRYSTAL) {
                              flag13 = true;
                           } else {
                              flag13 = false;
                           }

                           if (flag13) {
                              f17 = 0.0F;
                           } else if (ItemUtil.afp$p(itemStack41)) {
                              f17 = 0.0F;
                           } else {
                              label1293: {
                                 if (itemStack41.getItem() instanceof PickaxeItem) {
                                    f16 += itemStack41.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                                 } else if (itemStack41.getItem() instanceof AxeItem) {
                                    f16 += itemStack41.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                                 } else {
                                    if (!(itemStack41.getItem() instanceof ShovelItem)) {
                                       f17 = 0.0F;
                                       break label1293;
                                    }

                                    f16 += itemStack41.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                                 }

                                 int level8 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack41);
                                 if (level8 > 0) {
                                    f16 += (float)level8 * 0.0075F;
                                 }

                                 f17 = f16;
                              }
                           }
                        }

                        Float floatValue11 = f17;
                        f16 = 0.0F;
                        float f18;
                        if (itemStack42 == null) {
                           f18 = 0.0F;
                        } else if (itemStack42.isEmpty()) {
                           f18 = 0.0F;
                        } else {
                           ItemStack itemStack44 = itemStack42;
                           boolean flag14;
                           if (itemStack44.isEmpty()) {
                              flag14 = false;
                           } else if (itemStack44.getItem() instanceof AxeItem
                              && itemStack44.getItem() == Items.GOLDEN_AXE
                              && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack44) > 100) {
                              flag14 = true;
                           } else if (itemStack44.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack44) > 1) {
                              flag14 = true;
                           } else if (itemStack44.getItem() == Items.TOTEM_OF_UNDYING) {
                              flag14 = true;
                           } else if (itemStack44.getItem() == Items.END_CRYSTAL) {
                              flag14 = true;
                           } else {
                              flag14 = false;
                           }

                           if (flag14) {
                              f18 = 0.0F;
                           } else if (ItemUtil.afp$p(itemStack42)) {
                              f18 = 0.0F;
                           } else {
                              label1297: {
                                 if (itemStack42.getItem() instanceof PickaxeItem) {
                                    f16 += itemStack42.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                                 } else if (itemStack42.getItem() instanceof AxeItem) {
                                    f16 += itemStack42.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                                 } else {
                                    if (!(itemStack42.getItem() instanceof ShovelItem)) {
                                       f18 = 0.0F;
                                       break label1297;
                                    }

                                    f16 += itemStack42.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                                 }

                                 int level9 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack42);
                                 if (level9 > 0) {
                                    f16 += (float)level9 * 0.0075F;
                                 }

                                 f18 = f16;
                              }
                           }
                        }

                        Float floatValue12 = f18;
                        if (floatValue11 > floatValue12 || !(itemStack42.getItem() instanceof PickaxeItem)) {
                           this.swapItemIntoSlot(n16, itemStack41);
                        }
                     }
                  }

                  if (this.switchAxe.getValue()) {
                     int n17 = (int)(this.axeSlot.getValue().floatValue() - 1.0F);
                     ArrayList<ItemStack> itemStacks13 = new ArrayList<>(40);
                     itemStacks13.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks13.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     ItemStack itemStack45 = itemStacks13.stream()
                        .filter(ItemUtil::isUsableAxeClean)
                        .max(Comparator.comparingInt(ItemUtil::getToolMiningScore))
                        .orElse(null);
                     ItemStack itemStack46 = Module.minecraftClient.player.getInventory().main.get(n17);
                     if (itemStack45 != null && itemStack45.getItem() instanceof AxeItem) {
                        float f19 = 0.0F;
                        float f20;
                        if (itemStack45 == null) {
                           f20 = 0.0F;
                        } else if (itemStack45.isEmpty()) {
                           f20 = 0.0F;
                        } else {
                           ItemStack itemStack47 = itemStack45;
                           boolean flag15;
                           if (itemStack47.isEmpty()) {
                              flag15 = false;
                           } else if (itemStack47.getItem() instanceof AxeItem
                              && itemStack47.getItem() == Items.GOLDEN_AXE
                              && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack47) > 100) {
                              flag15 = true;
                           } else if (itemStack47.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack47) > 1) {
                              flag15 = true;
                           } else if (itemStack47.getItem() == Items.TOTEM_OF_UNDYING) {
                              flag15 = true;
                           } else if (itemStack47.getItem() == Items.END_CRYSTAL) {
                              flag15 = true;
                           } else {
                              flag15 = false;
                           }

                           if (flag15) {
                              f20 = 0.0F;
                           } else if (ItemUtil.afp$p(itemStack45)) {
                              f20 = 0.0F;
                           } else {
                              label1301: {
                                 if (itemStack45.getItem() instanceof PickaxeItem) {
                                    f19 += itemStack45.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                                 } else if (itemStack45.getItem() instanceof AxeItem) {
                                    f19 += itemStack45.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                                 } else {
                                    if (!(itemStack45.getItem() instanceof ShovelItem)) {
                                       f20 = 0.0F;
                                       break label1301;
                                    }

                                    f19 += itemStack45.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                                 }

                                 int level10 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack45);
                                 if (level10 > 0) {
                                    f19 += (float)level10 * 0.0075F;
                                 }

                                 f20 = f19;
                              }
                           }
                        }

                        Float floatValue13 = f20;
                        f19 = 0.0F;
                        float f21;
                        if (itemStack46 == null) {
                           f21 = 0.0F;
                        } else if (itemStack46.isEmpty()) {
                           f21 = 0.0F;
                        } else {
                           ItemStack itemStack48 = itemStack46;
                           boolean flag16;
                           if (itemStack48.isEmpty()) {
                              flag16 = false;
                           } else if (itemStack48.getItem() instanceof AxeItem
                              && itemStack48.getItem() == Items.GOLDEN_AXE
                              && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack48) > 100) {
                              flag16 = true;
                           } else if (itemStack48.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack48) > 1) {
                              flag16 = true;
                           } else if (itemStack48.getItem() == Items.TOTEM_OF_UNDYING) {
                              flag16 = true;
                           } else if (itemStack48.getItem() == Items.END_CRYSTAL) {
                              flag16 = true;
                           } else {
                              flag16 = false;
                           }

                           if (flag16) {
                              f21 = 0.0F;
                           } else if (ItemUtil.afp$p(itemStack46)) {
                              f21 = 0.0F;
                           } else {
                              label1305: {
                                 if (itemStack46.getItem() instanceof PickaxeItem) {
                                    f19 += itemStack46.getMiningSpeedMultiplier(Blocks.STONE.getDefaultState());
                                 } else if (itemStack46.getItem() instanceof AxeItem) {
                                    f19 += itemStack46.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
                                 } else {
                                    if (!(itemStack46.getItem() instanceof ShovelItem)) {
                                       f21 = 0.0F;
                                       break label1305;
                                    }

                                    f19 += itemStack46.getMiningSpeedMultiplier(Blocks.DIRT.getDefaultState());
                                 }

                                 int level11 = EnchantmentUtil.getLevel(Enchantments.EFFICIENCY, itemStack46);
                                 if (level11 > 0) {
                                    f19 += (float)level11 * 0.0075F;
                                 }

                                 f21 = f19;
                              }
                           }
                        }

                        Float floatValue14 = f21;
                        if (floatValue13 > floatValue14 || !(itemStack46.getItem() instanceof AxeItem)) {
                           this.swapItemIntoSlot(n17, itemStack45);
                        }
                     }
                  }

                  if (this.switchRod.getValue()) {
                     ModeSetting offhandItems7 = this.offhandItems;
                     (new Object[1])[0] = "Fishing Rod";
                     ModeSetting modeSetting7 = offhandItems7;
                     String str7 = "Fishing Rod";
                     if (!modeSetting7.options[modeSetting7.getValue()].equalsIgnoreCase(str7)) {
                        int n18 = (int)(this.rodSlot.getValue().floatValue() - 1.0F);
                        ArrayList<ItemStack> itemStacks7 = new ArrayList<>(40);
                        itemStacks7.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks7.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        ItemStack itemStack49 = itemStacks7.stream().filter(ItemUtil::isUsableFishingRod).findAny().orElse(null);
                        ItemStack itemStack50 = Module.minecraftClient.player.getInventory().main.get(n18);
                        if (!(itemStack50.getItem() instanceof FishingRodItem)) {
                           this.swapItemIntoSlot(n18, itemStack49);
                        }
                     }
                  }

                  if (this.switchBowOrCrossbow.getValue()) {
                     int n19 = (int)(this.bowSlot.getValue().floatValue() - 1.0F);
                     ItemStack itemStack51 = Module.minecraftClient.player.getInventory().main.get(n19);
                     ModeSetting bowPriority = this.bowPriority;
                     (new Object[1])[0] = "Crossbow";
                     ModeSetting modeSetting8 = bowPriority;
                     String str8 = "Crossbow";
                     float f22;
                     ItemStack itemStack52;
                     float f23;
                     if (modeSetting8.options[modeSetting8.getValue()].equalsIgnoreCase(str8)) {
                        ArrayList<ItemStack> itemStacks15 = new ArrayList<>(40);
                        itemStacks15.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks15.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        itemStack52 = itemStacks15.stream()
                           .filter(ItemUtil::isUsableCrossbowVariant)
                           .max(Comparator.comparingInt(ItemUtil::getCrossbowScore))
                           .orElse(null);
                        f23 = StealerItemUtil.getCrossbowScore(itemStack52);
                        f22 = StealerItemUtil.getCrossbowScore(itemStack51);
                     } else {
                        ModeSetting bowPriority2 = this.bowPriority;
                        (new Object[1])[0] = "Power Bow";
                        ModeSetting modeSetting9 = bowPriority2;
                        String str9 = "Power Bow";
                        if (modeSetting9.options[modeSetting9.getValue()].equalsIgnoreCase(str9)) {
                           ArrayList<ItemStack> itemStacks21 = new ArrayList<>(40);
                           itemStacks21.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                           itemStacks21.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                           itemStack52 = itemStacks21.stream()
                              .filter(ItemUtil::isUsableBowHitbox)
                              .max(Comparator.comparingInt(ItemUtil::getBowEnchantScoreInt))
                              .orElse(null);
                           float f24;
                           if (itemStack52 == null) {
                              f24 = 0.0F;
                           } else if (itemStack52.isEmpty()) {
                              f24 = 0.0F;
                           } else if (itemStack52.getItem() instanceof BowItem) {
                              float f25 = 10.0F;
                              f25 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack52) / 10.0F;
                              f25 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack52);
                              f25 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack52);
                              f25 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack52);
                              f24 = f25 + (float)itemStack52.getDamage() / (float)itemStack52.getMaxDamage();
                           } else {
                              f24 = 0.0F;
                           }

                           f23 = f24;
                           float f26;
                           if (itemStack51 == null) {
                              f26 = 0.0F;
                           } else if (itemStack51.isEmpty()) {
                              f26 = 0.0F;
                           } else if (itemStack51.getItem() instanceof BowItem) {
                              float f27 = 10.0F;
                              f27 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack51) / 10.0F;
                              f27 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack51);
                              f27 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack51);
                              f27 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack51);
                              f26 = f27 + (float)itemStack51.getDamage() / (float)itemStack51.getMaxDamage();
                           } else {
                              f26 = 0.0F;
                           }

                           f22 = f26;
                        } else {
                           ArrayList<ItemStack> itemStacks10 = new ArrayList<>(40);
                           itemStacks10.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                           itemStacks10.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                           itemStack52 = itemStacks10.stream()
                              .filter(ItemUtil::isUsableBowVariant)
                              .max(Comparator.comparingInt(ItemUtil::getBowScorePunch))
                              .orElse(null);
                           float f28;
                           if (itemStack52 == null) {
                              f28 = 0.0F;
                           } else if (itemStack52.isEmpty()) {
                              f28 = 0.0F;
                           } else if (itemStack52.getItem() instanceof BowItem) {
                              float f29 = 10.0F;
                              f29 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack52);
                              f29 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack52);
                              f29 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack52);
                              f29 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack52) / 10.0F;
                              f28 = f29 + (float)itemStack52.getDamage() / (float)itemStack52.getMaxDamage();
                           } else {
                              f28 = 0.0F;
                           }

                           f23 = f28;
                           float f30;
                           if (itemStack51 == null) {
                              f30 = 0.0F;
                           } else if (itemStack51.isEmpty()) {
                              f30 = 0.0F;
                           } else if (itemStack51.getItem() instanceof BowItem) {
                              float f31 = 10.0F;
                              f31 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack51);
                              f31 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack51);
                              f31 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack51);
                              f31 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack51) / 10.0F;
                              f30 = f31 + (float)itemStack51.getDamage() / (float)itemStack51.getMaxDamage();
                           } else {
                              f30 = 0.0F;
                           }

                           f22 = f30;
                        }
                     }

                     if (itemStack52 == null) {
                        ArrayList<ItemStack> itemStacks4 = new ArrayList<>(40);
                        itemStacks4.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks4.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        itemStack52 = itemStacks4.stream()
                           .filter(ItemUtil::isUsableCrossbowVariant)
                           .max(Comparator.comparingInt(ItemUtil::getCrossbowScore))
                           .orElse(null);
                        f23 = StealerItemUtil.getCrossbowScore(itemStack52);
                        f22 = StealerItemUtil.getCrossbowScore(itemStack51);
                     }

                     if (itemStack52 == null) {
                        ArrayList<ItemStack> itemStacks9 = new ArrayList<>(40);
                        itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        itemStack52 = itemStacks9.stream()
                           .filter(ItemUtil::isUsableBowHitbox)
                           .max(Comparator.comparingInt(ItemUtil::getBowEnchantScoreInt))
                           .orElse(null);
                        float f32;
                        if (itemStack52 == null) {
                           f32 = 0.0F;
                        } else if (itemStack52.isEmpty()) {
                           f32 = 0.0F;
                        } else if (itemStack52.getItem() instanceof BowItem) {
                           float f33 = 10.0F;
                           f33 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack52) / 10.0F;
                           f33 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack52);
                           f33 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack52);
                           f33 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack52);
                           f32 = f33 + (float)itemStack52.getDamage() / (float)itemStack52.getMaxDamage();
                        } else {
                           f32 = 0.0F;
                        }

                        f23 = f32;
                        float f34;
                        if (itemStack51 == null) {
                           f34 = 0.0F;
                        } else if (itemStack51.isEmpty()) {
                           f34 = 0.0F;
                        } else if (itemStack51.getItem() instanceof BowItem) {
                           float f35 = 10.0F;
                           f35 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack51) / 10.0F;
                           f35 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack51);
                           f35 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack51);
                           f35 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack51);
                           f34 = f35 + (float)itemStack51.getDamage() / (float)itemStack51.getMaxDamage();
                        } else {
                           f34 = 0.0F;
                        }

                        f22 = f34;
                     }

                     if (itemStack52 == null) {
                        ArrayList<ItemStack> itemStacks6 = new ArrayList<>(40);
                        itemStacks6.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks6.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        itemStack52 = itemStacks6.stream()
                           .filter(ItemUtil::isUsableBowVariant)
                           .max(Comparator.comparingInt(ItemUtil::getBowScorePunch))
                           .orElse(null);
                        float f36;
                        if (itemStack52 == null) {
                           f36 = 0.0F;
                        } else if (itemStack52.isEmpty()) {
                           f36 = 0.0F;
                        } else if (itemStack52.getItem() instanceof BowItem) {
                           float f37 = 10.0F;
                           f37 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack52);
                           f37 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack52);
                           f37 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack52);
                           f37 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack52) / 10.0F;
                           f36 = f37 + (float)itemStack52.getDamage() / (float)itemStack52.getMaxDamage();
                        } else {
                           f36 = 0.0F;
                        }

                        f23 = f36;
                        float f38;
                        if (itemStack51 == null) {
                           f38 = 0.0F;
                        } else if (itemStack51.isEmpty()) {
                           f38 = 0.0F;
                        } else if (itemStack51.getItem() instanceof BowItem) {
                           float f39 = 10.0F;
                           f39 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack51);
                           f39 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack51);
                           f39 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack51);
                           f39 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack51) / 10.0F;
                           f38 = f39 + (float)itemStack51.getDamage() / (float)itemStack51.getMaxDamage();
                        } else {
                           f38 = 0.0F;
                        }

                        f22 = f38;
                     }

                     if (itemStack52 != null && f23 > f22) {
                        this.swapItemIntoSlot(n19, itemStack52);
                     }

                     Item item5 = Items.ARROW;
                     Item item6 = item5;
                     ArrayList<ItemStack> itemStacks26 = new ArrayList<>(40);
                     itemStacks26.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks26.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     if (itemStacks26.stream().filter(var1x -> ItemUtil.isStackOfItem(item6, var1x)).mapToInt(ItemStack::getCount).sum()
                        > maxArrowSize.getValue().intValue()) {
                        ArrayList<ItemStack> itemStacks25 = new ArrayList<>(40);
                        itemStacks25.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks25.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        ItemStack itemStack53 = itemStacks25.stream().filter(ItemUtil::isUsableArrow).min(Comparator.comparingInt(ItemStack::getCount)).orElse(null);
                        this.dropItem(itemStack53);
                     }
                  }

                  if (this.switchEnderPearl.getValue()) {
                     this.moveItemToSlot((int)(this.enderPearlSlot.getValue().floatValue() - 1.0F), Items.ENDER_PEARL);
                  }

                  if (this.switchWaterBucket.getValue()) {
                     this.moveItemToSlot((int)(this.waterBucketSlot.getValue().floatValue() - 1.0F), Items.WATER_BUCKET);
                  }

                  if (this.switchFireball.getValue()) {
                     this.moveItemToSlot((int)(this.fireballSlot.getValue().floatValue() - 1.0F), Items.FIRE_CHARGE);
                  }

                  if (booleanSetting.getValue()) {
                     Item item7 = Items.EGG;
                     Item item8 = item7;
                     ArrayList<ItemStack> itemStacks5 = new ArrayList<>(40);
                     itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     int n20 = itemStacks5.stream().filter(var1x -> ItemUtil.isStackOfItem(item8, var1x)).mapToInt(ItemStack::getCount).sum();
                     Item item9 = Items.SNOWBALL;
                     Item item10 = item9;
                     itemStacks5 = new ArrayList<>(40);
                     int n21 = n20;
                     itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                     itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                     if (n21 + itemStacks5.stream().filter(var1x -> ItemUtil.isStackOfItem(item10, var1x)).mapToInt(ItemStack::getCount).sum()
                        > maxEggsSnowballsSize.getValue().intValue()) {
                        ArrayList<ItemStack> itemStacks11 = new ArrayList<>(40);
                        itemStacks11.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                        itemStacks11.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                        ItemStack itemStack54 = itemStacks11.stream()
                           .filter(ItemUtil::isThrowableItem)
                           .min(Comparator.comparingInt(ItemStack::getCount))
                           .orElse(null);
                        this.dropItem(itemStack54);
                     }

                     if (this.switchEggsSnowballs.getValue()) {
                        ModeSetting offhandItems8 = this.offhandItems;
                        (new Object[1])[0] = "Projectile";
                        ModeSetting modeSetting10 = offhandItems8;
                        String str10 = "Projectile";
                        if (!modeSetting10.options[modeSetting10.getValue()].equalsIgnoreCase(str10)) {
                           int n22 = (int)(this.eggsSnowballsSlot.getValue().floatValue() - 1.0F);
                           Item item11 = Items.EGG;
                           Item item12 = item11;
                           itemStacks5 = new ArrayList<>(40);
                           itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                           itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                           if (itemStacks5.stream().filter(var1x -> ItemUtil.isStackOfItem(item12, var1x)).mapToInt(ItemStack::getCount).sum() > 0) {
                              this.moveItemToSlot(n22, Items.EGG);
                           } else {
                              Item item13 = Items.SNOWBALL;
                              Item item14 = item13;
                              itemStacks5 = new ArrayList<>(40);
                              itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().main);
                              itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
                              if (itemStacks5.stream().filter(var1x -> ItemUtil.isStackOfItem(item14, var1x)).mapToInt(ItemStack::getCount).sum() > 0) {
                                 this.moveItemToSlot(n22, Items.SNOWBALL);
                              }
                           }
                        }
                     }
                  }

                  if (this.throwItems.getValue()) {
                     List<Integer> integersx = IntStream.range(0, Module.minecraftClient.player.getInventory().main.size())
                        .boxed()
                        .collect(Collectors.toList());
                     Collections.shuffle(integersx);

                     for (Integer integer : integersx) {
                        ItemStack itemStack55 = Module.minecraftClient.player.getInventory().main.get(integer);
                        if (!itemStack55.isEmpty() && !shouldKeepItem(itemStack55)) {
                           this.dropItem(itemStack55);
                        }
                     }
                  }

                  return;
               }
            }

            this.hotbarGoldenApplePickupPending = false;
         }
      }
   }

   public Boolean isGoldenAppleSlotVisible() {
      if (this.switchGoldenApple.getValue()) {
         ModeSetting offhandItems = this.offhandItems;
         (new Object[1])[0] = "Golden Apple";
         ModeSetting modeSetting = offhandItems;
         String str = "Golden Apple";
         if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            boolean flag = false;
            return flag;
         }
      }

      boolean flag2 = true;
      return flag2;
   }

   public Boolean isAxeSlotHidden() {
      boolean flag;
      if (!this.switchAxe.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int getMaxBlockSize() {
      return numberSetting.getValue().intValue();
   }

   public Boolean isInventoryOnlyHidden() {
      return this.inventoryOnly.getValue();
   }

   public Boolean isEggsSnowballsModeVisible() {
      if (booleanSetting.getValue()) {
         ModeSetting offhandItems = this.offhandItems;
         (new Object[1])[0] = "Projectile";
         ModeSetting modeSetting = offhandItems;
         String str = "Projectile";
         if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            boolean flag = false;
            return flag;
         }
      }

      boolean flag2 = true;
      return flag2;
   }

   public void swapItemIntoSlot(int n, ItemStack itemStack) {
      ItemStack itemStack2;
      boolean flag;
      label71: {
         itemStack2 = Module.minecraftClient.player.getInventory().main.get(n);
         ItemStack itemStack3 = itemStack2;
         if (!itemStack3.isEmpty()) {
            if (itemStack3.getItem() instanceof PlayerHeadItem) {
               flag = false;
               break label71;
            }

            String string = itemStack3.getName().getString();
            if (string.contains("Click")) {
               flag = false;
               break label71;
            }

            if (string.contains("Right")) {
               flag = false;
               break label71;
            }

            if (string.contains("点击")) {
               flag = false;
               break label71;
            }

            if (string.contains("Teleport")) {
               flag = false;
               break label71;
            }

            if (string.contains("使用")) {
               flag = false;
               break label71;
            }

            if (string.contains("传送")) {
               flag = false;
               break label71;
            }

            if (string.contains("再来")) {
               flag = false;
               break label71;
            }
         }

         flag = true;
      }

      if (flag && itemStack != itemStack2) {
         ItemStack itemStack4 = itemStack;
         int n2;
         if (itemStack4 == null) {
            n2 = -1;
         } else {
            int n3 = 0;

            while (true) {
               if (n3 >= ItemUtil.minecraftClient.player.getInventory().main.size()) {
                  n2 = -1;
                  break;
               }

               if (ItemUtil.minecraftClient.player.getInventory().main.get(n3) == itemStack4) {
                  n2 = n3;
                  break;
               }

               n3++;
            }
         }

         if (n2 != -1) {
            if (n2 < 9) {
               this.clickSlotGuarded(
                  Module.minecraftClient.player.playerScreenHandler.syncId, n2 + 36, n, SlotActionType.SWAP, Module.minecraftClient.player
               );
            } else {
               this.clickSlotGuarded(Module.minecraftClient.player.playerScreenHandler.syncId, n2, n, SlotActionType.SWAP, Module.minecraftClient.player);
            }

            this.inventoryChanged = true;
         }
      }
   }

   public static boolean shouldKeepItem(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else if (!itemStack.getItem().equals(Items.BOOK) && !itemStack.getItem().equals(Items.BOOKSHELF) && !itemStack.getItem().equals(Items.WRITABLE_BOOK)) {
         ItemStack itemStack2 = itemStack;
         boolean flag;
         if (itemStack2.isEmpty()) {
            flag = false;
         } else if (itemStack2.getItem() instanceof AxeItem && itemStack2.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
            flag = true;
         } else if (itemStack2.getItem() == Items.SLIME_BALL && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, itemStack2) > 1) {
            flag = true;
         } else if (itemStack2.getItem() == Items.TOTEM_OF_UNDYING) {
            flag = true;
         } else if (itemStack2.getItem() == Items.END_CRYSTAL) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag) {
            return true;
         } else if (itemStack.getName().getString().contains("点击使用")) {
            return false;
         } else if (itemStack.getItem() instanceof ArmorItem) {
            int n = 0;
            float f;
            if (itemStack == null) {
               f = 0.0F;
            } else if (itemStack.isEmpty()) {
               f = 0.0F;
            } else {
               if (itemStack.getItem() instanceof ArmorItem) {
                  ItemStack itemStack3 = itemStack;
                  EquippableComponent equippableComponent = itemStack3.get(DataComponentTypes.EQUIPPABLE);
                  RegistryKey registryKey;
                  if (equippableComponent != null) {
                     registryKey = equippableComponent.assetId().orElse(null);
                  } else {
                     registryKey = null;
                  }

                  if (registryKey != null) {
                     if (EquipmentAssetKeys.LEATHER.equals(registryKey)) {
                        n += 100;
                     } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey)) {
                        n += 200;
                     } else if (EquipmentAssetKeys.IRON.equals(registryKey)) {
                        n += 400;
                     } else if (EquipmentAssetKeys.GOLD.equals(registryKey)) {
                        n += 300;
                     } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey)) {
                        n += 500;
                     } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey)) {
                        n += 600;
                     }
                  }
               }

               n += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack);
               f = (float)n;
            }

            itemStack2 = itemStack;
            EquipmentSlot equipmentSlot = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot();
            EquipmentSlot equipmentSlot2 = equipmentSlot;
            float f2;
            if (equipmentSlot2 == EquipmentSlot.HEAD) {
               ItemStack itemStack4 = ItemUtil.minecraftClient.player.getInventory().armor.get(3);
               int n2 = 0;
               float f3;
               if (itemStack4 == null) {
                  f3 = 0.0F;
               } else if (itemStack4.isEmpty()) {
                  f3 = 0.0F;
               } else {
                  if (itemStack4.getItem() instanceof ArmorItem) {
                     ItemStack itemStack5 = itemStack4;
                     EquippableComponent equippableComponent2 = itemStack5.get(DataComponentTypes.EQUIPPABLE);
                     RegistryKey registryKey2;
                     if (equippableComponent2 != null) {
                        registryKey2 = equippableComponent2.assetId().orElse(null);
                     } else {
                        registryKey2 = null;
                     }

                     if (registryKey2 != null) {
                        if (EquipmentAssetKeys.LEATHER.equals(registryKey2)) {
                           n2 += 100;
                        } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey2)) {
                           n2 += 200;
                        } else if (EquipmentAssetKeys.IRON.equals(registryKey2)) {
                           n2 += 400;
                        } else if (EquipmentAssetKeys.GOLD.equals(registryKey2)) {
                           n2 += 300;
                        } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey2)) {
                           n2 += 500;
                        } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey2)) {
                           n2 += 600;
                        }
                     }
                  }

                  n2 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack4);
                  f3 = (float)n2;
               }

               f2 = f3;
            } else if (equipmentSlot2 == EquipmentSlot.CHEST) {
               ItemStack itemStack6 = ItemUtil.minecraftClient.player.getInventory().armor.get(2);
               int n3 = 0;
               float f4;
               if (itemStack6 == null) {
                  f4 = 0.0F;
               } else if (itemStack6.isEmpty()) {
                  f4 = 0.0F;
               } else {
                  if (itemStack6.getItem() instanceof ArmorItem) {
                     ItemStack itemStack7 = itemStack6;
                     EquippableComponent equippableComponent3 = itemStack7.get(DataComponentTypes.EQUIPPABLE);
                     RegistryKey registryKey3;
                     if (equippableComponent3 != null) {
                        registryKey3 = equippableComponent3.assetId().orElse(null);
                     } else {
                        registryKey3 = null;
                     }

                     if (registryKey3 != null) {
                        if (EquipmentAssetKeys.LEATHER.equals(registryKey3)) {
                           n3 += 100;
                        } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey3)) {
                           n3 += 200;
                        } else if (EquipmentAssetKeys.IRON.equals(registryKey3)) {
                           n3 += 400;
                        } else if (EquipmentAssetKeys.GOLD.equals(registryKey3)) {
                           n3 += 300;
                        } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey3)) {
                           n3 += 500;
                        } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey3)) {
                           n3 += 600;
                        }
                     }
                  }

                  n3 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack6);
                  f4 = (float)n3;
               }

               f2 = f4;
            } else if (equipmentSlot2 == EquipmentSlot.LEGS) {
               ItemStack itemStack8 = ItemUtil.minecraftClient.player.getInventory().armor.get(1);
               int n4 = 0;
               float f5;
               if (itemStack8 == null) {
                  f5 = 0.0F;
               } else if (itemStack8.isEmpty()) {
                  f5 = 0.0F;
               } else {
                  if (itemStack8.getItem() instanceof ArmorItem) {
                     ItemStack itemStack9 = itemStack8;
                     EquippableComponent equippableComponent4 = itemStack9.get(DataComponentTypes.EQUIPPABLE);
                     RegistryKey registryKey4;
                     if (equippableComponent4 != null) {
                        registryKey4 = equippableComponent4.assetId().orElse(null);
                     } else {
                        registryKey4 = null;
                     }

                     if (registryKey4 != null) {
                        if (EquipmentAssetKeys.LEATHER.equals(registryKey4)) {
                           n4 += 100;
                        } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey4)) {
                           n4 += 200;
                        } else if (EquipmentAssetKeys.IRON.equals(registryKey4)) {
                           n4 += 400;
                        } else if (EquipmentAssetKeys.GOLD.equals(registryKey4)) {
                           n4 += 300;
                        } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey4)) {
                           n4 += 500;
                        } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey4)) {
                           n4 += 600;
                        }
                     }
                  }

                  n4 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack8);
                  f5 = (float)n4;
               }

               f2 = f5;
            } else if (equipmentSlot2 == EquipmentSlot.FEET) {
               ItemStack itemStack10 = ItemUtil.minecraftClient.player.getInventory().armor.get(0);
               int n5 = 0;
               float f6;
               if (itemStack10 == null) {
                  f6 = 0.0F;
               } else if (itemStack10.isEmpty()) {
                  f6 = 0.0F;
               } else {
                  if (itemStack10.getItem() instanceof ArmorItem) {
                     ItemStack itemStack11 = itemStack10;
                     EquippableComponent equippableComponent5 = itemStack11.get(DataComponentTypes.EQUIPPABLE);
                     RegistryKey registryKey5;
                     if (equippableComponent5 != null) {
                        registryKey5 = equippableComponent5.assetId().orElse(null);
                     } else {
                        registryKey5 = null;
                     }

                     if (registryKey5 != null) {
                        if (EquipmentAssetKeys.LEATHER.equals(registryKey5)) {
                           n5 += 100;
                        } else if (EquipmentAssetKeys.CHAINMAIL.equals(registryKey5)) {
                           n5 += 200;
                        } else if (EquipmentAssetKeys.IRON.equals(registryKey5)) {
                           n5 += 400;
                        } else if (EquipmentAssetKeys.GOLD.equals(registryKey5)) {
                           n5 += 300;
                        } else if (EquipmentAssetKeys.DIAMOND.equals(registryKey5)) {
                           n5 += 500;
                        } else if (EquipmentAssetKeys.NETHERITE.equals(registryKey5)) {
                           n5 += 600;
                        }
                     }
                  }

                  n5 += EnchantmentUtil.getLevel(Enchantments.PROTECTION, itemStack10);
                  f6 = (float)n5;
               }

               f2 = f6;
            } else {
               f2 = 0.0F;
            }

            if (f2 >= f) {
               return false;
            } else {
               itemStack2 = itemStack;
               EquipmentSlot equipmentSlot3 = Objects.requireNonNull(itemStack2.get(DataComponentTypes.EQUIPPABLE)).slot();
               EquipmentSlot equipmentSlot4 = equipmentSlot3;
               ArrayList<ItemStack> itemStacks4 = new ArrayList<>(40);
               itemStacks4.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks4.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               float f7 = itemStacks4.stream()
                  .filter(var1 -> ItemUtil.isArmorForSlot(equipmentSlot4, var1))
                  .map(ItemUtil::getArmorScore)
                  .max(Float::compareTo)
                  .orElse(0.0F);
               boolean flag2;
               if (!(f < f7)) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }

               return flag2;
            }
         } else if (itemStack.getItem() instanceof SwordItem) {
            ArrayList<ItemStack> itemStacks2 = new ArrayList<>(40);
            itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks2.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            boolean flag3;
            if (itemStacks2.stream().filter(ItemUtil::isSword).max(Comparator.comparingInt(ItemUtil::getSwordAttackScore)).orElse(null) == itemStack) {
               flag3 = true;
            } else {
               flag3 = false;
            }

            return flag3;
         } else if (itemStack.getItem() instanceof PickaxeItem) {
            ArrayList<ItemStack> itemStacks = new ArrayList<>(40);
            itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            boolean flag4;
            if (itemStacks.stream().filter(ItemUtil::isUsablePickaxe).max(Comparator.comparingInt(ItemUtil::getToolScoreInt)).orElse(null) == itemStack) {
               flag4 = true;
            } else {
               flag4 = false;
            }

            return flag4;
         } else if (itemStack.getItem() instanceof AxeItem && !ItemUtil.afp$p(itemStack)) {
            ArrayList<ItemStack> itemStacks6 = new ArrayList<>(40);
            itemStacks6.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks6.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            boolean flag5;
            if (itemStacks6.stream().filter(ItemUtil::isUsableAxeClean).max(Comparator.comparingInt(ItemUtil::getToolMiningScore)).orElse(null) == itemStack) {
               flag5 = true;
            } else {
               flag5 = false;
            }

            return flag5;
         } else if (itemStack.getItem() instanceof ShovelItem) {
            ArrayList<ItemStack> itemStacks3 = new ArrayList<>(40);
            itemStacks3.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks3.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            boolean flag6;
            if (itemStacks3.stream().filter(ItemUtil::isUsableShovelVariant).max(Comparator.comparingInt(ItemUtil::getToolDigScore)).orElse(null) == itemStack) {
               flag6 = true;
            } else {
               flag6 = false;
            }

            return flag6;
         } else if (itemStack.getItem() instanceof HoeItem) {
            return false;
         } else if (itemStack.getItem() instanceof CrossbowItem) {
            ArrayList<ItemStack> itemStacks11 = new ArrayList<>(40);
            itemStacks11.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks11.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            boolean flag7;
            if (itemStacks11.stream().filter(ItemUtil::isUsableCrossbowVariant).max(Comparator.comparingInt(ItemUtil::getCrossbowScore)).orElse(null) == itemStack) {
               flag7 = true;
            } else {
               flag7 = false;
            }

            return flag7;
         } else if (itemStack.getItem() instanceof BowItem) {
            itemStack2 = itemStack;
            float f8;
            if (itemStack2 == null) {
               f8 = 0.0F;
            } else if (itemStack2.isEmpty()) {
               f8 = 0.0F;
            } else if (itemStack2.getItem() instanceof BowItem) {
               float f9 = 10.0F;
               f9 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack2);
               f9 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack2);
               f9 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack2);
               f9 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack2) / 10.0F;
               f8 = f9 + (float)itemStack2.getDamage() / (float)itemStack2.getMaxDamage();
            } else {
               f8 = 0.0F;
            }

            boolean flag8;
            label549: {
               if (f8 > 10.0F) {
                  boolean flag9;
                  label546: {
                     ItemStack itemStacks14 = itemStack2;
                     if (!itemStacks14.isEmpty()) {
                        if (itemStacks14.getItem() instanceof PlayerHeadItem) {
                           flag9 = false;
                           break label546;
                        }

                        String string = itemStacks14.getName().getString();
                        if (string.contains("Click")) {
                           flag9 = false;
                           break label546;
                        }

                        if (string.contains("Right")) {
                           flag9 = false;
                           break label546;
                        }

                        if (string.contains("点击")) {
                           flag9 = false;
                           break label546;
                        }

                        if (string.contains("Teleport")) {
                           flag9 = false;
                           break label546;
                        }

                        if (string.contains("使用")) {
                           flag9 = false;
                           break label546;
                        }

                        if (string.contains("传送")) {
                           flag9 = false;
                           break label546;
                        }

                        if (string.contains("再来")) {
                           flag9 = false;
                           break label546;
                        }
                     }

                     flag9 = true;
                  }

                  if (flag9) {
                     flag8 = true;
                     break label549;
                  }
               }

               flag8 = false;
            }

            if (flag8) {
               ArrayList<ItemStack> itemStacks10 = new ArrayList<>(40);
               itemStacks10.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks10.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               if (itemStacks10.stream().filter(ItemUtil::isUsableBowVariant).max(Comparator.comparingInt(ItemUtil::getBowScorePunch)).orElse(null) == itemStack) {
                  return true;
               }
            }

            long l = 32518118435508L;
            ItemStack itemStack12 = itemStack;
            float f10;
            if (itemStack12 == null) {
               f10 = 0.0F;
            } else if (itemStack12.isEmpty()) {
               f10 = 0.0F;
            } else if (itemStack12.getItem() instanceof BowItem) {
               float f11 = 10.0F;
               f11 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack12) / 10.0F;
               f11 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack12);
               f11 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack12);
               f11 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack12);
               f10 = f11 + (float)itemStack12.getDamage() / (float)itemStack12.getMaxDamage();
            } else {
               f10 = 0.0F;
            }

            boolean flag10;
            label522: {
               if (f10 > 10.0F) {
                  boolean flag11;
                  label519: {
                     ItemStack itemStack13 = itemStack12;
                     if (!itemStack13.isEmpty()) {
                        if (itemStack13.getItem() instanceof PlayerHeadItem) {
                           flag11 = false;
                           break label519;
                        }

                        String string2 = itemStack13.getName().getString();
                        if (string2.contains("Click")) {
                           flag11 = false;
                           break label519;
                        }

                        if (string2.contains("Right")) {
                           flag11 = false;
                           break label519;
                        }

                        if (string2.contains("点击")) {
                           flag11 = false;
                           break label519;
                        }

                        if (string2.contains("Teleport")) {
                           flag11 = false;
                           break label519;
                        }

                        if (string2.contains("使用")) {
                           flag11 = false;
                           break label519;
                        }

                        if (string2.contains("传送")) {
                           flag11 = false;
                           break label519;
                        }

                        if (string2.contains("再来")) {
                           flag11 = false;
                           break label519;
                        }
                     }

                     flag11 = true;
                  }

                  if (flag11) {
                     flag10 = true;
                     break label522;
                  }
               }

               flag10 = false;
            }

            if (flag10) {
               ArrayList<ItemStack> itemStacks9 = new ArrayList<>(40);
               itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks9.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               if (itemStacks9.stream().filter(ItemUtil::isUsableBowHitbox).max(Comparator.comparingInt(ItemUtil::getBowEnchantScoreInt)).orElse(null) == itemStack) {
                  return true;
               }
            }

            itemStack12 = itemStack;
            float f12;
            if (itemStack12 == null) {
               f12 = 0.0F;
            } else if (itemStack12.isEmpty()) {
               f12 = 0.0F;
            } else if (itemStack12.getItem() instanceof BowItem) {
               float f13 = 10.0F;
               f13 += (float)EnchantmentUtil.getLevel(Enchantments.FLAME, itemStack12) * 2.0F;
               f13 += (float)EnchantmentUtil.getLevel(Enchantments.INFINITY, itemStack12);
               f13 += (float)EnchantmentUtil.getLevel(Enchantments.POWER, itemStack12) / 10.0F;
               f13 += (float)EnchantmentUtil.getLevel(Enchantments.PUNCH, itemStack12) / 10.0F;
               f12 = f13 + (float)itemStack12.getDamage() / (float)itemStack12.getMaxDamage();
            } else {
               f12 = 0.0F;
            }

            boolean flag12;
            label495: {
               if (f12 > 10.0F) {
                  boolean flag13;
                  label492: {
                     ItemStack itemStack14 = itemStack12;
                     if (!itemStack14.isEmpty()) {
                        if (itemStack14.getItem() instanceof PlayerHeadItem) {
                           flag13 = false;
                           break label492;
                        }

                        String string3 = itemStack14.getName().getString();
                        if (string3.contains("Click")) {
                           flag13 = false;
                           break label492;
                        }

                        if (string3.contains("Right")) {
                           flag13 = false;
                           break label492;
                        }

                        if (string3.contains("点击")) {
                           flag13 = false;
                           break label492;
                        }

                        if (string3.contains("Teleport")) {
                           flag13 = false;
                           break label492;
                        }

                        if (string3.contains("使用")) {
                           flag13 = false;
                           break label492;
                        }

                        if (string3.contains("传送")) {
                           flag13 = false;
                           break label492;
                        }

                        if (string3.contains("再来")) {
                           flag13 = false;
                           break label492;
                        }
                     }

                     flag13 = true;
                  }

                  if (flag13) {
                     flag12 = true;
                     break label495;
                  }
               }

               flag12 = false;
            }

            if (flag12) {
               ArrayList<ItemStack> itemStacks14 = new ArrayList<>(40);
               itemStacks14.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks14.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               if (itemStacks14.stream().filter(ItemUtil::isUsableBowNonGui).max(Comparator.comparingInt(ItemUtil::getBowScoreFlame)).orElse(null) == itemStack) {
                  return true;
               }
            }

            Item item = Items.BOW;
            Item item2 = item;
            ArrayList<ItemStack> itemStacks8 = new ArrayList<>(40);
            itemStacks8.addAll(ItemUtil.minecraftClient.player.getInventory().main);
            itemStacks8.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
            boolean flag14;
            if (itemStacks8.stream().filter(var1 -> ItemUtil.isStackOfItem(item2, var1)).mapToInt(ItemStack::getCount).sum() <= 1) {
               flag14 = true;
            } else {
               flag14 = false;
            }

            return flag14;
         } else {
            if (itemStack.getItem() == Items.WATER_BUCKET) {
               long l2 = 83586166154130L;
               Item item3 = Items.WATER_BUCKET;
               Item item4 = item3;
               ArrayList<ItemStack> itemStacks7 = new ArrayList<>(40);
               itemStacks7.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks7.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               if (itemStacks7.stream().filter(var1 -> ItemUtil.isStackOfItem(item4, var1)).mapToInt(ItemStack::getCount).sum()
                  > maxWaterBucketCount.getValue().intValue()) {
                  return false;
               }
            }

            if (itemStack.getItem() == Items.LAVA_BUCKET) {
               long l3 = 83586166154130L;
               Item item5 = Items.LAVA_BUCKET;
               Item item6 = item5;
               ArrayList<ItemStack> itemStacks5 = new ArrayList<>(40);
               itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks5.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               if (itemStacks5.stream().filter(var1 -> ItemUtil.isStackOfItem(item6, var1)).mapToInt(ItemStack::getCount).sum()
                  > maxLavaBucketCount.getValue().intValue()) {
                  return false;
               }
            }

            if (itemStack.getItem() == Items.COBWEB) {
               Item item7 = Items.COBWEB;
               Item item8 = item7;
               ArrayList<ItemStack> itemStacks13 = new ArrayList<>(40);
               itemStacks13.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks13.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               if (itemStacks13.stream().filter(var1 -> ItemUtil.isStackOfItem(item8, var1)).mapToInt(ItemStack::getCount).sum()
                  > maxCobwebCount.getValue().intValue()) {
                  return false;
               }
            }

            if (itemStack.getItem() instanceof FishingRodItem) {
               long l4 = 83586166154130L;
               Item item9 = Items.FISHING_ROD;
               Item item10 = item9;
               ArrayList<ItemStack> itemStacks12 = new ArrayList<>(40);
               itemStacks12.addAll(ItemUtil.minecraftClient.player.getInventory().main);
               itemStacks12.addAll(ItemUtil.minecraftClient.player.getInventory().armor);
               if (itemStacks12.stream().filter(var1 -> ItemUtil.isStackOfItem(item10, var1)).mapToInt(ItemStack::getCount).sum() > 1) {
                  return false;
               }
            }

            if ((itemStack.getItem() == Items.SNOWBALL || itemStack.getItem() == Items.EGG) && !booleanSetting.getValue()) {
               return false;
            } else if (itemStack.getItem() == Items.TNT) {
               return true;
            } else {
               if (itemStack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof SlabBlock) {
                  return false;
               }

               if (itemStack.getItem() == Items.PRISMARINE_SHARD) {
                  return false;
               } else if (itemStack.getItem() != Items.GRAVEL && itemStack.getItem() != Items.FLINT) {
                  if (itemStack.getItem() instanceof BlockItem blockItem2 && blockItem2.getBlock() instanceof FlowerBlock) {
                     return false;
                  }

                  if (itemStack.getItem() instanceof BlockItem blockItem3 && blockItem3.getBlock() instanceof PressurePlateBlock) {
                     return false;
                  }

                  if (itemStack.getItem() instanceof BlockItem blockItem4 && blockItem4.getBlock() instanceof StairsBlock) {
                     return false;
                  }

                  itemStack2 = itemStack;
                  boolean flag15;
                  if (itemStack2.isEmpty()) {
                     flag15 = true;
                  } else {
                     Item item11 = itemStack2.getItem();
                     if (item11 instanceof WrittenBookItem) {
                        flag15 = false;
                     } else if (item11 instanceof WritableBookItem) {
                        flag15 = false;
                     } else if (item11 instanceof ExperienceBottleItem) {
                        flag15 = false;
                     } else if (item11 instanceof FireworkRocketItem) {
                        flag15 = false;
                     } else if (item11.equals(Items.CHEST) || item11.equals(Items.ANVIL) || item11.equals(Items.ENCHANTING_TABLE) || item11.equals(Items.COBWEB)) {
                        flag15 = false;
                     } else if (item11 == Items.WHEAT_SEEDS
                        || item11 == Items.BEETROOT_SEEDS
                        || item11 == Items.MELON_SEEDS
                        || item11 == Items.PUMPKIN_SEEDS
                        || item11 == Items.TORCHFLOWER_SEEDS) {
                        flag15 = false;
                     } else if (item11 == Items.FLINT_AND_STEEL) {
                        flag15 = false;
                     } else {
                        flag15 = true;
                     }
                  }

                  return flag15;
               } else {
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   public static int getMaxLavaBucketSlotCount() {
      return maxLavaBucketCount.getValue().intValue();
   }

   public static int getMaxWaterBucketCount() {
      return maxWaterBucketCount.getValue().intValue();
   }

   public Boolean isMaxBlockSizeHidden() {
      boolean flag;
      if (!this.switchBlock.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int getMaxArrowSize() {
      return maxArrowSize.getValue().intValue();
   }

   static {
      String[] strs = STRING_ARRAY;
      booleanSetting = new BooleanSetting(strs[24], true);
      numberSetting = new NumberSetting(strs[53], 256.0F, 64.0F, 20288, 6821, 10986, 1024.0F, 64.0F);
      maxArrowSize = new NumberSetting(strs[34], 256.0F, 64.0F, 20288, 6821, 10986, 512.0F, 64.0F);
      maxWaterBucketCount = new NumberSetting(strs[48], 1.0F, 0.0F, 20288, 6821, 10986, 5.0F, 1.0F);
      maxLavaBucketCount = new NumberSetting(strs[45], 1.0F, 0.0F, 20288, 6821, 10986, 5.0F, 1.0F);
      maxCobwebCount = new NumberSetting(strs[17], 1.0F, 0.0F, 20288, 6821, 10986, 10.0F, 1.0F);
      maxEggsSnowballsSize = new NumberSetting(strs[6], 64.0F, 16.0F, 20288, 6821, 10986, 256.0F, 16.0F);
   }
}
