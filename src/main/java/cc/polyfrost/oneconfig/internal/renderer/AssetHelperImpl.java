package cc.polyfrost.oneconfig.internal.renderer;

import cc.polyfrost.oneconfig.renderer.asset.AssetHelper;
import cc.polyfrost.oneconfig.renderer.asset.Image;
import cc.polyfrost.oneconfig.renderer.asset.NVGAsset;
import cc.polyfrost.oneconfig.renderer.asset.SVG;
import cc.polyfrost.oneconfig.utils.IOUtils;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.nanovg.NSVGImage;
import org.lwjgl.nanovg.NanoSVG;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;

public final class AssetHelperImpl implements AssetHelper {
   public static final int DEFAULT_FLAGS = AssetHelper.DEFAULT_FLAGS;
   public final Map<String, NVGAsset> bitmapCache = new HashMap<>();
   public final Map<String, NVGAsset> svgCache = new HashMap<>();

   @Override
   public boolean loadSvgIconForClass(long nvgContext, SVG svgIcon, float width, float height, Class<?> resourceClass) {
      return this.rasterizeSvg(nvgContext, svgIcon.filePath, width, height, svgIcon.flags);
   }

   @Override
   public void deleteAllBitmapImages(long nvgContext) {
      Map<String, NVGAsset> cachedImages = new HashMap<>(this.bitmapCache);

      for (String cacheKey : cachedImages.keySet()) {
         NanoVG.nvgDeleteImage(nvgContext, this.bitmapCache.get(cacheKey).getImageHandle());
         this.bitmapCache.remove(cacheKey);
      }
   }

   @Override
   public void deleteBitmapImage(long nvgContext, String resourcePath) {
      NanoVG.nvgDeleteImage(nvgContext, this.bitmapCache.get(resourcePath).getImageHandle());
      this.bitmapCache.remove(resourcePath);
   }

   @Override
   public void deleteSvgByPath(long nvgContext, String resourcePath, float width, float height) {
      String cacheKey = resourcePath + "-" + width + "-" + height;
      NanoVG.nvgDeleteImage(nvgContext, this.bitmapCache.get(cacheKey).getImageHandle());
      this.svgCache.remove(cacheKey);
   }

   @Override
   public int getSvgTextureId(String resourcePath, float width, float height) {
      String cacheKey = resourcePath + "-" + width + "-" + height;
      return this.svgCache.get(cacheKey).getImageHandle();
   }

   @Override
   public NVGAsset getSvgTexture(String cacheKey) {
      return this.svgCache.get(cacheKey);
   }

   @Override
   public boolean loadSvg(long nvgContext, String resourcePath, float width, float height, Class<?> resourceClass) {
      return this.rasterizeSvg(nvgContext, resourcePath, width, height, DEFAULT_FLAGS);
   }

   @Override
   public NVGAsset getBitmapTexture(String resourcePath) {
      return this.bitmapCache.get(resourcePath);
   }

   @Override
   public boolean loadSvgIcon(long nvgContext, SVG svgIcon, float width, float height) {
      return this.rasterizeSvg(nvgContext, svgIcon.filePath, width, height, svgIcon.flags);
   }

   @Override
   public void deleteAllSvgImages(long nvgContext) {
      Map<String, NVGAsset> cachedImages = new HashMap<>(this.svgCache);

      for (String cacheKey : cachedImages.keySet()) {
         NanoVG.nvgDeleteImage(nvgContext, this.svgCache.get(cacheKey).getImageHandle());
         this.svgCache.remove(cacheKey);
      }
   }

   @Override
   public boolean loadImage(long nvgContext, Image image, Class<?> resourceClass) {
      return this.loadBitmapImage(nvgContext, image.filePath, image.flags, resourceClass);
   }

   @Override
   public boolean loadImage(long nvgContext, String resourcePath, Class<?> resourceClass) {
      return this.loadBitmapImage(nvgContext, resourcePath, DEFAULT_FLAGS, resourceClass);
   }

   @Override
   public boolean rasterizeSvg(long nvgContext, String resourcePath, float width, float height, int flags) {
      String cacheKey = resourcePath + "-" + width + "-" + height;
      if (!this.svgCache.containsKey(cacheKey)) {
         try {
            InputStream resourceStream = this.getClass().getResourceAsStream(resourcePath);
            if (resourceStream == null) {
               return false;
            } else {
               StringBuilder svgSource = new StringBuilder();
               try (BufferedReader reader = new BufferedReader(new InputStreamReader(resourceStream))) {
                  String line;
                  while ((line = reader.readLine()) != null) {
                     svgSource.append(line);
                  }
               }

               String svgText = svgSource.toString();
               NSVGImage svgImage = NanoSVG.nsvgParse(svgText, "px", 96.0F);
               if (svgImage == null) {
                  return false;
               } else {
                  long rasterizer = NanoSVG.nsvgCreateRasterizer();
                  int rasterWidth = (int)svgImage.width();
                  int rasterHeight = (int)svgImage.height();
                  float rasterScale = Math.max(width / (float)rasterWidth, height / (float)rasterHeight);
                  rasterWidth = (int)((float)rasterWidth * rasterScale);
                  rasterHeight = (int)((float)rasterHeight * rasterScale);
                  ByteBuffer rgbaPixels = MemoryUtil.memAlloc(rasterWidth * rasterHeight * 4);
                  NanoSVG.nsvgRasterize(rasterizer, svgImage, 0.0F, 0.0F, rasterScale, rgbaPixels, rasterWidth, rasterHeight, rasterWidth * 4);
                  NanoSVG.nsvgDeleteRasterizer(rasterizer);
                  NanoSVG.nsvgDelete(svgImage);
                  this.svgCache
                     .put(cacheKey, new NVGAsset(NanoVG.nvgCreateImageRGBA(nvgContext, rasterWidth, rasterHeight, flags, rgbaPixels), rasterWidth, rasterHeight));
                  return true;
               }
            }
         } catch (Exception exception) {
            System.err.println("Failed to parse SVG file");
            exception.printStackTrace();
            return false;
         }
      } else {
         return true;
      }
   }

   @Override
   public int getBitmapTextureId(String resourcePath) {
      return this.bitmapCache.get(resourcePath).getImageHandle();
   }

   @Override
   public boolean loadImage(long nvgContext, Image image) {
      return this.loadBitmapImage(nvgContext, image.filePath, image.flags, image.getClass());
   }

   @Override
   public boolean loadBitmapImage(long nvgContext, String resourcePath, int flags, Class<?> resourceClass) {
      if (!this.bitmapCache.containsKey(resourcePath)) {
         int[] imageWidth = new int[]{0};
         int[] imageHeight = new int[]{0};
         int[] sourceChannels = new int[]{0};
         ByteBuffer encodedImage = IOUtils.resourceToByteBufferNullable(resourcePath, resourceClass);
         if (encodedImage == null) {
            return false;
         } else {
            ByteBuffer rgbaPixels = STBImage.stbi_load_from_memory(encodedImage, imageWidth, imageHeight, sourceChannels, 4);
            if (rgbaPixels == null) {
               return false;
            } else {
               this.bitmapCache
                  .put(
                     resourcePath,
                     new NVGAsset(NanoVG.nvgCreateImageRGBA(nvgContext, imageWidth[0], imageHeight[0], flags, rgbaPixels), imageWidth[0], imageHeight[0])
                  );
               return true;
            }
         }
      } else {
         return true;
      }
   }
}
