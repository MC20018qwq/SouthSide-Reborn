package dev.southside.module.impl.misc;

import dev.southside.event.Stage;
import dev.southside.event.events.TickEvent;
import dev.southside.manager.ServerPacketManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.player.InvManager;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.types.Rotation;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AutoGApple extends Module {
    public static boolean appleUsed;

    private boolean awaitingAppleSwap;
    private boolean pendingOffhandSwap;

    public AutoGApple() {
        super(Category.Misc, "AutoGApple", "Retard");
    }

    @Override
    public void onEnable() {
        pendingOffhandSwap = true;
        appleUsed = false;
        awaitingAppleSwap = false;
    }

    @Override
    public void onDisable() {
        appleUsed = false;
        awaitingAppleSwap = false;
        pendingOffhandSwap = false;
    }

    private static PlayerInteractItemC2SPacket createUseItemPacket(int sequence) {
        Rotation rotation = RotationUtils.getRotationSafely();
        return new PlayerInteractItemC2SPacket(Hand.OFF_HAND, sequence, rotation.yaw, rotation.pitch);
    }

    private static void swapHands() {
        PacketUtils.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.getState() != Stage.PRE || mc.player == null || mc.interactionManager == null) {
            return;
        }
        if (pendingOffhandSwap) {
            pendingOffhandSwap = false;
            swapHands();
            ChatUtils.info("1swap");
            awaitingAppleSwap = true;
        }
        if (awaitingAppleSwap && mc.player.getMainHandStack().isOf(Items.GOLDEN_APPLE)) {
            awaitingAppleSwap = false;
            ServerPacketManager.setup();
            swapHands();
            ChatUtils.info("2swap");
            appleUsed = true;
            PacketUtils.sendSequencedPacket(AutoGApple::createUseItemPacket);
            KillAura.attackTimer.reset();
        }
        if (appleUsed) {
            InvManager.clickDelay.reset();
        }
    }
}
