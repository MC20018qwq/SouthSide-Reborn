package dev.southside.util.compat;

import net.minecraft.client.gui.screen.Screen;

public class IasAccountScreenFactory {
   public static Screen createAccountScreen(Screen screen) {
      try {
         Class clazz = Class.forName("ru.vidtu.ias.screen.AccountScreen");
         return (Screen)clazz.getConstructor(Screen.class).newInstance(screen);
      } catch (Exception exception) {
         return null;
      }
   }
}
