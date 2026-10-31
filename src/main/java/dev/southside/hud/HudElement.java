package dev.southside.hud;

import dev.southside.config.ConfigValue;
import dev.southside.config.Configurable;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ButtonSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ClientPlatform;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.render.MatrixStackWrapper;
import net.minecraft.client.gui.DrawContext;

public abstract class HudElement implements MinecraftInstance {
   public ButtonSetting resetPosition;
   public BooleanSetting locked;
   public ConfigValue<HudPosition> positionSetting;
   public NumberSetting scale;
   public transient Configurable configurable;
   public int defaultAnchorIndex;
   public float defaultScale;
   public float initialScale;
   public boolean positionInitialized;
   public HudPosition defaultPosition;
   public BooleanSetting showInChat;
   public BooleanSetting showInF3Debug;
   public BooleanSetting showInGUIs;
   public static String staticString = "RKagn";

   public void resetPositionToDefault() {
      HudPosition defaultPosition = this.defaultPosition;
      float width = ((HudPosition)this.positionSetting.getValue()).getWidth();
      float height = ((HudPosition)this.positionSetting.getValue()).getHeight();
      NumberSetting scale = this.scale;
      Float initialScale = this.initialScale;
      Float floatValue = initialScale;
      scale.setValue(floatValue);
      ((HudPosition)this.positionSetting.getValue()).anchor = defaultPosition.anchor;
      float xFactor = ((HudPosition)this.positionSetting.getValue()).anchor.xFactor;
      float yFactor = ((HudPosition)this.positionSetting.getValue()).anchor.yFactor;
      if (xFactor == 0.0F) {
         ((HudPosition)this.positionSetting.getValue()).setX(defaultPosition.getX());
      } else if (xFactor == 0.5F) {
         ((HudPosition)this.positionSetting.getValue()).setX(defaultPosition.getCenterX() - width / 2.0F);
      } else {
         ((HudPosition)this.positionSetting.getValue()).setX(defaultPosition.getRight() - width);
      }

      if (yFactor == 0.0F) {
         ((HudPosition)this.positionSetting.getValue()).setY(defaultPosition.getY());
      } else if (yFactor == 0.5F) {
         ((HudPosition)this.positionSetting.getValue()).setY(defaultPosition.getCenterY() - height / 2.0F);
      } else {
         ((HudPosition)this.positionSetting.getValue()).setY(defaultPosition.getBottom() - height);
      }
   }

   public static String getStaticString() {
      return staticString;
   }

   public void applyScaleAndResize(float f, boolean flag) {
      NumberSetting scale = this.scale;
      Float floatValue = f;
      Float floatValue2 = floatValue;
      scale.setValue(floatValue2);
      ((HudPosition)this.positionSetting.getValue()).setContentSize(this.getContentWidth(f, flag), this.getContentHeight(f, flag));
   }

   public abstract float getContentHeight(float f, boolean flag);

   public void setConfigurable(Configurable configurable) {
      this.configurable = configurable;
   }

   public Configurable getConfigurable() {
      return this.configurable;
   }

   public HudElement(float f, float f2) {
      this(f, f2, 1.0F);
   }

   public abstract void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag);

   public boolean isLocked() {
      boolean flag;
      if (!this.locked.getValue() || this.configurable != null && !this.configurable.isEnabled()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public float getScale() {
      return this.scale.getValue().floatValue();
   }

   public HudElement() {
      this(0.0F, 0.0F, 1.0F);
   }

   public boolean shouldRender() {
      if (!this.showInGUIs.getValue()
         && ClientPlatform.getScreenManager().getScreen() != null
         && !(ClientPlatform.getScreenManager().getScreen() instanceof ClickGuiScreen)) {
         return false;
      } else if (!this.showInChat.getValue() && ClientPlatform.getScreenManager().isChatScreenOpen()) {
         return false;
      } else {
         boolean flag;
         if (!this.showInF3Debug.getValue() && ClientPlatform.getScreenManager().isDebugHudReduced()) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   public abstract float getContentWidth(float f, boolean flag);

   public void refreshContent(boolean flag) {
   }

   public HudElement(float f, float f2, int n, float f3) {
      this.resetPosition = new ButtonSetting(
         "Reset Position", "Reset", "Reset HUD to default position", 1, this::resetPositionToDefault
      );
      this.locked = new BooleanSetting("Locked", "If the position is locked", 2, false);
      getStaticString();
      this.positionSetting = new ConfigValue<>("HUD Position", new HudPosition(null, 0.0F, 0.0F, 0.0F, 0.0F));
      this.scale = new NumberSetting("Scale", 0.2F, 10.0F, "The scale of the HUD", false, 1);
      this.positionInitialized = false;
      this.showInChat = new BooleanSetting("Show in Chat", true);
      this.showInF3Debug = new BooleanSetting("Show in F3 (Debug)", false);
      this.showInGUIs = new BooleanSetting("Show in GUIs", true);
      this.scale.setValue(Float.valueOf(f3));
      this.positionSetting.setValue(new HudPosition(this, 0.0F, 0.0F, this.getContentWidth(f3, true), this.getContentHeight(f3, true)));
      ((HudPosition)this.positionSetting.getValue()).anchor = HudPosition.anchorFromOrdinal(n);
      if (!this.positionInitialized) {
         this.defaultPosition = new HudPosition(this, 0.0F, 0.0F, this.getContentWidth(f3, true), this.getContentHeight(f3, true));
         this.defaultPosition.setX(f);
         this.defaultPosition.setY(f2);
         this.defaultPosition.anchor = HudPosition.anchorFromOrdinal(n);
         this.defaultAnchorIndex = n;
         this.initialScale = f3;
         this.positionInitialized = true;
      }
   }

   public void renderHudElement(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, boolean flag) {
      if (flag || this.shouldRender()) {
         this.refreshContent(flag);
         ((HudPosition)this.positionSetting.getValue())
            .setSize(this.getContentWidth(this.scale.getValue().floatValue(), flag), this.getContentHeight(this.scale.getValue().floatValue(), flag));
         this.renderContent(
            drawContext,
            matrixStackWrapper,
            ((HudPosition)this.positionSetting.getValue()).getX(),
            ((HudPosition)this.positionSetting.getValue()).getY(),
            this.scale.getValue().floatValue(),
            flag
         );
      }
   }

   public boolean shouldDisplay() {
      boolean flag;
      if (this.configurable != null && !this.configurable.isEnabled()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static void setStaticString(String str) {
      staticString = str;
   }

   public HudElement(float f, float f2, float f3) {
      this(f, f2, 0, f3);
   }
}
