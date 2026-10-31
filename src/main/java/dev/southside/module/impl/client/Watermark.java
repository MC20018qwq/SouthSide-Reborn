package dev.southside.module.impl.client;

import dev.southside.hud.WatermarkElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.TextSetting;
import lombok.Generated;

public class Watermark extends Module {
   public final ModeSetting style = new ModeSetting("Style", new String[]{"Southside", "Southside", "SigmaJello", "Old", "Retro"}, "Watermark Style", 1, 0);
   public final TextSetting clientName = new TextSetting("Client Name", "请输入客户端名称", false, false, "Watermark显示的客户端名称", 1, "Southside");
   public final HudSetting watermark = new HudSetting("Watermark", new WatermarkElement());

   public Watermark() {
      super(Category.Client, "Watermark", "漏狗", true);
   }

   @Generated
   public ModeSetting getStyle() {
      return this.style;
   }
}
