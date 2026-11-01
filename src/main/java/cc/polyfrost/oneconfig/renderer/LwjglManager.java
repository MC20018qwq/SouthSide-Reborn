package cc.polyfrost.oneconfig.renderer;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.internal.renderer.LwjglManagerImpl;
import cc.polyfrost.oneconfig.renderer.font.FontHelper;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import cc.polyfrost.oneconfig.renderer.asset.AssetHelper;

@Deprecated
public interface LwjglManager {
   LwjglManager INSTANCE = new LwjglManagerImpl();

   @Deprecated
   NanoVGHelper getRenderer();

   @Deprecated
   FontHelper getFontHelper();

   TinyFD getFileDialogs();

   @Deprecated
   AssetHelper getAssetHelper();

   @Deprecated
   ScissorHelper getScissorHelper();
}
