package dev.southside.gui;

import dev.southside.utils.MinecraftUtil;
import dev.southside.utils.WindowUtil;
import dev.southside.utils.render.MatrixStackWrapper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public abstract class GuiScreenBase extends Screen {
   public static final GuiScreenBase.ScreenAccessor screenAccessor = new GuiScreenBase.ScreenAccessor();
   public final boolean restoreCurrentGuiOnClose;
   public int newGuiScale;
   public String unlocalizedName;
   public int iconHeight;
   public final Screen screenToRestore;

   public void onMouseDragged(double d, double d2, int n, double d3, double d4) {
      super.mouseDragged(d, d2, n, d3, d4);
   }

   public static Screen getCurrentScreen() {
      return screenAccessor.getScreen();
   }

   public Object drawBackgroundLayer(DrawContext drawContext, int n, int n2, float f) throws Exception {
      this.drawBackgroundLayer(drawContext, f);
      return null;
   }

   public void renderBackgroundLayerWithMatrix(MatrixStackWrapper matrixStackWrapper, DrawContext drawContext, float f) {
      matrixStackWrapper.runWithMatrixAndModelView(() -> {
         this.renderPanoramaBackground(drawContext, f);
         return null;
      });
   }

   public void updateGuiScale() {
   }

   @Override
   public final boolean mouseReleased(double d, double d2, int n) {
      this.onMouseReleased(d, d2, n);
      return true;
   }

   public GuiScreenBase(boolean flag, GuiScreenBase.GuiScale guiScale) {
      this(29862 + guiScale.ordinal(), flag, 23622, (short)15006);
   }

   public void onMouseClicked(double d, double d2, int n) {
      super.mouseClicked((double)((int)d), (double)((int)d2), n);
   }

   public void draw(MatrixStackWrapper matrixStackWrapper, DrawContext drawContext, int n, int n2, float f) {
      matrixStackWrapper.runWithMatrixAndModelView(() -> this.renderScreenContent(drawContext, n, n2, f));
   }

   public final boolean getRestoreCurrentGuiOnClose() {
      return this.restoreCurrentGuiOnClose;
   }

   public void onMouseScrolled(double d) {
   }

   public GuiScreenBase() {
      this(false, (String)null);
   }

   @Override
   public final void close() {
      this.onClosed();
      super.close();
   }

   public GuiScreenBase(int n, boolean flag, int n2, short s) {
      this(flag, (String)null);
   }

   public void onKeyPressed(int n, int n2, int n3) {
      super.keyPressed(n, n2, n3);
   }

   public Object renderScreenContent(DrawContext drawContext, int n, int n2, float f) throws Exception {
      super.render(drawContext, n, n2, f);
      return null;
   }

   @Override
   public final boolean mouseClicked(double d, double d2, int n) {
      this.onMouseClicked(d, d2, n);
      return true;
   }

   @Override
   public void renderPanoramaBackground(DrawContext drawContext, float f) {
      if (this.client.world == null) {
         super.renderPanoramaBackground(drawContext, f);
      }
   }

   public Object renderWithMatrix(DrawContext drawContext, int n, int n2, float f) throws Exception {
      this.renderWithCurrentMatrix(drawContext, n, n2, f);
      return null;
   }

   public final void renderBackground(MatrixStackWrapper matrixStackWrapper, DrawContext drawContext, int n, int n2, float f) {
      MatrixStackWrapper.MatrixStackScope.instance.withMatrixStack(matrixStackWrapper, () -> this.drawBackgroundLayer(drawContext, n, n2, f));
   }

   public GuiScreenBase(boolean flag, String str) {
      super(Text.literal("one_config"));
      this.restoreCurrentGuiOnClose = flag;
      this.newGuiScale = 0;
      this.unlocalizedName = str;
      this.iconHeight = -1;
      Screen screen = !this.restoreCurrentGuiOnClose ? null : screenAccessor.getScreen();

      this.screenToRestore = screen;
   }

   @Override
   public final boolean keyReleased(int n, int n2, int n3) {
      this.onKeyReleased();
      return true;
   }

   public String getUnlocalizedName() {
      return this.unlocalizedName;
   }

   public void onCharTyped(int n, int n2) {
      super.charTyped((char)n, n2);
   }

   public int getNewGuiScale() {
      return this.newGuiScale;
   }

   @Override
   public final void tick() {
      this.onTick();
   }

   @Override
   public final boolean mouseScrolled(double d, double d2, double d3, double d4) {
      this.onMouseScrolled(d4);
      return true;
   }

   public void renderWithCurrentMatrix(DrawContext drawContext, int n, int n2, float f) {
      this.draw(MatrixStackWrapper.MatrixStackScope.instance.current(), drawContext, n, n2, f);
   }

   @Override
   public final boolean mouseDragged(double d, double d2, int n, double d3, double d4) {
      this.onMouseDragged(d, d2, n, d3, d4);
      return true;
   }

   @Override
   public final boolean charTyped(char c, int n) {
      this.onCharTyped(c, n);
      return true;
   }

   public void onClosed() {
   }

   public GuiScreenBase(boolean flag) {
      this(flag, (String)null);
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Override
   public final boolean keyPressed(int n, int n2, int n3) {
      this.onKeyPressed(n, n2, n3);
      return true;
   }

   @Override
   public final void init() {
      this.updateGuiScale();
      this.onInit(this.width, this.height);
   }

   public void onTick() {
      super.tick();
   }

   public final void openPreviousScreen() {
      screenAccessor.setScreen(this.screenToRestore);
   }

   public static void openScreen(Screen screen) {
      screenAccessor.setScreen(screen);
   }

   public void onMouseReleased(double d, double d2, int n) {
      super.mouseReleased(d, d2, n);
   }

   public void drawBackgroundLayer(DrawContext drawContext, float f) {
      this.renderBackgroundLayerWithMatrix(MatrixStackWrapper.MatrixStackScope.instance.current(), drawContext, f);
   }

   public void onInit(int n, int n2) {
      super.init();
   }

   @Override
   public final void render(DrawContext drawContext, int n, int n2, float f) {
      this.renderScreen(new MatrixStackWrapper(), drawContext, n, n2, f);
   }

   @Override
   public void renderBackground(DrawContext drawContext, int n, int n2, float f) {
      this.renderBackground(new MatrixStackWrapper(), drawContext, n, n2, f);
   }

   public final void renderScreen(MatrixStackWrapper matrixStackWrapper, DrawContext drawContext, int n, int n2, float f) {
      MatrixStackWrapper.MatrixStackScope.instance.withMatrixStack(matrixStackWrapper, () -> this.renderWithMatrix(drawContext, n, n2, f));
   }

   public void setNewGuiScale(int n) {
      this.newGuiScale = n;
   }

   public void setUnlocalizedName(String str) {
      this.unlocalizedName = str;
   }

   public void onKeyReleased() {
   }

   public static enum GuiScale {
      Auto,
      Small,
      Medium,
      Large,
      VeryLarge;

      private static final int guiScaleOverride = Integer.parseInt(System.getProperty("essential.guiScaleOverride", "-1"));

      public static GuiScreenBase.GuiScale byName(String str) {
         return Enum.valueOf(GuiScreenBase.GuiScale.class, str);
      }

      public static GuiScreenBase.GuiScale scaleForScreenSize(int step) {
         if (guiScaleOverride != -1) {
            return fromNumber(MathHelper.clamp(guiScaleOverride, 0, 4));
         }
         int width = WindowUtil.getFramebufferWidth();
         int height = WindowUtil.getScaledHeight();
         int widthScale = MathHelper.clamp(width / step, 1, 4);
         int heightScale = MathHelper.clamp(height / (step / 16 * 9), 1, 4);
         return fromNumber(Math.min(widthScale, heightScale));
      }

      public static GuiScreenBase.GuiScale fromNumber(int number) {
         return values()[number];
      }

      public static GuiScreenBase.GuiScale scaleForScreenSize() {
         return scaleForScreenSize(650);
      }
   }

   public static final class ScreenAccessor {
      public final void setScreen(Screen screen) {
         MinecraftUtil.getClient().setScreen(screen);
      }

      public final Screen getScreen() {
         return MinecraftUtil.getClient().currentScreen;
      }

      private ScreenAccessor() {
      }
   }
}
