package dev.southside.gui;

import dev.southside.event.EventManager;
import dev.southside.event.Stage;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientRenderEvent;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.util.ClientPlatform;
import dev.southside.util.DelayedTickTask;
import java.util.Deque;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Util;

public final class ScreenManager {
   public static long lastFrameTime = -1L;
   public static long frameDelta = 17L;
   private static boolean leftMouseButtonWasDown = false;
   public static final Deque<Optional<Screen>> pendingScreens = new ConcurrentLinkedDeque<>();

   static {
      EventManager.instance.register(new ScreenManager());
   }

   @EventTarget
   public void onClientRender(ClientRenderEvent clientRenderEvent) {
      if (clientRenderEvent.phase == Stage.PRE) {
         if (lastFrameTime == -1L) {
            lastFrameTime = Util.getMeasuringTimeMs();
         } else {
            long measuringTimeMs = Util.getMeasuringTimeMs();
            frameDelta = measuringTimeMs - lastFrameTime;
            lastFrameTime = measuringTimeMs;
         }
      } else if (clientRenderEvent.phase == Stage.POST) {
         leftMouseButtonWasDown = ClientPlatform.getMouseInput().isLeftButtonDown();
      }
   }

   public static void openScreenOptional(Optional<Screen> optional) {
      GuiScreenBase.openScreen(optional.orElse(null));
      pendingScreens.remove(optional);
   }

   public static void openScreenDelayed(Screen screen, int delayTicks) {
      Optional<Screen> pendingScreen = Optional.ofNullable(screen);
      pendingScreens.add(pendingScreen);
      new DelayedTickTask(() -> openScreenOptional(pendingScreen), delayTicks);
   }

   public static float getFrameDelta() {
      return (float)frameDelta;
   }

   public static void closeCurrentScreen() {
      GuiScreenBase.openScreen(null);
   }

   public static Deque<Optional<Screen>> getPendingScreens() {
      return pendingScreens;
   }

   public static boolean wasLeftMouseButtonDown() {
      return leftMouseButtonWasDown;
   }

   @Deprecated
   public static void openScreenDeprecated(Object obj) {
      openScreen((Screen)obj);
   }

   public static void openScreen(Screen screen) {
      openScreenDelayed(screen, screen instanceof ClickGuiScreen ? 2 : 1);
   }
}
