package cc.polyfrost.oneconfig.renderer.asset;

import cc.polyfrost.oneconfig.renderer.LwjglManager;
import org.lwjgl.nanovg.NanoVG;

public interface AssetHelper {
   AssetHelper INSTANCE = LwjglManager.INSTANCE.getAssetHelper();
   int DEFAULT_FLAGS = NanoVG.NVG_IMAGE_REPEATX | NanoVG.NVG_IMAGE_REPEATY | NanoVG.NVG_IMAGE_GENERATE_MIPMAPS;

   boolean loadImage(long nvgContext, Image image);

   boolean loadImage(long nvgContext, Image image, Class<?> resourceClass);

   NVGAsset getSvgTexture(String cacheKey);

   boolean loadImage(long nvgContext, String resourcePath, Class<?> resourceClass);

   boolean loadBitmapImage(long nvgContext, String resourcePath, int flags, Class<?> resourceClass);

   boolean loadSvgIcon(long nvgContext, SVG svgIcon, float width, float height);

   void deleteAllSvgImages(long nvgContext);

   int getBitmapTextureId(String resourcePath);

   void deleteSvgByPath(long nvgContext, String resourcePath, float width, float height);

   boolean rasterizeSvg(long nvgContext, String resourcePath, float width, float height, int flags);

   void deleteBitmapImage(long nvgContext, String resourcePath);

   int getSvgTextureId(String resourcePath, float width, float height);

   NVGAsset getBitmapTexture(String resourcePath);

   boolean loadSvg(long nvgContext, String resourcePath, float width, float height, Class<?> resourceClass);

   boolean loadSvgIconForClass(long nvgContext, SVG svgIcon, float width, float height, Class<?> resourceClass);

   void deleteAllBitmapImages(long nvgContext);
}
