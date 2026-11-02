package dev.southside.gui.hud.targethud;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.gui.animation.AnimatedFloat;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;

public class ModernVanillaTargetRenderer {
   private static final float WIDTH = 160.0F;
   private static final float HEIGHT = 40.0F;
   public final AnimatedFloat offsetAnimation = new AnimatedFloat(3.0F, 0.0F);
   public final AnimatedFloat healthAnimation = new AnimatedFloat(3.0F, 1.0F);
   public AbstractClientPlayerEntity player;

   public ModernVanillaTargetRenderer(AbstractClientPlayerEntity player) {
      this.player = player;
   }

   public void render(long vg, float scale, float x, float y) {
      if (offsetAnimation.getValue() < -(HEIGHT * scale)) {
         return;
      }

      float renderY = offsetAnimation.getValue() + y;
      float width = WIDTH * scale;
      float height = HEIGHT * scale;
      float radius = 8.0F * scale;
      float border = scale;
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      renderer.drawRoundedRect(vg, x, renderY, width, height, 0x32FFFFFF, radius);
      renderer.drawRoundedRect(vg, x + border, renderY + border, width - border * 2.0F,
         height - border * 2.0F, 0x64141414, radius - border);
      renderer.drawTextWithFormatting(vg, player.getDisplayName().getString(), x + 44.0F * scale,
         renderY + 11.0F * scale, -1, 10.0F * scale, Fonts.REGULAR);

      float barX = x + 44.0F * scale;
      float barY = renderY + 25.0F * scale;
      float barWidth = width - 54.0F * scale;
      float barHeight = 6.0F * scale;
      renderer.drawRoundedRect(vg, barX, barY, barWidth, barHeight, 0x50000000, 3.0F * scale);
      float healthRatio = player.getHealth() / player.getMaxHealth();
      healthAnimation.setTarget(healthRatio);
      float fillWidth = barWidth * healthAnimation.getValue();
      int healthColor = Color.HSBtoRGB(Math.max(0.0F, healthRatio) / 3.0F, 1.0F, 1.0F);
      renderer.drawRoundedRect(vg, barX, barY, fillWidth, barHeight, healthColor, 3.0F * scale);
   }

   public void drawHead(DrawContext context, float scale, float x, float y) {
      MatrixStack matrices = context.getMatrices();
      matrices.push();
      matrices.translate(x, y + offsetAnimation.getValue(), 0.0F);
      float headSize = 28.0F * scale;
      float headX = 8.0F * scale;
      float headY = (HEIGHT * scale - headSize) / 2.0F;
      PlayerSkinDrawer.draw(context, player.getSkinTextures(), (int) headX, (int) headY, (int) headSize);
      matrices.pop();
   }
}
