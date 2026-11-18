package dev.southside.module.impl.movement;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.event.PacketDirection;
import dev.southside.event.Stage;
import dev.southside.event.events.InteractItemEvent;
import dev.southside.event.events.ItemUseEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.PlayerSlowdownEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.UpdateFoVEvent;
import dev.southside.manager.PacketOrderManager;
import dev.southside.manager.ServerPacketManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.ItemUseUtil;
import dev.southside.utils.misc.BlinkUtils;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.player.PlayerUtils;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class NoSlow extends Module {
   public static boolean holding;
   public final Switch old = new Switch("Old", false);
   public final Switch bowNoSlow = new Switch("BowNoSlow", true);
   public final Switch useBlink = new Switch("Use Blink", true);
   private boolean flushPending;
   private boolean skipNext;
   private boolean swapPending;
   private int lagTicks;
   private boolean bypassPrimed;
   private boolean holdingPackets;

   public NoSlow() {
      super(Category.Movement, "NoSlow", "666这个入开挂了，使用不减速。。");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      addDependency(useBlink.getLabel(), old.getLabel());
      hideIf(bowNoSlow.getLabel(), old::getValue);
      addListener(old.getLabel(), this::resetState);
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (old.getValue() || mc.player == null || skipNext || event.getDirection() != PacketDirection.SEND) {
         return;
      }
      if (event.getPacket() instanceof PlayerActionC2SPacket action
         && action.getAction() == Action.RELEASE_USE_ITEM && holding) {
         flushPending = true;
      } else if (event.getPacket() instanceof PlayerInteractItemC2SPacket interact) {
         ItemStack stack = mc.player.getStackInHand(interact.getHand());
         if (ItemUseUtil.isChargedCrossbow(stack) || isStewFood(stack)) {
            return;
         }
         UseAction useAction = stack.getUseAction();
         if (!shouldApplyNoSlow(useAction)) {
            return;
         }
         holding = true;
         if (!ItemUseUtil.hasUsableBothHands() && (useAction == UseAction.EAT || useAction == UseAction.DRINK)) {
            event.setCancelled(true);
            swapHands();
            swapPending = true;
            Hand useHand = interact.getHand() == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
            // This replaces the cancelled interaction, so retain its allocated sequence and rotation.
            PacketUtils.sendPacketNoEvent(new PlayerInteractItemC2SPacket(
               useHand, interact.getSequence(), interact.getYaw(), interact.getPitch()
            ));
         }
         ServerPacketManager.setup();
      }
   }

   @EventHandler
   public void onItemUse(ItemUseEvent event) {
      if (!old.getValue() && mc.crosshairTarget != null && mc.crosshairTarget.getType() != Type.MISS) {
         skipNext = true;
      }
   }

   @EventHandler
   public void onSlowdown(PlayerSlowdownEvent event) {
      if (mc.player == null) {
         return;
      }
      if (!old.getValue()) {
         if (holding && !skipNext && !isStewFood(mc.player.getActiveItem())
            && shouldApplyNoSlow(mc.player.getActiveItem().getUseAction())) {
            event.setCancelled(true);
            mc.player.setSprinting(true);
         }
         return;
      }
      if (mc.player.getItemUseTime() % 3 == 0 || isUsingBow()) {
         bypassPrimed = false;
      } else if (!bypassPrimed) {
         bypassPrimed = true;
      } else {
         event.setCancelled(true);
         mc.player.setSprinting(true);
      }
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (old.getValue() || mc.player == null || event.getState() == Stage.POST) {
         return;
      }
      skipNext = false;
      if (flushPending) {
         flushQueuedPackets();
         flushPending = false;
      }
      int holdLimit = ItemUseUtil.isRangedUseAction(mc.player.getActiveItem().getUseAction()) ? 35 : 32;
      if (holding && ServerPacketManager.deSyncing && ServerPacketManager.deSyncTick >= holdLimit) {
         flushPending = true;
         mc.options.useKey.setPressed(false);
      }
      if (swapPending && !holding && !mc.player.isUsingItem() && !ServerPacketManager.deSyncing) {
         restoreHands();
      }
   }

   @EventHandler
   public void onInteractItem(InteractItemEvent event) {
      if (old.getValue() || mc.player == null || mc.world == null || event.getHand() != Hand.MAIN_HAND
         || isConsumableStack(event.getItemStack()) || !isConsumableStack(mc.player.getOffHandStack())) {
         return;
      }
      if (event.getItemStack().isOf(Items.FIRE_CHARGE)) {
         skipNext = true;
         return;
      }
      ActionResult result = event.getItemStack().copy().getItem().use(mc.world, mc.player, Hand.MAIN_HAND);
      if (result instanceof ActionResult.Success) {
         skipNext = true;
      } else {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onUpdate(RotationEvent event) {
      if (!old.getValue()) {
         if (holding && Southside.INSTANCE.getModuleManager().getModuleByClass(Scaffold.class).isEnabled()) {
            ServerPacketManager.reset();
            holding = false;
         }
         return;
      }
      if (mc.player == null || mc.world == null || !useBlink.getValue()) {
         releasePackets();
         return;
      }
      if (holdingPackets && !BlinkUtils.blinking) {
         holdingPackets = false;
         lagTicks = 0;
      }
      if (holdingPackets) {
         lagTicks++;
      }
      if (mc.player.getItemUseTime() > 16 && !isUsingBow() && BlinkUtils.startLag()) {
         holdingPackets = true;
         lagTicks = mc.player.getItemUseTime();
         mc.options.useKey.setPressed(false);
      }
      if (holdingPackets && lagTicks >= 32) {
         releasePackets();
      }
   }

   @EventHandler
   public void onFov(UpdateFoVEvent event) {
      if (old.getValue() && mc.player != null && PlayerUtils.isMoving() && mc.player.isUsingItem()) {
         event.setFovMultiplier(1.0F);
      }
   }

   @Override
   public void onDisable() {
      resetState();
   }

   private void resetState() {
      releasePackets();
      bypassPrimed = false;
      if (holding || swapPending) {
         flushQueuedPackets();
      }
      skipNext = false;
      flushPending = false;
   }

   private void flushQueuedPackets() {
      ServerPacketManager.reset();
      restoreHands();
      holding = false;
   }

   private void restoreHands() {
      if (swapPending) {
         swapHands();
         swapPending = false;
      }
   }

   private void swapHands() {
      PacketUtils.sendPacketNoEvent(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
      PacketOrderManager.swap = true;
   }

   private boolean shouldApplyNoSlow(UseAction action) {
      return switch (action) {
         case EAT, DRINK, SPEAR -> true;
         case BOW, CROSSBOW -> bowNoSlow.getValue();
         default -> false;
      };
   }

   private static boolean isConsumableStack(ItemStack stack) {
      return switch (stack.getUseAction()) {
         case EAT, DRINK, SPEAR, BOW, CROSSBOW -> true;
         default -> false;
      };
   }

   private static boolean isStewFood(ItemStack stack) {
      return stack.isOf(Items.MUSHROOM_STEW) || stack.isOf(Items.RABBIT_STEW)
         || stack.isOf(Items.BEETROOT_SOUP) || stack.isOf(Items.SUSPICIOUS_STEW);
   }

   private boolean isUsingBow() {
      return mc.player.getActiveItem().getItem() instanceof BowItem
         || mc.player.getActiveItem().getItem() instanceof CrossbowItem;
   }

   private void releasePackets() {
      if (holdingPackets) {
         BlinkUtils.reset();
         holdingPackets = false;
      }
      lagTicks = 0;
   }
}
