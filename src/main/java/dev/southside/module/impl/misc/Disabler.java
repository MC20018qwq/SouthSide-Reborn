package dev.southside.module.impl.misc;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.manager.ServerPacketManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.GrimFly;
import dev.southside.module.impl.player.NoFall;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.math.DeltaThreshold;
import dev.southside.utils.math.RandomUtils;
import dev.southside.utils.network.PacketUtils;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.entity.player.PlayerPosition;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.SlotChangedStateC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.Vec3d;

public class Disabler extends Module {
    public final Switch badPacketsA = new Switch("BadPackets A", true);
    public final Switch badPacketsB = new Switch("BadPackets B", true);
    public final Switch badPacketsD = new Switch("BadPackets D", true);
    public final Switch badPacketsF = new Switch("BadPackets F", true);
    public final Switch badPacketsP = new Switch("BadPackets P", true);
    public final Switch badPacketsW = new Switch("BadPackets W", true);
    public final Switch badPacketsX = new Switch("BadPackets X", true);
    public final Switch badPacketsY = new Switch("BadPackets Y", true);
    public final Switch inventory = new Switch("Inventory", false);
    public final Switch aimDuplicateLook = new Switch("AimDuplicateLook", true);
    public final Switch fastSwitch = new Switch("FastSwitch", false);
    public final Switch aimStep = new Switch("AimStep", true);
    public final Switch equalRotation = new Switch("equalRotation", true);
    public static final Switch grimPost = new Switch("GrimPost", true);
    public final Switch showLogging = new Switch("ShowLogging", true);
    public final Switch loggingLag = new Switch("LoggingLag", false);

    private static final List<Packet<?>> bufferedPackets = new CopyOnWriteArrayList<>();
    private static boolean inboundDelayActive;
    private static boolean rotationAdjustmentsSuppressed;
    private static boolean sprintingStarted;
    private static float lastSentYaw;
    private boolean sprintCommandSeen;
    private int previousSelectedSlot;
    private int lastSelectedSlot;
    private float lastYaw;
    private float lastPitch;

    public Disabler() {
        super(Category.Misc, "Disabler", "ABCDEFG");
    }

    public static float wrapAngleTo(float angle, float reference) {
        while (angle - reference > 180.0F) {
            angle -= 360.0F;
        }
        while (angle - reference < -180.0F) {
            angle += 360.0F;
        }
        return angle;
    }

    public static void setRotationAdjustmentsSuppressed(boolean suppressed) {
        rotationAdjustmentsSuppressed = suppressed;
    }

    public static boolean shouldDelayInboundPackets() {
        ModuleManager modules = Southside.INSTANCE.getModuleManager();
        NoFall noFall = modules.getModuleByClass(NoFall.class);
        GrimFly grimFly = modules.getModuleByClass(GrimFly.class);
        Disabler disabler = modules.getModuleByClass(Disabler.class);
        boolean flyingWithoutDelay = grimFly.isEnabled() && grimFly.tickCounter % 2 == 0
                && (grimFly.tickCounter >= 20 || grimFly.tickCounter % 4 == 0);
        boolean shouldDelay = disabler.isEnabled() && grimPost.getValue()
                && !flyingWithoutDelay && !(noFall.isEnabled() && noFall.isAwaitingCorrection());
        if (inboundDelayActive && !shouldDelay) {
            inboundDelayActive = false;
            mc.execute(Disabler::flushBufferedPackets);
        }
        inboundDelayActive = shouldDelay;
        return shouldDelay;
    }

    public static boolean isGameplayScreen() {
        return mc.player != null
                && !(mc.currentScreen instanceof DownloadingTerrainScreen)
                && !(mc.currentScreen instanceof DeathScreen);
    }

    public static void bufferInboundPacket(Packet<?> packet) {
        bufferedPackets.add(packet);
    }

    public static void flushBufferedPackets() {
        for (Packet<?> packet : bufferedPackets) {
            if (mc.getNetworkHandler() == null || ServerPacketManager.queuePacket(packet)) {
                continue;
            }
            PacketEvent event = new PacketEvent(
                    PacketDirection.RECEIVE, packet, mc.getNetworkHandler().getConnection());
            Southside.INSTANCE.getEventBus().postCancellable(event);
            if (!event.isCancelled()) {
                try {
                    PacketUtils.sendOrQueuePacket(packet);
                } catch (IllegalStateException exception) {
                    Southside.LOGGER.warn(
                            "Failed to handle packet (likely team-related): {}", exception.getMessage());
                }
            }
        }
        bufferedPackets.clear();
    }

