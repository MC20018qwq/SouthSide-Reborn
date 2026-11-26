package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.event.PacketDirection;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.MovementInputEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import cc.polyfrost.oneconfig.gui.OneConfigGui;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.movement.NoSlow;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.EnchantmentUtil;
import dev.southside.utils.ItemUtil;
import dev.southside.utils.TimerUtil;
import dev.southside.utils.player.InventoryItemSearch;
import dev.southside.utils.player.StealerItemUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.PressurePlateBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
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
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EmptyBlockView;

public class InvManager extends Module {
   public static final TimerUtil clickDelay = new TimerUtil();
   public final Slider delay = new Slider("Delay", 50.0F, 0.0F, 200.0F, 1.0F);
   public final Dropdown offhandItems = new Dropdown("Offhand Items", "None", "Golden Apple", "Projectile", "Fishing Rod", "Block", "None");
   public final Switch autoArmor = new Switch("AutoArmor", true);
   public final Switch inventoryOnly = new Switch("Inventory Only", true);
   public final Switch noMove = new Switch("No Move", false);
   public final Switch switchSword = new Switch("Switch Sword", true);
   public final Switch switchBlock = new Switch("Switch Block", true);
   public final Switch switchPickaxe = new Switch("Switch Pickaxe", true);
   public final Switch switchAxe = new Switch("Switch Axe", true);
   public final Switch switchBowOrCrossbow = new Switch("Switch Bow or Crossbow", true);
   public final Dropdown bowPriority = new Dropdown("Bow Priority", "Crossbow", "Power Bow", "Punch Bow", "Crossbow");
   public final Switch switchWaterBucket = new Switch("Switch Water Bucket", true);
   public final Switch switchEnderPearl = new Switch("Switch Ender Pearl", true);
   public final Switch switchFireball = new Switch("Switch Fireball", true);
   public final Switch switchGoldenApple = new Switch("Switch Golden Apple", true);
   public final Switch throwItems = new Switch("Throw Items", true);
   public static final Switch keepEggsSnowballs = new Switch("Keep Eggs & Snowballs", true);
   public final Switch switchEggsSnowballs = new Switch("Switch Eggs & Snowballs", false);
   public final Switch switchRod = new Switch("Switch Rod", false);
   public final Switch autoDisable = new Switch("Auto Disable", false);
   public final Slider swordSlot = new Slider("Sword Slot", 1.0F, 1.0F, 9.0F, 1.0F);
   public final Slider blockSlot = new Slider("Block Slot", 2.0F, 1.0F, 9.0F, 1.0F);
   public static final Slider maxBlockSize = new Slider("Max Block Size", 256.0F, 64.0F, 1024.0F, 64.0F);
   public final Slider pickaxeSlot = new Slider("Pickaxe Slot", 3.0F, 1.0F, 9.0F, 1.0F);
   public final Slider axeSlot = new Slider("Axe Slot", 4.0F, 1.0F, 9.0F, 1.0F);
   public final Slider bowSlot = new Slider("Bow Slot", 5.0F, 1.0F, 9.0F, 1.0F);
   public static final Slider maxArrowSize = new Slider("Max Arrow Size", 256.0F, 64.0F, 512.0F, 64.0F);
   public final Slider waterBucketSlot = new Slider("Water Bucket Slot", 6.0F, 1.0F, 9.0F, 1.0F);
   public final Slider enderPearlSlot = new Slider("Ender Pearl Slot", 7.0F, 1.0F, 9.0F, 1.0F);
   public final Slider fireballSlot = new Slider("Fireball Slot", 8.0F, 1.0F, 9.0F, 1.0F);
   public final Slider goldenAppleSlot = new Slider("Golden Apple Slot", 9.0F, 1.0F, 9.0F, 1.0F);
   public static final Slider maxWaterBucketCount = new Slider("Keep Water Buckets", 1.0F, 0.0F, 5.0F, 1.0F);
   public static final Slider maxLavaBucketCount = new Slider("Keep Lava Buckets", 1.0F, 0.0F, 5.0F, 1.0F);
   public static final Slider maxCobwebCount = new Slider("Keep Cobweb", 1.0F, 0.0F, 10.0F, 1.0F);
   public final Slider eggsSnowballsSlot = new Slider("Eggs & Snowballs Slot", 9.0F, 1.0F, 9.0F, 1.0F);
   public static final Slider maxEggsSnowballsSize = new Slider("Max Eggs & Snowballs Size", 64.0F, 16.0F, 256.0F, 16.0F);
   public final Slider rodSlot = new Slider("Rod Slot", 9.0F, 1.0F, 9.0F, 1.0F);

