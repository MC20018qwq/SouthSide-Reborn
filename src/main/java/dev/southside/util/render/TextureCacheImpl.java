package dev.southside.util.render;

import dev.southside.gui.render.SvgIcon;
import dev.southside.util.misc.IOUtil;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import lombok.SneakyThrows;
import org.lwjgl.nanovg.NSVGImage;
import org.lwjgl.nanovg.NanoSVG;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;

public final class TextureCacheImpl implements TextureCache {
   public static final int INT_VALUE = 7;
   public final Map<String, NvgTexture> bitmapCache = new HashMap<>();
   public final Map<String, NvgTexture> svgCache = new HashMap<>();

   @Override
   public boolean loadSvgIconForClass(long l, SvgIcon svgIcon, float f, float f2, Class clazz) {
      return this.rasterizeSvg(l, svgIcon.path, f, f2, svgIcon.flags);
   }

   @Override
   public void deleteAllBitmapImages(long l) {
      HashMap<String, Object> valueMap = new HashMap<>(this.bitmapCache);

      for (String str : valueMap.keySet()) {
         NanoVG.nvgDeleteImage(l, this.bitmapCache.get(str).getImageHandle());
         this.bitmapCache.remove(str);
      }
   }

   @Override
   public void deleteSvgByPath(long l, String str) {
      NanoVG.nvgDeleteImage(l, this.bitmapCache.get(str).getImageHandle());
      this.bitmapCache.remove(str);
   }

   @Override
   public void deleteSvgByPath(long l, String str, float f, float f2) {
      String str2 = str + "-" + f + "-" + f2;
      NanoVG.nvgDeleteImage(l, this.bitmapCache.get(str2).getImageHandle());
      this.svgCache.remove(str2);
   }

   @Override
   public int getSvgTextureId(String str, float f, float f2) {
      String str2 = str + "-" + f + "-" + f2;
      return this.svgCache.get(str2).getImageHandle();
   }

   @Override
   public NvgTexture gf(String str) {
      return this.svgCache.get(str);
   }

   @Override
   public boolean loadSvg(long l, String str, float f, float f2, Class clazz) {
      return this.rasterizeSvg(l, str, f, f2, 7);
   }

   @Override
   public NvgTexture getImage(String str) {
      return this.bitmapCache.get(str);
   }

   @Override
   public boolean loadSvgIcon(long l, SvgIcon svgIcon, float f, float f2) {
      String path = svgIcon.path;
      int flags = svgIcon.flags;
      svgIcon.getClass();
      return this.rasterizeSvg(l, path, f, f2, flags);
   }

   @Override
   public void deleteAllImages(long l) {
      HashMap<String, Object> valueMap = new HashMap<>(this.svgCache);

      for (String str : valueMap.keySet()) {
         NanoVG.nvgDeleteImage(l, this.svgCache.get(str).getImageHandle());
         this.svgCache.remove(str);
      }
   }

   @Override
   public boolean loadPngTextureForClass(long l, PngTexture pngTexture, Class clazz) {
      long l2 = 101380458597985L;
      int flags = pngTexture.flags;
      String path = pngTexture.path;
      return this.ge(l, path, flags, clazz);
   }

   @Override
   public boolean loadImage(long l, String str, Class clazz) {
      return this.ge(l, str, 7, clazz);
   }

   @SneakyThrows
   @Override
   public boolean rasterizeSvg(long l, String str, float f, float f2, int n) {
      String str2 = str + "-" + f + "-" + f2;
      if (!this.svgCache.containsKey(str2)) {
         try {
            InputStream resourceAsStream = this.getClass().getResourceAsStream(str);
            if (resourceAsStream == null) {
               return false;
            } else {
               StringBuilder stringBuilder = new StringBuilder();
               BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resourceAsStream));

               try {
                  while (true) {
                     String line = bufferedReader.readLine();
                     if (line == null) {
                        break;
                     }

                     stringBuilder.append(line);
                  }
               } catch (Throwable throwable) {
                  try {
                     bufferedReader.close();
                  } catch (Throwable throwable2) {
                     throwable.addSuppressed(throwable2);
                  }

                  throw throwable;
               }

               bufferedReader.close();
               String string = stringBuilder.toString();
               NSVGImage nsvgImage = NanoSVG.nsvgParse(string, "px", 96.0F);
               if (nsvgImage == null) {
                  return false;
               } else {
                  long l2 = NanoSVG.nsvgCreateRasterizer();
                  int n2 = (int)nsvgImage.width();
                  int n3 = (int)nsvgImage.height();
                  float f3 = Math.max(f / (float)n2, f2 / (float)n3);
                  n2 = (int)((float)n2 * f3);
                  n3 = (int)((float)n3 * f3);
                  ByteBuffer byteBuffer = MemoryUtil.memAlloc(n2 * n3 * 4);
                  NanoSVG.nsvgRasterize(l2, nsvgImage, 0.0F, 0.0F, f3, byteBuffer, n2, n3, n2 * 4);
                  NanoSVG.nsvgDeleteRasterizer(l2);
                  NanoSVG.nsvgDelete(nsvgImage);
                  this.svgCache
                     .put(str2, new NvgTexture(2942, (short)29448, (short)-30265, NanoVG.nvgCreateImageRGBA(l, n2, n3, n, byteBuffer), n2, n3));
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
   public int ge(String str) {
      return this.bitmapCache.get(str).getImageHandle();
   }

   @Override
   public boolean loadPngTexture(long l, PngTexture pngTexture) {
      String path = pngTexture.path;
      int flags = pngTexture.flags;
      long l2 = 106659860188233L;
      Class classValue = pngTexture.getClass();
      int n = flags;
      String str = path;
      return this.ge(l, str, n, classValue);
   }

   @Override
   public boolean ge(long l, String str, int n, Class clazz) {
      if (!this.bitmapCache.containsKey(str)) {
         int[] ns = new int[]{0};
         int[] ns2 = new int[]{0};
         int[] ns3 = new int[]{0};
         ByteBuffer byteBuffer = IOUtil.readByteBuffer(str, clazz);
         if (byteBuffer == null) {
            return false;
         } else {
            ByteBuffer byteBuffer2 = STBImage.stbi_load_from_memory(byteBuffer, ns, ns2, ns3, 4);
            if (byteBuffer2 == null) {
               return false;
            } else {
               this.bitmapCache
                  .put(
                     str,
                     new NvgTexture(2942, (short)29448, (short)-30265, NanoVG.nvgCreateImageRGBA(l, ns[0], ns2[0], n, byteBuffer2), ns[0], ns2[0])
                  );
               return true;
            }
         }
      } else {
         return true;
      }
   }
}
