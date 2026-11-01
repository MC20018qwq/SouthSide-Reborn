/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2023 Polyfrost.
 *   <https://polyfrost.cc> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.cc/legal/oneconfig/additional-terms>
 */

package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.gui.elements.IFocusable;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import cc.polyfrost.oneconfig.gui.OneConfigGui;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.utils.InputHandler;
import cc.polyfrost.oneconfig.gui.elements.BasicButton;
import cc.polyfrost.oneconfig.config.core.OneKeyBind;
import cc.polyfrost.oneconfig.libs.universal.UMinecraft;
import java.lang.reflect.Field;
import org.lwjgl.glfw.GLFW;

public class ConfigKeyBind extends BasicOption implements IFocusable {
   private final BasicButton button;
   private final boolean[] mouseButtons = new boolean[GLFW.GLFW_MOUSE_BUTTON_LAST + 1];
   private boolean clicked;
   private InputHandler inputHandler;

   public ConfigKeyBind(Field field, Object parent, String name, String description,
                        String category, String subcategory, int size) {
      super(field, parent, name, description, category, subcategory, size);
      this.button = new BasicButton(256, 32, "", SVGs.KEYSTROKE, null,
         BasicButton.ALIGNMENT_JUSTIFIED, ColorPalette.SECONDARY);
      this.button.setToggleable(true);
   }

   @Override
   public void draw(long nvgContext, int x, int y, InputHandler renderContext) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      this.inputHandler = renderContext;
      if (!this.isEnabled()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }
      renderer.drawText(nvgContext, this.name, x, y + 17, this.nameColor, 14.0F, Fonts.defaultFont);
      OneKeyBind keybind = this.getKeyBind();
      String text = keybind.getDisplay();
      this.button.disable(!this.isEnabled());
      if (this.button.isToggled()) {
         renderContext.blockAllInput();
         if (text.isEmpty()) {
            text = "Recording... (ESC to clear)";
         }
         if (!this.clicked) {
            keybind.clearKeys();
            this.setKeyBind(keybind);
            this.clicked = true;
            for (int button = 0; button < this.mouseButtons.length; button++) {
               this.mouseButtons[button] = GLFW.glfwGetMouseButton(UMinecraft.getWindowHandle(), button) == GLFW.GLFW_PRESS;
            }
         } else if (keybind.getSize() != 0 && !keybind.isActive()) {
            this.button.setToggled(false);
            this.clicked = false;
            OneConfigGui.INSTANCE.allowClose = true;
            renderContext.stopBlockingInput();
         } else {
            OneConfigGui.INSTANCE.allowClose = false;
            this.pollMouseButtons(keybind);
         }
      } else if (text.isEmpty()) {
         text = "NONE";
      }
      this.button.setText(text);
      this.button.draw(nvgContext, x + (this.size != 1 ? 736 : 224), y, renderContext);
      renderer.setAlpha(nvgContext, 1.0F);
   }

   @Override
   public void onKeyPressed(int keyCode) {
      if (this.button.isToggled()) {
         OneKeyBind keybind = this.getKeyBind();
         if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            keybind.clearKeys();
            this.button.setToggled(false);
            OneConfigGui.INSTANCE.allowClose = true;
            this.clicked = false;
            this.inputHandler.stopBlockingInput();
         } else {
            keybind.addKey(keyCode);
         }
         this.setKeyBind(keybind);
      }
   }

   private OneKeyBind getKeyBind() {
      OneKeyBind keybind = new OneKeyBind();
      try {
         this.field.setAccessible(true);
         keybind = (OneKeyBind)this.get();
      } catch (IllegalAccessException ignored) {
      }
      return keybind;
   }

   private void setKeyBind(OneKeyBind keybind) {
      try {
         this.set(keybind);
      } catch (IllegalAccessException ignored) {
      }
   }

   private void pollMouseButtons(OneKeyBind keybind) {
      long window = UMinecraft.getWindowHandle();
      for (int button = GLFW.GLFW_MOUSE_BUTTON_MIDDLE; button < this.mouseButtons.length; button++) {
         boolean pressed = GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS;
         if (pressed && !this.mouseButtons[button]) {
            keybind.addKey(button, true);
            this.setKeyBind(keybind);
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
      return this.clicked;
   }
}
