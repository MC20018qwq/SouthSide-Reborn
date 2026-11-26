package dev.southside.module.impl.misc;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import com.google.gson.JsonObject;
import dev.southside.Southside;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.manager.ServerPacketManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.GrimFly;
import dev.southside.module.impl.player.InvManager;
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
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Disabler extends Module {
    public final Switch badPacketsA = option("Grim", "Bad Packets A", "Filter duplicate selected-slot packets", true);
    public final Switch badPacketsB = option("Grim", "Bad Packets B", "Filter interactions with your own entity", false);
    public final Switch badPacketsD = option("Grim", "Bad Packets D", "Filter pitch outside the valid range", false);
    public final Switch badPacketsF = option("Grim", "Bad Packets F", "Filter repeated sprint-state commands", false);
    public final Switch badPacketsP = option("Grim", "Bad Packets P", "Filter invalid inventory click buttons", false);
    public final Switch badPacketsW = option("Grim", "Bad Packets W", "Filter interactions with missing entities", false);
    public final Switch badPacketsX = option("Grim", "Bad Packets X", "Filter additional sprint commands", false);
    public final Switch badPacketsY = option("Grim", "Bad Packets Y", "Filter invalid slot-state updates", false);
    public final Switch inventory = option("Grim", "Inventory Sprint", "Suspend sprinting around inventory actions", false);
    public final Switch aimDuplicateLook = option("Grim", "Duplicate Look", "Adjust duplicate look packets", false);
    public static final Switch grimPost = option("Grim", "Grim Post", "Delay incoming packets until the movement update", false);
    public final Switch showLogging = option("Grim", "Show Logging", "Show adjustment messages for both Grim and ACA", true);
    public final Switch loggingLag = option("Grim", "Log Corrections", "Log server position and velocity corrections", false);

    public final Switch fastSwitch = option("ACA", "Fast Switch", "Send intermediate hotbar selections", false);
    public final Switch aimStep = option("ACA", "Aim Step", "Adjust isolated yaw or pitch steps", true);
    public final Switch equalRotation = option("ACA", "Equal Rotation", "Adjust identical consecutive rotations", false);
    public final Switch perfectRotation = option("ACA", "Perfect Rotation", "Adjust exact 0.1 or 0.25 degree rotation multiples", true);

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
    private boolean perfectRotationInitialized;
    private boolean teleportRotationPending;

    public Disabler() {
        super(Category.Misc, "Disabler", "ABCDEFG");
    }

    private static Switch option(String category, String name, String description, boolean defaultValue) {
        return new Switch(name, description, defaultValue) {
            @Override
            public String category() {
                return category;
            }
        };
    }

    @Override
    public void load(JsonObject root) {
        JsonObject original = root.getAsJsonObject(mod.name);
        if (original == null) {
            return;
        }
        JsonObject settings = original.deepCopy();
        copyLegacySetting(settings, badPacketsA, "BadPackets A");
        copyLegacySetting(settings, badPacketsB, "BadPackets B");
        copyLegacySetting(settings, badPacketsD, "BadPackets D");
        copyLegacySetting(settings, badPacketsF, "BadPackets F");
        copyLegacySetting(settings, badPacketsP, "BadPackets P");
        copyLegacySetting(settings, badPacketsW, "BadPackets W");
        copyLegacySetting(settings, badPacketsX, "BadPackets X");
        copyLegacySetting(settings, badPacketsY, "BadPackets Y");
        copyLegacySetting(settings, inventory, "Inventory");
        copyLegacySetting(settings, aimDuplicateLook, "AimDuplicateLook");
        copyLegacySetting(settings, grimPost, "GrimPost");
        copyLegacySetting(settings, showLogging, "ShowLogging");
        copyLegacySetting(settings, loggingLag, "LoggingLag");
        copyLegacySetting(settings, fastSwitch, "FastSwitch");
        copyLegacySetting(settings, aimStep, "AimStep");
        copyLegacySetting(settings, equalRotation, "equalRotation");
        JsonObject migrated = new JsonObject();
        migrated.add(mod.name, settings);
        super.load(migrated);
    }

    private static void copyLegacySetting(JsonObject settings, Switch option, String oldName) {
        if (!settings.has(option.getLabel()) && settings.has(oldName)) {
            settings.add(option.getLabel(), settings.get(oldName));
        }
    }

    @Override
    public void onEnable() {
        perfectRotationInitialized = false;
        teleportRotationPending = false;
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
        perfectRotationInitialized = false;
        teleportRotationPending = false;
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
        if (packet instanceof TeleportConfirmC2SPacket) {
            teleportRotationPending = true;
        }
        if (packet instanceof PlayerMoveC2SPacket movement && !rotationAdjustmentsSuppressed) {
            if (!movement.changesLook()) {
                return;
            }
            applyPerfectRotation(movement);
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
        if (inventory.getValue() && !InvManager.isSilentClickInProgress() && isPlayerInventoryPacket(packet)) {
            resendInventoryPacket(packet, event);
        }
        if (packet instanceof ClientCommandC2SPacket command && !InvManager.isSilentClickInProgress()) {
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

    private void applyPerfectRotation(PlayerMoveC2SPacket packet) {
        boolean teleportRotation = teleportRotationPending;
        teleportRotationPending = false;
        if (!perfectRotationInitialized) {
            perfectRotationInitialized = true;
            return;
        }
        if (!perfectRotation.getValue() || teleportRotation
                || !Float.isFinite(packet.yaw) || !Float.isFinite(packet.pitch)
                || !Float.isFinite(lastSentYaw) || !Float.isFinite(lastPitch)) {
            return;
        }
        // Apply the new option first; the original AimStep logic still handles the resulting rotation.
        float yaw = adjustPerfectRotation(packet.yaw, lastSentYaw, true);
        float pitch = adjustPerfectRotation(packet.pitch, lastPitch, false);
        if (yaw != packet.yaw || pitch != packet.pitch) {
            packet.yaw = yaw;
            packet.pitch = pitch;
            logRotationIssue("Adjusted ACA Perfect Rotation");
        }
    }

    private static float adjustPerfectRotation(float angle, float previous, boolean yaw) {
        if (!yaw && (angle < -90.0F || angle > 90.0F)) {
            return angle;
        }
        float current = yaw ? MathHelper.wrapDegrees(angle) : angle;
        float reference = yaw ? MathHelper.wrapDegrees(previous) : previous;
        double difference = (double) current - reference;
        double delta = Math.abs(yaw ? MathHelper.wrapDegrees(difference) : difference);
        if (delta <= 1.0E-10 || !isRotationMultiple(delta, 0.1) && !isRotationMultiple(delta, 0.25)) {
            return angle;
        }
        // Keep the original yaw revolution; wrapping the outgoing value creates a full-circle jump.
        float step = Math.max(1.0E-4F, Math.ulp(angle));
        if (step >= 0.25F) {
            // Float precision cannot express a finer adjustment at this magnitude.
            return angle;
        }
        float adjusted = angle + step;
        if (!yaw && adjusted > 90.0F) {
            adjusted = angle - step;
        }
        return adjusted;
    }

    private static boolean isRotationMultiple(double delta, double step) {
        double multiple = delta / step;
        return Math.abs(multiple - Math.rint(multiple)) <= 1.0E-10;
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