   private boolean goldenAppleMergePending;
   private boolean usedItemRecently;
   private int ticksSinceItemUse;
   private boolean blockSprintWhileManaging;
   private MotionEvent silentPreMotion;
   private ClientPlayerEntity lastSilentClickPlayer;
   private int lastSilentClickAge = -1;
   private static boolean silentClickInProgress;

   public InvManager() {
      super(Category.Player, "InvManager", "欣欣哥！");
   }

   @Override
   public void onEnable() {
      resetState();
   }

   @Override
   public void onDisable() {
      resetState();
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      resetState();
   }

   private void resetState() {
      goldenAppleMergePending = false;
      usedItemRecently = false;
      ticksSinceItemUse = 0;
      blockSprintWhileManaging = false;
      silentPreMotion = null;
      lastSilentClickPlayer = null;
      lastSilentClickAge = -1;
   }

   public Set<Integer> getManagedHotbarSlots() {
      Set<Integer> slots = new HashSet<>();
      if (!isEnabled()) {
         return slots;
      }
      reserveHotbarSlot(slots, switchSword.getValue(), swordSlot);
      reserveHotbarSlot(slots, switchBlock.getValue(), blockSlot);
      reserveHotbarSlot(slots, switchPickaxe.getValue(), pickaxeSlot);
      reserveHotbarSlot(slots, switchAxe.getValue(), axeSlot);
      reserveHotbarSlot(slots, switchBowOrCrossbow.getValue(), bowSlot);
      reserveHotbarSlot(slots, switchWaterBucket.getValue(), waterBucketSlot);
      reserveHotbarSlot(slots, switchEnderPearl.getValue(), enderPearlSlot);
      reserveHotbarSlot(slots, switchFireball.getValue(), fireballSlot);
      reserveHotbarSlot(slots, switchGoldenApple.getValue() && !offhandItems.isMode("Golden Apple"), goldenAppleSlot);
      reserveHotbarSlot(slots, switchEggsSnowballs.getValue() && keepEggsSnowballs.getValue()
         && !offhandItems.isMode("Projectile"), eggsSnowballsSlot);
      reserveHotbarSlot(slots, switchRod.getValue() && !offhandItems.isMode("Fishing Rod"), rodSlot);
      return slots;
   }

   private static void reserveHotbarSlot(Set<Integer> slots, boolean enabled, Slider slot) {
      if (enabled) {
         slots.add(slot.getValue().intValue() - 1);
      }
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      hideIf(noMove.getLabel(), inventoryOnly::getValue);
      hideIf(switchBlock.getLabel(), () -> offhandItems.isMode("Block"));
      hideIf(blockSlot.getLabel(), () -> !switchBlock.getValue() || offhandItems.isMode("Block"));
      hideIf(maxBlockSize.getLabel(), () -> !switchBlock.getValue());
      hideIf(pickaxeSlot.getLabel(), () -> !switchPickaxe.getValue());
      hideIf(axeSlot.getLabel(), () -> !switchAxe.getValue());
      hideIf(bowSlot.getLabel(), () -> !switchBowOrCrossbow.getValue());
      hideIf(bowPriority.getLabel(), () -> !switchBowOrCrossbow.getValue());
      hideIf(maxArrowSize.getLabel(), () -> !switchBowOrCrossbow.getValue());
      hideIf(waterBucketSlot.getLabel(), () -> !switchWaterBucket.getValue());
      hideIf(enderPearlSlot.getLabel(), () -> !switchEnderPearl.getValue());
      hideIf(fireballSlot.getLabel(), () -> !switchFireball.getValue());
      hideIf(switchGoldenApple.getLabel(), () -> offhandItems.isMode("Golden Apple"));
      hideIf(goldenAppleSlot.getLabel(), () -> !switchGoldenApple.getValue() || offhandItems.isMode("Golden Apple"));
      hideIf(maxWaterBucketCount.getLabel(), () -> !throwItems.getValue());
      hideIf(maxLavaBucketCount.getLabel(), () -> !throwItems.getValue());
      hideIf(maxCobwebCount.getLabel(), () -> !throwItems.getValue());
      hideIf(switchEggsSnowballs.getLabel(), () -> !keepEggsSnowballs.getValue() || offhandItems.isMode("Projectile"));
      hideIf(eggsSnowballsSlot.getLabel(), () -> !switchEggsSnowballs.getValue() || !keepEggsSnowballs.getValue() || offhandItems.isMode("Projectile"));
      hideIf(maxEggsSnowballsSize.getLabel(), () -> !keepEggsSnowballs.getValue());
      hideIf(switchRod.getLabel(), () -> offhandItems.isMode("Fishing Rod"));
      hideIf(rodSlot.getLabel(), () -> !switchRod.getValue() || offhandItems.isMode("Fishing Rod"));
   }

