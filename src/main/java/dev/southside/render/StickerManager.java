package dev.southside.render;

import dev.southside.Southside;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class StickerManager {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static final int INT_VALUE = 64;
   public static final String[] STRING_ARRAY;
   public final File file;
   public final Map<String, StickerManager.StickerAnimation> map = new LinkedHashMap<>();
   public String string = null;
   public static final String[] STRING_ARRAY2 = new String[]{
      "ImageDescriptor",
      ".gif",
      "Failed to extract default sticker: ",
      ".gif",
      "southside",
      "javax_imageio_gif_image_1.0",
      "sticker/",
      ".png",
      "_f",
      "javax_imageio_gif_image_1.0",
      "[^a-z0-9._-]",
      "imageLeftPosition",
      "sticker/",
      "imageTopPosition",
      "gif",
      "disposalMethod",
      "pig.gif",
      "Failed to load sticker: ",
      "/assets/southside/stickers/",
      "southside",
      "logicalScreenHeight",
      "button.gif",
      "LogicalScreenDescriptor",
      "javax_imageio_gif_stream_1.0",
      "logicalScreenWidth",
      "sweat.gif",
      "stickers",
      "hot.gif",
      "sh1t.gif",
      "restoreToBackgroundColor",
      "GraphicControlExtension",
      "restoreToPrevious",
      "delayTime",
      "GraphicControlExtension"
   };
   public static final Map map2 = new HashMap(13);

   @SneakyThrows
   public void avg2() {
      for (String str : STRING_ARRAY) {
         File file = new File(this.file, str);
         if (!file.exists()) {
            try (InputStream resourceAsStream = this.getClass().getResourceAsStream("/assets/southside/stickers/" + str)) {
               if (resourceAsStream != null) {
                  Files.copy(resourceAsStream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
               }
            } catch (IOException ioException) {
               Southside.LOGGER.warn("Failed to extract default sticker: " + str, (Throwable)ioException);
            }
         }
      }
   }

   public BufferedImage avg(BufferedImage bufferedImage) {
      BufferedImage bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), 2);
      Graphics2D graphics = bufferedImage2.createGraphics();
      graphics.drawImage(bufferedImage, 0, 0, null);
      graphics.dispose();
      return bufferedImage2;
   }

   public void avh2() {
      for (StickerManager.StickerAnimation stickerAnimation : this.map.values()) {
         this.avk(stickerAnimation);
      }

      this.map.clear();
      this.string = null;
      File[] files = this.file.listFiles((java.io.FilenameFilter)StickerManager::avg);
      if (files != null) {
         for (File file : files) {
            try {
               String str = file.getName();
               String lowerCase = str.toLowerCase();
               if (lowerCase.endsWith(".gif")) {
                  this.avj(str, file);
               } else {
                  this.avi(str, file);
               }
            } catch (Exception exception) {
               Southside.LOGGER.warn("Failed to load sticker: " + file.getName(), (Throwable)exception);
            }
         }
      }
   }

   public StickerManager.StickerRenderInfo avg() {
      if (this.string == null) {
         return null;
      } else {
         StickerManager.StickerAnimation stickerAnimation = this.map.get(this.string);
         if (stickerAnimation != null && stickerAnimation.frames.length != 0) {
            Identifier identifier;
            if (stickerAnimation.animated && stickerAnimation.frames.length > 1) {
               long totalDurationMs = System.currentTimeMillis() % stickerAnimation.totalDurationMs;
               long l = 0L;
               int n = 0;

               for (int i = 0; i < stickerAnimation.frames.length; i++) {
                  l += (long)stickerAnimation.frames[i].delayMs;
                  if (totalDurationMs < l) {
                     n = i;
                     break;
                  }
               }

               identifier = stickerAnimation.frames[n].identifier;
            } else {
               identifier = stickerAnimation.frames[0].identifier;
            }

            int n2;
            int n3;
            if (stickerAnimation.width >= stickerAnimation.height) {
               n3 = 64;
               n2 = (int)((float)stickerAnimation.height / (float)stickerAnimation.width * 64.0F);
            } else {
               n2 = 64;
               n3 = (int)((float)stickerAnimation.width / (float)stickerAnimation.height * 64.0F);
            }

            return new StickerManager.StickerRenderInfo(identifier, n3, n2);
         } else {
            return null;
         }
      }
   }

   static {
      String[] strs = new String[5];
      String[] strs2 = STRING_ARRAY2;
      strs[0] = strs2[28];
      strs[1] = strs2[21];
      strs[2] = strs2[27];
      strs[3] = strs2[16];
      strs[4] = strs2[25];
      STRING_ARRAY = strs;
   }

   public void avl(String str) {
      if (this.map.containsKey(str)) {
         this.string = str;
      }
   }

   public static void avg(StickerManager.StickerFrame stickerFrame) {
      minecraftClient.getTextureManager().destroyTexture(stickerFrame.identifier);
   }

   @SneakyThrows
   public void avj(String str, File file) throws IOException {
      ImageReader imageReader = ImageIO.getImageReadersByFormatName("gif").next();

      try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(file)) {
         imageReader.setInput(imageInputStream);
         int numImages = imageReader.getNumImages(true);
         if (numImages == 0) {
            return;
         }

         ArrayList arrayList = new ArrayList();
         int n = 0;
         int n2 = 0;
         long l = 0L;
         BufferedImage bufferedImage = null;
         BufferedImage bufferedImage2 = null;

         for (int i = 0; i < numImages; i++) {
            BufferedImage bufferedImage3 = imageReader.read(i);
            IIOMetadata imageMetadata = imageReader.getImageMetadata(i);
            int n3 = 0;
            int n4 = 0;

            try {
               IIOMetadataNode asTree = (IIOMetadataNode)imageMetadata.getAsTree("javax_imageio_gif_image_1.0");
               NodeList elementsByTagName = asTree.getElementsByTagName("ImageDescriptor");
               if (elementsByTagName.getLength() > 0) {
                  Node node = elementsByTagName.item(0);
                  n3 = Integer.parseInt(node.getAttributes().getNamedItem("imageLeftPosition").getNodeValue());
                  n4 = Integer.parseInt(node.getAttributes().getNamedItem("imageTopPosition").getNodeValue());
               }
            } catch (Exception exception) {
            }

            if (bufferedImage == null) {
               n = Math.max(bufferedImage3.getWidth() + n3, bufferedImage3.getWidth());
               n2 = Math.max(bufferedImage3.getHeight() + n4, bufferedImage3.getHeight());

               try {
                  IIOMetadataNode asTree2 = (IIOMetadataNode)imageReader.getStreamMetadata().getAsTree("javax_imageio_gif_stream_1.0");
                  NodeList elementsByTagName2 = asTree2.getElementsByTagName("LogicalScreenDescriptor");
                  if (elementsByTagName2.getLength() > 0) {
                     Node node2 = elementsByTagName2.item(0);
                     n = Integer.parseInt(node2.getAttributes().getNamedItem("logicalScreenWidth").getNodeValue());
                     n2 = Integer.parseInt(node2.getAttributes().getNamedItem("logicalScreenHeight").getNodeValue());
                  }
               } catch (Exception exception2) {
               }

               bufferedImage = new BufferedImage(n, n2, 2);
            }

            int n5 = this.avh(imageMetadata);
            if (n5 == 3) {
               bufferedImage2 = this.avg(bufferedImage);
            }

            Graphics2D graphics = bufferedImage.createGraphics();
            graphics.drawImage(bufferedImage3, n3, n4, null);
            graphics.dispose();
            int n6 = this.avg(imageMetadata);
            if (n6 <= 0) {
               n6 = 100;
            }

            Identifier identifier = Identifier.of("southside", "sticker/" + this.avg(str) + "_f" + i);
            NativeImage nativeImage = this.avg4(bufferedImage);
            NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(nativeImage);
            minecraftClient.execute(() -> avg(identifier, nativeImageBackedTexture));
            arrayList.add(new StickerManager.StickerFrame(identifier, n6));
            l += (long)n6;
            if (n5 == 2) {
               Graphics2D graphics2 = bufferedImage.createGraphics();
               graphics2.setComposite(AlphaComposite.Clear);
               graphics2.fillRect(n3, n4, bufferedImage3.getWidth(), bufferedImage3.getHeight());
               graphics2.setComposite(AlphaComposite.SrcOver);
               graphics2.dispose();
            } else {
               byte b = 3;
               if (n5 == b && bufferedImage2 != null) {
                  bufferedImage = bufferedImage2;
               }
            }
         }

         StickerManager.StickerAnimation stickerAnimation = new StickerManager.StickerAnimation();
         stickerAnimation.frames = (StickerManager.StickerFrame[])arrayList.toArray(new StickerManager.StickerFrame[0]);
         stickerAnimation.totalDurationMs = l;
         stickerAnimation.animated = true;
         stickerAnimation.width = n;
         stickerAnimation.height = n2;
         this.map.put(str, stickerAnimation);
      } finally {
         imageReader.dispose();
      }
   }

   public void avk(StickerManager.StickerAnimation stickerAnimation) {
      for (StickerManager.StickerFrame stickerFrame : stickerAnimation.frames) {
         minecraftClient.execute(() -> avg(stickerFrame));
      }
   }

   public String avg(String str) {
      return str.toLowerCase().replaceAll("[^a-z0-9._-]", "_");
   }

   public String avh() {
      return this.string;
   }

   public static boolean avg(File file, String str) {
      String lowerCase = str.toLowerCase();
      boolean flag;
      if (!lowerCase.endsWith(".png") && !lowerCase.endsWith(".gif")) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static void avg(Identifier identifier, NativeImageBackedTexture nativeImageBackedTexture) {
      minecraftClient.getTextureManager().registerTexture(identifier, nativeImageBackedTexture);
   }

   public int avh(IIOMetadata iioMetadata) {
      try {
         Node asTree = iioMetadata.getAsTree("javax_imageio_gif_image_1.0");
         NodeList childNodes = asTree.getChildNodes();

         for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);
            boolean flag = "GraphicControlExtension".equals(node.getNodeName());
            if (flag) {
               String nodeValue = node.getAttributes().getNamedItem("disposalMethod").getNodeValue();
               byte b = -1;
               switch (nodeValue.hashCode()) {
                  case -1954179604:
                     boolean flag2 = nodeValue.equals("restoreToBackgroundColor");
                     if (flag2) {
                        b = 0;
                     }
                     break;
                  case 1612371904:
                     boolean flag3 = nodeValue.equals("restoreToPrevious");
                     if (flag3) {
                        b = 1;
                     }
               }
               return switch (b) {
                  case 0 -> 2;
                  case 1 -> 3;
                  default -> 0;
               };
            }
         }
      } catch (Exception exception) {
      }

      return 0;
   }

   public NativeImage avg4(BufferedImage bufferedImage) {
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      NativeImage nativeImage = new NativeImage(width, height, false);

      for (int i = 0; i < height; i++) {
         for (int j = 0; j < width; j++) {
            int rgb = bufferedImage.getRGB(j, i);
            nativeImage.setColorArgb(j, i, rgb);
         }
      }

      return nativeImage;
   }

   public StickerManager() {
      this.file = new File(Southside.DIRECTORY, "stickers");
      if (!this.file.exists()) {
         this.file.mkdirs();
      }

      this.avg2();
      this.avh2();
   }

   public int avg(IIOMetadata iioMetadata) {
      try {
         Node asTree = iioMetadata.getAsTree("javax_imageio_gif_image_1.0");
         NodeList childNodes = asTree.getChildNodes();

         for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);
            boolean flag = "GraphicControlExtension".equals(node.getNodeName());
            if (flag) {
               String nodeValue = node.getAttributes().getNamedItem("delayTime").getNodeValue();
               return Integer.parseInt(nodeValue) * 10;
            }
         }
      } catch (Exception exception) {
      }

      return 100;
   }

   @SneakyThrows
   public void avi(String str, File file) throws IOException {
      Identifier identifier = Identifier.of("southside", "sticker/" + this.avg(str));

      try (FileInputStream fileInputStream = new FileInputStream(file)) {
         NativeImage nativeImage = NativeImage.read(fileInputStream);
         NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(nativeImage);
         minecraftClient.execute(() -> avh(identifier, nativeImageBackedTexture));
         StickerManager.StickerAnimation stickerAnimation = new StickerManager.StickerAnimation();
         stickerAnimation.frames = new StickerManager.StickerFrame[]{new StickerManager.StickerFrame(identifier, 0)};
         stickerAnimation.totalDurationMs = 0L;
         stickerAnimation.animated = false;
         stickerAnimation.width = nativeImage.getWidth();
         stickerAnimation.height = nativeImage.getHeight();
         this.map.put(str, stickerAnimation);
      }
   }

   public static void avh(Identifier identifier, NativeImageBackedTexture nativeImageBackedTexture) {
      minecraftClient.getTextureManager().registerTexture(identifier, nativeImageBackedTexture);
   }

   public List<String> avg3() {
      return new ArrayList<>(this.map.keySet());
   }

   public void avm() {
      this.string = null;
   }

   public static class StickerAnimation {
      public StickerManager.StickerFrame[] frames;
      public long totalDurationMs;
      public boolean animated;
      public int width;
      public int height;

      private StickerAnimation() {
      }
   }

   public static record StickerFrame(Identifier identifier, int delayMs) {

      public int getDelayMs() {
         return this.delayMs;
      }

      public Identifier getIdentifier() {
         return this.identifier;
      }
   }

   public static record StickerRenderInfo(Identifier identifier, int width, int height) {

      public int getHeight() {
         return this.height;
      }

      public int getWidth() {
         return this.width;
      }

      public Identifier getIdentifier() {
         return this.identifier;
      }
   }
}
