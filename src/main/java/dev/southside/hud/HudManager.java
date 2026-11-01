package dev.southside.hud;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.Render2DEvent;
import cc.polyfrost.oneconfig.config.options.impl.HUD;
import dev.southside.utils.render.MatrixStackWrapper;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class HudManager {
   public static final ConcurrentHashMap<HUD, HudElement> elements = new ConcurrentHashMap<>();
   public static final ArrayList<BasicOption> options = new ArrayList<>();
   public static boolean renderingDisabled = false;



   public static void rebuildHudElements() {

      for (HUD hudSetting : elements.keySet()) {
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

   @EventHandler
   public void onGameRendererRender(Render2DEvent gameRendererRenderEvent) {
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
