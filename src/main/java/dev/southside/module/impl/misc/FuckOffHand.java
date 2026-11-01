package dev.southside.module.impl.misc;

import dev.southside.event.Stage;
import dev.southside.event.events.InteractItemEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.network.PacketUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class FuckOffHand extends Module {
    private boolean pendingSwapBack;

    public FuckOffHand() {
        super(Category.Misc, "FuckOffHand");
    }

    private static boolean isThrowableProjectile(ItemStack stack) {
        return stack != null && (stack.isOf(Items.SNOWBALL) || stack.isOf(Items.EGG));
    }

    @EventHandler
    public void onInteractItem(InteractItemEvent event) {
        if (mc.player == null || mc.interactionManager == null || mc.crosshairTarget == null
                || mc.crosshairTarget.getType() != HitResult.Type.MISS
                || !isThrowableProjectile(mc.player.getOffHandStack())
                || event.getItemStack().isOf(Items.FIRE_CHARGE)) {
            return;
        }

        if (event.getHand() == Hand.MAIN_HAND && !isThrowableProjectile(event.getItemStack())) {
            if (!(event.getItemStack().copy().getItem().use(mc.world, mc.player, Hand.MAIN_HAND) instanceof Success)) {
                event.cancel();
            }
            return;
        }
        if (event.getHand() == Hand.OFF_HAND && isThrowableProjectile(event.getItemStack())) {
            event.cancel();
            useOffhandProjectile();
        }
        pendingSwapBack = true;
    }

    private void useOffhandProjectile() {
        sendSwapHands();
        ItemStack mainHand = mc.player.getMainHandStack().copy();
        mc.player.setStackInHand(Hand.MAIN_HAND, mc.player.getOffHandStack());
        mc.player.setStackInHand(Hand.OFF_HAND, mainHand);
        if (mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND) instanceof Success success) {
            if (success.swingSource() == SwingSource.CLIENT) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }
            mc.gameRenderer.firstPersonRenderer.resetEquipProgress(Hand.MAIN_HAND);
        }
    }

    private static void sendSwapHands() {
        PacketUtils.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.getState() != Stage.PRE || !pendingSwapBack) {
            return;
        }
        pendingSwapBack = false;
        if (mc.player != null && !isThrowableProjectile(mc.player.getOffHandStack())) {
            sendSwapHands();
        }
    }
}
