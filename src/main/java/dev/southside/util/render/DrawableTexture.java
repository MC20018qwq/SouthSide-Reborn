package dev.southside.util.render;

import com.google.gson.annotations.SerializedName;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.SvgIcon;

public class DrawableTexture {
   public final Object resource;
   public final DrawableTexture.TextureType type;

   public void draw(long l, float f, float f2, float f3, float f4, int n) {
      if (this.type == DrawableTexture.TextureType.SVG) {
         NanoVGRenderer.instance.drawSvgIconTinted(l, this.asSvg(), f, f2, f3, f4, n);
      } else if (this.type == DrawableTexture.TextureType.IMAGE) {
         NanoVGRenderer.instance.drawImageTinted(l, this.asImage(), f, f2, f3, f4, n);
      }
   }

   public DrawableTexture(PngTexture pngTexture) {
      this.resource = pngTexture;
      this.type = DrawableTexture.TextureType.IMAGE;
   }

   public SvgIcon asSvg() {
      return (SvgIcon)this.resource;
   }

   public PngTexture asImage() {
      return (PngTexture)this.resource;
   }

   public void drawScaled(long l, float f, float f2, float f3, float f4, int n, float f5) {
      if (this.type == DrawableTexture.TextureType.SVG) {
         NanoVGRenderer.instance.drawSvgIconTinted(l, this.asSvg(), f, f2, 14158315226253L, f3, f4, n, f5);
      } else if (this.type == DrawableTexture.TextureType.IMAGE) {
         NanoVGRenderer.instance.drawImageTinted(l, this.asImage(), f, f2, f3, f4, n);
      }
   }

   public void drawUncolored(long l, float f, float f2, float f3, float f4) {
      if (this.type == DrawableTexture.TextureType.SVG) {
         NanoVGRenderer.instance.drawSvgIcon(l, this.asSvg(), f, f2, f3, f4);
      } else if (this.type == DrawableTexture.TextureType.IMAGE) {
         NanoVGRenderer.instance.drawImage(l, this.asImage(), f, f2, f3, f4);
      }
   }

   public DrawableTexture(String str) {
      Object obj;
      if (!str.endsWith(".svg")) {
         obj = new PngTexture(str);
      } else {
         obj = new SvgIcon(129713534122580L, str);
      }

      this.resource = obj;
      DrawableTexture.TextureType textureType;
      if (!str.endsWith(".svg")) {
         textureType = DrawableTexture.TextureType.IMAGE;
      } else {
         textureType = DrawableTexture.TextureType.SVG;
      }

      this.type = textureType;
   }

   public DrawableTexture(SvgIcon svgIcon) {
      this.resource = svgIcon;
      this.type = DrawableTexture.TextureType.SVG;
   }

   public static enum TextureType {
      @SerializedName("0")
      SVG,
      @SerializedName("1")
      IMAGE;

      public static final DrawableTexture.TextureType[] values = values();

      public static DrawableTexture.TextureType fromName(String str) {
         return Enum.valueOf(DrawableTexture.TextureType.class, str);
      }
   }
}
