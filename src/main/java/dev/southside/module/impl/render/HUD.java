package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Text;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.event.events.Render2DEvent;
import dev.southside.gui.hud.StickerHudElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;

public class HUD extends Module {
   public final Switch hotbar = new Switch("Hotbar", true);
   public final Switch hotbarAnimation = new Switch("Hotbar Animation", true);
   public final Switch info = new Switch("Info", true);
   public final Text userName = new Text("User Name", "请输入文本", false, false, "", 1, "Player");
   public final Text serverReplaceTo = new Text("Server Replace to", "布吉岛", false, false, "打几把", 1, "南极岛");
   public final cc.polyfrost.oneconfig.config.options.impl.HUD sticker =
      new cc.polyfrost.oneconfig.config.options.impl.HUD("Sticker", new StickerHudElement());

   public HUD() {
      super(Category.Render, "HUD", "请输入文本。", true);
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      addDependency(userName.getLabel(), info.getLabel());
   }

   @EventHandler
   public void onRender(Render2DEvent event) {
      if (info.getValue()) {
         NanoVGHelper renderer = NanoVGHelper.INSTANCE;
         renderer.setupAndDraw(true, context -> drawBottomRightText(renderer, userName.getValue(), context));
      }
   }

   public static void drawBottomRightText(NanoVGHelper renderer, String text, long context) {
      float x = mc.getWindow().getGuiScaledWidth() - renderer.getTextWidth(context, text, 10.0F, Fonts.WQY);
      float y = mc.getWindow().getGuiScaledHeight() - renderer.getTextHeight(context, 10.0F, Fonts.WQY) / 2.0F;
      renderer.drawTextWithFormatting(context, text, x, y, -1, 10.0F, Fonts.WQY);
   }
}
