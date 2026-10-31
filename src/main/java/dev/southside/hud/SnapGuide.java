package dev.southside.hud;

import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.util.WindowUtil;
import java.awt.Color;

public class SnapGuide {
   public static final int INT_VALUE = new Color(138, 43, 226).getRGB();
   public final float position;
   public final float distance;
   public final float snappedPosition;

   public float getDistance() {
      return this.distance;
   }

   public float getSnappedPosition() {
      return this.snappedPosition;
   }

   public void drawGuide(long l, float f, boolean flag) {
      float f2 = this.position * WindowUtil.getScaleFactor() - f / 2.0F;
      if (flag) {
         NanoVGRenderer.instance.drawLine(l, f2, 0.0F, f2, (float)WindowUtil.getFramebufferHeight(), 78467745110131L, f, -7722014);
      } else {
         NanoVGRenderer.instance.drawLine(l, 0.0F, f2, (float)WindowUtil.getFramebufferWidth(), f2, 78467745110131L, f, -7722014);
      }
   }

   public static void setStringArray(String[] strs) {
   }

   public SnapGuide(float f, float f2, float f3, boolean flag) {
      this.position = f;
      float f4 = f2 + f3 / 2.0F;
      float f5 = f2 + f3;
      float f6 = Math.abs(f - f2);
      float f7 = Math.abs(f - f4);
      float f8 = Math.abs(f - f5);
      if (flag && (!(f6 <= f7) || !(f6 <= f8))) {
         if (f7 <= f8) {
            this.distance = f7;
            this.snappedPosition = f - f3 / 2.0F;
         } else {
            this.distance = f8;
            this.snappedPosition = f - f3;
         }
      } else {
         this.distance = f6;
         this.snappedPosition = f;
      }
   }
}
