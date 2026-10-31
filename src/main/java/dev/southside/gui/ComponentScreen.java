package dev.southside.gui;

import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.WindowUtil;
import dev.southside.util.render.MatrixStackWrapper;
import net.minecraft.client.gui.DrawContext;
import org.jetbrains.annotations.NotNull;

public abstract class ComponentScreen extends GuiScreenBase implements ToggleableScreen, BlurScreen {
   public final boolean enableScaling;
   public final RenderContext renderContext = new RenderContext();
   public static boolean flag2;

   public abstract void renderComponents(long l, RenderContext renderContext);

   public ComponentScreen(boolean flag, boolean flag2) {
      super(flag2);
      this.enableScaling = flag;
   }

   @Override
   public boolean isEnabled() {
      return false;
   }

   @Override
   public final void draw(@NotNull MatrixStackWrapper matrixStackWrapper, DrawContext drawContext, int n, int n2, float f) {
      super.draw(matrixStackWrapper, drawContext, n, n2, f);
      if (this.enableScaling) {
         this.renderContext.setScale((double)WindowUtil.getScaleFactor(), (double)WindowUtil.getScaleFactor());
      }

      NanoVGRenderer.instance.beginFrame(74081765030516L, this.enableScaling, var2x -> this.renderComponents(f, var2x));
   }

   @Override
   public void onMouseScrolled(double d) {
      this.renderContext.addScroll(d * 40.0);
   }

   public static void setStaticFlag(boolean flag) {
      flag2 = flag;
   }

   public ComponentScreen(boolean flag) {
      this(flag, false);
   }

   @Override
   public boolean shouldBlur() {
      return false;
   }

   public ComponentScreen() {
      this(false, false);
   }

   public void renderComponents(float f, long l) {
      this.renderComponents(l, this.renderContext);
   }
}
