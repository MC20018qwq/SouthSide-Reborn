package dev.southside.gui;

import dev.southside.event.EventManager;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientRenderEvent;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.util.ClientPlatform;
import dev.southside.util.DelayedTickTask;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Util;

public final class ScreenManager {
   public static long lastFrameTime = -1L;
   public static long frameDelta = 17L;
   public static boolean screenOpen = false;
   public static final Deque<Optional<Screen>> pendingScreens = new ConcurrentLinkedDeque<>();
   public static int intValue;
   public static final Map map = new HashMap(13);

   static {
      bjt$k();
      EventManager.instance.postArray(new ScreenManager());
   }

   public static void bjt$k() {
      intValue = 31;
   }

   @EventTarget
   public void onClientRender(ClientRenderEvent clientRenderEvent) {
      if (clientRenderEvent.fqf$0 == EventPhase.PRE) {
         if (lastFrameTime == -1L) {
            lastFrameTime = Util.getMeasuringTimeMs();
         } else {
            long measuringTimeMs = Util.getMeasuringTimeMs();
            frameDelta = measuringTimeMs - lastFrameTime;
            lastFrameTime = measuringTimeMs;
         }
      } else if (clientRenderEvent.fqf$0 == EventPhase.POST) {
         screenOpen = ClientPlatform.getMouseInput().isLeftButtonDown();
      }
   }

   public static void openScreenOptional(Optional<Screen> optional) {
      GuiScreenBase.openScreen((Screen)optional.orElse(null));
      pendingScreens.remove(optional);
   }

   public static void openScreenDelayed(Screen screen, int n) {
      Optional optional;
      if (screen == null) {
         optional = Optional.empty();
      } else {
         optional = Optional.of(screen);
      }

      Optional optional2 = optional;
      pendingScreens.add(optional2);
      new DelayedTickTask(() -> openScreenOptional(optional2), n);
   }

   public static int getGuiScaleValue() {
      return intValue;
   }

   public static float getFrameDelta() {
      return (float)frameDelta;
   }

   public static void closeCurrentScreen() {
      GuiScreenBase.openScreen(null);
   }

   public static Deque getPendingScreens() {
      return pendingScreens;
   }

   public static boolean isScreenOpen() {
      return screenOpen;
   }

   @Deprecated
   public static void openScreenDeprecated(Object obj) {
      openScreen((Screen)obj);
   }

   public static int getInvertedGuiScaleValue() {
      int guiScaleValue = getGuiScaleValue();
      return guiScaleValue == 0 ? 2 : 0;
   }

   public static void openScreen(Screen screen) {
      Screen screen2;
      byte b;
      if (!(screen instanceof ClickGuiScreen)) {
         b = 1;
         screen2 = screen;
      } else {
         b = 2;
         screen2 = screen;
      }

      openScreenDelayed(screen2, b);
   }
}
