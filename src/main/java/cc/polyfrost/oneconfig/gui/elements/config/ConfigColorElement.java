package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.internal.assets.Images;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.component.ColorPickerPopup;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.utils.ChatUtils;
import cc.polyfrost.oneconfig.utils.RenderTickDelay;
import java.lang.reflect.Field;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class ConfigColorElement extends BasicOption {
   private final GuiWidget swatch = new GuiWidget(64, 32, false);
   private final boolean allowAlpha;
   private ColorPickerPopup picker;
   private boolean open;

   public ConfigColorElement(Field field, Object boundObject, String displayName, String description,
                             String category, String subcategory, int size, boolean allowAlpha) {
      super(field, boundObject, displayName, description, category, subcategory, size);
      this.allowAlpha = allowAlpha;
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      if (ClickGuiScreen.instance == null) {
         return;
      }
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }
      this.swatch.setWidgetDisabled(!this.isConditionMet());
      int layoutX = this.layoutColumn == 1 ? x : x + 512;
      OneColor color;
      try {
         color = (OneColor)this.readFieldValue();
      } catch (IllegalAccessException ignored) {
         return;
      }

      renderer.drawTextLeftTop(nvgContext, this.displayName, x, y + 16, this.textColor, 14.0F, Fonts.defaultFont);
      this.swatch.updateMouseState(layoutX + 416, y, renderContext);
      renderer.drawRoundedOutline(nvgContext, layoutX + 415, y - 1, 64.0F, 32.0F, Colors.GRAY_300, 12.0F, 2.0F);
      renderer.drawImageRounded(nvgContext, Images.ALPHA_GRID.filePath, layoutX + 420, y + 4,
         56.0F, 24.0F, 8.0F, this.getClass());
      renderer.drawRoundedRect(nvgContext, layoutX + 420, y + 4, 56.0F, 24.0F, color.getArgb(), 8.0F);
      if (this.swatch.wasClicked() && !this.open) {
         OneColor initialColor = new OneColor(color.getArgb());
         new RenderTickDelay(() -> this.openColorPicker(initialColor, renderContext));
      }

      if (ClickGuiScreen.instance.activeColorPicker != this.picker) {
         this.open = false;
      } else if (this.open) {
         try {
            if (!ClickGuiScreen.instance.getPickerColor().toAwtColor().equals(((OneColor)this.field.get(this.boundObject)).toAwtColor())) {
               ((OneColor)this.field.get(this.boundObject)).copyFrom(ClickGuiScreen.instance.getPickerColor());
               this.fireChangeListeners();
            }
         } catch (IllegalAccessException ignored) {
         }
      }
      renderer.setAlpha(nvgContext, 1.0F);
   }

   protected void setColor(OneColor color) {
      try {
         this.writeFieldValue(color);
      } catch (IllegalAccessException ignored) {
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText message = Text.empty().append(ChatUtils.chatPrefix);
            chatHud.addMessage(message.append(Text.literal("?")));
         }
      }
   }

   private void openColorPicker(OneColor color, RenderContext renderContext) {
      this.open = true;
      this.picker = new ColorPickerPopup(color, renderContext.getMouseX(), renderContext.getMouseY(), this.allowAlpha, renderContext);
      ClickGuiScreen.instance.openColorPicker(this.picker);
   }
}
