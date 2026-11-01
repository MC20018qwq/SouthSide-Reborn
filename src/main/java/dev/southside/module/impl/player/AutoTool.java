package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.Stage;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.UpdateHeldItemEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.AttackCounter;
import dev.southside.utils.EnchantmentUtil;
import dev.southside.utils.ItemUtil;
import dev.southside.utils.network.PacketUtils;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;

public class AutoTool extends Module {
   public final Switch autoWeapon = new Switch("AutoWeapon", false);
   public final Switch shieldBreak = new Switch("ShieldBreak", false);
   public final Switch maceOnFall = new Switch("Mace on Fall", true);
   public final Slider maceFallDistance = new Slider("Mace Fall Distance", 4, 2, 10, 1);
   public final Switch checkGoldenAxe = new Switch("Check Golden Axe", true);
   public final Switch spoofItem = new Switch("Spoof Item", true);
   public final Slider returnDelay = new Slider("Return Delay", 2, 0, 10, 1);

   private int previousSlot = -1;
   private int currentToolSlot = -1;
   private int returnDelayTicks;
   private boolean shieldBreakPerformed;
   private boolean shieldBreakPacketSent;
   private boolean miningToolSwitched;

   public AutoTool() {
      super(Category.Player, "AutoTool", "自动打胶");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      hideIf(maceOnFall.getLabel(), () -> !autoWeapon.getValue());
      hideIf(maceFallDistance.getLabel(), () -> !autoWeapon.getValue() || !maceOnFall.getValue());
   }

   public void switchAutoWeapon() {
      if (!autoWeapon.getValue() || mc.player == null || shouldKeepHeldItem(mc.player.getMainHandStack())) {
         return;
      }
      if (maceOnFall.getValue() && mc.player.fallDistance > maceFallDistance.getValue().floatValue()) {
         int maceSlot = findMaceSlot();
         if (maceSlot != -1) {
            mc.player.getInventory().selectedSlot = maceSlot;
            return;
         }
      }
      int weaponSlot = findBestWeaponSlot();
      if (weaponSlot != -1) {
         mc.player.getInventory().selectedSlot = weaponSlot;
      }
   }

