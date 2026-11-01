package dev.southside.gui.render;

import java.util.ArrayList;
import java.util.List;

public class FontRegistry {
   public static final List<Font> fonts = new ArrayList<>();
   public static final Font interBold = registerFont("inter-bold", "/assets/oneconfig/font/Bold.otf");
   public static final Font interSemiBold = registerFont("inter-semibold", "/assets/oneconfig/font/SemiBold.ttf");
   public static final Font interRegular = registerFont("inter-regular", "/assets/oneconfig/font/Regular.ttf");
   public static final Font defaultFont = interRegular;
   public static final Font minecraftRegular = registerFont("mc-regular", "/assets/oneconfig/font/Minecraft-Regular.otf");
   public static final Font minecraftBold = registerFont("mc-bold", "/assets/oneconfig/font/Minecraft-Bold.otf");
   public static final Font wqyMicrohei = registerFont("wqy", "/assets/southside/fonts/ui/wqy_microhei.ttf");
   public static final Font jelloLight = registerFont("jello-light", "/assets/southside/fonts/ui/jellolight.ttf");
   public static final Font jelloMedium = registerFont("jello-medium", "/assets/southside/fonts/ui/jellomedium.ttf");
   public static final Font jelloRegular = registerFont("jello-regular", "/assets/southside/fonts/ui/jelloregular.ttf");

   public static Font registerFont(String name, String path) {
      Font font = new Font(name, path);
      fonts.add(font);
      return font;
   }
}
