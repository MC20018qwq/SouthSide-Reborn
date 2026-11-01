package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.gui.elements.IFocusable;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import dev.southside.gui.clickgui.ClickGuiScreen;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.IconButton;
import dev.southside.module.Keybind;
import dev.southside.utils.MinecraftUtil;
import java.lang.reflect.Field;
import org.lwjgl.glfw.GLFW;

public class ConfigKeyBind extends BasicOption implements IFocusable {
   private final IconButton keybindBox;
   private final boolean[] mouseButtons = new boolean[GLFW.GLFW_MOUSE_BUTTON_LAST + 1];
   private boolean recording;
   private RenderContext context;

   public ConfigKeyBind(Field field, Object boundObject, String displayName, String description,
                        String category, String subcategory, int size) {
      super(field, boundObject, displayName, description, category, subcategory, size);
      this.keybindBox = new IconButton(256, 32, "", SVGs.KEYSTROKE, null,
         IconButton.ALIGNMENT_JUSTIFIED, ColorPalette.SECONDARY);
      this.keybindBox.setHighlightSelection(true);
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      this.context = renderContext;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }
      renderer.drawTextLeftTop(nvgContext, this.displayName, x, y + 17, this.textColor, 14.0F, Fonts.defaultFont);
      Keybind keybind = this.getKeybind();
      String text = keybind.getDisplayName();
      this.keybindBox.setWidgetDisabled(!this.isConditionMet());
      if (this.keybindBox.isSelected()) {
         renderContext.pushFullScreenRegion();
         if (text.isEmpty()) {
            text = "Recording... (ESC to clear)";
         }
         if (!this.recording) {
            keybind.clearKeys();
            this.applyKeybind(keybind);
            this.recording = true;
            for (int button = 0; button < this.mouseButtons.length; button++) {
               this.mouseButtons[button] = GLFW.glfwGetMouseButton(MinecraftUtil.getWindowHandle(), button) == GLFW.GLFW_PRESS;
            }
         } else if (keybind.getKeyCount() != 0 && !keybind.isHeld()) {
            this.keybindBox.setSelected(false);
            this.recording = false;
            ClickGuiScreen.instance.guiKeysEnabled = true;
            renderContext.clearRegions();
         } else {
            ClickGuiScreen.instance.guiKeysEnabled = false;
            this.pollMouseButtons(keybind);
         }
      } else if (text.isEmpty()) {
         text = "NONE";
      }
      this.keybindBox.setText(text);
      this.keybindBox.draw(nvgContext, x + (this.layoutColumn != 1 ? 736 : 224), y, renderContext);
      renderer.setAlpha(nvgContext, 1.0F);
   }

   @Override
   public void onKeyPressed(int keyCode) {
      if (this.keybindBox.isSelected()) {
         Keybind keybind = this.getKeybind();
         if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            keybind.clearKeys();
            this.keybindBox.setSelected(false);
            ClickGuiScreen.instance.guiKeysEnabled = true;
            this.recording = false;
            this.context.clearRegions();
         } else {
            keybind.addKeyOnce(keyCode);
         }
         this.applyKeybind(keybind);
      }
   }

   private Keybind getKeybind() {
      Keybind keybind = new Keybind();
      try {
         this.field.setAccessible(true);
         keybind = (Keybind)this.readFieldValue();
      } catch (IllegalAccessException ignored) {
      }
      return keybind;
   }

   private void applyKeybind(Keybind keybind) {
      try {
         this.writeFieldValue(keybind);
      } catch (IllegalAccessException ignored) {
      }
   }

   private void pollMouseButtons(Keybind keybind) {
      long window = MinecraftUtil.getWindowHandle();
      for (int button = GLFW.GLFW_MOUSE_BUTTON_MIDDLE; button < this.mouseButtons.length; button++) {
         boolean pressed = GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS;
         if (pressed && !this.mouseButtons[button]) {
            keybind.addKey(button, true);
            this.applyKeybind(keybind);
         }
         this.mouseButtons[button] = pressed;
      }
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public boolean hasFocus() {
      return this.recording;
   }
}
