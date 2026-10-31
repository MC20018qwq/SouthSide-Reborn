package dev.southside.config;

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

public class KeybindOption extends Option implements FocusableOption {
   public final IconButton keybindBox;
   public boolean recording = false;
   public RenderContext context;
   public final boolean[] mouseButtons = new boolean[8];

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.context = renderContext;
      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      instance.drawTextLeftTop(l, this.displayName, (float)n, (float)(n2 + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      Keybind keybind = this.getKeybind();
      String displayName = keybind.getDisplayName();
      IconButton keybindBox = this.keybindBox;
      IconButton iconButton;
      boolean flag;
      if (this.isConditionMet()) {
         IconButton iconButton2 = keybindBox;
         flag = false;
         iconButton = iconButton2;
      } else {
         flag = true;
         iconButton = keybindBox;
      }

      iconButton.setDisabled2(flag);
      if (this.keybindBox.isSelected()) {
         renderContext.pushFullScreenRegion();
         if (displayName.equals("")) {
            displayName = "Recording... (ESC to clear)";
         }

         if (!this.recording) {
            keybind.clearKeys();
            this.applyKeybind(keybind);
            this.recording = true;

            for (int i = 0; i < this.mouseButtons.length; i++) {
               boolean[] mouseButtons = this.mouseButtons;
               boolean[] flags;
               int n3;
               boolean flag2;
               if (GLFW.glfwGetMouseButton(MinecraftUtil.getWindowHandle(), i) != 1) {
                  boolean[] flags2 = mouseButtons;
                  flag2 = false;
                  n3 = i;
                  flags = flags2;
               } else {
                  flag2 = true;
                  n3 = i;
                  flags = mouseButtons;
               }

               flags[n3] = flag2;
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
      IconButton iconButton3;
      long l2;
      int n4;
      short s;
      if (this.layoutColumn != 1) {
         IconButton keybindBox2 = this.keybindBox;
         s = 736;
         n4 = n;
         l2 = l;
         iconButton3 = keybindBox2;
      } else {
         s = 224;
         n4 = n;
         l2 = l;
         iconButton3 = this.keybindBox;
      }

      iconButton3.draw(l2, 4616839855180L, (float)(n4 + s), (float)n2, renderContext);
      instance.setAlpha(l, 1.0F);
   }

   @Override
   public void onKeyPressed(int n) {
      if (this.keybindBox.isSelected()) {
         Keybind keybind = this.getKeybind();
         if (n == 256) {
            keybind.clearKeys();
            this.keybindBox.setSelected(false);
            ClickGuiScreen.instance.guiKeysEnabled = true;
            this.recording = false;
            this.context.clearRegions();
         } else {
            keybind.addKeyOnce(n);
         }

         this.applyKeybind(keybind);
      }
   }

   public KeybindOption(Field field, Object obj, String str, String str2, String str3, String str4, int n) {
      super(field, obj, str, str2, str3, str4, n);
      this.keybindBox = new IconButton(256, 32, "", SvgIcons.keybindIcon, null, 3, ColorPalette.secondary);
      this.keybindBox.setActive(true);
   }

   public Keybind getKeybind() {
      Keybind keybind = new Keybind();

      try {
         this.field.setAccessible(true);
         keybind = (Keybind)this.readFieldValue();
      } catch (IllegalAccessException illegalAccessException) {
      }

      return keybind;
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

      for (int i = 2; i < this.mouseButtons.length; i++) {
         boolean flag;
         if (GLFW.glfwGetMouseButton(windowHandle, i) == 1) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag && !this.mouseButtons[i]) {
            keybind.addKey(i, true);
            this.applyKeybind(keybind);
         }

         this.mouseButtons[i] = flag;
      }
   }
}
