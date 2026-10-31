package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import dev.southside.setting.TextSetting;
import java.awt.Color;

public class FakerVSBin extends Module {
   public TextSetting scrollText = new TextSetting("Scroll Text", "请输入滚动文本", false, false, "在屏幕上方滚动显示的文本内容", 2, "本影片由東方紅對戰平臺傾情贊助  本影片資源僅供學習交流使用,切勿用於其他用途");
   public NumberSetting fontSize = new NumberSetting("Font Size", 14.0F, 8.0F, 20288, 6821, 10986, 30.0F, 1.0F);
   public NumberSetting scrollSpeed = new NumberSetting("Scroll Speed", 2.0F, 0.5F, 20288, 6821, 10986, 10.0F, 0.5F);
   public float scrollOffset = 0.0F;

   public void drawScrollingText(NanoVGRenderer nanoVGRenderer, String str, float f, int n, float f2, float f3, long l) {
      float textWidth = nanoVGRenderer.getTextWidth(l, str, f, FontRegistry.wqyMicrohei);
      NoRender.getConfigurables();
      float lineHeight = nanoVGRenderer.getLineHeight(l, f, FontRegistry.wqyMicrohei);
      float scrollOffset = (float)n - this.scrollOffset;
      nanoVGRenderer.drawTextLeftTop(l, str, scrollOffset + 1.0F, f2 - lineHeight / 2.0F + 1.0F, new Color(0, 0, 0, 150).getRGB(), f, FontRegistry.wqyMicrohei);
      nanoVGRenderer.drawTextLeftTop(l, str, scrollOffset, f2 - lineHeight / 2.0F, new Color(255, 255, 255, 230).getRGB(), f, FontRegistry.wqyMicrohei);
      this.scrollOffset += f3;
      if (this.scrollOffset > (float)n + textWidth) {
         this.scrollOffset = 0.0F;
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (Module.minecraftClient.getWindow() != null) {
         String scrollText = this.scrollText.getValue();
         if (scrollText != null && !scrollText.isEmpty()) {
            float f = this.fontSize.getValue().floatValue();
            float f2 = this.scrollSpeed.getValue().floatValue();
            int scaledWidth = Module.minecraftClient.getWindow().getScaledWidth();
            int scaledHeight = Module.minecraftClient.getWindow().getScaledHeight();
            float f3 = (float)scaledHeight / 5.0F;
            NanoVGRenderer instance = NanoVGRenderer.instance;
            instance.beginFrame(74081765030516L, true, var7x -> this.drawScrollingText(instance, scrollText, f, scaledWidth, f3, f2, var7x));
         }
      }
   }

   @Override
   public void onEnable$k() {
      super.onEnable$k();
      this.scrollOffset = 0.0F;
   }

   public FakerVSBin() {
      super(Category.Render, "FakerVSBin", "滚动字幕赞助商广告。");
   }
}
