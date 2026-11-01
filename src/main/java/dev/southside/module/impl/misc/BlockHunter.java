package dev.southside.module.impl.misc;

import cc.polyfrost.oneconfig.config.core.OneColor;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.Render3DEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.render.Render3D;
import dev.southside.utils.ChatUtils;
import java.awt.Color;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class BlockHunter extends Module {
    public final cc.polyfrost.oneconfig.config.options.impl.Color sideColor =
            new cc.polyfrost.oneconfig.config.options.impl.Color("Side Color", true, new OneColor(255, 120, 40, 60));
    public final cc.polyfrost.oneconfig.config.options.impl.Color lineColor =
            new cc.polyfrost.oneconfig.config.options.impl.Color("Line Color", true, new OneColor(255, 120, 40, 160));

    private final Set<BlockPos> hiddenBlocks = ConcurrentHashMap.newKeySet();

    public BlockHunter() {
        super(Category.Misc, "BlockHunter");
    }

    private void onBlockUpdate(BlockPos position, BlockState state) {
        if (position == null || state == null || mc.world == null) {
            return;
        }
        if (state.isAir()) {
            hiddenBlocks.remove(position);
        } else if (mc.world.getBlockState(position).isAir()) {
            BlockPos block = position.toImmutable();
            if (hiddenBlocks.add(block)) {
                mc.execute(() -> ChatUtils.info(
                        "Detected a hider! (" + block.getX() + ", " + block.getY() + ", " + block.getZ() + ")"));
            }
        }
    }

    @EventHandler
    public void onPacket(PacketEvent event) {
        if (event.getDirection() != PacketDirection.RECEIVE || mc.world == null) {
            return;
        }
        if (event.getPacket() instanceof BlockUpdateS2CPacket update) {
            onBlockUpdate(update.getPos(), update.getState());
        } else if (event.getPacket() instanceof ChunkDeltaUpdateS2CPacket updates) {
            updates.visitUpdates(this::onBlockUpdate);
        }
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null || hiddenBlocks.isEmpty()) {
            return;
        }
        Color sides = sideColor.getValue().toJavaColor();
        Color lines = lineColor.getValue().toJavaColor();
        for (BlockPos position : hiddenBlocks) {
            Box box = new Box(position);
            Render3D.boxSides(box, sides);
            Render3D.boxLines(box, lines);
        }
    }

    @Override
    public void onDisable() {
        hiddenBlocks.clear();
        super.onDisable();
    }

    @EventHandler
    public void onSetWorld(SetWorldEvent event) {
        hiddenBlocks.clear();
    }
}
