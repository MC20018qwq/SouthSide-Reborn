package dev.southside.util;

public interface ScreenManager {
   Object getScreen();

   boolean isChatScreenOpen();

   void setScreen(Object obj);

   boolean isDebugHudReduced();

   void playClickSound();
}
