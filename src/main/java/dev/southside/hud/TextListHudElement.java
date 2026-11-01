package dev.southside.hud;

import cc.polyfrost.oneconfig.config.core.OneColor;
import dev.southside.event.EventManager;
import dev.southside.event.Stage;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.TickEvent;
import cc.polyfrost.oneconfig.config.options.impl.Color;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import dev.southside.utils.ClientPlatform;
import dev.southside.utils.render.MatrixStackWrapper;
import dev.southside.utils.render.TextRenderUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public abstract class TextListHudElement extends BackgroundHudElement {
   public transient List<String> entries = new ArrayList<>();
   public Color textColor = new Color("Text Color", new OneColor(255, 255, 255));
   public Dropdown textType = new Dropdown("Text Type", new String[]{"No Shadow", "Shadow", "Full Shadow"}, "", 1, 0);

   public void drawText(String str, float f, float f2, float f3) {
      TextRenderUtil.drawString(
         str, f, f2, this.textColor.getValue().getArgb(), TextRenderUtil.TextShadowType.fromOrdinal(this.textType.getValue()), f3
      );
   }

   public abstract void collectEntries(List list, boolean flag);

   public TextListHudElement(int x, int y) {
      super(x, y);
      EventManager.instance.register(new TextListHudElement.HudListRefresher());
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      if (this.entries == null) {
         return 0.0F;
      } else {
         float f2 = 0.0F;

         for (String str : this.entries) {
            f2 = Math.max(f2, this.measureTextWidth(str, f));
         }

         return f2;
      }
   }

   public TextListHudElement(
      float x,
      float y,
      float scale,
      boolean background,
      boolean roundedCorners,
      float cornerRadius,
      float xPadding,
      float yPadding,
      OneColor backgroundColor,
      boolean outlineBorder,
      float borderThickness,
      OneColor borderColor
   ) {
      super(x, y, scale, background, roundedCorners, cornerRadius, xPadding, yPadding, backgroundColor, outlineBorder, borderThickness, borderColor);
      EventManager.instance.register(new TextListHudElement.HudListRefresher());
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return this.entries == null ? 0.0F : (float)(this.entries.size() * 12 - 4) * f;
   }

   public TextListHudElement() {
      this(0, 0);
   }

   public void onListUpdated(List list, boolean flag) {
   }

   public float measureTextWidth(String str, float f) {
      return (float)ClientPlatform.getRenderer().getTextWidth(str) * f;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      if (this.entries != null && this.entries.size() != 0) {
         float f4 = f2;

         for (String str : this.entries) {
            this.drawText(str, f, f4, f3);
            f4 += 12.0F * f3;
         }
      }
   }

   @Override
   public boolean canRenderBgLayer() {
      return super.canRenderBgLayer() && this.entries != null && this.entries.size() > 0;
   }

   @Override
   public void refreshContent(boolean flag) {
      this.onListUpdated(this.entries, flag);
   }

   public class HudListRefresher {
      @EventHandler
      public void onClientTickPost(TickEvent clientTickPostEvent) {
         if (clientTickPostEvent.getState() == Stage.PRE && TextListHudElement.this.shouldDisplay()) {
            TextListHudElement.this.entries.clear();
            TextListHudElement.this.collectEntries(TextListHudElement.this.entries, HudManager.renderingDisabled);
         }
      }

      private HudListRefresher() {
      }
   }
}
