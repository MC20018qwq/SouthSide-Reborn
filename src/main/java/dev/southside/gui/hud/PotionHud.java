package dev.southside.gui.hud;

import cc.polyfrost.oneconfig.hud.Hud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.module.impl.render.PotionEffects;
import dev.southside.utils.MinecraftInstance;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;

public class PotionHud extends Hud {
   private static final float WIDTH = 150.0F;
   private final Map<String, StatusEffectEntry> effectRows = new HashMap<>();
   private final AnimatedFloat listHeight = new AnimatedFloat(4.0F, 200.0F);

   public PotionHud(float x, float y, float scale) {
      super(x, y, 1, scale);
   }

   @Override
   public void draw(GuiGraphics context, UMatrixStack matrixStack, float x, float y, float scale, boolean preview) {
      if (client.player == null) {
         return;
      }
      Collection<MobEffectInstance> effects = client.player.getActiveEffects();
      if (listHeight.getValue() < 1.0F && !preview && effects.isEmpty()) {
         return;
      }

      ScissorHelper scissors = ScissorHelper.INSTANCE;
      NanoVGHelper.INSTANCE.setupAndDraw(true, vg -> renderEffects(vg, scissors, x, y, scale, preview, effects));
      if (!preview) {
         context.enableScissor((int) x, (int) y, (int) (x + WIDTH * scale), (int) (y + listHeight.getValue()));
         for (StatusEffectEntry entry : effectRows.values()) {
            entry.drawIcon(context, x, y, scale);
         }
         context.disableScissor();
      }
   }

   @Override
   public float getWidth(float scale, boolean preview) {
      return WIDTH * scale;
   }

   @Override
   public float getHeight(float scale, boolean preview) {
      return listHeight == null ? 37.5F * scale : listHeight.targetValue;
   }

   private void renderEffects(long vg, ScissorHelper scissors, float x, float y, float scale,
                              boolean preview, Collection<MobEffectInstance> effects) {
      Scissor listClip = scissors.scissor(vg, x, y, WIDTH * scale, listHeight.getValue());
      if (!preview) {
         float rowOffset = 0.0F;
         for (MobEffectInstance effect : new ArrayList<>(effects)) {
            String name = effect.getEffect().value().getDisplayName().getString();
            StatusEffectEntry entry = effectRows.computeIfAbsent(name, key -> new StatusEffectEntry(effect));
            entry.effect = effect;
            entry.slideOffset.setTarget(rowOffset);
            entry.drawEntry(vg, x, y, scale);
            rowOffset += (PotionEffects.modeSetting.isMode("Simple") ? 46.0F : 37.5F) * scale;
         }

         for (StatusEffectEntry entry : effectRows.values()) {
            if (!effects.contains(entry.effect)) {
               entry.slideOffset.setTarget(-75.0F * scale);
               entry.drawEntry(vg, x, y, scale);
            }
         }
         listHeight.setTarget(rowOffset > 0.0F ? rowOffset : 0.0F);
      }
      scissors.resetScissor(vg, listClip);
   }

   private static final class StatusEffectEntry {
      private final AnimatedFloat slideOffset = new AnimatedFloat(3.0F, 0.0F);
      private final int initialDuration;
      private MobEffectInstance effect;

      private StatusEffectEntry(MobEffectInstance effect) {
         this.effect = effect;
         initialDuration = effect.getDuration();
      }

      private void drawEntry(long vg, float x, float listY, float scale) {
         if (slideOffset.getValue() < -30.0F || MinecraftInstance.client.player == null) {
            return;
         }
         float rowY = slideOffset.getValue() + listY;
         NanoVGHelper renderer = NanoVGHelper.INSTANCE;
         String duration = null;
         if (MinecraftInstance.client.level != null) {
            duration = MobEffectUtil.formatDuration(effect, 1.0F,
               MinecraftInstance.client.level.tickRateManager().tickrate()).getString();
         }

         if (PotionEffects.modeSetting.isMode("Simple")) {
            drawSimpleEntry(vg, renderer, x, rowY, scale, duration);
         } else {
            drawTimedEntry(vg, renderer, x, rowY, listY, scale, duration);
         }
      }