    @EventHandler
    public void onSetWorld(SetWorldEvent event) {
        sprintingStarted = false;
        lastSelectedSlot = -1;
    }

    @EventHandler
    public void onPacket(PacketEvent event) {
        if (mc.player == null) {
            return;
        }
        Packet<?> packet = event.getPacket();
        if (event.getDirection() != PacketDirection.SEND) {
            if (packet instanceof PlayerPositionLookS2CPacket correction && loggingLag.getValue()) {
                logPositionCorrection(correction.change());
            }
            return;
        }
        if (packet instanceof PlayerMoveC2SPacket movement && !rotationAdjustmentsSuppressed) {
            if (!movement.changesLook()) {
                return;
            }
            adjustRotation(movement, event);
        }
        if (packet instanceof ClickSlotC2SPacket click && badPacketsP.getValue()
                && !isValidClickButton(click.getActionType(), click.getButton())) {
            cancelWithCaution(event, "§7BadPacketP detected!");
        }
        if (packet instanceof PlayerInteractEntityC2SPacket interaction) {
            filterEntityInteraction(interaction, event);
        }
        if (packet instanceof SlotChangedStateC2SPacket slot && badPacketsY.getValue()
                && (slot.slotId() < 0 || slot.slotId() > 8)) {
            cancelWithCaution(event, "§7BadPacketsY detected!");
        }
        if (packet instanceof UpdateSelectedSlotC2SPacket slot) {
            handleSelectedSlot(slot, event);
        }
        if (packet instanceof UpdateSelectedSlotS2CPacket slot
                && (badPacketsA.getValue() || fastSwitch.getValue())) {
            lastSelectedSlot = slot.slot();
        }
        if (inventory.getValue() && isPlayerInventoryPacket(packet)) {
            resendInventoryPacket(packet, event);
        }
        if (packet instanceof ClientCommandC2SPacket command) {
            filterSprintCommand(command.getMode(), event);
        }
    }

    private void adjustRotation(PlayerMoveC2SPacket packet, PacketEvent event) {
        if (badPacketsD.getValue() && (packet.pitch > 90.0F || packet.pitch < -90.0F)) {
            logRotationIssue("§7BadPacketD detected!");
            event.cancel();
        }
        if (aimStep.getValue()) {
            double yawDifference = (double) lastSentYaw - packet.yaw;
            double yawDelta = Math.abs(((yawDifference + 180.0) % 360.0 + 360.0) % 360.0 - 180.0);
            double pitchDelta = Math.abs(lastPitch - packet.pitch);
            if (DeltaThreshold.isSuspicious(yawDelta, pitchDelta)) {
                packet.yaw += 1.0E-4F;
                logRotationIssue("§7AimStep detected!");
            }
            if (DeltaThreshold.isSuspicious(pitchDelta, yawDelta)) {
                nudgePitch(packet);
            }
        }
        if (equalRotation.getValue() && lastYaw - packet.yaw == 0.0F && lastPitch - packet.pitch == 0.0F) {
            packet.yaw += 0.001F;
            nudgePitch(packet);
            logRotationIssue("§7equalRotation detected!");
        }
        if (aimDuplicateLook.getValue() && packet.yaw == lastYaw && packet.pitch == lastPitch && packet.yaw != 0.0F) {
            packet.yaw += RandomUtils.generateRandomFloat(1.0E-4F, 0.001F);
        }
        if (packet.changeLook) {
            lastPitch = packet.pitch;
            lastSentYaw = packet.yaw;
        }
        lastYaw = packet.yaw;
    }

    private static void nudgePitch(PlayerMoveC2SPacket packet) {
        packet.pitch += packet.pitch == 90.0F ? -1.0E-4F : 1.0E-4F;
    }

