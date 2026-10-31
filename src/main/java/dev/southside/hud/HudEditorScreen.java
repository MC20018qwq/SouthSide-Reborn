package dev.southside.hud;

import dev.southside.config.ConfigReloadScheduler;
import dev.southside.gui.GuiScreenBase;
import dev.southside.gui.ScreenManager;
import dev.southside.gui.ToggleableScreen;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.setting.HudSetting;
import dev.southside.util.KeyUtil;
import dev.southside.util.WindowUtil;
import dev.southside.util.math.InterpolationUtil;
import dev.southside.util.render.MatrixStackWrapper;
import dev.southside.util.render.NvgTexture;
import dev.southside.util.render.TextureCache;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.gui.DrawContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HudEditorScreen extends GuiScreenBase implements ToggleableScreen {
   public static final int INT_VALUE = 10;
   public final HashMap<HudElement, DragOffset> selectedElements = new HashMap<>();
   public boolean dragging;
   public boolean selecting;
   public float dragStartX;
   public float dragStartY;
   public boolean resizing;
   public String secretInput = "";

   @Override
   public void onMouseClicked(double d, double d2, int n) {
      super.onMouseClicked(d, d2, n);
      if (n == 1) {
         for (HudElement hudElement : this.selectedElements.keySet()) {
            if (this.isMouseOverElement(hudElement, (float)d, (float)d2) && !hudElement.isLocked()) {
               float x = ((HudPosition)hudElement.positionSetting.getValue()).getX();
               float y = ((HudPosition)hudElement.positionSetting.getValue()).getY();
               ((HudPosition)hudElement.positionSetting.getValue()).anchor = HudPosition.anchorFromOrdinal(
                  (((HudPosition)hudElement.positionSetting.getValue()).anchor.ordinal() + 1) % 9
               );
               ((HudPosition)hudElement.positionSetting.getValue()).setX(x);
               ((HudPosition)hudElement.positionSetting.getValue()).setY(y);
               return;
            }
         }
      }

      if (n == 0) {
         this.dragging = false;
         this.selecting = false;
         this.resizing = false;
         if (this.selectedElements.size() == 1) {
            HudPosition positionSetting = (HudPosition)((HudElement)this.selectedElements.keySet().toArray()[0]).positionSetting.getValue();
            if (d >= (double)(positionSetting.getRight() - 7.0F)
               && d <= (double)(positionSetting.getRight() + 7.0F)
               && d2 >= (double)(positionSetting.getBottom() - 7.0F)
               && d2 <= (double)(positionSetting.getBottom() + 7.0F)) {
               this.resizing = true;
               return;
            }
         }

         for (HudElement hudElement2 : HudManager.elements.values()) {
            if (hudElement2.shouldDisplay() && this.isMouseOverElement(hudElement2, (float)d, (float)d2) && !hudElement2.isLocked()) {
               if (!this.selectedElements.containsKey(hudElement2)) {
                  if (!KeyUtil.isControlDown()) {
                     this.selectedElements.clear();
                  }

                  this.selectedElements.put(hudElement2, new DragOffset());
               }

               this.dragging = true;
               this.selectedElements.forEach((var4, var5x) -> setDragOffsetFromMouse(d, d2, var4, var5x));
               return;
            }
         }

         this.selecting = true;
         this.dragStartX = (float)d;
         this.dragStartY = (float)d2;
      }
   }

   public void drawSelectionRect(NanoVGRenderer nanoVGRenderer, int n, int n2, long l) {
      nanoVGRenderer.drawRect(
         l,
         this.dragStartX,
         47859392016180L,
         this.dragStartY,
         (float)n - this.dragStartX,
         (float)n2 - this.dragStartY,
         new Color(0, 0, 255, 100).getRGB()
      );
   }

   public static void drawElementOverlay(NanoVGRenderer nanoVGRenderer, HudPosition hudPosition, long l) {
      nanoVGRenderer.drawRect(l, hudPosition.getX(), 47859392016180L, hudPosition.getY(), hudPosition.getWidth(), hudPosition.getHeight(), new Color(238, 36, 36, 60).getRGB());
   }

   @Override
   public void onCharTyped(int n, int n2) {
      if (!this.dragging) {
         this.handleTypedChar(n);
         super.onCharTyped(n, n2);
      }
   }

   public static void drawSelectedOverlay(NanoVGRenderer nanoVGRenderer, HudPosition hudPosition, long l) {
      nanoVGRenderer.drawRect(l, hudPosition.getX(), 47859392016180L, hudPosition.getY(), hudPosition.getWidth(), hudPosition.getHeight(), new Color(0, 128, 128, 60).getRGB());
   }

   public ArrayList<Float> collectHorizontalSnapLines() {
      ArrayList<Float> floats = new ArrayList<>();
      floats.add((float)WindowUtil.getScaledWidth() / 2.0F);

      for (HudElement hudElement : HudManager.elements.values()) {
         if (hudElement.shouldDisplay() && !this.selectedElements.containsKey(hudElement)) {
            floats.add(((HudPosition)hudElement.positionSetting.getValue()).getX());
            floats.add(((HudPosition)hudElement.positionSetting.getValue()).getCenterX());
            floats.add(((HudPosition)hudElement.positionSetting.getValue()).getRight());
         }
      }

      return floats;
   }

   public ArrayList<Float> collectVerticalSnapLines() {
      ArrayList<Float> floats = new ArrayList<>();
      floats.add((float)WindowUtil.getScaledHeight() / 2.0F);

      for (HudElement hudElement : HudManager.elements.values()) {
         if (hudElement.shouldDisplay() && !this.selectedElements.containsKey(hudElement)) {
            floats.add(((HudPosition)hudElement.positionSetting.getValue()).getY());
            floats.add(((HudPosition)hudElement.positionSetting.getValue()).getCenterY());
            floats.add(((HudPosition)hudElement.positionSetting.getValue()).getBottom());
         }
      }

      return floats;
   }

   public static void resetDragOffset(HudElement hudElement, DragOffset dragOffset) {
      dragOffset.set(-((HudPosition)hudElement.positionSetting.getValue()).getX(), -((HudPosition)hudElement.positionSetting.getValue()).getY());
   }

   public void drawDraggingSelection(int n, int n2, int n3, long l) {
      this.moveSelectedElements(l, (float)n, (float)n2, true, true, n3);
   }

   public boolean isMouseOverElement(HudElement hudElement, float f, float f2) {
      HudPosition positionSetting = (HudPosition)hudElement.positionSetting.getValue();
      boolean flag;
      if (f >= positionSetting.getX() && f <= positionSetting.getRight() && f2 >= positionSetting.getY() && f2 <= positionSetting.getBottom()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void onKeyPressed(int n, int n2, @Nullable int n3) {
      if (!this.dragging) {
         this.selectedElements.forEach(HudEditorScreen::resetDragOffset);
         if (n == 265) {
            this.nudgeSelected(0.0F, -1.0F, false);
         } else if (n == 264) {
            this.nudgeSelected(0.0F, 1.0F, false);
         } else if (n == 263) {
            this.nudgeSelected(-1.0F, 0.0F, false);
         } else if (n == 262) {
            this.nudgeSelected(1.0F, 0.0F, false);
         }

         super.onKeyPressed(n, n2, n3);
      }
   }

   public static void drawSelectionBorder(NanoVGRenderer nanoVGRenderer, HudPosition hudPosition, float f, int n, long l) {
      nanoVGRenderer.drawLine(
         l,
         hudPosition.getX() * f - (float)n / 2.0F,
         hudPosition.getY() * f - (float)n / 2.0F,
         hudPosition.getRight() * f + (float)n / 2.0F,
         hudPosition.getY() * f - (float)n / 2.0F,
         78467745110131L,
         (float)n,
         new Color(255, 255, 255).getRGB()
      );
      nanoVGRenderer.drawLine(
         l,
         hudPosition.getX() * f - (float)n / 2.0F,
         hudPosition.getBottom() * f + (float)n / 2.0F,
         hudPosition.getRight() * f + (float)n / 2.0F,
         hudPosition.getBottom() * f + (float)n / 2.0F,
         78467745110131L,
         (float)n,
         new Color(255, 255, 255).getRGB()
      );
      nanoVGRenderer.drawLine(
         l,
         hudPosition.getX() * f - (float)n / 2.0F,
         hudPosition.getY() * f - (float)n / 2.0F,
         hudPosition.getX() * f - (float)n / 2.0F,
         hudPosition.getBottom() * f + (float)n / 2.0F,
         78467745110131L,
         (float)n,
         new Color(255, 255, 255).getRGB()
      );
      nanoVGRenderer.drawLine(
         l,
         hudPosition.getRight() * f + (float)n / 2.0F,
         hudPosition.getY() * f - (float)n / 2.0F,
         hudPosition.getRight() * f + (float)n / 2.0F,
         hudPosition.getBottom() * f + (float)n / 2.0F,
         78467745110131L,
         (float)n,
         new Color(255, 255, 255).getRGB()
      );
   }

   public float snapY(long l, float f, float f2, float f3, boolean flag) {
      ArrayList<Float> floats = this.collectVerticalSnapLines();
      ArrayList<SnapGuide> snapGuides = new ArrayList<>();
      float scaleFactor = 10.0F / WindowUtil.getScaleFactor();

      for (Float floatValue : floats) {
         SnapGuide snapGuide = new SnapGuide(floatValue, f2, f3, flag);
         if (Math.round(snapGuide.getDistance()) == Math.round(scaleFactor)) {
            snapGuides.add(snapGuide);
         } else if (snapGuide.getDistance() < scaleFactor) {
            scaleFactor = snapGuide.getDistance();
            snapGuides.clear();
            snapGuides.add(snapGuide);
         }
      }

      if (snapGuides.isEmpty()) {
         return f2;
      } else {
         for (SnapGuide snapGuide2 : snapGuides) {
            snapGuide2.drawGuide(l, f, false);
         }

         return snapGuides.get(0).getSnappedPosition();
      }
   }

   public void moveSelectedElements(long l, float f, float f2, boolean flag, boolean flag2, int n) {
      for (HudElement hudElement : this.selectedElements.keySet()) {
         DragOffset dragOffset = this.selectedElements.get(hudElement);
         HudPosition positionSetting = (HudPosition)hudElement.positionSetting.getValue();
         float x = f - dragOffset.getX();
         float y = f2 - dragOffset.getY();
         if (this.selectedElements.size() == 1 && flag) {
            x = this.snapX(l, (float)n, x, positionSetting.getWidth(), true);
            y = this.snapY(l, (float)n, y, positionSetting.getHeight(), true);
         }

         if (flag2) {
            if (x < 0.0F) {
               x = 0.0F;
            } else if (x + positionSetting.getWidth() > (float)WindowUtil.getScaledWidth()) {
               x = (float)WindowUtil.getScaledWidth() - positionSetting.getWidth();
            }

            if (y < 0.0F) {
               y = 0.0F;
            } else if (y + positionSetting.getHeight() > (float)WindowUtil.getScaledHeight()) {
               y = (float)WindowUtil.getScaledHeight() - positionSetting.getHeight();
            }
         }

         positionSetting.moveToAbsolute(x, y);
      }
   }

   public void resizeSelectedElement(int n, int n2, long l) {
      HudElement hudElement = (HudElement)this.selectedElements.keySet().toArray()[0];
      HudPosition positionSetting = (HudPosition)hudElement.positionSetting.getValue();
      float f = this.snapX(l, (float)n, (float)n2, positionSetting.getWidth(), false);
      float f2 = (f - positionSetting.getX()) / (positionSetting.getWidth() / hudElement.getScale());
      long l2 = 1486185357L;
      float f3 = 10.0F;
      float f4 = 0.2F;
      float f5 = f2;
      hudElement.applyScaleAndResize(InterpolationUtil.clamp(f5, f4, f3), true);
   }

   public static void loadTextureAsync(AtomicBoolean atomicBoolean, TextureCache textureCache, String str, long l) {
      atomicBoolean.set(textureCache.loadImage(l, str, HudEditorScreen.class));
   }

   @Override
   public void onMouseReleased(double d, double d2, int n) {
      this.dragging = false;
      this.selecting = false;
      this.resizing = false;
      super.onMouseReleased(d, d2, n);
   }

   public void nudgeSelected(float f, float f2, boolean flag) {
      this.moveSelectedElements(0L, f, f2, false, flag, 0);
   }

   @Override
   public void draw(@NotNull MatrixStackWrapper matrixStackWrapper, DrawContext drawContext, int n, int n2, float f) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      int n3 = Math.max(1, Math.round(Math.min((float)WindowUtil.getFramebufferWidth() / 1920.0F, (float)WindowUtil.getFramebufferHeight() / 1080.0F)));
      if (this.dragging) {
         instance.renderFrame(var4x -> this.drawDraggingSelection(n, n2, n3, var4x));
      } else if (this.selecting) {
         long l = 28007781520573L;
         float f2 = (float)n;
         float f3 = (float)n2;
         float f4 = f2;
         float dragStartY = this.dragStartY;
         float dragStartX = this.dragStartX;
         this.selectInRect(dragStartX, dragStartY, f4, f3);
      } else if (this.resizing && this.selectedElements.size() == 1) {
         instance.renderFrame(var3x -> this.resizeSelectedElement(n3, n, var3x));
      }

      float scaleFactor = WindowUtil.getScaleFactor();

      for (HudElement hudElement : HudManager.elements.values()) {
         if (hudElement.shouldDisplay()) {
            HudPosition positionSetting = (HudPosition)hudElement.positionSetting.getValue();
            hudElement.renderHudElement(drawContext, matrixStackWrapper, true);
            if (this.selectedElements.containsKey(hudElement)) {
               instance.renderFrame(var3x -> drawElementOutline(instance, positionSetting, scaleFactor, var3x));
               instance.beginFrame(74081765030516L, true, var2x -> drawSelectedOverlay(instance, positionSetting, var2x));
            }

            if (hudElement.isLocked()) {
               instance.beginFrame(74081765030516L, true, var2x -> drawElementOverlay(instance, positionSetting, var2x));
            }

            instance.renderFrame(var4x -> drawSelectionBorder(instance, positionSetting, scaleFactor, n3, var4x));
            if (this.selectedElements.containsKey(hudElement) && this.selectedElements.size() == 1) {
               instance.beginFrame(74081765030516L, true, var2x -> drawResizeHandle(instance, positionSetting, var2x));
            }
         }
      }

      if (this.selecting) {
         instance.beginFrame(74081765030516L, true, var4x -> this.drawSelectionRect(instance, n, n2, var4x));
      }
   }

   @Override
   public void onClosed() {
      super.onClosed();
      HudManager.renderingDisabled = false;
      ConfigReloadScheduler.scheduledSave();
      ScreenManager.openScreen(ClickGuiScreen.getInstance());
   }

   public void handleTypedChar(int n) {
      this.secretInput = this.secretInput + n;
      this.secretInput = this.secretInput.toLowerCase();
      if (!"blahaj".substring(0, this.secretInput.length()).equals(this.secretInput)
         && !"blåhaj".substring(0, this.secretInput.length()).equals(this.secretInput)
         && !"bigrat".substring(0, this.secretInput.length()).equals(this.secretInput)) {
         this.secretInput = "";
      } else if ("blahaj".equals(this.secretInput) || "blåhaj".equals(this.secretInput) || "bigrat".equals(this.secretInput)) {
         String secretInput = this.secretInput;
         String str;
         switch (secretInput) {
            case "blahaj":
            case "blåhaj":
               str = "https://blahaj.shop/api/random/image?" + UUID.randomUUID();
               break;
            case "bigrat":
               str = "https://bigrat.monster/media/bigrat.png";
               break;
            default:
               return;
         }

         this.secretInput = "";
         AtomicBoolean atomicBoolean = new AtomicBoolean();
         TextureCache textureCache = TextureCache.ge;
         String str2 = str;
         NanoVGRenderer.instance.renderFrame(var3 -> loadTextureAsync(atomicBoolean, textureCache, str2, var3));
         if (atomicBoolean.get()) {
            NvgTexture image2 = textureCache.getImage(str);
            int width = image2.getWidth();
            int height = image2.getHeight();
            float f = Math.min(300.0F / (float)width, 300.0F / (float)height);
            float f2 = (float)width * f;
            float f3 = (float)height * f;
            HudManager.elements.put(new HudSetting("bigrat", null), new HudEditorScreen.TextHudElement(this, str, f2, f3));
         }
      }
   }

   public static void drawElementOutline(NanoVGRenderer nanoVGRenderer, HudPosition hudPosition, float f, long l) {
      nanoVGRenderer.drawTextLeftTop(
         l, hudPosition.anchor.toString(), (hudPosition.getX() + 2.0F) * f, (hudPosition.getY() - 6.0F) * f, -16777216, 10.0F * f, FontRegistry.minecraftRegular
      );
   }

   @Override
   public boolean isEnabled() {
      return false;
   }

   @Override
   public void onInit(int n, int n2) {
      HudManager.renderingDisabled = true;
      super.onInit(0, 0);
   }

   public float snapX(long l, float f, float f2, float f3, boolean flag) {
      ArrayList<Float> floats = this.collectHorizontalSnapLines();
      ArrayList<SnapGuide> snapGuides = new ArrayList<>();
      float scaleFactor = 10.0F / WindowUtil.getScaleFactor();

      for (Float floatValue : floats) {
         SnapGuide snapGuide = new SnapGuide(floatValue, f2, f3, flag);
         if (Math.round(snapGuide.getDistance()) == Math.round(scaleFactor)) {
            snapGuides.add(snapGuide);
         } else if (snapGuide.getDistance() < scaleFactor) {
            scaleFactor = snapGuide.getDistance();
            snapGuides.clear();
            snapGuides.add(snapGuide);
         }
      }

      if (snapGuides.isEmpty()) {
         return f2;
      } else {
         for (SnapGuide snapGuide2 : snapGuides) {
            snapGuide2.drawGuide(l, f, true);
         }

         return snapGuides.get(0).getSnappedPosition();
      }
   }

   public static void drawResizeHandle(NanoVGRenderer nanoVGRenderer, HudPosition hudPosition, long l) {
      nanoVGRenderer.drawRect(l, hudPosition.getRight() - 4.0F, 47859392016180L, hudPosition.getBottom() - 4.0F, 8.0F, 8.0F, new Color(0, 128, 128, 200).getRGB());
   }

   public void selectInRect(float f, float f2, float f3, float f4) {
      float f5 = f;
      float f6 = f2;
      float f7 = f3;
      float f8 = f4;
      if (f > f3) {
         f5 = f3;
         f7 = f;
      }

      if (f2 > f4) {
         f6 = f4;
         f8 = f2;
      }

      this.selectedElements.clear();

      for (HudElement hudElement : HudManager.elements.values()) {
         if (hudElement.shouldDisplay() && !hudElement.isLocked()) {
            HudPosition positionSetting = (HudPosition)hudElement.positionSetting.getValue();
            if ((f5 <= positionSetting.getX() && f7 >= positionSetting.getX() || f5 <= positionSetting.getRight() && f7 >= positionSetting.getRight())
               && (f6 <= positionSetting.getY() && f8 >= positionSetting.getY() || f6 <= positionSetting.getBottom() && f8 >= positionSetting.getBottom())) {
               this.selectedElements.put(hudElement, new DragOffset());
            }
         }
      }
   }

   public static void setDragOffsetFromMouse(double d, double d2, HudElement hudElement, DragOffset dragOffset) {
      dragOffset.set(
         (float)(d - (double)((HudPosition)hudElement.positionSetting.getValue()).getX()),
         (float)(d2 - (double)((HudPosition)hudElement.positionSetting.getValue()).getY())
      );
   }

   public static class TextHudElement extends HudElement {
      public final String text;
      public final float width;
      public final float height;

      @Override
      public float getContentHeight(float f, boolean flag) {
         return this.height * f;
      }

      public static void drawScaledText(String str, float f, float f2, float f3, float f4, float f5, long l) {
         NanoVGRenderer.instance.drawImage(l, str, f, f2, f3 * f4, f5 * f4);
      }

      @Override
      public float getContentWidth(float f, boolean flag) {
         return this.width * f;
      }

      @Override
      public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
         String str = null;
         float f4 = 0.0F;
         float f5 = 0.0F;
         NanoVGRenderer.instance.beginFrame(74081765030516L, true, var6x -> drawScaledText(str, f, f2, f4, f3, f5, var6x));
      }

      TextHudElement(HudEditorScreen hudEditorScreen, String str, float f, float f2) {
         this.text = str;
         this.width = f;
         this.height = f2;
      }
   }
}
