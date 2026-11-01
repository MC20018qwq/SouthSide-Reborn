package dev.southside.util.render;

import com.google.gson.annotations.SerializedName;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.SvgIcon;

public class DrawableTexture {
   public final Object resource;
   public final DrawableTexture.TextureType type;

   public void draw(long context, float x, float y, float width, float height, int argb) {
      if (this.type == DrawableTexture.TextureType.SVG) {
         NanoVGRenderer.instance.drawSvgIconTinted(context, this.asSvg(), x, y, width, height, argb);
      } else if (this.type == DrawableTexture.TextureType.IMAGE) {
         NanoVGRenderer.instance.drawImageTinted(context, this.asImage(), x, y, width, height, argb);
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

   public void drawScaled(long context, float x, float y, float width, float height, int argb, float scale) {
      if (this.type == DrawableTexture.TextureType.SVG) {
         NanoVGRenderer.instance.drawSvgIconTinted(context, this.asSvg(), x, y, width, height, argb, scale);
      } else if (this.type == DrawableTexture.TextureType.IMAGE) {
         NanoVGRenderer.instance.drawImageTinted(context, this.asImage(), x, y, width, height, argb);
      }
   }

   public void drawUncolored(long context, float x, float y, float width, float height) {
      if (this.type == DrawableTexture.TextureType.SVG) {
         NanoVGRenderer.instance.drawSvgIcon(context, this.asSvg(), x, y, width, height);
      } else if (this.type == DrawableTexture.TextureType.IMAGE) {
         NanoVGRenderer.instance.drawImage(context, this.asImage(), x, y, width, height);
      }
   }

   public DrawableTexture(String resourcePath) {
      Object resource;
      if (!resourcePath.endsWith(".svg")) {
         resource = new PngTexture(resourcePath);
      } else {
         resource = new SvgIcon(resourcePath);
      }

      this.resource = resource;
      DrawableTexture.TextureType textureType = !resourcePath.endsWith(".svg") ? DrawableTexture.TextureType.IMAGE : DrawableTexture.TextureType.SVG;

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

      public static DrawableTexture.TextureType fromName(String name) {
         return Enum.valueOf(DrawableTexture.TextureType.class, name);
      }
   }
}
