package dev.southside.util.render;

import dev.southside.gui.render.NanoVGRenderer;
import cc.polyfrost.oneconfig.renderer.TinyFD;

@Deprecated
public interface RenderServiceProvider {
   RenderServiceProvider instance = new RenderServiceProviderImpl();

   @Deprecated
   NanoVGRenderer getRenderer();

   @Deprecated
   NanoVg getFontManager();

   TinyFD getFileDialogs();

   @Deprecated
   TextureCache getTextureCache();

   @Deprecated
   ScissorStack getScissorStack();
}
