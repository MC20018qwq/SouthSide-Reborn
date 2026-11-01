package cc.polyfrost.oneconfig.config.elements;

import dev.southside.data.ColorPalette;
import dev.southside.gui.ScreenManager;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.clickgui.TooltipRenderer;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import cc.polyfrost.oneconfig.config.options.Option;
import dev.southside.util.WindowUtil;
import dev.southside.util.color.ColorUtil;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.SneakyThrows;

public abstract class BasicOption {
   public final int layoutColumn;
   public final Field field;
   public Object boundObject;
   public final String displayName;
   public final String tooltipText;
   public String groupName;
   public String categoryName;
   public final AnimatedPalette hoverPalette;
   public int textColor;
   public final Map<String, Supplier<Boolean>> visibilityConditions;
   public final List<Runnable> changeListeners;
   public final List<Supplier<Boolean>> hideConditions;
   public Animation animation;
   public float hoverTime;
   public static int[] intValueArray = null;

   public boolean isConditionMet() {
      for (Supplier condition : this.visibilityConditions.values()) {
         if (!(Boolean)condition.get()) {
            return false;
         }
      }

      return true;
   }

   @SneakyThrows
   public Object readFieldValue() throws IllegalAccessException {
      return this.field == null ? null : this.field.get(this.boundObject);
   }

   @SneakyThrows
   public void writeFieldValue(Object value) throws IllegalAccessException {
      if (this.field != null) {
         if (!value.equals(this.field.get(this.boundObject))) {
            this.field.set(this.boundObject, value);
            this.fireChangeListeners();
         }
      }
   }

   public void onCharTyped(int character) {
   }

   public abstract int getHeight();

   public void putCondition(String description, Supplier condition) {
      this.visibilityConditions.put(description, condition);
   }

   public Object getBoundObject() {
      return this.boundObject;
   }

   public void setBoundObject(Object boundObject) {
      this.boundObject = boundObject;
   }

   public void addHideCondition(Supplier condition) {
      this.hideConditions.add(condition);
   }

   public void addChangeListener(Runnable listener) {
      this.changeListeners.add(listener);
   }

   public boolean isTooltipHoveredLong() {
      return this.hoverTime > 350.0F;
   }

   public boolean isHidden() {
      for (Supplier condition : this.hideConditions) {
         if ((Boolean)condition.get()) {
            return true;
         }
      }

      return false;
   }

   public void onFocusLost() {
   }

   public void onKeyPressed(int keyCode) {
   }

   public void setHoverAnimation(Animation animation) {
      this.animation = animation;
   }

   public float getContentOffsetX(int x) {
      return (float)x;
   }

   public void fireChangeListeners() {
      for (Runnable listener : this.changeListeners) {
         listener.run();
      }
   }

   public void onMouseReleased(double mouseX, double mouseY, int button) {
   }

   public void renderOverlay(long context, int x, int y, RenderContext renderContext) {
      this.renderTooltip(context, x, y, renderContext);
   }

   public static int[] getStateArray() {
      return intValueArray;
   }

   public void onMouseClicked(double mouseX, double mouseY, int button) {
   }

   public BasicOption(Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn) {
      super();
      this.hoverPalette = new AnimatedPalette(new ColorPalette(-436207617, -1, -436207617));
      this.textColor = -436207617;
      this.visibilityConditions = new HashMap<>();
      this.changeListeners = new ArrayList<>();
      this.hideConditions = new ArrayList<>();
      this.animation = new InstantAnimation(0.0F);
      this.hoverTime = 0.0F;
      this.field = field;
      this.boundObject = boundObject;
      this.displayName = displayName;
      this.tooltipText = ColorUtil.stripFormatCodes(tooltipText);
      this.groupName = groupName;
      this.categoryName = categoryName;
      this.layoutColumn = layoutColumn;
      if (field != null) {
         field.setAccessible(true);
      }

      if (boundObject instanceof Option) {
         ((Option)boundObject).option = this;
      }
   }

   public abstract void renderWidget(long context, int x, int y, RenderContext renderContext);

   public Animation getHoverAnimation() {
      return this.animation;
   }

   public Field getField() {
      return this.field;
   }

   public void renderTooltip(long context, int x, int y, RenderContext renderContext) {
      if (!this.tooltipText.trim().isEmpty() || !this.visibilityConditions.isEmpty()) {
         boolean hovered = renderContext.isMouseOverDirect(
            this.getContentOffsetX(x),
            (float)y,
            NanoVGRenderer.instance.getTextWidth(context, this.displayName, 14.0F, FontRegistry.defaultFont),
            32.0F
         );
         this.textColor = this.hoverPalette.getStateColor(hovered, false);
         if (hovered) {
            this.hoverTime = this.hoverTime + ScreenManager.getFrameDelta();
         } else {
            this.hoverTime = 0.0F;
         }

         String disabledReason = null;
         int anonymousConditionCount = 0;
         ArrayList<String> failedDescriptions = new ArrayList<>();
         if (!this.visibilityConditions.isEmpty()) {
            for (Entry dependency : this.visibilityConditions.entrySet()) {
               String description = (String)dependency.getKey();
               Supplier condition = (Supplier)dependency.getValue();
               if (description.startsWith("unknown-")) {
                  anonymousConditionCount++;
               } else if (!(Boolean)condition.get()) {
                  failedDescriptions.add(description);
               }
            }
         }

         if (!failedDescriptions.isEmpty() || anonymousConditionCount != 0) {
            boolean noNamedReasons = failedDescriptions.isEmpty();
            StringBuilder reasonBuilder = new StringBuilder("Option disabled by ");

            for (String failedDescription : failedDescriptions) {
               reasonBuilder.append("\"").append(failedDescription).append("\", ");
            }

            reasonBuilder = new StringBuilder(reasonBuilder.substring(0, reasonBuilder.length() - 2));
            if (anonymousConditionCount != 0) {
               if (noNamedReasons) {
                  reasonBuilder.append(" and ");
               }

               StringBuilder countBuilder = reasonBuilder.append(anonymousConditionCount).append(" other option");
               countBuilder.append(anonymousConditionCount != 1 ? "s" : "");
            }

            reasonBuilder.append(".");
            disabledReason = reasonBuilder.toString();
         }

         if (!this.tooltipText.trim().isEmpty()) {
            String tooltipText = this.tooltipText;
            Supplier animationGetter = this::getHoverAnimation;
            Consumer<Animation> animationSetter = this::setHoverAnimation;
            boolean visible = this.isTooltipHoveredLong();
            TooltipRenderer.HorizontalAlignment alignment;
            if (!((float)WindowUtil.getFramebufferWidth() / 2.0F < renderContext.getMouseX())) {
               alignment = TooltipRenderer.HorizontalAlignment.LEFT;
            } else {
               alignment = TooltipRenderer.HorizontalAlignment.RIGHT;
            }

            TooltipRenderer.renderTooltip(context, x, y, tooltipText, disabledReason, animationGetter, animationSetter, null, visible, alignment, renderContext);
         }
      }
   }

   @Deprecated
   public void addAnonymousCondition(Supplier condition) {
      this.visibilityConditions.put("unknown-" + UUID.randomUUID(), condition);
   }
}