    private static boolean isValidClickButton(SlotActionType action, int button) {
        return switch (action) {
            case PICKUP, QUICK_MOVE, CLONE -> button >= 0 && button <= 2;
            case SWAP -> button >= 0 && button <= 8 || button == 40;
            case THROW -> button == 0 || button == 1;
            case QUICK_CRAFT -> button >= 0 && button <= 10 && button != 3 && button != 7;
            case PICKUP_ALL -> button == 0;
        };
    }

    private void filterEntityInteraction(PlayerInteractEntityC2SPacket packet, PacketEvent event) {
        if (badPacketsB.getValue() && packet.entityId == mc.player.getId()) {
            cancelWithCaution(event, "§7BadPacketB detected!");
        }
        if (badPacketsW.getValue() && mc.world != null && mc.world.getEntityById(packet.entityId) == null) {
            cancelWithCaution(event, "§7BadPacketsW detected!");
        }
    }

    private void handleSelectedSlot(UpdateSelectedSlotC2SPacket packet, PacketEvent event) {
        int selectedSlot = packet.getSelectedSlot();
        if (badPacketsA.getValue() || fastSwitch.getValue()) {
            if (lastSelectedSlot == selectedSlot && !fastSwitch.getValue()) {
                event.cancel();
            }
            lastSelectedSlot = selectedSlot;
        }
        if (!fastSwitch.getValue()) {
            return;
        }
        lastSelectedSlot = previousSelectedSlot;
        previousSelectedSlot = selectedSlot;
        if (lastSelectedSlot == selectedSlot
                || lastSelectedSlot == 0 && selectedSlot == 8
                || lastSelectedSlot == 8 && selectedSlot == 0) {
            return;
        }
        event.cancel();
        int direction = Integer.compare(selectedSlot, lastSelectedSlot);
        for (int slot = lastSelectedSlot + direction; slot != selectedSlot; slot += direction) {
            PacketUtils.sendPacketNoEvent(new UpdateSelectedSlotC2SPacket(slot));
        }
        PacketUtils.sendPacketNoEvent(packet);
    }

    private boolean isPlayerInventoryPacket(Packet<?> packet) {
        int syncId = mc.player.playerScreenHandler.syncId;
        return packet instanceof ClickSlotC2SPacket click && click.getSyncId() == syncId
                || packet instanceof CloseHandledScreenC2SPacket close && close.getSyncId() == syncId;
    }

    private void resendInventoryPacket(Packet<?> packet, PacketEvent event) {
        event.cancel();
        if (mc.player.lastSprinting) {
            PacketUtils.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
        }
        PacketUtils.sendPacketNoEvent(packet);
        if (mc.player.lastSprinting && mc.player.isSprinting()) {
            PacketUtils.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
        }
    }

    private void filterSprintCommand(Mode mode, PacketEvent event) {
        if (mode != Mode.START_SPRINTING && mode != Mode.STOP_SPRINTING) {
            return;
        }
        boolean starting = mode == Mode.START_SPRINTING;
        if (badPacketsF.getValue()) {
            if (sprintingStarted == starting) {
                cancelWithCaution(event, starting
                        ? "§7BadPacketF(BadSprintingPacket) detected!"
                        : "§7BadPacketF(BadStopSprintingPacket) detected!");
                return;
            }
            sprintingStarted = starting;
        }
        if (badPacketsX.getValue()) {
            if (sprintCommandSeen) {
                cancelWithCaution(event, "§7BadPacketX detected!");
            }
            sprintCommandSeen = true;
        }
    }

    private void cancelWithCaution(PacketEvent event, String message) {
        if (showLogging.getValue()) {
            sendChatCaution(message);
        }
        event.cancel();
    }

    private void logRotationIssue(String message) {
        if (showLogging.getValue()) {
            sendChatPrefix(message);
        }
    }

    private static void logPositionCorrection(PlayerPosition correction) {
        Vec3d position = correction.position();
        Vec3d velocity = correction.deltaMovement();
        ChatUtils.info(String.format(
                "§fPos §7%.1f %.1f %.1f §7| §fVel §7%.2f %.2f %.2f §7| §fYaw §7%.1f §fPitch §7%.1f",
                position.x, position.y, position.z, velocity.x, velocity.y, velocity.z,
                correction.yaw(), correction.pitch()));
    }
}
