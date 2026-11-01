package dev.southside.hud;

import dev.southside.config.ConfigValue;
import dev.southside.config.Configurable;
import dev.southside.gui.clickgui.ClickGuiScreen;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Button;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.utils.ClientPlatform;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.render.MatrixStackWrapper;
import net.minecraft.client.gui.DrawContext;

public abstract class HudElement implements MinecraftInstance {
   public Button resetPosition;
   public Switch locked;
   public ConfigValue<HudPosition> positionSetting;
   public Slider scale;
   public transient Configurable configurable;
   public int defaultAnchorIndex;
   public float defaultScale;
   public float initialScale;
   public boolean positionInitialized;
   public HudPosition defaultPosition;
   public Switch showInChat;
   public Switch showInF3Debug;
   public Switch showInGUIs;
   public static String staticString = "RKagn";

   public void resetPositionToDefault() {
      HudPosition defaultPosition = this.defaultPosition;
      float width = ((HudPosition)this.positionSetting.getValue()).getWidth();
      float height = ((HudPosition)this.positionSetting.getValue()).getHeight();
      Slider scale = this.scale;
      Float initialScale = this.initialScale;
      scale.setValue(initialScale);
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
      Slider scale = this.scale;
      Float floatValue = f;
      scale.setValue(floatValue);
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
      return (this.locked.getValue() && (this.configurable == null || this.configurable.isEnabled()));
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
         return (this.showInF3Debug.getValue() || !ClientPlatform.getScreenManager().isDebugHudReduced());
      }
   }

   public abstract float getContentWidth(float f, boolean flag);

   public void refreshContent(boolean flag) {
   }

   public HudElement(float f, float f2, int n, float f3) {
      this.resetPosition = new Button(
         "Reset Position", "Reset", "Reset HUD to default position", 1, this::resetPositionToDefault
      );
      this.locked = new Switch("Locked", "If the position is locked", 2, false);
      this.positionSetting = new ConfigValue<>("HUD Position", new HudPosition(null, 0.0F, 0.0F, 0.0F, 0.0F));
      this.scale = new Slider("Scale", 0.2F, 10.0F, "The scale of the HUD", false, 1);
      this.positionInitialized = false;
      this.showInChat = new Switch("Show in Chat", true);
      this.showInF3Debug = new Switch("Show in F3 (Debug)", false);
      this.showInGUIs = new Switch("Show in GUIs", true);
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
      return (this.configurable == null || this.configurable.isEnabled());
   }

   public static void setStaticString(String str) {
      staticString = str;
   }

   public HudElement(float f, float f2, float f3) {
      this(f, f2, 0, f3);
   }
}
