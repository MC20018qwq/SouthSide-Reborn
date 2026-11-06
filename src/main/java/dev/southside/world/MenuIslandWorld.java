package dev.southside.world;

import com.mojang.authlib.GameProfile;
import dev.southside.Southside;
import dev.southside.gui.menu.MenuIslandLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.datafixer.Schemas;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServerLoader;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPreset;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorConfig;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.storage.LevelStorage;

/**
 * The main menu's "join" action: builds the diorama as a real, playable void world.
 *
 * <p>The save lives in a temporary directory that never touches {@code run/saves}, and it is deleted
 * when the world is closed or the game exits, so nothing about the visit is kept on disk.
 */
public final class MenuIslandWorld {
    private static final String LEVEL_NAME = "southside-island";
    /** Diorama y = -1 lands on this world layer, so the grass surface is {@link #SURFACE_Y}. */
    private static final int Y_OFFSET = 65;
    private static final double SURFACE_Y = Y_OFFSET;
    private static final double VISITOR_X = 0.5;
    /** Hip height above the feet is 0.75 blocks; the hips rest exactly on the island's edge. */
    private static final double VISITOR_Y = SURFACE_Y - 0.75;
    private static final double VISITOR_Z = 1.10;
    private static final double SPAWN_X = 0.5;
    private static final double SPAWN_Z = -2.5;

    private static MenuIslandWorld pending;
    private static MenuIslandWorld active;

    private final Path tempDirectory;
    private boolean joinedClientWorld;
    private boolean visitorSpawned;
    private MenuIslandVisitor visitor;

