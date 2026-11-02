package dev.southside.gui.hud.targethud;

import cc.polyfrost.oneconfig.libs.universal.UResolution;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.utils.color.ColorUtil;
import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public class VanillaTargetRenderer {
   public final AnimatedFloat slideOffset = new AnimatedFloat(3.0F, 0.0F);
   public final AnimatedFloat healthAnim = new AnimatedFloat(3.0F, 1.0F);
   public final AnimatedFloat highlightAnim = new AnimatedFloat(10.0F, 0.0F);
   public AbstractClientPlayerEntity player;
   private final TargetSkinRenderer skinRenderer = new TargetSkinRenderer();

   public VanillaTargetRenderer(AbstractClientPlayerEntity player) {
      this.player = player;
   }

   public void drawPanel(long vg, float scale, float x, float y) {
      if (slideOffset.getValue() < -30.0F * scale) {
         return;
      }
      float renderY = slideOffset.getValue() + y;
      double roundedHealth = new BigDecimal((double) player.getHealth()).setScale(1, RoundingMode.HALF_UP).doubleValue();
      String healthText = "Health: " + roundedHealth;
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      ScissorHelper scissors = ScissorHelper.INSTANCE;
      float radius = 7.5F * scale;
      float width = 197.5F * scale;
      float height = 52.5F * scale;
      renderer.drawRoundedRect(vg, x, renderY, width, height, 0xBF222326, radius);
      Scissor highlightClip = scissors.scissor(vg, x, renderY, 4.0F * scale, height);
      if (player == KillAura.target) {
         highlightAnim.setTarget(1.0F);
         highlightAnim.setValue(1.0F);
         renderer.drawRoundedRect(vg, x, renderY, width, height, -1, radius);
         scissors.resetScissor(vg, highlightClip);
         renderer.drawDropShadow(vg, x + 3.0F * scale, renderY, scale, height,
            8.5F, 0.01F, radius, new Color(255, 255, 255, 150));
      } else {
         highlightAnim.setTarget(0.0F);
         int alpha = (int) ColorUtil.lerpFloat(0.0F, 150.0F, highlightAnim.getValue());
         renderer.drawRoundedRect(vg, x, renderY, width, height, new Color(255, 255, 255, alpha).getRGB(), radius);
         scissors.resetScissor(vg, highlightClip);
         int shadowAlpha = (int) ColorUtil.lerpFloat(0.0F, 150.0F, highlightAnim.getValue());
         renderer.drawDropShadow(vg, x + 3.0F * scale, renderY, scale, height,
            8.5F, 0.01F, radius, new Color(255, 255, 255, shadowAlpha));
      }

      float lineHeight = renderer.getTextHeight(vg, 13.0F * scale, Fonts.SEMIBOLD);
      float textOffset = (height - 30.0F * scale) / 2.0F + lineHeight / 2.0F;
      renderer.drawTextWithFormatting(vg, player.getDisplayName().getString(), (int) (x + 58.0F * scale),
         renderY + textOffset, -1, 13.0F * scale, Fonts.SEMIBOLD);
      renderer.drawTextWithFormatting(vg, healthText, x + 58.0F * scale,
         renderY + textOffset + lineHeight + 4.5F * scale, -1, 8.0F * scale, Fonts.REGULAR);

      healthAnim.setTarget(player.getHealth() / player.getMaxHealth());
      float filledWidth = width * healthAnim.getValue();
      Scissor healthClip = scissors.scissor(vg, x, renderY, filledWidth, height);
      renderer.drawRoundedRect(vg, x, renderY, width, height, 0x1EFFFFFF, radius);
      scissors.resetScissor(vg, healthClip);
   }

   public void renderEntry(float scale, float x, float y) {
      float headSize = 30.0F * scale;
      float headX = x + 16.0F * scale;
      float headY = y + slideOffset.getValue() + (52.5F * scale - headSize) / 2.0F;
      float radius = 6.0F * scale;
      ScissorHelper scissors = ScissorHelper.INSTANCE;
      NanoVGHelper.INSTANCE.setupAndDraw(true, vg -> {
         Scissor clip = scissors.scissor(vg, x - 5.0F * scale, y,
            UResolution.getScaledWidth(), UResolution.getScaledHeight());
         skinRenderer.draw(vg, player, headX, headY, headSize, radius);
         scissors.resetScissor(vg, clip);
      });
   }
}