   @EventHandler
   public void onMovementInput(MovementInputEvent event) {
      if (blockSprintWhileManaging && mc.player != null) {
         if (mc.options.jumpKey.isPressed() && mc.player.isOnGround()) {
            return;
         }
         mc.options.sprintKey.setPressed(false);
         mc.player.setSprinting(false);
         event.setSprint(false);
      }
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (event.getState() == Stage.POST) {
         blockSprintWhileManaging = false;
         silentPreMotion = null;
      }
   }

   @EventHandler(priority = 1)
   public void onMotion(MotionEvent event) {
      silentPreMotion = null;
      if (event.getPhase() != Stage.PRE) {
         return;
      }
      if (autoDisable.getValue() && mc.world != null && mc.player != null) {
         if (!mc.player.isAlive()) {
            setEnabled(false);
            return;
         }
         if (mc.player.age <= 1) {
            setEnabled(false);
            return;
         }
      }
      if (isSilentMode()) {
         silentPreMotion = event;
      }
   }

   @EventHandler(priority = Integer.MIN_VALUE)
   public void onPacket(PacketEvent event) {
      if (event.getDirection() != PacketDirection.SEND || !(event.getPacket() instanceof PlayerMoveC2SPacket)
         || event.isCancelled() || !mc.isOnThread()) {
         return;
      }
      MotionEvent before = silentPreMotion;
      silentPreMotion = null;
      // Sprint/sneak synchronization has finished, and this movement packet has passed the other packet filters.
      if (before != null && !before.isCancelled() && isSilentMode()) {
         manageInventory();
      }
   }

   @EventHandler
   public void onRotation(RotationEvent event) {
      if (mc.player == null || mc.world == null) {
         return;
      }
      if (mc.player.isUsingItem()) {
         ticksSinceItemUse = 0;
         usedItemRecently = true;
      } else if (usedItemRecently && ++ticksSinceItemUse >= 5) {
         ticksSinceItemUse = 0;
         usedItemRecently = false;
      }
      if (!isSilentMode()) {
         manageInventory();
      }
   }

   private boolean isSilentMode() {
      return !inventoryOnly.getValue() && mc.currentScreen == null;
   }

   private void manageInventory() {
      if (mc.player == null || mc.world == null || mc.interactionManager == null) {
         return;
      }
      if (isSilentMode()) {
         goldenAppleMergePending = false;
         if (!mc.player.isAlive() || mc.player.isSpectator() || mc.player.isUsingItem()
            || !mc.player.playerScreenHandler.getCursorStack().isEmpty()) {
            return;
         }
      }
      if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
         return;
      }
      if (!(mc.currentScreen instanceof OneConfigGui) && !areHotbarSlotsUnique()) {
         sendChatInfo("[Inv]配置错误请检查");
         toggle();
         return;
      }
      boolean bucketBusy = Southside.INSTANCE.getModuleManager().getModuleByClass(AutoBucket.class).updatePendingAction();
      if (NoSlow.holding || inventoryStacks().anyMatch(ItemUtil::isGuiButtonItem) || bucketBusy) {
         return;
      }

      boolean busy = mc.player.isUsingItem() || usedItemRecently
         || KillAura.target != null && delay.getDouble() != 0.0 && mc.currentScreen == null;
      boolean canManage = !Stealer.hasClickedRecently()
         && !Southside.INSTANCE.getModuleManager().getModuleByClass(Scaffold.class).isEnabled()
         && (inventoryOnly.getValue() ? mc.currentScreen instanceof InventoryScreen : !busy);
      if (!canManage) {
         goldenAppleMergePending = false;
         return;
      }
      if (mc.currentScreen instanceof HandledScreen<?> screen && screen.getScreenHandler().syncId != mc.player.playerScreenHandler.syncId) {
         return;
      }

