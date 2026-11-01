package dev.southside.module.impl.misc;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.Stage;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.AutoReport;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.OwnBedTracker;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class BedwarsHelper extends Module {
    private static final int PROTECTION_RADIUS = 3;
    private static final double INTRUDER_DISTANCE = 16.0;

    public final Switch debug = new Switch("Debug", false);
    public final Switch autoINC = new Switch("AutoINC", false);
    public final Switch antiBreakBed = new Switch("AntiBreakBed", false);

    private final Set<String> reportedIntruders = new HashSet<>();
    private final Set<String> reportedBedBreakers = new HashSet<>();

    public BedwarsHelper() {
        super(Category.Misc, "BedwarsHelper", "Bedwars helper");
    }

    private Set<BlockPos> getProtectedPositions(BlockPos position) {
        Set<BlockPos> protectedPositions = new LinkedHashSet<>();
        BlockState state = mc.world.getBlockState(position);
        if (!(state.getBlock() instanceof BedBlock)) {
            return protectedPositions;
        }
        BlockPos head;
        BlockPos foot;
        if (state.get(BedBlock.PART) == BedPart.HEAD) {
            head = position;
            foot = position.offset(state.get(BedBlock.FACING).getOpposite());
        } else {
            foot = position;
            head = position.offset(state.get(BedBlock.FACING));
        }
        List<BlockPos> bedParts = List.of(head.toImmutable(), foot.toImmutable());
        for (BlockPos bedPart : bedParts) {
            protectedPositions.add(bedPart.up());
            for (int x = -PROTECTION_RADIUS; x <= PROTECTION_RADIUS; x++) {
                for (int z = -PROTECTION_RADIUS; z <= PROTECTION_RADIUS; z++) {
                    if (x == 0 && z == 0) {
                        continue;
                    }
                    BlockPos neighbor = bedPart.add(x, 0, z);
                    if (!bedParts.contains(neighbor)) {
                        protectedPositions.add(neighbor);
                    }
                }
            }
        }
        protectedPositions.removeIf(block -> mc.world.getBlockState(block).isAir());
        return protectedPositions;
    }

    private BlockPos getLookedAtBlock(PlayerEntity player) {
        Vec3d start = player.getEyePos();
        Vec3d end = start.add(player.getRotationVec(1.0F).multiply(4.5));
        BlockHitResult hit = mc.world.raycast(new RaycastContext(
                start, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
        return hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : null;
    }

    private boolean isPlayerAwayFrom(BlockPos bed, String name) {
        PlayerEntity player = mc.world.getPlayers().stream()
                .filter(candidate -> candidate.getGameProfile().getName().equals(name))
                .findFirst().orElse(null);
        return player == null || !player.getBlockPos().isWithinDistance(bed, INTRUDER_DISTANCE);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.getState() != Stage.PRE || mc.player == null || mc.world == null
                || mc.getNetworkHandler() == null || !OwnBedTracker.INSTANCE.isTracking()) {
            return;
        }
        BlockPos bed = OwnBedTracker.INSTANCE.getBedPos();
        if (bed == null) {
            return;
        }
        if (autoINC.getValue()) {
            reportIntruders(bed);
        }
        if (antiBreakBed.getValue()) {
            reportBedBreakers(getProtectedPositions(bed));
        }
    }

    private void reportIntruders(BlockPos bed) {
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || Teams.isTeammate(player)
                    || !player.getBlockPos().isWithinDistance(bed, INTRUDER_DISTANCE)) {
                continue;
            }
            String name = player.getGameProfile().getName();
            if (reportedIntruders.add(name)) {
                mc.getNetworkHandler().sendChatMessage("inc! " + name + " 来我们家了!");
                if (debug.getValue()) {
                    ChatUtils.info("[AutoINC] " + name + " entered bed range");
                }
            }
        }
        reportedIntruders.removeIf(name -> isPlayerAwayFrom(bed, name));
    }

    private void reportBedBreakers(Set<BlockPos> protectedPositions) {
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || Teams.isTeammate(player) || !player.handSwinging) {
                continue;
            }
            String name = player.getGameProfile().getName();
            if (reportedBedBreakers.contains(name)) {
                continue;
            }
            BlockPos target = getLookedAtBlock(player);
            if (target != null && protectedPositions.contains(target)) {
                reportedBedBreakers.add(name);
                if (debug.getValue()) {
                    ChatUtils.info("[AntiBreakBed] " + name + " is breaking bed protection at "
                            + target.toShortString() + ", reporting...");
                }
                AutoReport.startReport(name);
            }
        }
    }

    @Override
    public void onDisable() {
        reportedIntruders.clear();
        reportedBedBreakers.clear();
    }

    @EventHandler
    public void onSetWorld(SetWorldEvent event) {
        reportedIntruders.clear();
        reportedBedBreakers.clear();
    }
}
