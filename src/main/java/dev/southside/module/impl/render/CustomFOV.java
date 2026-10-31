package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.GetFovMultiplierEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;

public class CustomFOV extends Module {
   public final NumberSetting FOV = new NumberSetting("FOV", 90, 10, 300, 1);

   @EventTarget
   public void onGetFovMultiplier(GetFovMultiplierEvent getFovMultiplierEvent) {
      float f = this.FOV.getValue().floatValue();
      float f2 = (float)Module.minecraftClient.options.getFov().getValue().intValue();
      if (f2 != 0.0F) {
         getFovMultiplierEvent.setFovMultiplier(f / f2);
      }
   }

   public CustomFOV() {
      super(Category.Render, "CustomFOV", "自定义视角场大小。");
   }
}
