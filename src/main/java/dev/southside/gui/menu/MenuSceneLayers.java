package dev.southside.gui.menu;

import java.util.OptionalDouble;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;

/** All parts of the diorama must render into the same color/depth target. */
final class MenuSceneLayers {
    static final RenderLayer BLOCKS = RenderLayer.of("southside_menu_blocks",
            VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS,
            262144, false, false, RenderLayer.MultiPhaseParameters.builder()
                    .program(RenderPhase.ENTITY_CUTOUT_NONULL_PROGRAM)
                    .texture(RenderPhase.MIPMAP_BLOCK_ATLAS_TEXTURE)
                    .lightmap(RenderPhase.ENABLE_LIGHTMAP)
                    .overlay(RenderPhase.ENABLE_OVERLAY_COLOR)
                    // GUI's Y reflection must not discard the visible side of a model.
                    .cull(RenderPhase.DISABLE_CULLING)
                    .depthTest(RenderPhase.LEQUAL_DEPTH_TEST)
                    .writeMaskState(RenderPhase.ALL_MASK)
                    .target(RenderPhase.MAIN_TARGET)
                    .build(false));

    static final RenderLayer OUTLINE = RenderLayer.of("southside_menu_block_outline",
            VertexFormats.LINES, VertexFormat.DrawMode.LINES, 1536, false, false,
            RenderLayer.MultiPhaseParameters.builder()
                    .program(RenderPhase.LINES_PROGRAM)
                    .lineWidth(new RenderPhase.LineWidth(OptionalDouble.empty()))
                    .layering(RenderPhase.NO_LAYERING)
                    .transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
                    .cull(RenderPhase.DISABLE_CULLING)
                    .depthTest(RenderPhase.LEQUAL_DEPTH_TEST)
                    .writeMaskState(RenderPhase.COLOR_MASK)
                    .target(RenderPhase.MAIN_TARGET)
                    .build(false));

    static final RenderLayer PARTICLES = RenderLayer.of("southside_menu_block_particles",
            VertexFormats.POSITION_TEXTURE_COLOR_LIGHT, VertexFormat.DrawMode.QUADS, 65536, false, true,
            RenderLayer.MultiPhaseParameters.builder()
                    .program(RenderPhase.PARTICLE)
                    .texture(RenderPhase.BLOCK_ATLAS_TEXTURE)
                    .lightmap(RenderPhase.ENABLE_LIGHTMAP)
                    .transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
                    .cull(RenderPhase.DISABLE_CULLING)
                    .depthTest(RenderPhase.LEQUAL_DEPTH_TEST)
                    .writeMaskState(RenderPhase.ALL_MASK)
                    .target(RenderPhase.MAIN_TARGET)
                    .build(false));

    static final RenderLayer SHADOW = RenderLayer.of("southside_menu_shadow",
            VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS, 4096, false, false,
            RenderLayer.MultiPhaseParameters.builder()
                    .program(RenderPhase.POSITION_COLOR_PROGRAM)
                    .transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
                    .cull(RenderPhase.DISABLE_CULLING)
                    .depthTest(RenderPhase.LEQUAL_DEPTH_TEST)
                    .writeMaskState(RenderPhase.COLOR_MASK)
                    .target(RenderPhase.MAIN_TARGET)
                    .build(false));

    private MenuSceneLayers() {}
}