   private int findMaceSlot() {
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (!stack.isEmpty() && stack.getItem() instanceof MaceItem) {
            return slot;
         }
      }
      return -1;
   }

   private int findBestWeaponSlot() {
      int bestSlot = -1;
      float bestScore = -1.0F;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (stack.isEmpty()) {
            continue;
         }
         float score;
         if (stack.getItem() instanceof SwordItem) {
            score = ItemUtil.getSwordAttackDamage(stack);
         } else if (stack.getItem() instanceof AxeItem && !isOneHitItem(stack) && ItemUtil.isSharpness8To49Axe(stack)) {
            score = getAxeDamage(stack);
         } else {
            continue;
         }
         if (score > bestScore) {
            bestScore = score;
            bestSlot = slot;
         }
      }
      return bestSlot;
   }

   private int findBestAxeSlot() {
      int bestSlot = -1;
      float bestScore = 0.0F;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (stack.getItem() instanceof AxeItem) {
            float score = getAxeDamage(stack);
            if (!(bestScore > score)) {
               bestScore = score;
               bestSlot = slot;
            }
         }
      }
      return bestSlot;
   }

   private float getAxeDamage(ItemStack stack) {
      float damage = 0.0F;
      if (ItemUtil.isSharpness8To49Axe(stack)) {
         double baseDamage = mc.player.getAttributes().hasAttribute(EntityAttributes.ATTACK_DAMAGE)
            ? mc.player.getAttributeBaseValue(EntityAttributes.ATTACK_DAMAGE) : 0.0;
         damage = (float)stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT)
            .applyOperations(baseDamage, EquipmentSlot.MAINHAND);
      }
      int sharpness = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
      return sharpness > 0 ? damage + 1.25F * sharpness : damage;
   }

   private int findBestToolSlot(BlockState blockState) {
      int bestSlot = -1;
      float bestSpeed = 1.0F;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (stack.isEmpty() || checkGoldenAxe.getValue() && isOneHitItem(stack)) {
            continue;
         }
         float speed = stack.getMiningSpeedMultiplier(blockState);
         if (speed > bestSpeed) {
            bestSpeed = speed;
            bestSlot = slot;
         }
      }
      return bestSlot;
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (mc.player == null || mc.world == null) {
         return;
      }
      if (shieldBreak.getValue() && shieldBreakPerformed && shieldBreakPacketSent) {
         restorePreviousSlot();
         previousSlot = -1;
         shieldBreakPerformed = false;
         shieldBreakPacketSent = false;
      }
      if (mc.interactionManager != null && mc.interactionManager.isBreakingBlock()) {
         if (!(mc.crosshairTarget instanceof BlockHitResult hit)) {
            return;
         }
         if (!miningToolSwitched) {
            previousSlot = mc.player.getInventory().selectedSlot;
            miningToolSwitched = true;
            returnDelayTicks = 0;
         }
         int toolSlot = findBestToolSlot(mc.world.getBlockState(hit.getBlockPos()));
         if (toolSlot != -1 && toolSlot != currentToolSlot) {
            currentToolSlot = toolSlot;
            mc.player.getInventory().selectedSlot = toolSlot;
         }
      } else if (miningToolSwitched && ++returnDelayTicks >= returnDelay.getValue().intValue()) {
         restorePreviousSlot();
         previousSlot = -1;
         currentToolSlot = -1;
         returnDelayTicks = 0;
         miningToolSwitched = false;
      }
   }

   private void restorePreviousSlot() {
      if (previousSlot != -1) {
         mc.player.getInventory().selectedSlot = previousSlot;
      }
   }

   @EventHandler
   public void onAttackEntity(AttackEntityEvent event) {
      if (mc.player == null || mc.interactionManager == null || event.phase != Stage.PRE) {
         return;
      }
      if (shieldBreak.getValue()) {
         int axeSlot = findBestAxeSlot();
         if (event.entity instanceof PlayerEntity target && isShieldBlocking(target) && axeSlot != -1) {
            currentToolSlot = axeSlot;
         }
         if (currentToolSlot != -1 && currentToolSlot == axeSlot) {
            previousSlot = mc.player.getInventory().selectedSlot;
            mc.player.getInventory().selectedSlot = currentToolSlot;
         }
         if (axeSlot != -1 && mc.player.getMainHandStack() == mc.player.getInventory().getStack(axeSlot)) {
            event.setCancelled(true);
            if (!performShieldBreak(event)) {
               return;
            }
         }
      }
      if (event.entity instanceof PlayerEntity) {
         switchAutoWeapon();
      }
   }

   private boolean performShieldBreak(AttackEntityEvent event) {
      for (int attack = 0; attack < 2; attack++) {
         if (mc.attackCooldown > 0) {
            return false;
         }
         if (mc.crosshairTarget == null) {
            if (mc.interactionManager.hasLimitedAttackSpeed()) {
               mc.attackCooldown = 10;
            }
            return false;
         }
         mc.interactionManager.syncSelectedSlot();
         PacketUtils.sendPacket(PlayerInteractEntityC2SPacket.attack(event.entity, mc.player.isSneaking()));
         mc.player.attack(event.entity);
         mc.player.resetLastAttackedTicks();
         mc.player.swingHand(Hand.MAIN_HAND);
         AttackCounter.instance.recordAttack();
         shieldBreakPerformed = true;
      }
      return true;
   }

   @EventHandler
   public void onUpdateHeldItem(UpdateHeldItemEvent event) {
      if (mc.player != null && spoofItem.getValue() && event.getHand() == Hand.MAIN_HAND
         && miningToolSwitched && previousSlot != -1) {
         ItemStack stack = mc.player.getInventory().getStack(previousSlot);
         if (!stack.isEmpty()) {
            event.setItemStack(stack);
         }
      }
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (mc.player != null && shieldBreak.getValue()
         && event.getPacket() instanceof PlayerInteractEntityC2SPacket packet && packet.type.getType() == InteractType.ATTACK) {
         int axeSlot = findBestAxeSlot();
         if (axeSlot != -1 && mc.player.getMainHandStack() == mc.player.getInventory().getStack(axeSlot)) {
            shieldBreakPacketSent = true;
         }
      }
   }

   private static boolean isShieldBlocking(PlayerEntity player) {
      return player.isBlocking()
         && (player.getMainHandStack().getItem() instanceof ShieldItem || player.getOffHandStack().getItem() instanceof ShieldItem);
   }

   private static boolean isOneHitItem(ItemStack stack) {
      return !stack.isEmpty() && (stack.getName().getString().contains("一刀")
         || stack.getComponents() != null && stack.getComponents().toString().contains("一刀")
         || stack.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack) > 100);
   }

   private static boolean shouldKeepHeldItem(ItemStack stack) {
      return !stack.isEmpty() && (stack.getItem() == Items.END_CRYSTAL
         || stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE || isOneHitItem(stack)
         || stack.getItem() == Items.SLIME_BALL && !stack.contains(DataComponentTypes.CUSTOM_NAME));
   }
}
