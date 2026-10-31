package dev.southside.util.render;

import dev.southside.gui.render.SvgIcon;

public interface TextureCache {
   TextureCache ge = RenderServiceProvider.instance.getTextureCache();
   int INT_VALUE = 7;

   boolean loadPngTexture(long l, PngTexture pngTexture);

   boolean loadPngTextureForClass(long l, PngTexture pngTexture, Class clazz);

   NvgTexture gf(String str);

   boolean loadImage(long l, String str, Class clazz);

   boolean ge(long l, String str, int n, Class clazz);

   boolean loadSvgIcon(long l, SvgIcon svgIcon, float f, float f2);

   void deleteAllImages(long l);

   int ge(String str);

   void deleteSvgByPath(long l, String str, float f, float f2);

   boolean rasterizeSvg(long l, String str, float f, float f2, int n);

   void deleteSvgByPath(long l, String str);

   int getSvgTextureId(String str, float f, float f2);

   NvgTexture getImage(String str);

   boolean loadSvg(long l, String str, float f, float f2, Class clazz);

   boolean loadSvgIconForClass(long l, SvgIcon svgIcon, float f, float f2, Class clazz);

   void deleteAllBitmapImages(long l);
}
