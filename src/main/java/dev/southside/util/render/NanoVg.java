package dev.southside.util.render;

import dev.southside.gui.render.Font;

public interface NanoVg {
   NanoVg fontManager = RenderServiceProvider.instance.getFontManager();

   void initFont(long context, Font font);

   void init(long context);
}
