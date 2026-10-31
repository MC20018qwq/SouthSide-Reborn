package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.hud.StickerHudElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.HudSetting;
import dev.southside.setting.TextSetting;

public class HUD extends Module {
   public BooleanSetting hotbar = new BooleanSetting("Hotbar", true);
   public BooleanSetting hotbarAnimation = new BooleanSetting("Hotbar Animation", true);
   public BooleanSetting info = new BooleanSetting("Info", true);
   public TextSetting userName = new TextSetting("User Name", "请输入文本", false, false, "", 1, "Player");
   public TextSetting serverReplaceTo = new TextSetting("Server Replace to", "布吉岛", false, false, "打几把", 1, "南极岛");
   public final HudSetting sticker = new HudSetting("Sticker", new StickerHudElement());
   public static double lastFrameTime = 0.0;
   public static double doubleValue2 = 0.0;

   public static void drawBottomRightText(NanoVGRenderer nanoVGRenderer, String str, long l) {
      nanoVGRenderer.drawTextCenteredTop(
         l,
         str,
         (float)Module.minecraftClient.getWindow().getScaledWidth() - nanoVGRenderer.getTextWidth(l, str, 10.0F, FontRegistry.wqyMicrohei),
         (float)Module.minecraftClient.getWindow().getScaledHeight() - nanoVGRenderer.getLineHeight(l, 10.0F, FontRegistry.wqyMicrohei) / 2.0F,
         -1,
         10.0F,
         FontRegistry.wqyMicrohei
      );
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (this.info.getValue()) {
         String userName = this.userName.getValue();
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var2 -> drawBottomRightText(instance, userName, var2));
      }
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionDependsOnOption(124301206006595L, this.userName.getName(), this.info.getName());
   }

   public HUD() {
      super(Category.Render, "HUD", "请输入文本。", true);
   }
}
