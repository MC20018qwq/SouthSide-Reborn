package dev.southside.hud;

import com.google.gson.annotations.SerializedName;
import dev.southside.util.WindowUtil;
import org.jetbrains.annotations.Nullable;

public class HudPosition {
   public HudPosition.ScreenAnchor anchor;
   public float anchorOffsetX;
   public float anchorOffsetY;
   public float width;
   public float height;
   @Nullable
   public HudElement owner;

   public float getWidth() {
      return this.width;
   }

   public void updateFromAbsolute(float f, float f2, float f3, float f4) {
      float width = f + this.width;
      float height = f2 + this.height;
      if (f <= f3 / 3.0F && f2 <= f4 / 3.0F) {
         this.anchor = HudPosition.ScreenAnchor.TOP_LEFT;
      } else if (width >= f3 / 3.0F * 2.0F && f2 <= f4 / 3.0F) {
         this.anchor = HudPosition.ScreenAnchor.TOP_RIGHT;
      } else if (f <= f3 / 3.0F && height >= f4 / 3.0F * 2.0F) {
         this.anchor = HudPosition.ScreenAnchor.BOTTOM_LEFT;
      } else if (width >= f3 / 3.0F * 2.0F && height >= f4 / 3.0F * 2.0F) {
         this.anchor = HudPosition.ScreenAnchor.BOTTOM_RIGHT;
      } else if (f2 <= f4 / 3.0F) {
         this.anchor = HudPosition.ScreenAnchor.TOP_CENTER;
      } else if (f <= f3 / 3.0F) {
         this.anchor = HudPosition.ScreenAnchor.MIDDLE_LEFT;
      } else if (width >= f3 / 3.0F * 2.0F) {
         this.anchor = HudPosition.ScreenAnchor.MIDDLE_RIGHT;
      } else if (height >= f4 / 3.0F * 2.0F) {
         this.anchor = HudPosition.ScreenAnchor.BOTTOM_CENTER;
      } else {
         this.anchor = HudPosition.ScreenAnchor.MIDDLE_CENTER;
      }

      this.anchorOffsetX = f - this.scaleX(f3) + this.scaleX(this.width);
      this.anchorOffsetY = f2 - this.scaleY(f4) + this.scaleY(this.height);
   }

   public void setContentSize(float f, float f2) {
      float x = this.getX();
      float y = this.getY();
      this.setSize(f, f2);
      this.moveToAbsolute(x, y);
   }

   public void setOwner(HudElement hudElement) {
      this.owner = hudElement;
   }

   public void setSize(float f, float f2) {
      this.width = f;
      this.height = f2;
   }

   public HudPosition.ScreenAnchor getAnchor() {
      return this.anchor;
   }

   public float scaleY(float f) {
      return f * this.anchor.yFactor;
   }

   public float getCenterY() {
      return this.getCenterYForHeight((float)WindowUtil.getScaledHeight());
   }

   public float getContentBottom(float f) {
      return this.getTop(f) + this.height;
   }

   public float getContentRight(float f) {
      return this.getLeft(f) + this.width;
   }

   public void setX(float f) {
      this.anchorOffsetX = f - this.scaleX((float)WindowUtil.getScaledWidth()) + this.scaleX(this.width);
   }

   public void setY(float f) {
      this.anchorOffsetY = f - this.scaleY((float)WindowUtil.getScaledHeight()) + this.scaleY(this.height);
   }

   public float getRight() {
      return this.getContentRight((float)WindowUtil.getScaledWidth());
   }

   public float getTop(float f) {
      return this.anchorOffsetY + this.scaleY(f) - this.scaleY(this.height);
   }

   public HudElement getOwner() {
      return this.owner;
   }

   public float getCenterX() {
      return this.getCenterXForWidth((float)WindowUtil.getScaledWidth());
   }

   public float getLeft(float f) {
      return this.anchorOffsetX + this.scaleX(f) - this.scaleX(this.width);
   }

   public float getCenterXForWidth(float f) {
      return this.getLeft(f) + this.width / 2.0F;
   }

   public float getBottom() {
      return this.getContentBottom((float)WindowUtil.getScaledHeight());
   }

   public float getY() {
      return this.getTop((float)WindowUtil.getScaledHeight());
   }

   public float getHeight() {
      return this.height;
   }

   public float getX() {
      return this.getLeft((float)WindowUtil.getScaledWidth());
   }

   public float scaleX(float f) {
      return f * this.anchor.xFactor;
   }

   public void moveToAbsolute(float f, float f2) {
      this.updateFromAbsolute(f, f2, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight());
   }

   public HudPosition(long l, HudElement hudElement, float f, float f2, float f3, float f4) {
      this(hudElement, f, f2, f3, f4, 1920.0F, 1080.0F);
   }

   public HudPosition(HudElement hudElement, float f, float f2, float f3, float f4, float f5, float f6) {
      this.owner = hudElement;
      this.setSize(f3, f4);
      this.updateFromAbsolute(f, f2, f5, f6);
   }

   public float getCenterYForHeight(float f) {
      return this.getTop(f) + this.height / 2.0F;
   }

   public static HudPosition.ScreenAnchor anchorFromOrdinal(int n) {
      return switch (n) {
         case 1 -> HudPosition.ScreenAnchor.TOP_CENTER;
         case 2 -> HudPosition.ScreenAnchor.TOP_RIGHT;
         case 3 -> HudPosition.ScreenAnchor.MIDDLE_LEFT;
         case 4 -> HudPosition.ScreenAnchor.MIDDLE_CENTER;
         case 5 -> HudPosition.ScreenAnchor.MIDDLE_RIGHT;
         case 6 -> HudPosition.ScreenAnchor.BOTTOM_LEFT;
         case 7 -> HudPosition.ScreenAnchor.BOTTOM_CENTER;
         case 8 -> HudPosition.ScreenAnchor.BOTTOM_RIGHT;
         default -> HudPosition.ScreenAnchor.TOP_LEFT;
      };
   }

   public static enum ScreenAnchor {
      @SerializedName("0")
      TOP_LEFT(0.0F, 0.0F),
      @SerializedName("1")
      TOP_CENTER(0.5F, 0.0F),
      @SerializedName("2")
      TOP_RIGHT(1.0F, 0.0F),
      @SerializedName("3")
      MIDDLE_LEFT(0.0F, 0.5F),
      @SerializedName("4")
      MIDDLE_CENTER(0.5F, 0.5F),
      @SerializedName("5")
      MIDDLE_RIGHT(1.0F, 0.5F),
      @SerializedName("6")
      BOTTOM_LEFT(0.0F, 1.0F),
      @SerializedName("7")
      BOTTOM_CENTER(0.5F, 1.0F),
      @SerializedName("8")
      BOTTOM_RIGHT(1.0F, 1.0F);

      public final float xFactor;
      public final float yFactor;
      public static final HudPosition.ScreenAnchor[] VALUES = getAll();

      public static HudPosition.ScreenAnchor[] getAll() {
         return new HudPosition.ScreenAnchor[]{
            TOP_LEFT, TOP_CENTER, TOP_RIGHT, MIDDLE_LEFT, MIDDLE_CENTER, MIDDLE_RIGHT, BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT
         };
      }

      public static HudPosition.ScreenAnchor fromName(String str) {
         return Enum.valueOf(HudPosition.ScreenAnchor.class, str);
      }

      private ScreenAnchor(float f, float f2) {
         this.xFactor = f;
         this.yFactor = f2;
      }
   }
}