    static {
        ServerLifecycleEvents.SERVER_STARTED.register(MenuIslandWorld::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> onServerStopped());
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onPlayerJoin(handler.getPlayer(), server));
        ClientTickEvents.END_CLIENT_TICK.register(MenuIslandWorld::onClientTick);
    }

    private MenuIslandWorld(Path tempDirectory) {
        this.tempDirectory = tempDirectory;
    }

    public static boolean isJoining() {
        return pending != null;
    }

    /** Creates the throwaway world and hands control to the vanilla loading screen. */
    public static void join(Screen parent) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (pending != null || active != null || client.world != null) return;
        try {
            Path directory = Files.createTempDirectory("southside-island-");
            pending = new MenuIslandWorld(directory);
            Southside.LOGGER.info("Opening the menu island world in {}", directory);
            Runtime.getRuntime().addShutdownHook(
                    new Thread(() -> deleteRecursively(directory), "Southside-Island-Cleanup"));
            LevelStorage storage = new LevelStorage(directory, directory.resolve("backups"),
                    LevelStorage.createSymlinkFinder(directory.resolve("allowed_symlinks.txt")), Schemas.getFixer());
            IntegratedServerLoader loader = new IntegratedServerLoader(client, storage);
            LevelInfo levelInfo = new LevelInfo(LEVEL_NAME, GameMode.CREATIVE, false, Difficulty.NORMAL, true,
                    new GameRules(FeatureSet.empty()), DataConfiguration.SAFE_MODE);
            GeneratorOptions options = new GeneratorOptions(0L, false, false);
            loader.createAndStart(LEVEL_NAME, levelInfo, options, MenuIslandWorld::createDimensions, parent);
        } catch (Throwable throwable) {
            MenuIslandWorld failed = pending;
            pending = null;
            Southside.LOGGER.error("Could not open the Southside island world", throwable);
            if (failed != null) failed.discardTempDirectory();
        }
    }

    /** Everything is void except the island, so the diorama can float exactly as it does in the menu. */
    private static DimensionOptionsRegistryHolder createDimensions(RegistryWrapper.WrapperLookup lookup) {
        RegistryEntry.Reference<WorldPreset> flatPreset =
                lookup.getOrThrow(RegistryKeys.WORLD_PRESET).getOrThrow(WorldPresets.FLAT);
        FlatChunkGeneratorConfig config = new FlatChunkGeneratorConfig(Optional.empty(),
                FlatChunkGeneratorConfig.getPlains(lookup.getOrThrow(RegistryKeys.BIOME)), List.of());
        return flatPreset.value().createDimensionsRegistryHolder().with(lookup, new FlatChunkGenerator(config));
    }

    private static void onServerStarted(MinecraftServer server) {
        MenuIslandWorld world = pending;
        if (world == null) return;
        pending = null;
        active = world;
        if (server instanceof dev.southside.mixininterfaces.IntegratedServerSkipSave skipSave) {
            skipSave.southside$setSkipSaveOnShutdown(true);
        }
        ServerWorld overworld = server.getOverworld();
        buildIsland(overworld);
        overworld.setSpawnPos(new BlockPos((int) Math.floor(SPAWN_X), (int) SURFACE_Y, (int) Math.floor(SPAWN_Z)), 0.0F);
        Southside.LOGGER.info("Built the menu island at y={} ({} blocks)",
                Y_OFFSET + 1, MenuIslandLayout.island().size() + MenuIslandLayout.tree().size());
    }

    private static void buildIsland(ServerWorld world) {
        for (MenuIslandLayout.Placement placement : MenuIslandLayout.island()) placeBlock(world, placement);
        for (MenuIslandLayout.Placement placement : MenuIslandLayout.tree()) placeBlock(world, placement);
    }

    private static void placeBlock(ServerWorld world, MenuIslandLayout.Placement placement) {
        BlockState state = placement.state();
        // The decorative leaves are never ticked, but a real world would drop them without this.
        if (state.contains(LeavesBlock.PERSISTENT)) state = state.with(LeavesBlock.PERSISTENT, true);
        world.setBlockState(placement.pos().add(0, Y_OFFSET, 0), state, Block.NOTIFY_ALL);
    }

    private static void onPlayerJoin(ServerPlayerEntity player, MinecraftServer server) {
        if (active == null) return;
        ServerWorld world = server.getOverworld();
        if (player.getWorld() != world) return;
        // Spawn looking slightly down at the seated figure so the visitor is the first thing seen.
        player.teleport(world, SPAWN_X, SURFACE_Y, SPAWN_Z, Set.<PositionFlag>of(), 0.0F, 22.0F, false);
        Southside.LOGGER.info("Moved {} onto the menu island", player.getName().getString());
    }

    private static void onClientTick(MinecraftClient client) {
        MenuIslandWorld world = active;
        if (world == null) return;
        if (client.world == null || client.player == null) {
            if (world.joinedClientWorld) leave();
            return;
        }
        world.joinedClientWorld = true;
        if (!world.visitorSpawned) world.spawnVisitor(client);
    }

    private void spawnVisitor(MinecraftClient client) {
        GameProfile profile = new GameProfile(client.player.getUuid(), client.player.getGameProfile().getName());
        MenuIslandVisitor seated = new MenuIslandVisitor(client.world, profile, VISITOR_X, VISITOR_Y, VISITOR_Z, 0.0F);
        client.world.addEntity(seated);
        if (client.world.getEntityById(seated.getId()) == null) {
            Southside.LOGGER.warn("The client world refused the menu visitor entity");
            return;
        }
        this.visitor = seated;
        this.visitorSpawned = true;
        Southside.LOGGER.info("Seated the menu visitor at {}, {}, {}", VISITOR_X, VISITOR_Y, VISITOR_Z);
    }

    private static void leave() {
        MenuIslandWorld world = active;
        if (world == null) return;
        if (world.visitor != null) {
            world.visitor.despawn();
            world.visitor = null;
        }
        world.joinedClientWorld = false;
        world.visitorSpawned = false;
        active = null;
        pending = null;
        world.discardTempDirectory();
    }

    private static void onServerStopped() {
        MenuIslandWorld wasActive = active;
        MenuIslandWorld wasPending = pending;
        active = null;
        pending = null;
        if (wasActive != null) {
            wasActive.joinedClientWorld = false;
            wasActive.visitor = null;
            wasActive.visitorSpawned = false;
            wasActive.discardTempDirectory();
        }
        if (wasPending != null) {
            wasPending.discardTempDirectory();
        }
    }

    private void discardTempDirectory() {
        Path directory = this.tempDirectory;
        Thread thread = new Thread(() -> {
            deleteRecursively(directory);
            if (!Files.exists(directory)) {
                Southside.LOGGER.info("Removed temporary island world at {}", directory);
            }
        }, "Southside-Island-Cleanup");
        thread.setDaemon(true);
        thread.start();
    }

    private static void deleteRecursively(Path directory) {
        for (int attempt = 0; attempt < 6; attempt++) {
            if (!Files.exists(directory)) return;
            try (Stream<Path> paths = Files.walk(directory)) {
                paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ignored) {
                        // Retried below while the server may still be releasing the session lock.
                    }
                });
            } catch (IOException ignored) {
                // Same as above.
            }
            if (!Files.exists(directory)) return;
            try {
                Thread.sleep(200L);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        Southside.LOGGER.warn("Could not fully remove the temporary island world at {}", directory);
    }
}
