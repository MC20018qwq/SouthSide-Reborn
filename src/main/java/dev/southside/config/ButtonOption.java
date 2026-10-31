package dev.southside.config;

import dev.southside.data.ColorPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.IconButton;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class ButtonOption extends Option {
   public final IconButton button;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> map;

   public static void noop() {
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      IconButton button = this.button;
      IconButton iconButton;
      boolean flag;
      if (this.isConditionMet()) {
         IconButton iconButton2 = button;
         flag = false;
         iconButton = iconButton2;
      } else {
         flag = true;
         iconButton = button;
      }

      iconButton.setDisabled2(flag);
      NanoVGRenderer instance = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      instance.drawTextLeftTop(l, this.displayName, (float)n, (float)(n2 + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      IconButton iconButton3;
      long l2;
      int n3;
      short s;
      if (this.layoutColumn != 1) {
         IconButton button2 = this.button;
         s = 736;
         n3 = n;
         l2 = l;
         iconButton3 = button2;
      } else {
         s = 352;
         n3 = n;
         l2 = l;
         iconButton3 = this.button;
      }

      iconButton3.draw(l2, 4616839855180L, (float)(n3 + s), (float)n2, renderContext);
      instance.setAlpha(l, 1.0F);
   }

   public ButtonOption(Runnable runnable, Object obj, long l, String str, String str2, String str3, String str4, int n, char c, String str5) {
      super(null, obj, str, str2, str3, str4, n);
      short s;
      if (n != 1) {
         s = 256;
      } else {
         s = 128;
      }

      ColorPalette primary = ColorPalette.primary;
      byte b = 32;
      this.button = new IconButton(s, b, str5, primary);
      this.button.setClickAction(runnable);
   }

   static {
      clinit$body();
   }

   public static void invokeMethod(Method method2, Object obj) {
      try {
         method2.invoke(obj);
      } catch (Exception exception) {
         if (exception.getMessage() != null && exception.getMessage().contains("wrong number of arguments")) {
            String name = method2.getDeclaringClass().getName();
            String str = Arrays.toString((Object[])method2.getGenericParameterTypes());
            String str2 = method2.getName();
            String str3 = name;
            throw new IllegalArgumentException("Button method " + str3 + "." + str2 + "(" + str + ") must take no arguments!");
         }

         exception.printStackTrace();
      }
   }

   @Override
   public int getHeight() {
      return 32;
   }

   private static void clinit$body() {
      map = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         5197415547578210920L,
         -4651479075097007163L,
         4064991388484010683L,
         4904223251026584505L,
         -8802841896277508926L,
         -8463083658559181129L,
         -7531961810560878278L,
         5699652192365645365L,
         -7245265372011250189L
      };
      INTEGER_ARRAY = new Integer[9];
   }
}
