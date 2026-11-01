package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.data.OneColor;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.component.ColorPickerPopup;
import dev.southside.gui.component.ColorPickerTextures;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.util.ChatUtil;
import dev.southside.util.NextFrameTask;
import java.lang.reflect.Field;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class ColorOption extends BasicOption {
   public final GuiWidget swatchWidget = new GuiWidget(64, 32, false);
   public final boolean hasAlphaChannel;
   public ColorPickerPopup colorPickerPopup;
   public boolean pickerOpen = false;

   @Override
   public int getHeight() {
      return 32;
   }

   public ColorOption(Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn, boolean hasAlphaChannel) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
      this.hasAlphaChannel = hasAlphaChannel;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      if (ClickGuiScreen.instance != null) {
         NanoVGRenderer renderer = NanoVGRenderer.instance;
         if (!this.isConditionMet()) {
            renderer.setAlpha(nvgContext, 0.5F);
         }

         GuiWidget swatchWidget = this.swatchWidget;
         swatchWidget.setWidgetDisabled(!this.isConditionMet());
         int layoutX = this.layoutColumn == 1 ? x : x + 512;

         OneColor color;
         try {
            color = (OneColor)this.readFieldValue();
         } catch (IllegalAccessException illegalAccessException) {
            return;
         }

         renderer.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 16), this.textColor, 14.0F, FontRegistry.defaultFont);
         this.swatchWidget.updateMouseState((float)(layoutX + 416), (float)y, renderContext);
         renderer.drawRoundedOutline(nvgContext, (float)(layoutX + 415), (float)(y - 1), 64.0F, 32.0F, -11972772, 12.0F, 2.0F);
         String alphaGridPath = ColorPickerTextures.alphaGrid.path;
         float imageX = (float)(layoutX + 420);
         float imageY = (float)(y + 4);
         Class textureOwner = this.getClass();
         renderer.drawImageRounded(nvgContext, alphaGridPath, imageX, imageY, 56.0F, 24.0F, 8.0F, textureOwner);
         renderer.drawRoundedRect(nvgContext, (float)(layoutX + 420), (float)(y + 4), 56.0F, 24.0F, color.getArgb(), 8.0F);
         if (this.swatchWidget.wasClicked() && !this.pickerOpen) {
            OneColor initialPickerColor = new OneColor(color.getArgb());
            new NextFrameTask(() -> this.openColorPickerPopup(initialPickerColor, renderContext));
         }

         if (ClickGuiScreen.instance.activeColorPicker != this.colorPickerPopup) {
            this.pickerOpen = false;
         } else if (this.pickerOpen) {
            try {
               boolean sameColor = ClickGuiScreen.instance.getPickerColor().toAwtColor().equals(((OneColor)this.field.get(this.boundObject)).toAwtColor());
               if (!sameColor) {
                  Object boundColorValue = this.field.get(this.boundObject);
                  ((OneColor)boundColorValue).copyFrom(ClickGuiScreen.instance.getPickerColor());
                  this.fireChangeListeners();
               }
            } catch (IllegalAccessException illegalAccessException2) {
            }
         }

         renderer.setAlpha(nvgContext, 1.0F);
      }
   }

   public void commitColorPickerResult(OneColor color) {
      try {
         this.writeFieldValue(color);
      } catch (IllegalAccessException illegalAccessException) {
         Object[] messageArguments = new Object[0];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText message = Text.empty().append(ChatUtil.chatPrefix);
            String messageTemplate = "?";
            String formattedMessage = messageTemplate;

            for (Object argument : messageArguments) {
               String formatInput;
               String placeholderPattern;
               String replacementText;
               if (argument != null) {
                  String nonNullPattern = "\\{}";
                  replacementText = argument.toString();
                  placeholderPattern = nonNullPattern;
                  formatInput = formattedMessage;
               } else {
                  replacementText = "null";
                  placeholderPattern = "\\{}";
                  formatInput = formattedMessage;
               }

               formattedMessage = formatInput.replaceFirst(placeholderPattern, replacementText);
            }

            chatHud.addMessage(message.append(Text.literal(formattedMessage)));
         }
      }
   }

   public void openColorPickerPopup(OneColor color, RenderContext renderContext) {
      this.pickerOpen = true;
      this.colorPickerPopup = new ColorPickerPopup(color, renderContext.getMouseX(), renderContext.getMouseY(), this.hasAlphaChannel, renderContext);
      ClickGuiScreen.instance.openColorPicker(this.colorPickerPopup);
   }
}
