package dev.southside.util.render;

import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.util.FileDialogService;

@Deprecated
public interface RenderServiceProvider {
   RenderServiceProvider instance = new RenderServiceProviderImpl();

   @Deprecated
   NanoVGRenderer getRenderer();

   @Deprecated
   NanoVg getFontManager();

   FileDialogService getFileDialogs();

   @Deprecated
   TextureCache getTextureCache();

   @Deprecated
   ScissorStack getScissorStack();
}
