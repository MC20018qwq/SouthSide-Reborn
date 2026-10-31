package dev.southside.hud;

import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.util.render.MatrixStackWrapper;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class RenderTestElement extends HudElement {
   public static final Text text;

   public void renderTestBox(NanoVGRenderer nanoVGRenderer, float f, float f2, float f3, boolean flag, long l) {
      float contentWidth = this.getContentWidth(f3, flag);
      long l2 = 22762178547491L;
      float contentHeight = this.getContentHeight(f3, flag);
      int n = new Color(0, 0, 255, 200).getRGB();
      float f4 = 40.0F;
      int n2 = n;
      float f5 = contentHeight;
      float f6 = contentWidth;
      nanoVGRenderer.fillRoundedRect(l, f, f2, f6, f5, n2, f4);
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(74081765030516L, true, var6x -> this.renderTestBox(instance, f, f2, f3, flag, var6x));
   }

   public RenderTestElement(float f, float f2, float f3) {
      super(f, f2, 1, f3);
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return 200.0F * f;
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      return 400.0F * f;
   }

   static {
      String str = ": ";
      text = Text.literal(str);
   }
}
