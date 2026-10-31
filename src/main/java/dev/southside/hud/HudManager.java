package dev.southside.hud;

import dev.southside.config.Option;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.setting.HudSetting;
import dev.southside.util.render.MatrixStackWrapper;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class HudManager {
   public static final ConcurrentHashMap<HudSetting, HudElement> elements = new ConcurrentHashMap<>();
   public static final ArrayList<Option> options = new ArrayList<>();
   public static boolean renderingDisabled = false;
   public static String[] stringArray;

   public static void setStringArray(String[] strs) {
      stringArray = strs;
   }

   public static String[] getStringArray() {
      return stringArray;
   }

   public static void rebuildHudElements() {
      getStringArray();

      for (HudSetting hudSetting : elements.keySet()) {
         if (hudSetting != null && hudSetting.getValue() != null) {
            HudElement hudElement = elements.get(hudSetting);
            HudElement hudElement2 = hudSetting.getValue();
            hudElement2.setConfigurable(hudElement.getConfigurable());

            for (Option option : options) {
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

   static {
      setStringArray(null);
   }
}
