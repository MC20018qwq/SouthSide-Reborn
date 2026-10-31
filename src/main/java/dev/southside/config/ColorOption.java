package dev.southside.config;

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

public class ColorOption extends Option {
   public final GuiWidget swatchWidget = new GuiWidget(64, 130596763964633L, 32, false);
   public final boolean hasAlphaChannel;
   public ColorPickerPopup colorPickerPopup;
   public boolean pickerOpen = false;

   @Override
   public int getHeight() {
      return 32;
   }

   public ColorOption(Field field, Object obj, String str, String str2, long l, String str3, String str4, short s, int n, boolean flag) {
      super(field, obj, str, str2, str3, str4, n);
      this.hasAlphaChannel = flag;
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      if (ClickGuiScreen.instance != null) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         if (!this.isConditionMet()) {
            instance.setAlpha(l, 0.5F);
         }

         GuiWidget swatchWidget = this.swatchWidget;
         GuiWidget guiWidget;
         boolean flag;
         if (this.isConditionMet()) {
            GuiWidget guiWidget2 = swatchWidget;
            flag = false;
            guiWidget = guiWidget2;
         } else {
            flag = true;
            guiWidget = swatchWidget;
         }

         guiWidget.setDisabled2(flag);
         int n3;
         if (this.layoutColumn == 1) {
            n3 = n;
         } else {
            n3 = n + 512;
         }

         OneColor oneColor;
         try {
            oneColor = (OneColor)this.readFieldValue();
         } catch (IllegalAccessException illegalAccessException) {
            return;
         }

         instance.drawTextLeftTop(l, this.displayName, (float)n, (float)(n2 + 16), this.textColor, 14.0F, FontRegistry.defaultFont);
         this.swatchWidget.updateMouseState((float)(n3 + 416), 35760205524711L, (float)n2, renderContext);
         instance.drawRoundedOutline(l, (float)(n3 + 415), (float)(n2 - 1), 64.0F, 82259409755868L, 32.0F, -11972772, 12.0F, 2.0F);
         String path = ColorPickerTextures.alphaGrid.path;
         float f = (float)(n3 + 420);
         float f2 = (float)(n2 + 4);
         long l2 = 92111772782911L;
         Class classValue = this.getClass();
         float f3 = 8.0F;
         float f4 = 24.0F;
         float f5 = 56.0F;
         float f6 = f2;
         float f7 = f;
         String str = path;
         instance.drawImageRounded(l, str, f7, f6, f5, f4, f3, classValue);
         instance.drawRoundedRect(l, (float)(n3 + 420), (float)(n2 + 4), 56.0F, 51467338689617L, 24.0F, oneColor.getArgb(), 8.0F);
         if (this.swatchWidget.wasClicked() && !this.pickerOpen) {
            OneColor oneColor2 = new OneColor(oneColor.getArgb());
            new NextFrameTask(() -> this.openColorPickerPopup(oneColor2, renderContext));
         }

         if (ClickGuiScreen.instance.activeColorPicker != this.colorPickerPopup) {
            this.pickerOpen = false;
         } else if (this.pickerOpen) {
            try {
               boolean flag2 = ClickGuiScreen.instance.getPickerColor().toAwtColor().equals(((OneColor)this.field.get(this.boundObject)).toAwtColor());
               if (!flag2) {
                  Object obj = this.field.get(this.boundObject);
                  ((OneColor)obj).copyFrom(ClickGuiScreen.instance.getPickerColor());
                  this.fireChangeListeners();
               }
            } catch (IllegalAccessException illegalAccessException2) {
            }
         }

         instance.setAlpha(l, 1.0F);
      }
   }

   public void commitColorPickerResult(OneColor oneColor) {
      try {
         this.writeFieldValue(oneColor);
      } catch (IllegalAccessException illegalAccessException) {
         Object[] objs = new Object[0];
         Object[] objs2 = objs;
         Object[] objs3 = objs2;
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud2 = chatHud;
            String str = "?";
            Object[] objs4 = objs3;
            String str2 = str;

            for (Object obj : objs4) {
               String str3;
               String str4;
               String str5;
               if (obj != null) {
                  String str6 = "\\{}";
                  str5 = obj.toString();
                  str4 = str6;
                  str3 = str2;
               } else {
                  str5 = "null";
                  str4 = "\\{}";
                  str3 = str2;
               }

               str2 = str3.replaceFirst(str4, str5);
            }

            chatHud2.addMessage(mutableText.append(Text.literal(str2)));
         }
      }
   }

   public void openColorPickerPopup(OneColor oneColor, RenderContext renderContext) {
      this.pickerOpen = true;
      this.colorPickerPopup = new ColorPickerPopup(oneColor, renderContext.getMouseX(), renderContext.getMouseY(), this.hasAlphaChannel, renderContext);
      ClickGuiScreen.instance.openColorPicker(this.colorPickerPopup);
   }
}
