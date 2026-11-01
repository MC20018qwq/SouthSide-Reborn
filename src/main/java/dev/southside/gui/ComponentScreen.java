package dev.southside.gui;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.utils.WindowUtil;
import dev.southside.utils.render.MatrixStackWrapper;
import net.minecraft.client.gui.DrawContext;
import org.jetbrains.annotations.NotNull;

public abstract class ComponentScreen extends GuiScreenBase implements ToggleableScreen, BlurScreen {
   public final boolean enableScaling;
   public final RenderContext renderContext = new RenderContext();

   public abstract void renderComponents(long l, RenderContext renderContext);

   public ComponentScreen(boolean enableScaling, boolean restoreCurrentGuiOnClose) {
      super(restoreCurrentGuiOnClose);
      this.enableScaling = enableScaling;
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

      NanoVGHelper.INSTANCE.beginFrame(this.enableScaling, var2x -> this.renderComponents(f, var2x));
   }

   @Override
   public void onMouseScrolled(double d) {
      this.renderContext.addScroll(d * 40.0);
   }

   public ComponentScreen(boolean enableScaling) {
      this(enableScaling, false);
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
