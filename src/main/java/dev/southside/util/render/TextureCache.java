package dev.southside.util.render;

import dev.southside.gui.render.SvgIcon;

public interface TextureCache {
   TextureCache instance = RenderServiceProvider.instance.getTextureCache();
   int DEFAULT_IMAGE_FLAGS = 7;

   boolean loadPngTexture(long nvgContext, PngTexture pngTexture);

   boolean loadPngTextureForClass(long nvgContext, PngTexture pngTexture, Class resourceClass);

   NvgTexture getSvgTexture(String cacheKey);

   boolean loadImage(long nvgContext, String resourcePath, Class resourceClass);

   boolean loadBitmapImage(long nvgContext, String resourcePath, int flags, Class resourceClass);

   boolean loadSvgIcon(long nvgContext, SvgIcon svgIcon, float width, float height);

   void deleteAllSvgImages(long nvgContext);

   int getBitmapTextureId(String resourcePath);

   void deleteSvgByPath(long nvgContext, String resourcePath, float width, float height);

   boolean rasterizeSvg(long nvgContext, String resourcePath, float width, float height, int flags);

   void deleteBitmapImage(long nvgContext, String resourcePath);

   int getSvgTextureId(String resourcePath, float width, float height);

   NvgTexture getBitmapTexture(String resourcePath);

   boolean loadSvg(long nvgContext, String resourcePath, float width, float height, Class resourceClass);

   boolean loadSvgIconForClass(long nvgContext, SvgIcon svgIcon, float width, float height, Class resourceClass);

   void deleteAllBitmapImages(long nvgContext);
}
