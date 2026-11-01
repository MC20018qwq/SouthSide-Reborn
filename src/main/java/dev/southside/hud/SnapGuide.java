package dev.southside.hud;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.utils.WindowUtil;
import java.awt.Color;

public class SnapGuide {
   public static final int GUIDE_COLOR = new Color(138, 43, 226).getRGB();
   public final float position;
   public final float distance;
   public final float snappedPosition;

   public float getDistance() {
      return this.distance;
   }

   public float getSnappedPosition() {
      return this.snappedPosition;
   }

   public void drawGuide(long nvgContext, float lineWidth, boolean vertical) {
      float screenPosition = this.position * WindowUtil.getScaleFactor() - lineWidth / 2.0F;
      if (vertical) {
         NanoVGHelper.INSTANCE.drawLine(nvgContext, screenPosition, 0.0F, screenPosition, (float)WindowUtil.getFramebufferHeight(), lineWidth, GUIDE_COLOR);
      } else {
         NanoVGHelper.INSTANCE.drawLine(nvgContext, 0.0F, screenPosition, (float)WindowUtil.getFramebufferWidth(), screenPosition, lineWidth, GUIDE_COLOR);
      }
   }

   public SnapGuide(float guidePosition, float widgetPosition, float widgetSize, boolean snapCenterAndEnd) {
      this.position = guidePosition;
      float centerPosition = widgetPosition + widgetSize / 2.0F;
      float endPosition = widgetPosition + widgetSize;
      float startDistance = Math.abs(guidePosition - widgetPosition);
      float centerDistance = Math.abs(guidePosition - centerPosition);
      float endDistance = Math.abs(guidePosition - endPosition);
      if (snapCenterAndEnd && (!(startDistance <= centerDistance) || !(startDistance <= endDistance))) {
         if (centerDistance <= endDistance) {
            this.distance = centerDistance;
            this.snappedPosition = guidePosition - widgetSize / 2.0F;
         } else {
            this.distance = endDistance;
            this.snappedPosition = guidePosition - widgetSize;
         }
      } else {
         this.distance = startDistance;
         this.snappedPosition = guidePosition;
      }
   }
}
