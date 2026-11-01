package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.data.ColorPalette;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.IconButton;
import dev.southside.module.Keybind;
import dev.southside.util.MinecraftUtil;
import dev.southside.util.render.SvgIcons;
import java.lang.reflect.Field;
import org.lwjgl.glfw.GLFW;

public class KeybindOption extends BasicOption implements FocusableOption {
   public final IconButton keybindBox;
   public boolean recording = false;
   public RenderContext context;
   public final boolean[] mouseButtons = new boolean[8];

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      this.context = renderContext;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      Keybind keybind = this.getKeybind();
      String displayName = keybind.getDisplayName();
      IconButton inputButton = this.keybindBox;
      inputButton.setWidgetDisabled(!this.isConditionMet());
      if (this.keybindBox.isSelected()) {
         renderContext.pushFullScreenRegion();
         if (displayName.equals("")) {
            displayName = "Recording... (ESC to clear)";
         }

         if (!this.recording) {
            keybind.clearKeys();
            this.applyKeybind(keybind);
            this.recording = true;

            for (int buttonIndex = 0; buttonIndex < this.mouseButtons.length; buttonIndex++) {
               boolean[] buttonStates = this.mouseButtons;
               boolean[] targetStates;
               int targetIndex;
               boolean pressed;
               if (GLFW.glfwGetMouseButton(MinecraftUtil.getWindowHandle(), buttonIndex) != 1) {
                  pressed = false;
                  targetIndex = buttonIndex;
                  targetStates = buttonStates;
               } else {
                  pressed = true;
                  targetIndex = buttonIndex;
                  targetStates = buttonStates;
               }

               targetStates[targetIndex] = pressed;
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
      } else if (displayName.equals("")) {
         displayName = "NONE";
      }

      this.keybindBox.setText(displayName);
      boolean wideLayout = this.layoutColumn != 1;
      IconButton inputWidget = this.keybindBox;
      int horizontalOffset = wideLayout ? 736 : 224;
      inputWidget.draw(nvgContext, (float)(x + horizontalOffset), (float)y, renderContext);
      renderer.setAlpha(nvgContext, 1.0F);
   }

   @Override
   public void onKeyPressed(int keyCode) {
      if (this.keybindBox.isSelected()) {
         Keybind keybind = this.getKeybind();
         if (keyCode == 256) {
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

   public KeybindOption(Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
      this.keybindBox = new IconButton(256, 32, "", SvgIcons.keybindIcon, null, 3, ColorPalette.secondary);
      this.keybindBox.setHighlightSelection(true);
   }

   public Keybind getKeybind() {
      Keybind resolvedKeybind = new Keybind();

      try {
         this.field.setAccessible(true);
         resolvedKeybind = (Keybind)this.readFieldValue();
      } catch (IllegalAccessException illegalAccessException) {
      }

      return resolvedKeybind;
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public boolean hasActiveInput() {
      return this.recording;
   }

   public void applyKeybind(Keybind keybind) {
      try {
         this.writeFieldValue(keybind);
      } catch (IllegalAccessException illegalAccessException) {
      }
   }

   public void pollMouseButtons(Keybind keybind) {
      long windowHandle = MinecraftUtil.getWindowHandle();

      for (int buttonIndex = 2; buttonIndex < this.mouseButtons.length; buttonIndex++) {
         boolean pressed = GLFW.glfwGetMouseButton(windowHandle, buttonIndex) == 1;

         if (pressed && !this.mouseButtons[buttonIndex]) {
            keybind.addKey(buttonIndex, true);
            this.applyKeybind(keybind);
         }

         this.mouseButtons[buttonIndex] = pressed;
      }
   }
}
