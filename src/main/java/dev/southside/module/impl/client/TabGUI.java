package dev.southside.module.impl.client;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.asset.AssetHelper;
import cc.polyfrost.oneconfig.renderer.asset.NVGAsset;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.Southside;
import dev.southside.event.events.KeyPressEvent;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.event.events.Render2DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.anim.SmoothFloat;
import dev.southside.utils.color.GradientUtil;
import java.awt.Color;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class TabGUI extends Module {
   private static final float SCALE = 2.0F;
   private static final float ROW_HEIGHT = 15.0F;
   private static final String SELECTOR_TEXTURE = "/assets/southside/textures/gui/hud/tabgui/slector.png";
   private static final Color PANEL_SHADOW = new Color(0, 0, 0, 30);

   private TabGuiState state;

   public TabGUI() {
      super(Category.Client, "TabGUI", "Jello tab gui");
   }

   @Override
   public void onEnable() {
      state = new TabGuiState();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      state = null;
      super.onDisable();
   }

   @EventHandler
   public void onRender2D(Render2DEvent event) {
      if (state == null) {
         state = new TabGuiState();
      }
      CategoryTab selected = state.selectedTab();
      List<Module> modules = modulesInCategory(selected.category);
      selected.clampSelection(modules.size());
      NanoVGHelper.INSTANCE.renderFrame(vg -> renderPanels(vg, event.getTickDelta(), selected, modules));
   }

   private void renderPanels(long vg, float tickDelta, CategoryTab selected, List<Module> modules) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      drawPanel(vg, tickDelta, state.categoryPanel, 5.0F, 75.0F, state.categories.size());
      drawSelector(vg, SCALE * 5.0F, SCALE * (50.0F + state.selectorAnimation.getEasedValue()), SCALE * 75.0F);

      for (int index = 0; index < state.categories.size(); index++) {
         CategoryTab tab = state.categories.get(index);
         renderer.drawTextLeftTop(
            vg, tab.category.name(), SCALE * (10.5F + tab.highlight.getEasedValue()),
            SCALE * (58.0F + index * ROW_HEIGHT), -1, 20.0F, Fonts.jelloLight
         );
      }

      if (!state.moduleListOpen || modules.isEmpty()) {
         return;
      }
      drawPanel(vg, tickDelta, state.modulePanel, 85.5F, 84.0F, modules.size());
      drawSelector(vg, SCALE * 85.0F, SCALE * (50.0F + selected.moduleSelector.getEasedValue()), SCALE * 85.0F);

      for (int index = 0; index < modules.size(); index++) {
         Module module = modules.get(index);
         renderer.drawTextLeftTop(
            vg, module.getDisplayName(), SCALE * (90.5F + state.moduleOffset(module).getEasedValue()),
            SCALE * (58.0F + index * ROW_HEIGHT), -1, 20.0F,
            module.isEnabled() ? Fonts.jelloMedium : Fonts.jelloLight
         );
      }
   }

   private static void drawPanel(long vg, float tickDelta, BackdropSampler panel,
                                 float x, float width, int rows) {
      panel.setBounds(SCALE * x, SCALE * 50.0F, SCALE * width, SCALE * ROW_HEIGHT * rows);
      NanoVGHelper.INSTANCE.drawRoundedGlowShadow(
         vg, panel.x, panel.y, panel.width, panel.height, 4.0F, 4.0F, 0.0F, PANEL_SHADOW
      );
      panel.sampleAndDraw(vg, tickDelta);
   }

   private static void drawSelector(long vg, float x, float y, float width) {
      AssetHelper assets = AssetHelper.INSTANCE;
      if (!assets.loadImage(vg, SELECTOR_TEXTURE, TabGUI.class)) {
         return;
      }
      NVGAsset image = assets.getBitmapTexture(SELECTOR_TEXTURE);
      try (NVGPaint paint = NVGPaint.calloc()) {
         NanoVG.nvgImagePattern(vg, x, y, width, SCALE * ROW_HEIGHT, 0.0F, image.getImageHandle(), 1.0F, paint);
         NanoVG.nvgBeginPath(vg);
         NanoVG.nvgRect(vg, x, y, width, SCALE * ROW_HEIGHT);
         NanoVG.nvgFillPaint(vg, paint);
         NanoVG.nvgFill(vg);
      }
   }

   @EventHandler
   public void onKeyPress(KeyPressEvent event) {
      if (state == null || mc.currentScreen != null) {
         return;
      }
      switch (event.getKeyCode()) {
         case GLFW.GLFW_KEY_UP -> state.moveSelection(-1);
         case GLFW.GLFW_KEY_DOWN -> state.moveSelection(1);
         case GLFW.GLFW_KEY_RIGHT -> state.openOrToggleModule();
         case GLFW.GLFW_KEY_LEFT -> state.moduleListOpen = false;
         default -> { }
      }
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      if (state == null) {
         return;
      }
      state.categoryPanel.beginTick();
      state.modulePanel.beginTick();
      CategoryTab selected = state.selectedTab();
      for (CategoryTab tab : state.categories) {
         tab.highlight.animateTo(tab == selected ? 7.0F : 0.0F, -1.0);
      }
      state.selectorAnimation.animateTo(state.selectedCategory * ROW_HEIGHT, 3.0);

      List<Module> modules = modulesInCategory(selected.category);
      selected.clampSelection(modules.size());
      selected.moduleSelector.animateTo(selected.selectedModule * ROW_HEIGHT, 3.0);
      for (int index = 0; index < modules.size(); index++) {
         state.moduleOffset(modules.get(index)).animateTo(index == selected.selectedModule ? 5.0F : 0.0F, 3.0);
      }
   }

   private static List<Module> modulesInCategory(Category category) {
      return Southside.INSTANCE.getModuleManager().modules.stream()
         .filter(module -> module.getCategory() == category).toList();
   }

   private static final class CategoryTab {
      private final Category category;
      private final SmoothFloat highlight = new SmoothFloat(0.0F);
      private final SmoothFloat moduleSelector = new SmoothFloat(0.0F);
      private int selectedModule;

      private CategoryTab(Category category) {
         this.category = category;
      }

      private void clampSelection(int moduleCount) {
         selectedModule = moduleCount == 0 ? 0 : MathHelper.clamp(selectedModule, 0, moduleCount - 1);
      }
   }

   private static final class TabGuiState {
      private final List<CategoryTab> categories = List.of(
         new CategoryTab(Category.Combat), new CategoryTab(Category.Misc),
         new CategoryTab(Category.Movement), new CategoryTab(Category.Player), new CategoryTab(Category.World)
      );
      private final Map<Module, SmoothFloat> moduleOffsets = new HashMap<>();
      private final SmoothFloat selectorAnimation = new SmoothFloat(0.0F);
      private final BackdropSampler categoryPanel = new BackdropSampler();
      private final BackdropSampler modulePanel = new BackdropSampler();
      private int selectedCategory;
      private boolean moduleListOpen;

      private CategoryTab selectedTab() {
         return categories.get(selectedCategory);
      }

      private SmoothFloat moduleOffset(Module module) {
         return moduleOffsets.computeIfAbsent(module, ignored -> new SmoothFloat(0.0F));
      }

      private void moveSelection(int direction) {
         if (!moduleListOpen) {
            selectedCategory = Math.floorMod(selectedCategory + direction, categories.size());
            return;
         }
         CategoryTab selected = selectedTab();
         int moduleCount = modulesInCategory(selected.category).size();
         selected.selectedModule = moduleCount == 0
            ? 0 : Math.floorMod(selected.selectedModule + direction, moduleCount);
      }

      private void openOrToggleModule() {
         CategoryTab selected = selectedTab();
         if (!moduleListOpen) {
            moduleListOpen = true;
            selected.selectedModule = 0;
            return;
         }
         List<Module> modules = modulesInCategory(selected.category);
         selected.clampSelection(modules.size());
         if (!modules.isEmpty()) {
            Module module = modules.get(selected.selectedModule);
            module.setEnabled(!module.isEnabled());
         }
      }
   }

   private static final class BackdropSampler {
      private Color top = Color.BLACK;
      private Color bottom = Color.BLACK;
      private Color previousTop = Color.BLACK;
      private Color previousBottom = Color.BLACK;
      private IntBuffer pixels;
      private int x;
      private int y;
      private int width;
      private int height;

      private void beginTick() {
         previousTop = top;
         previousBottom = bottom;
      }

      private void setBounds(float x, float y, float width, float height) {
         this.x = (int) x;
         this.y = (int) y;
         this.width = (int) width;
         this.height = (int) height;
      }

      private void sampleAndDraw(long vg, float tickDelta) {
         if (!(mc.currentScreen instanceof ChatScreen)) {
            sampleBackground();
         }
         float progress = MathHelper.clamp(tickDelta, 0.0F, 1.0F);
         NanoVGHelper.INSTANCE.fillRectGradient(
            vg, x, y, width, height, interpolate(previousTop, top, progress).getRGB(),
            interpolate(previousBottom, bottom, progress).getRGB(), NanoVGHelper.GradientDirection.DOWN
         );
      }

      private void sampleBackground() {
         int framebufferWidth = mc.getWindow().getFramebufferWidth();
         int framebufferHeight = mc.getWindow().getFramebufferHeight();
         int left = MathHelper.clamp(x, 0, framebufferWidth);
         int topEdge = MathHelper.clamp(y, 0, framebufferHeight);
         int right = MathHelper.clamp(x + width, 0, framebufferWidth);
         int bottomEdge = MathHelper.clamp(y + height, 0, framebufferHeight);
         int sampleWidth = right - left;
         int sampleHeight = bottomEdge - topEdge;
         if (sampleWidth <= 0 || sampleHeight <= 0) {
            return;
         }

         int pixelCount = sampleWidth * sampleHeight;
         if (pixels == null || pixels.capacity() < pixelCount) {
            pixels = BufferUtils.createIntBuffer(pixelCount);
         }
         pixels.clear();
         pixels.limit(pixelCount);
         int previousAlignment = GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
         try {
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
            GL11.glReadPixels(left, framebufferHeight - bottomEdge, sampleWidth, sampleHeight,
               GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixels);
         } finally {
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, previousAlignment);
         }

         Color sampledTop = GradientUtil.mixHalf(
            new Color(pixels.get(pixelCount - 1)), new Color(pixels.get(sampleWidth * (sampleHeight - 1)))
         );
         Color sampledBottom = GradientUtil.mixHalf(new Color(pixels.get(0)), new Color(pixels.get(sampleWidth - 1)));
         top = approach(top, sampledTop);
         bottom = approach(bottom, sampledBottom);
      }

      private static Color approach(Color current, Color target) {
         return new Color(
            current.getRed() + (target.getRed() - current.getRed()) / 5,
            current.getGreen() + (target.getGreen() - current.getGreen()) / 5,
            current.getBlue() + (target.getBlue() - current.getBlue()) / 5
         );
      }

      private static Color interpolate(Color previous, Color current, float progress) {
         return new Color(
            (int) MathHelper.lerp(progress, previous.getRed(), current.getRed()),
            (int) MathHelper.lerp(progress, previous.getGreen(), current.getGreen()),
            (int) MathHelper.lerp(progress, previous.getBlue(), current.getBlue())
         );
      }
   }
}
