package dev.southside.gui.menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;

/** Breakable menu scenery, independent of client worlds and server state. */
final class MenuDioramaRenderer {
    private static final int LIGHT = LightmapTextureManager.MAX_LIGHT_COORDINATE;
    private static final int SHADOW_SEGMENTS = 32;
    private static final int TREE_ROOT_X = MenuIslandLayout.TREE_ROOT_X;
    private static final int TREE_ROOT_Z = MenuIslandLayout.TREE_ROOT_Z;
    private static final Direction[] FACES = Direction.values();
    private static final BlockPos TREE_ROOT = new BlockPos(TREE_ROOT_X, 0, TREE_ROOT_Z);
    private static final float[] SHADOW_X = new float[SHADOW_SEGMENTS + 1];
    private static final float[] SHADOW_Z = new float[SHADOW_SEGMENTS + 1];
    private final List<SceneBlock> initialIsland = createIsland();
    private final List<SceneBlock> initialTree = createTree();
    private final List<SceneBlock> island = new ArrayList<>();
    private final List<SceneBlock> tree = new ArrayList<>();
    private final List<VoxelShape> collisions = new ArrayList<>();
    private final Map<BlockPos, SceneBlock> blocksByPos = new HashMap<>();
    private final Random modelRandom = Random.create();

    static {
        for (int i = 0; i <= SHADOW_SEGMENTS; i++) {
            double angle = i * Math.PI * 2 / SHADOW_SEGMENTS;
            SHADOW_X[i] = (float) Math.cos(angle);
            SHADOW_Z[i] = (float) Math.sin(angle);
        }
    }

    MenuDioramaRenderer() {
        reset();
    }

    void reset() {
        island.clear();
        island.addAll(initialIsland);
        tree.clear();
        tree.addAll(initialTree);
        rebuildSceneIndex();
    }

    Hit pick(MenuPointerRay ray) {
        if (ray == null) return null;
        Hit closest = pick(island, ray, null);
        return pick(tree, ray, closest);
    }

    private static Hit pick(List<SceneBlock> blocks, MenuPointerRay ray, Hit closest) {
        for (SceneBlock block : blocks) {
            var hit = block.outline.raycast(ray.start(), ray.end(), block.pos);
            if (hit == null) continue;
            double fraction = ray.fraction(hit.getPos());
            if (closest == null || fraction < closest.fraction) closest = new Hit(block, fraction);
        }
        return closest;
    }

    boolean remove(SceneBlock block) {
        if (!island.remove(block) && !tree.remove(block)) return false;
        rebuildSceneIndex();
        return true;
    }

    List<VoxelShape> collisionShapes() {
        return collisions;
    }

    private void rebuildSceneIndex() {
        collisions.clear();
        blocksByPos.clear();
        for (SceneBlock block : island) indexBlock(block);
        for (SceneBlock block : tree) indexBlock(block);
    }

    private void indexBlock(SceneBlock block) {
        blocksByPos.put(block.pos, block);
        VoxelShape shape = block.state.getCollisionShape(EmptyBlockView.INSTANCE, block.pos);
        if (!shape.isEmpty()) collisions.add(shape.offset(block.pos.getX(), block.pos.getY(), block.pos.getZ()));
    }

    void renderOutline(MatrixStack matrices, VertexConsumerProvider consumers, SceneBlock block) {
        VertexRendering.drawOutline(matrices, consumers.getBuffer(MenuSceneLayers.OUTLINE), block.outline,
                block.pos.getX(), block.pos.getY(), block.pos.getZ(), 0x66000000);
    }

    public void render(MatrixStack matrices, VertexConsumerProvider consumers) {
        for (SceneBlock block : island) drawBlock(matrices, consumers, block);
        for (SceneBlock block : tree) drawBlock(matrices, consumers, block);
    }

    public void renderShadows(MatrixStack matrices, VertexConsumerProvider consumers, float playerVisibility) {
        if (blocksByPos.containsKey(TREE_ROOT)
                && supportsShadow(TREE_ROOT_X + 0.5F, TREE_ROOT_Z + 0.5F, 1.3F, 0.65F)) {
            drawShadow(matrices, consumers, TREE_ROOT_X + 0.5F, TREE_ROOT_Z + 0.5F, 1.3F, 0.65F, 65);
        }
        if (playerVisibility > 0.005F && supportsShadow(0.55F, 0.76F, 0.48F, 0.25F)) {
            drawShadow(matrices, consumers, 0.55F, 0.76F, 0.48F, 0.25F, (int) (50 * playerVisibility));
        }
    }

