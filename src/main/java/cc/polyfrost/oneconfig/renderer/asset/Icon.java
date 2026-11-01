package cc.polyfrost.oneconfig.renderer.asset;

import com.google.gson.annotations.SerializedName;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;

public class Icon {
   public final Object resource;
   public final Type type;

   public void draw(long context, float x, float y, float width, float height, int argb) {
      if (this.type == Type.SVG) {
         NanoVGHelper.INSTANCE.drawSvgIconTinted(context, this.asSvg(), x, y, width, height, argb);
      } else if (this.type == Type.IMAGE) {
         NanoVGHelper.INSTANCE.drawImageTinted(context, this.asImage(), x, y, width, height, argb);
      }
   }

   public Icon(Image image) {
      this.resource = image;
      this.type = Type.IMAGE;
   }

   public SVG asSvg() {
      return (SVG)this.resource;
   }

   public Image asImage() {
      return (Image)this.resource;
   }

   public void drawScaled(long context, float x, float y, float width, float height, int argb, float scale) {
      if (this.type == Type.SVG) {
         NanoVGHelper.INSTANCE.drawSvgIconTinted(context, this.asSvg(), x, y, width, height, argb, scale);
      } else if (this.type == Type.IMAGE) {
         NanoVGHelper.INSTANCE.drawImageTinted(context, this.asImage(), x, y, width, height, argb);
      }
   }

   public void drawUncolored(long context, float x, float y, float width, float height) {
      if (this.type == Type.SVG) {
         NanoVGHelper.INSTANCE.drawSvgIcon(context, this.asSvg(), x, y, width, height);
      } else if (this.type == Type.IMAGE) {
         NanoVGHelper.INSTANCE.drawImage(context, this.asImage(), x, y, width, height);
      }
   }

   public Icon(String resourcePath) {
      if (resourcePath.endsWith(".svg")) {
         this.resource = new SVG(resourcePath);
         this.type = Type.SVG;
      } else {
         this.resource = new Image(resourcePath);
         this.type = Type.IMAGE;
      }
   }

   public Icon(SVG svgIcon) {
      this.resource = svgIcon;
      this.type = Type.SVG;
   }

   public enum Type {
      @SerializedName("0")
      SVG,
      @SerializedName("1")
      IMAGE;

      public static Type fromName(String name) {
         return Enum.valueOf(Type.class, name);
      }
   }
}