      if (autoArmor.getValue()) {
         equipArmor();
      }
      manageOffhand();
      sortHotbar();
      if (throwItems.getValue()) {
         discardUnwantedItems();
      }
   }

   public boolean areHotbarSlotsUnique() {
      if (!keepEggsSnowballs.getValue()) {
         switchEggsSnowballs.setValue(false);
      }
      Set<Integer> usedSlots = new HashSet<>();
      return reserveSlot(usedSlots, switchSword.getValue(), swordSlot)
         && reserveSlot(usedSlots, switchPickaxe.getValue(), pickaxeSlot)
         && reserveSlot(usedSlots, switchAxe.getValue(), axeSlot)
         && reserveSlot(usedSlots, switchBowOrCrossbow.getValue(), bowSlot)
         && reserveSlot(usedSlots, switchWaterBucket.getValue(), waterBucketSlot)
         && reserveSlot(usedSlots, switchEnderPearl.getValue(), enderPearlSlot)
         && reserveSlot(usedSlots, switchFireball.getValue(), fireballSlot)
         && reserveSlot(usedSlots, switchGoldenApple.getValue() && !offhandItems.isMode("Golden Apple"), goldenAppleSlot)
         && reserveSlot(usedSlots, switchEggsSnowballs.getValue() && !offhandItems.isMode("Projectile"), eggsSnowballsSlot)
         && reserveSlot(usedSlots, switchRod.getValue() && !offhandItems.isMode("Fishing Rod"), rodSlot)
         && reserveSlot(usedSlots, switchBlock.getValue() && !offhandItems.isMode("Block"), blockSlot);
   }

   private static boolean reserveSlot(Set<Integer> usedSlots, boolean enabled, Slider setting) {
      return !enabled || usedSlots.add(hotbarSlot(setting));
   }

   private boolean clickSlot(int slot, int button, SlotActionType action) {
      boolean silent = isSilentMode();
      if (!silent && !Southside.INSTANCE.getModuleManager().getModuleByClass(Scaffold.class).isEnabled() && !noMove.getValue()) {
         blockSprintWhileManaging = true;
      }
      if (!clickDelay.hasElapsed(delay.getValue().longValue()) && delay.getDouble() != 0.0) {
         return false;
      }
      if (silent) {
         if (lastSilentClickPlayer == mc.player && lastSilentClickAge == mc.player.age) {
            return false;
         }
         clickDelay.reset();
         clickSilentSlot(slot, button, action);
         return true;
      }
      if (!inventoryOnly.getValue() && mc.player.lastSprinting) {
         return false;
      }
      mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, button, action, mc.player);
      clickDelay.reset();
      if (!inventoryOnly.getValue()) {
         mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
      }
      return true;
   }

   private void clickSilentSlot(int slot, int button, SlotActionType action) {
      var player = mc.player;
      var network = player.networkHandler;
      int syncId = player.playerScreenHandler.syncId;
      boolean sprinting = player.isSprinting();
      boolean sneaking = player.isSneaking();
      // Reserve the tick before sending so a partial failure cannot trigger a second action in this tick.
      lastSilentClickPlayer = player;
      lastSilentClickAge = player.age;
      silentClickInProgress = true;
      try {
         if (sprinting) {
            network.sendPacket(new ClientCommandC2SPacket(player, Mode.STOP_SPRINTING));
         }
         if (sneaking) {
            network.sendPacket(new ClientCommandC2SPacket(player, Mode.RELEASE_SHIFT_KEY));
         }
         try {
            mc.interactionManager.clickSlot(syncId, slot, button, action, player);
         } finally {
            network.sendPacket(new CloseHandledScreenC2SPacket(syncId));
         }
      } finally {
         try {
            if (sneaking) {
               network.sendPacket(new ClientCommandC2SPacket(player, Mode.PRESS_SHIFT_KEY));
            }
         } finally {
            try {
               if (sprinting) {
                  network.sendPacket(new ClientCommandC2SPacket(player, Mode.START_SPRINTING));
               }
            } finally {
               silentClickInProgress = false;
            }
         }
      }
   }

   public static boolean isSilentClickInProgress() {
      return silentClickInProgress && mc.isOnThread();
   }

   private void equipArmor() {
      for (int armorSlot = 0; armorSlot < mc.player.getInventory().armor.size(); armorSlot++) {
         ItemStack worn = mc.player.getInventory().armor.get(armorSlot);
         if (!worn.isEmpty() && worn.getItem() instanceof ArmorItem) {
            EquipmentSlot equipmentSlot = Objects.requireNonNull(worn.get(DataComponentTypes.EQUIPPABLE)).slot();
            if (bestArmorScore(equipmentSlot) > ItemUtil.getArmorScore(worn)) {
               clickSlot(8 - armorSlot, 1, SlotActionType.THROW);
            }
         }
      }
      for (int slot = 0; slot < mc.player.getInventory().main.size(); slot++) {
         ItemStack candidate = mc.player.getInventory().main.get(slot);
         if (!candidate.isEmpty() && candidate.getItem() instanceof ArmorItem) {
            EquipmentSlot equipmentSlot = Objects.requireNonNull(candidate.get(DataComponentTypes.EQUIPPABLE)).slot();
            float score = ItemUtil.getArmorScore(candidate);
            if (bestArmorScore(equipmentSlot) == score && StealerItemUtil.getArmorScoreByEquipmentSlot(equipmentSlot) < score) {
               clickSlot(toScreenSlot(slot), 0, SlotActionType.QUICK_MOVE);
            }
         }
      }
   }

   private void manageOffhand() {
      if (goldenAppleMergePending) {
         if (clickSlot(45, 0, SlotActionType.PICKUP)) {
            goldenAppleMergePending = false;
         }
         return;
      }
      ItemStack offhand = mc.player.getOffHandStack();
      if (offhandItems.isMode("Golden Apple")) {
         int slot = findItem(Items.GOLDEN_APPLE);
         if (slot != -1) {
            if (offhand.isOf(Items.GOLDEN_APPLE)) {
               if (!isSilentMode() && offhand.getCount() + mc.player.getInventory().main.get(slot).getCount() <= 64
                  && clickSlot(toScreenSlot(slot), 0, SlotActionType.PICKUP)) {
                  goldenAppleMergePending = true;
               }
            } else {
               swapToOffhand(slot);
            }
         }
      } else if (offhandItems.isMode("Projectile")) {
         ItemStack best = bestStack(ItemUtil::isUsableThrowable, ItemStack::getCount);
         if (best != null && (!(offhand.isOf(Items.EGG) || offhand.isOf(Items.SNOWBALL)) || offhand.getCount() < best.getCount())) {
            swapToOffhand(findStack(best));
         }
      } else if (offhandItems.isMode("Fishing Rod")) {
         int slot = findItem(Items.FISHING_ROD);
         if (slot != -1 && !offhand.isOf(Items.FISHING_ROD)) {
            swapToOffhand(slot);
         }
      } else if (offhandItems.isMode("Block")) {
         ItemStack best = bestStack(ItemUtil::isValidPlacementBlock, ItemStack::getCount);
         if (best != null && (isRejectedBlock(offhand) || offhand.getCount() < best.getCount())) {
            swapToOffhand(findStack(best));
         }
      }
   }

   private void sortHotbar() {
      if (switchGoldenApple.getValue() && !offhandItems.isMode("Golden Apple")) {
         moveItemToSlot(hotbarSlot(goldenAppleSlot), Items.GOLDEN_APPLE);
      }
      if (switchBlock.getValue()) {
         int slot = hotbarSlot(blockSlot);
         ItemStack current = mc.player.getInventory().main.get(slot);
         ItemStack best = bestStack(ItemUtil::isValidPlacementBlock, ItemStack::getCount);
         if (best != null && (best.getCount() > current.getCount() || isRejectedBlock(current)) && !offhandItems.isMode("Block")) {
            swapItemIntoSlot(slot, best);
         }
         if (inventoryStacks().filter(ItemUtil::isValidScaffoldBlock).mapToInt(ItemStack::getCount).sum() > maxBlockSize.getValue().intValue()) {
            dropItem(inventoryStacks().filter(ItemUtil::isValidPlacementBlock).min(Comparator.comparingInt(ItemStack::getCount)).orElse(null));
         }
      }
      if (switchSword.getValue()) {
         sortWeapon();
      }
      if (switchPickaxe.getValue()) {
         sortMiningTool(pickaxeSlot, ItemUtil::isUsablePickaxe, ItemUtil::getToolMiningScore, item -> item instanceof PickaxeItem);
      }
      if (switchAxe.getValue()) {
         sortMiningTool(axeSlot, ItemUtil::isUsableAxe, ItemUtil::getToolMiningScore, item -> item instanceof AxeItem);
      }
      if (switchRod.getValue() && !offhandItems.isMode("Fishing Rod")) {
         int slot = hotbarSlot(rodSlot);
         ItemStack rod = inventoryStacks().filter(ItemUtil::isUsableFishingRod).findAny().orElse(null);
         if (!(mc.player.getInventory().main.get(slot).getItem() instanceof FishingRodItem)) {
            swapItemIntoSlot(slot, rod);
         }
      }
      if (switchBowOrCrossbow.getValue()) {
         sortBow();
         if (itemCount(Items.ARROW) > maxArrowSize.getValue().intValue()) {
            dropItem(inventoryStacks().filter(ItemUtil::isUsableArrow).min(Comparator.comparingInt(ItemStack::getCount)).orElse(null));
         }
      }
      if (switchEnderPearl.getValue()) {
         moveItemToSlot(hotbarSlot(enderPearlSlot), Items.ENDER_PEARL);
      }
      if (switchWaterBucket.getValue()) {
         moveItemToSlot(hotbarSlot(waterBucketSlot), Items.WATER_BUCKET);
      }
      if (switchFireball.getValue()) {
         moveItemToSlot(hotbarSlot(fireballSlot), Items.FIRE_CHARGE);
      }
      if (keepEggsSnowballs.getValue()) {
         if (itemCount(Items.EGG) + itemCount(Items.SNOWBALL) > maxEggsSnowballsSize.getValue().intValue()) {
            dropItem(inventoryStacks().filter(ItemUtil::isThrowableItem).min(Comparator.comparingInt(ItemStack::getCount)).orElse(null));
         }
         if (switchEggsSnowballs.getValue() && !offhandItems.isMode("Projectile")) {
            int slot = hotbarSlot(eggsSnowballsSlot);
            if (itemCount(Items.EGG) > 0) {
               moveItemToSlot(slot, Items.EGG);
            } else if (itemCount(Items.SNOWBALL) > 0) {
               moveItemToSlot(slot, Items.SNOWBALL);
            }
         }
      }
   }

   private void sortWeapon() {
      int slot = hotbarSlot(swordSlot);
      ItemStack current = mc.player.getInventory().main.get(slot);
      ItemStack best = bestStack(ItemUtil::isSword, ItemUtil::getSwordAttackScore);
      ItemStack axe = bestStack(ItemUtil::isUsableSharpnessAxe, ItemUtil::getSharpnessAxeAttackScore);
      if (weaponScore(axe) > weaponScore(best)) {
         best = axe;
      }
      if (best != null && weaponScore(best) > weaponScore(current)) {
         swapItemIntoSlot(slot, best);
      }
   }

   private void sortMiningTool(Slider setting, Predicate<ItemStack> filter, ToIntFunction<ItemStack> score, Predicate<Item> matchesToolType) {
      int slot = hotbarSlot(setting);
      ItemStack best = bestStack(filter, score);
      ItemStack current = mc.player.getInventory().main.get(slot);
      if (best != null && matchesToolType.test(best.getItem())
         && (ItemUtil.getToolMiningSpeed(best) > ItemUtil.getToolMiningSpeed(current) || !matchesToolType.test(current.getItem()))) {
         swapItemIntoSlot(slot, best);
      }
   }

   private void sortBow() {
      BowChoice choice;
      if (bowPriority.isMode("Crossbow")) {
         choice = findCrossbow();
      } else if (bowPriority.isMode("Power Bow")) {
         choice = findPowerBow();
      } else {
         choice = findPunchBow();
      }
      if (choice.stack == null) {
         choice = findCrossbow();
      }
      if (choice.stack == null) {
         choice = findPowerBow();
      }
      if (choice.stack == null) {
         choice = findPunchBow();
      }
      int slot = hotbarSlot(bowSlot);
      ItemStack current = mc.player.getInventory().main.get(slot);
      if (choice.stack != null && choice.score.apply(choice.stack) > choice.score.apply(current)) {
         swapItemIntoSlot(slot, choice.stack);
      }
   }

   private static BowChoice findCrossbow() {
      return new BowChoice(bestStack(ItemUtil::isUsableCrossbow, ItemUtil::getCrossbowScoreInt), ItemUtil::getCrossbowScore);
   }

   private static BowChoice findPowerBow() {
      return new BowChoice(bestStack(ItemUtil::isUsableBow, ItemUtil::getBowPowerScoreInt), ItemUtil::getBowPowerScore);
   }

   private static BowChoice findPunchBow() {
      return new BowChoice(bestStack(ItemUtil::isUsableBow, ItemUtil::getBowPunchScoreInt), ItemUtil::getBowPunchScore);
   }

   private void discardUnwantedItems() {
      List<Integer> slots = new ArrayList<>();
      for (int slot = 0; slot < mc.player.getInventory().main.size(); slot++) {
         slots.add(slot);
      }
      Collections.shuffle(slots);
      for (int slot : slots) {
         ItemStack stack = mc.player.getInventory().main.get(slot);
         if (!stack.isEmpty() && !shouldKeepItem(stack)) {
            dropItem(stack);
         }
      }
   }

   private void swapToOffhand(int inventorySlot) {
      if (inventorySlot != -1) {
         clickSlot(toScreenSlot(inventorySlot), 40, SlotActionType.SWAP);
      }
   }

   private void moveItemToSlot(int targetSlot, Item item) {
      ItemStack current = mc.player.getInventory().main.get(targetSlot);
      if (!canMoveInventoryStack(current)) {
         return;
      }
      int sourceSlot = findItem(item);
      if (sourceSlot != -1) {
         ItemStack candidate = mc.player.getInventory().main.get(sourceSlot);
         if (current.getItem() != item || current.getCount() < candidate.getCount()) {
            clickSlot(toScreenSlot(sourceSlot), targetSlot, SlotActionType.SWAP);
         }
      }
   }

   private void swapItemIntoSlot(int targetSlot, ItemStack stack) {
      ItemStack current = mc.player.getInventory().main.get(targetSlot);
      if (canMoveInventoryStack(current) && stack != current) {
         int sourceSlot = findStack(stack);
         if (sourceSlot != -1) {
            clickSlot(toScreenSlot(sourceSlot), targetSlot, SlotActionType.SWAP);
         }
      }
   }

   private void dropItem(ItemStack stack) {
      if (stack != null && canMoveInventoryStack(stack)) {
         int slot = findStack(stack);
         if (slot != -1) {
            clickSlot(toScreenSlot(slot), 1, SlotActionType.THROW);
         }
      }
   }

   public static boolean shouldKeepItem(ItemStack stack) {
      Item item = stack.getItem();
      if (stack.isEmpty() || item == Items.BOOK || item == Items.BOOKSHELF || item == Items.WRITABLE_BOOK) {
         return false;
      }
      if (StealerItemUtil.isValuableSpecialItem(stack)) {
         return true;
      }
      if (stack.getName().getString().contains("点击使用")) {
         return false;
      }
      if (item instanceof ArmorItem) {
         EquipmentSlot slot = Objects.requireNonNull(stack.get(DataComponentTypes.EQUIPPABLE)).slot();
         float score = ItemUtil.getArmorScore(stack);
         if (StealerItemUtil.getArmorScoreByEquipmentSlot(slot) >= score) {
            return false;
         }
         return !(score < bestArmorScore(slot));
      }
      if (item instanceof SwordItem) {
         return bestStack(ItemUtil::isSword, ItemUtil::getSwordAttackScore) == stack;
      }
      if (item instanceof PickaxeItem) {
         return bestStack(ItemUtil::isUsablePickaxe, ItemUtil::getToolMiningScore) == stack;
      }
      if (item instanceof AxeItem && !ItemUtil.isSharpness8To49Axe(stack)) {
         return bestStack(ItemUtil::isUsableAxe, ItemUtil::getToolMiningScore) == stack;
      }
      if (item instanceof ShovelItem) {
         return bestStack(ItemUtil::isUsableShovel, ItemUtil::getToolMiningScore) == stack;
      }
      if (item instanceof HoeItem) {
         return false;
      }
      if (item instanceof CrossbowItem) {
         return bestStack(ItemUtil::isUsableCrossbow, ItemUtil::getCrossbowScoreInt) == stack;
      }
      if (item instanceof BowItem) {
         return shouldKeepBow(stack);
      }
      if (item == Items.WATER_BUCKET && itemCount(item) > maxWaterBucketCount.getValue().intValue()
         || item == Items.LAVA_BUCKET && itemCount(item) > maxLavaBucketCount.getValue().intValue()
         || item == Items.COBWEB && itemCount(item) > maxCobwebCount.getValue().intValue()
         || item instanceof FishingRodItem && itemCount(Items.FISHING_ROD) > 1) {
         return false;
      }
      if ((item == Items.SNOWBALL || item == Items.EGG) && !keepEggsSnowballs.getValue()) {
         return false;
      }
      if (item == Items.TNT) {
         return true;
      }
      if (item instanceof BlockItem block && (block.getBlock() instanceof SlabBlock || block.getBlock() instanceof FlowerBlock
         || block.getBlock() instanceof PressurePlateBlock || block.getBlock() instanceof StairsBlock)) {
         return false;
      }
      return !(item == Items.PRISMARINE_SHARD || item == Items.GRAVEL || item == Items.FLINT
         || item instanceof WrittenBookItem || item instanceof WritableBookItem
         || item instanceof ExperienceBottleItem || item instanceof FireworkRocketItem
         || item == Items.CHEST || item == Items.ANVIL || item == Items.ENCHANTING_TABLE || item == Items.COBWEB
         || item == Items.WHEAT_SEEDS || item == Items.BEETROOT_SEEDS || item == Items.MELON_SEEDS
         || item == Items.PUMPKIN_SEEDS || item == Items.TORCHFLOWER_SEEDS || item == Items.FLINT_AND_STEEL);
   }

   private static boolean shouldKeepBow(ItemStack stack) {
      if (canMoveInventoryStack(stack)) {
         if (ItemUtil.getBowPunchScore(stack) > 10.0F
            && bestStack(ItemUtil::isUsableBow, ItemUtil::getBowPunchScoreInt) == stack) {
            return true;
         }
         if (ItemUtil.getBowPowerScore(stack) > 10.0F
            && bestStack(ItemUtil::isUsableBow, ItemUtil::getBowPowerScoreInt) == stack) {
            return true;
         }
         if (ItemUtil.getBowFlameScore(stack) > 10.0F
            && bestStack(ItemUtil::isUsableBow, ItemUtil::getBowFlameScoreInt) == stack) {
            return true;
         }
      }
      return itemCount(Items.BOW) <= 1;
   }

   private static Stream<ItemStack> inventoryStacks() {
      return Stream.concat(mc.player.getInventory().main.stream(), mc.player.getInventory().armor.stream());
   }

   private static ItemStack bestStack(Predicate<ItemStack> filter, ToIntFunction<ItemStack> score) {
      return inventoryStacks().filter(filter).max(Comparator.comparingInt(score)).orElse(null);
   }

   private static float bestArmorScore(EquipmentSlot slot) {
      return inventoryStacks().filter(stack -> ItemUtil.isArmorForSlot(slot, stack)).map(ItemUtil::getArmorScore).max(Float::compareTo).orElse(0.0F);
   }

   private static int itemCount(Item item) {
      return inventoryStacks().filter(stack -> stack.getItem() == item).mapToInt(ItemStack::getCount).sum();
   }

   private static boolean canMoveInventoryStack(ItemStack stack) {
      if (stack.isEmpty()) {
         return true;
      }
      if (stack.getItem() instanceof PlayerHeadItem) {
         return false;
      }
      String name = stack.getName().getString();
      return !name.contains("Click") && !name.contains("Right") && !name.contains("点击") && !name.contains("Teleport")
         && !name.contains("使用") && !name.contains("传送") && !name.contains("再来");
   }

   private static boolean isRejectedBlock(ItemStack stack) {
      return stack != null && !stack.isEmpty() && stack.getItem() instanceof BlockItem block
         && (!block.getBlock().getDefaultState().isFullCube(mc.world != null ? mc.world : EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            || Scaffold.invalidBlocks.contains(block.getBlock()));
   }

   private static float weaponScore(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return 0.0F;
      }
      float score = 0.0F;
      if (stack.getItem() instanceof SwordItem || ItemUtil.isSharpness8To49Axe(stack)) {
         double baseDamage = mc.player.getAttributes().hasAttribute(EntityAttributes.ATTACK_DAMAGE)
            ? mc.player.getAttributeBaseValue(EntityAttributes.ATTACK_DAMAGE) : 0.0;
         score += (float)stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT)
            .applyOperations(baseDamage, EquipmentSlot.MAINHAND);
      }
      int sharpness = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
      if (sharpness > 0) {
         score += 1.25F * sharpness;
      }
      return score;
   }

   private static int hotbarSlot(Slider setting) {
      return (int)(setting.getValue().floatValue() - 1.0F);
   }

   private static int toScreenSlot(int inventorySlot) {
      return inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
   }

   private static int findItem(Item item) {
      return InventoryItemSearch.findSlotWithItem(0, mc.player.getInventory().main.size(), item);
   }

   private static int findStack(ItemStack stack) {
      if (stack != null) {
         for (int slot = 0; slot < mc.player.getInventory().main.size(); slot++) {
            if (mc.player.getInventory().main.get(slot) == stack) {
               return slot;
            }
         }
      }
      return -1;
   }

   public static boolean isClickDelayActive() {
      return !clickDelay.hasElapsed(200L);
   }

   public static boolean isKeepEggsSnowballsEnabled() {
      return keepEggsSnowballs.getValue();
   }

   public static int getMaxBlockSize() {
      return maxBlockSize.getValue().intValue();
   }

   public static int getMaxArrowSize() {
      return maxArrowSize.getValue().intValue();
   }

   public static int getMaxWaterBucketCount() {
      return maxWaterBucketCount.getValue().intValue();
   }

   public static int getMaxLavaBucketCount() {
      return maxLavaBucketCount.getValue().intValue();
   }

   public static int getMaxCobwebCount() {
      return maxCobwebCount.getValue().intValue();
   }

   public static int getMaxEggsSnowballsSize() {
      return maxEggsSnowballsSize.getValue().intValue();
   }

   private record BowChoice(ItemStack stack, Function<ItemStack, Float> score) {}
}