    private boolean supportsShadow(float x, float z, float radiusX, float radiusZ) {
        // Do not leave a floating shadow over a hole the user has opened in the island.
        for (int bx = (int) Math.floor(x - radiusX); bx <= (int) Math.floor(x + radiusX); bx++) {
            for (int bz = (int) Math.floor(z - radiusZ); bz <= (int) Math.floor(Math.min(0.99F, z + radiusZ)); bz++) {
                BlockPos support = new BlockPos(bx, -1, bz);
                if (!blocksByPos.containsKey(support)) return false;
            }
        }
        return true;
    }

    private static List<SceneBlock> createIsland() {
        return sceneBlocks(MenuIslandLayout.island());
    }

    private static List<SceneBlock> createTree() {
        return sceneBlocks(MenuIslandLayout.tree());
    }

    private static List<SceneBlock> sceneBlocks(List<MenuIslandLayout.Placement> placements) {
        List<SceneBlock> blocks = new ArrayList<>(placements.size());
        for (MenuIslandLayout.Placement placement : placements) {
            blocks.add(new SceneBlock(placement.state(), placement.pos()));
        }
        return List.copyOf(blocks);
    }

    private void drawBlock(MatrixStack matrices, VertexConsumerProvider consumers, SceneBlock block) {
        matrices.push();
        try {
            matrices.translate(block.pos.getX(), block.pos.getY(), block.pos.getZ());
            var model = MinecraftClient.getInstance().getBlockRenderManager().getModel(block.state);
            VertexConsumer vertices = consumers.getBuffer(MenuSceneLayers.BLOCKS);
            long seed = block.state.getRenderingSeed(block.pos);
            for (Direction face : FACES) {
                SceneBlock neighbor = blocksByPos.get(block.pos.offset(face));
                BlockState neighborState = neighbor == null ? Blocks.AIR.getDefaultState() : neighbor.state;
                // Vanilla occlusion rules remove shared internal faces, including newly exposed holes.
                if (!Block.shouldDrawSide(block.state, neighborState, face)) continue;
                modelRandom.setSeed(seed);
                drawQuads(matrices, vertices, block.state, model.getQuads(block.state, face, modelRandom));
            }
            modelRandom.setSeed(seed);
            drawQuads(matrices, vertices, block.state, model.getQuads(block.state, null, modelRandom));
        } finally {
            matrices.pop();
        }
    }

    private static void drawQuads(MatrixStack matrices, VertexConsumer vertices, BlockState state,
                                  List<BakedQuad> quads) {
        var colors = MinecraftClient.getInstance().getBlockColors();
        for (BakedQuad quad : quads) {
            int tint = quad.hasTint() ? colors.getColor(state, null, null, quad.getTintIndex()) : 0xFFFFFF;
            // Consume the original baked vertices and UVs without editing or rebuilding the model.
            vertices.quad(matrices.peek(), quad, ((tint >> 16) & 255) / 255F,
                    ((tint >> 8) & 255) / 255F, (tint & 255) / 255F, 1, LIGHT, OverlayTexture.DEFAULT_UV);
        }
    }

    private static void drawShadow(MatrixStack matrices, VertexConsumerProvider consumers, float x, float z,
                                   float radiusX, float radiusZ, int alpha) {
        VertexConsumer vertices = consumers.getBuffer(MenuSceneLayers.SHADOW);
        for (int i = 0; i < SHADOW_SEGMENTS; i++) {
            vertices.vertex(matrices.peek(), x, 0.006F, z).color(alpha << 24);
            vertices.vertex(matrices.peek(), x + SHADOW_X[i] * radiusX, 0.006F,
                    Math.min(0.99F, z + SHADOW_Z[i] * radiusZ)).color(0);
            vertices.vertex(matrices.peek(), x + SHADOW_X[i + 1] * radiusX, 0.006F,
                    Math.min(0.99F, z + SHADOW_Z[i + 1] * radiusZ)).color(0);
            vertices.vertex(matrices.peek(), x, 0.006F, z).color(alpha << 24);
        }
    }

    record Hit(SceneBlock block, double fraction) {}

    record SceneBlock(BlockState state, BlockPos pos, VoxelShape outline) {
        SceneBlock(BlockState state, BlockPos pos) {
            this(state, pos, outline(state, pos));
        }

        SceneBlock(BlockState state, int x, int y, int z) {
            this(state, new BlockPos(x, y, z), outline(state, new BlockPos(x, y, z)));
        }

        private static VoxelShape outline(BlockState state, BlockPos pos) {
            VoxelShape shape = state.getOutlineShape(EmptyBlockView.INSTANCE, pos);
            // Flowers include a positional jitter in their shape; the standalone baked model does not.
            if (state.getBlock() instanceof FlowerBlock) {
                Vec3d offset = state.getModelOffset(pos);
                shape = shape.offset(-offset.x, -offset.y, -offset.z);
            }
            return shape;
        }
    }
}
