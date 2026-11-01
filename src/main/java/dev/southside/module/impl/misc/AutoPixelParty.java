package dev.southside.module.impl.misc;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.event.Stage;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.path.PathFinder;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import net.minecraft.block.Block;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;

public class AutoPixelParty extends Module {
    private static final int SEARCH_DEPTH_BELOW_PLAYER = 10;
    private static final long CHUNK_SCAN_PAUSE_MILLIS = 8L;
    private static final long PATH_STOP_DELAY_MILLIS = 3000L;

    public final Slider searchChunkRadius = new Slider("Search Chunk Radius", 6, 5, 10);
    public final Slider hotbarIndex = new Slider("HotBar Index", 5, 1, 9, 1);

    private final ExecutorService searchExecutor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "AutoPixelParty-Search");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });
    private volatile BlockSearch activeSearch;
    private Future<?> searchFuture;
    private Block targetBlock;
    private boolean hasTarget;
    private long pathStopDeadline = -1L;
    private int pathStopGeneration;

    public AutoPixelParty() {
        super(Category.Misc, "AutoPixelParty", "Automatically goes to pixel party block (hotbar slot 5)");
    }

    @Override
    public void onEnable() {
        pathStopGeneration++;
        pathStopDeadline = -1L;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        cancelActiveSearch();
        targetBlock = null;
        int generation = ++pathStopGeneration;
        CompletableFuture.delayedExecutor(PATH_STOP_DELAY_MILLIS, TimeUnit.MILLISECONDS).execute(() ->
                mc.execute(() -> {
                    if (pathStopGeneration == generation) {
                        PathFinder.stop();
                    }
                }));
        super.onDisable();
    }

    @EventHandler
    public void onSetWorld(SetWorldEvent event) {
        cancelActiveSearch();
        targetBlock = null;
        pathStopDeadline = -1L;
        pathStopGeneration++;
    }

    private void cancelActiveSearch() {
        activeSearch = null;
        if (searchFuture != null) {
            searchFuture.cancel(true);
            searchFuture = null;
        }
        hasTarget = false;
    }

    private void cancelPathStop() {
        if (pathStopDeadline >= 0L) {
            pathStopDeadline = -1L;
            pathStopGeneration++;
        }
    }

    private void tickPathStop() {
        if (pathStopDeadline >= 0L && System.currentTimeMillis() >= pathStopDeadline) {
            pathStopDeadline = -1L;
            PathFinder.stop();
        }
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (event.getState() != Stage.PRE) {
            return;
        }
        tickPathStop();
        if (mc.player == null || mc.world == null) {
            cancelActiveSearch();
            targetBlock = null;
            return;
        }

        int slot = hotbarIndex.getValue().intValue() - 1;
        ItemStack stack = slot >= 0 && slot < 9 ? mc.player.getInventory().getStack(slot) : ItemStack.EMPTY;
        if (stack.isEmpty()) {
            if (pathStopDeadline < 0L) {
                pathStopDeadline = System.currentTimeMillis() + PATH_STOP_DELAY_MILLIS;
            }
            cancelActiveSearch();
            targetBlock = null;
            return;
        }
        cancelPathStop();
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            cancelActiveSearch();
            targetBlock = null;
            return;
        }

        Block block = blockItem.getBlock();
        if (block != targetBlock) {
            cancelActiveSearch();
            targetBlock = block;
        }
        if (!hasTarget && activeSearch == null) {
            BlockSearch search = new BlockSearch(mc.world, mc.player.getPos(), block, searchChunkRadius.getValue().intValue());
            activeSearch = search;
            searchFuture = searchExecutor.submit(search);
        }
    }

    private void completeSearch(BlockSearch search, BlockPos position) {
        if (activeSearch != search || !isEnabled() || mc.world != search.world) {
            return;
        }
        activeSearch = null;
        searchFuture = null;
        if (position == null) {
            showSearchMessage("未在附近找到该方块");
            hasTarget = false;
        } else {
            showSearchMessage("找到方块, 前往: " + position.toShortString());
            PathFinder.navigateTo(position);
            hasTarget = true;
        }
    }

    private void failSearch(BlockSearch search, Exception exception) {
        if (activeSearch != search || !isEnabled()) {
            return;
        }
        activeSearch = null;
        searchFuture = null;
        hasTarget = false;
        showSearchMessage("搜索时发生错误: " + exception.getMessage());
    }

    private void showSearchMessage(String message) {
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("[AutoPixelParty] " + message), false);
        }
    }

    private final class BlockSearch implements Runnable {
        private final ClientWorld world;
        private final Vec3d origin;
        private final Block block;
        private final int radius;
        private final int minY;
        private final int maxY;
        private final BlockPos.Mutable cursor = new BlockPos.Mutable();

        private BlockPos closest;
        private double closestDistanceSquared = Double.MAX_VALUE;

        private BlockSearch(ClientWorld world, Vec3d origin, Block block, int radius) {
            this.world = world;
            this.origin = origin;
            this.block = block;
            this.radius = radius;
            int playerY = BlockPos.ofFloored(origin).getY();
            minY = Math.max(world.getBottomY(), playerY - SEARCH_DEPTH_BELOW_PLAYER);
            maxY = Math.min(world.getBottomY() + world.getHeight() - 1, playerY);
        }

        private boolean isCurrent() {
            return activeSearch == this && !Thread.currentThread().isInterrupted() && mc.world == world;
        }

        @Override
        public void run() {
            try {
                BlockPos start = BlockPos.ofFloored(origin);
                int centerX = start.getX() >> 4;
                int centerZ = start.getZ() >> 4;
                for (int distance = 0; distance <= radius && isCurrent(); distance++) {
                    for (int chunkX = centerX - distance; chunkX <= centerX + distance && isCurrent(); chunkX++) {
                        for (int chunkZ = centerZ - distance; chunkZ <= centerZ + distance && isCurrent(); chunkZ++) {
                            if (distance > 0 && Math.abs(chunkX - centerX) < distance
                                    && Math.abs(chunkZ - centerZ) < distance) {
                                continue;
                            }
                            Chunk chunk = world.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
                            if (chunk != null) {
                                scanChunk(chunk, chunkX << 4, chunkZ << 4);
                                Thread.sleep(CHUNK_SCAN_PAUSE_MILLIS);
                            }
                        }
                    }
                }
                if (isCurrent()) {
                    BlockPos result = closest;
                    mc.execute(() -> completeSearch(this, result));
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } catch (Exception exception) {
                mc.execute(() -> failSearch(this, exception));
            }
        }

        private void scanChunk(Chunk chunk, int startX, int startZ) {
            for (int localX = 0; localX < 16 && isCurrent(); localX++) {
                for (int localZ = 0; localZ < 16 && isCurrent(); localZ++) {
                    int x = startX + localX;
                    int z = startZ + localZ;
                    double dx = x + 0.5 - origin.x;
                    double dz = z + 0.5 - origin.z;
                    if (closest != null && dx * dx + dz * dz > closestDistanceSquared) {
                        continue;
                    }
                    for (int y = minY; y <= maxY && isCurrent(); y++) {
                        cursor.set(x, y, z);
                        if (chunk.getBlockState(cursor).getBlock() == block) {
                            double distanceSquared = origin.squaredDistanceTo(cursor.toCenterPos());
                            if (closest == null || distanceSquared < closestDistanceSquared) {
                                closest = cursor.toImmutable();
                                closestDistanceSquared = distanceSquared;
                            }
                            break;
                        }
                    }
                }
            }
        }
    }
}
