package dev.southside.util.render;

import dev.southside.gui.render.Font;

public interface NanoVg {
   NanoVg fontManager = RenderServiceProvider.instance.getFontManager();

   void initFont(long l, Font font);

   void init(long l);
}
