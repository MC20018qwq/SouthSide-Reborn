package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.util.render.ScissorStack;
import java.awt.Color;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

public final class CustomButton extends PressableWidget {
   public final AnimatedPalette palette = new AnimatedPalette(
      new ColorPalette(new Color(32, 32, 32, 150).getRGB(), new Color(255, 255, 255, 100).getRGB(), 30997326182528L, new Color(21, 21, 21, 205).getRGB()), 200
   );
   public static final CustomButton.NarrationProvider DEFAULT_NARRATION = CustomButton::isMouseOver;
   public final CustomButton.ButtonPressListener pressAction;
   public final CustomButton.NarrationProvider narration;
   public final CustomButton.TextAlignment alignment;
   public static boolean disabled = false;

   public static boolean isMouseOver(int n, int n2, int n3, int n4, int n5, int n6) {
      boolean flag;
      if (n5 >= n && n5 <= n + n3 && n6 >= n2 && n6 <= n2 + n4) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static CustomButton.ButtonBuilder create(Text text, CustomButton.ButtonPressListener buttonPressListener, CustomButton.TextAlignment textAlignment) {
      return new CustomButton.ButtonBuilder(text, buttonPressListener, textAlignment);
   }

   public CustomButton(
      int n,
      int n2,
      int n3,
      int n4,
      CustomButton.TextAlignment textAlignment,
      Text text,
      long l,
      CustomButton.ButtonPressListener buttonPressListener,
      CustomButton.NarrationProvider narrationProvider
   ) {
      super(n, n2, n3, n4, text);
      this.pressAction = buttonPressListener;
      this.narration = narrationProvider;
      this.alignment = textAlignment;
   }

   @Override
   protected void renderWidget(DrawContext drawContext, int n, int n2, float f) {
      if (this.visible) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         ScissorStack instance2 = ScissorStack.instance;
         int n3 = Math.max(10, Math.round((float)this.height * 0.4F));
         float f2 = (float)this.height * 0.22F;
         int n4 = Math.max(6, Math.round((float)this.height * 0.3F));
         int x = this.getX();
         int y = this.getY();
         long l = 101315912327818L;
         int height = this.height;
         int width = this.width;
         int n5 = y;
         int n6 = x;
         boolean flag = isMouseOver(n6, n5, width, height, n, n2);
         int n7 = this.palette.getStateColor(flag, this.isFocused());
         if (!this.active) {
            Color color = new Color(n7, true);
            n7 = new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(120, color.getAlpha() / 2)).getRGB();
         }

         int n8;
         if (this.active) {
            n8 = new Color(255, 255, 255, 190).getRGB();
         } else {
            n8 = new Color(255, 255, 255, 90).getRGB();
         }

         int n9 = n8;
         int n10 = n7;
         instance.beginFrame(74081765030516L, true, var8 -> this.drawButton(instance, n3, n10, f2, n9, instance2, n4, var8));
      }
   }

   @Override
   public void onPress() {
      this.pressAction.onButtonPress(this);
   }

   public static MutableText isMouseOver(Supplier supplier) {
      return (MutableText)supplier.get();
   }

   @Override
   protected MutableText getNarrationMessage() {
      return this.narration.getNarrationText(this::getNarrationText);
   }

   public static void isMouseOver(boolean flag) {
      disabled = flag;
   }

   public void drawButton(NanoVGRenderer nanoVGRenderer, int n, int n2, float f, int n3, ScissorStack scissorStack, int n4, long l) {
      float f2 = nanoVGRenderer.getTextWidth(l, this.getMessage().getString(), (float)n, FontRegistry.interRegular);
      boolean flag = false;
      nanoVGRenderer.drawRoundedRect(l, (float)this.getX(), (float)this.getY(), (float)this.width, 51467338689617L, (float)this.height, n2, f);
      switch (this.alignment) {
         case LEFT:
            nanoVGRenderer.drawTextLeftTop(
               l,
               this.getMessage().getString(),
               (float)this.getX() + (float)this.height / 2.0F,
               (float)this.getY() + (float)this.height / 2.0F,
               n3,
               (float)n,
               FontRegistry.interRegular
            );
            scissorStack.pushScissor(l, (float)this.getX(), 123779087867067L, (float)this.getY(), (float)n4, (float)this.height);
            nanoVGRenderer.drawRoundedRect(l, (float)this.getX(), (float)this.getY(), (float)this.width, 51467338689617L, (float)this.height, n2, f);
            scissorStack.reset(l);
            break;
         case CENTER:
            nanoVGRenderer.drawTextCenterTop(
               l,
               this.getMessage().getString(),
               (float)this.getX() + (float)this.width / 2.0F,
               (float)this.getY() + (float)this.height / 2.0F,
               n3,
               (float)n,
               FontRegistry.interRegular
            );
            break;
         case RIGHT:
            nanoVGRenderer.drawTextLeftTop(
               l,
               this.getMessage().getString(),
               (float)(this.getX() + this.width) - (float)this.height / 2.0F - f2,
               (float)this.getY() + (float)this.height / 2.0F,
               n3,
               (float)n,
               FontRegistry.interRegular
            );
            scissorStack.pushScissor(l, (float)(this.getX() + this.width - n4), 123779087867067L, (float)this.getY(), (float)n4, (float)this.height);
            nanoVGRenderer.drawRoundedRect(l, (float)this.getX(), (float)this.getY(), (float)this.width, 51467338689617L, (float)this.height, n2, f);
            scissorStack.reset(l);
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.active && this.visible) {
         int x = this.getX();
         int y = this.getY();
         long l = 101315912327818L;
         int n2 = (int)d;
         int n3 = (int)d2;
         int n4 = n2;
         int height = this.height;
         int width = this.width;
         int n5 = y;
         int n6 = x;
         if (isMouseOver(n6, n5, width, height, n4, n3)) {
            this.onClick(d, d2);
            return true;
         }
      }

      return false;
   }

   public MutableText getNarrationText() {
      return super.getNarrationMessage();
   }

   @Override
   protected void appendClickableNarrations(NarrationMessageBuilder narrationMessageBuilder) {
      this.appendDefaultNarrations(narrationMessageBuilder);
   }

   public static class ButtonBuilder {
      public final Text text;
      public final CustomButton.ButtonPressListener pressAction;
      @Nullable
      public Tooltip tooltip;
      public int posX;
      public int posY;
      public int width = 150;
      public int height = 20;
      public CustomButton.TextAlignment alignment;
      public CustomButton.NarrationProvider narration = CustomButton.DEFAULT_NARRATION;

      public CustomButton.ButtonBuilder tooltip(Tooltip tooltip2) {
         this.tooltip = tooltip2;
         return this;
      }

      public CustomButton.ButtonBuilder narration(CustomButton.NarrationProvider narrationProvider) {
         this.narration = narrationProvider;
         return this;
      }

      public CustomButton.ButtonBuilder width(int n) {
         this.width = n;
         return this;
      }

      public CustomButton.ButtonBuilder position(int n, int n2) {
         this.posX = n;
         this.posY = n2;
         return this;
      }

      public CustomButton.ButtonBuilder size(int n, int n2) {
         this.width = n;
         this.height = n2;
         return this;
      }

      public CustomButton.ButtonBuilder alignment(CustomButton.TextAlignment textAlignment) {
         this.alignment = textAlignment;
         return this;
      }

      public ButtonBuilder(Text text, CustomButton.ButtonPressListener buttonPressListener, CustomButton.TextAlignment textAlignment) {
         this.text = text;
         this.pressAction = buttonPressListener;
         this.alignment = textAlignment;
      }

      public CustomButton build() {
         CustomButton customButton = new CustomButton(
            this.posX, this.posY, this.width, this.height, this.alignment, this.text, 101989094684699L, this.pressAction, this.narration
         );
         customButton.setTooltip(this.tooltip);
         return customButton;
      }

      public CustomButton.ButtonBuilder bounds(int n, int n2, int n3, int n4) {
         return this.position(n, n2).size(n3, n4);
      }
   }

   public interface ButtonPressListener {
      void onButtonPress(CustomButton customButton);
   }

   public interface NarrationProvider {
      MutableText getNarrationText(Supplier<MutableText> supplier);
   }

   public static enum TextAlignment {
      LEFT,
      CENTER,
      RIGHT;

      public static final CustomButton.TextAlignment[] VALUES = allValues();

      public static CustomButton.TextAlignment[] allValues() {
         return new CustomButton.TextAlignment[]{LEFT, CENTER, RIGHT};
      }

      public static CustomButton.TextAlignment byName(String str) {
         return Enum.valueOf(CustomButton.TextAlignment.class, str);
      }
   }
}
