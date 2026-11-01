package dev.southside.hud;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.setting.HudSetting;
import dev.southside.util.render.MatrixStackWrapper;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class HudManager {
   public static final ConcurrentHashMap<HudSetting, HudElement> elements = new ConcurrentHashMap<>();
   public static final ArrayList<BasicOption> options = new ArrayList<>();
   public static boolean renderingDisabled = false;



   public static void rebuildHudElements() {

      for (HudSetting hudSetting : elements.keySet()) {
         if (hudSetting != null && hudSetting.getValue() != null) {
            HudElement hudElement = elements.get(hudSetting);
            HudElement hudElement2 = hudSetting.getValue();
            hudElement2.setConfigurable(hudElement.getConfigurable());

            for (BasicOption option : options) {
               if (option.getBoundObject() != null && option.getBoundObject().equals(hudElement)) {
                  option.setBoundObject(hudElement2);
               }
            }

            elements.put(hudSetting, hudElement2);
         }
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      MatrixStackWrapper matrixStackWrapper = new MatrixStackWrapper();
      if (!renderingDisabled) {
         for (HudElement hudElement : elements.values()) {
            if (hudElement.shouldDisplay()) {
               hudElement.defaultScale = gameRendererRenderEvent.getTickDelta();
               hudElement.renderHudElement(gameRendererRenderEvent.getDrawContext(), matrixStackWrapper, false);
            }
         }
      }
   }

}