      private void drawTimedEntry(long vg, NanoVGHelper renderer, float x, float rowY,
                                  float listY, float scale, String duration) {
         float width = WIDTH * scale;
         float filledWidth = width * (1.0F * effect.getDuration() / initialDuration);
         float height = 36.5F * scale;
         int effectCount = MinecraftInstance.client.player.getActiveEffects().size();
         RowShape shape;
         if (effectCount == 1) {
            shape = RowShape.SINGLE;
         } else if (!(rowY + height >= listY + 35.5F * scale * effectCount)
                    && !(rowY <= listY + 35.5F * scale)) {
            shape = RowShape.MIDDLE;
         } else {
            shape = rowY + height <= listY + 35.5F * scale * effectCount ? RowShape.FIRST : RowShape.LAST;
         }

         ScissorHelper scissors = ScissorHelper.INSTANCE;
         Scissor remainingClip = scissors.scissor(vg, x + filledWidth, rowY + scale, width - filledWidth, height);
         drawTimedLayer(vg, renderer, x, rowY, scale, duration, shape, 0x4D000000, -1);
         scissors.resetScissor(vg, remainingClip);
         Scissor filledClip = scissors.scissor(vg, x, rowY + scale, filledWidth, height);
         drawTimedLayer(vg, renderer, x, rowY, scale, duration, shape, 0x87FFFFFF, 0xFF000000);
         scissors.resetScissor(vg, filledClip);
      }

      private void drawTimedLayer(long vg, NanoVGHelper renderer, float x, float rowY, float scale,
                                  String duration, RowShape shape, int backgroundColor, int textColor) {
         float width = WIDTH * scale;
         float height = 36.5F * scale;
         if (shape == RowShape.MIDDLE) {
            renderer.drawRect(vg, x, rowY + scale, width, height, backgroundColor);
         } else {
            float radius = 5.0F * scale;
            float topRadius = shape == RowShape.SINGLE || shape == RowShape.FIRST ? radius : 0.0F;
            float bottomRadius = shape == RowShape.SINGLE || shape == RowShape.LAST ? radius : 0.0F;
            renderer.drawRoundedRectVaried(vg, x, rowY + scale, width, height, backgroundColor,
               topRadius, topRadius, bottomRadius, bottomRadius);
         }
         renderer.drawText(vg, getDisplayName().getString(), x + 32.5F * scale,
            rowY + 18.75F * scale, textColor, 11.25F * scale, Fonts.SEMIBOLD);
         if (duration != null) {
            float durationX = x + 147.5F * scale - renderer.getTextWidth(vg, duration, 8.75F * scale, Fonts.REGULAR);
            renderer.drawText(vg, duration, durationX, rowY + 31.25F * scale,
               textColor, 8.75F * scale, Fonts.REGULAR);
         }
      }

      private void drawSimpleEntry(long vg, NanoVGHelper renderer, float x, float rowY, float scale, String duration) {
         float width = WIDTH * scale;
         float height = 40.0F * scale;
         renderer.drawRect(vg, x, rowY + scale, width, height, 0xB4000000);
         String name = getDisplayName().getString();
         float fontSize = 11.25F * scale;
         float textY = rowY + scale + height / 2.0F;
         renderer.drawText(vg, name, x + 32.5F * scale, textY, -1, fontSize, Fonts.SEMIBOLD);
         if (duration != null) {
            float durationWidth = renderer.getTextWidth(vg, duration, fontSize, Fonts.SEMIBOLD);
            renderer.drawText(vg, duration, x + width - durationWidth - 5.0F * scale, textY,
               0xFFB4B4B4, fontSize, Fonts.SEMIBOLD);
         }

         float barY = rowY + scale + height - 2.0F * scale;
         float barHeight = 2.0F * scale;
         float durationRatio = 1.0F * effect.getDuration() / initialDuration;
         renderer.drawRect(vg, x, barY, width, barHeight, 0x1EFFFFFF);
         if (durationRatio > 0.0F) {
            renderer.drawRect(vg, x, barY, width * durationRatio, barHeight, 0xDCFFFFFF);
         }
      }

      private void drawIcon(GuiGraphics context, float x, float listY, float scale) {
         if (slideOffset.getValue() < -30.0F) {
            return;
         }
         float rowY = slideOffset.getValue() + listY;
         var sprite = net.minecraft.client.gui.Gui.getMobEffectSprite(effect.getEffect());
         var matrices = context.pose();
         matrices.pushMatrix();
         matrices.translate(x, rowY);
         matrices.scale(scale * 1.25F, scale * 1.25F);
         context.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, sprite, 5, 5, 18, 18);
         matrices.popMatrix();
      }

      private Component getDisplayName() {
         MutableComponent name = effect.getEffect().value().getDisplayName().copy();
         if (effect.getAmplifier() >= 1 && effect.getAmplifier() <= 9) {
            name.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + (effect.getAmplifier() + 1)));
         }
         return name;
      }

      private enum RowShape {
         SINGLE, FIRST, MIDDLE, LAST
      }
   }
}
