package dev.southside.config;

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
import dev.southside.setting.Setting;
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

public abstract class Option {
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
   public final List<Supplier<Boolean>> showConditions;
   public Animation animation;
   public float hoverTime;
   public static int[] intValueArray = null;

   public boolean isConditionMet() {
      for (Supplier supplier : this.visibilityConditions.values()) {
         if (!(Boolean)supplier.get()) {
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
   public void writeFieldValue(Object obj) throws IllegalAccessException {
      if (this.field != null) {
         if (!obj.equals(this.field.get(this.boundObject))) {
            this.field.set(this.boundObject, obj);
            this.fireChangeListeners();
         }
      }
   }

   public void onCharTyped(int n) {
   }

   public abstract int getHeight();

   public void putCondition(String str, Supplier supplier) {
      this.visibilityConditions.put(str, supplier);
   }

   public Object getBoundObject() {
      return this.boundObject;
   }

   public void setBoundObject(Object obj) {
      this.boundObject = obj;
   }

   public void addShowCondition(Supplier supplier) {
      this.showConditions.add(supplier);
   }

   public void addChangeListener(Runnable runnable) {
      this.changeListeners.add(runnable);
   }

   public boolean isTooltipHoveredLong() {
      boolean flag;
      if (this.hoverTime > 350.0F) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isHidden() {
      for (Supplier supplier : this.showConditions) {
         if ((Boolean)supplier.get()) {
            return true;
         }
      }

      return false;
   }

   public void onFocusLost() {
   }

   public void onKeyPressed(int n) {
   }

   public void setHoverAnimation(Animation animation) {
      this.animation = animation;
   }

   public float getContentOffsetX(int n) {
      return (float)n;
   }

   public void fireChangeListeners() {
      for (Runnable runnable : this.changeListeners) {
         runnable.run();
      }
   }

   public void onMouseDragged(double d, double d2, int n) {
   }

   public void renderOverlay(long l, int n, int n2, RenderContext renderContext) {
      this.renderTooltip(l, n, n2, renderContext);
   }

   public static int[] getStateArray() {
      return intValueArray;
   }

   public void onMouseReleased(double d, double d2, int n) {
   }

   public Option(Field field, Object obj, String str, String str2, String str3, String str4, int n) {
      super();
      getStateArray();
      this.hoverPalette = new AnimatedPalette(82318750194076L, new ColorPalette(-436207617, -1, 107184271998019L, -436207617));
      this.textColor = -436207617;
      this.visibilityConditions = new HashMap<>();
      this.changeListeners = new ArrayList<>();
      this.showConditions = new ArrayList<>();
      this.animation = new InstantAnimation(21791326631466L, 0.0F);
      this.hoverTime = 0.0F;
      this.field = field;
      this.boundObject = obj;
      this.displayName = str;
      this.tooltipText = ColorUtil.stripFormatCodes(str2);
      this.groupName = str3;
      this.categoryName = str4;
      this.layoutColumn = n;
      if (field != null) {
         field.setAccessible(true);
      }

      if (obj instanceof Setting) {
         ((Setting)obj).option = this;
      }
   }

   public abstract void renderWidget(long l, int n, int n2, RenderContext renderContext);

   public Animation getHoverAnimation() {
      return this.animation;
   }

   public Field getField() {
      return this.field;
   }

   public void renderTooltip(long l, int n, int n2, RenderContext renderContext) {
      if (!this.tooltipText.trim().isEmpty() || !this.visibilityConditions.isEmpty()) {
         boolean flag = renderContext.isMouseOverDirect(
            this.getContentOffsetX(n),
            (float)n2,
            19324751501460L,
            NanoVGRenderer.instance.getTextWidth(l, this.displayName, 14.0F, FontRegistry.defaultFont),
            32.0F
         );
         this.textColor = this.hoverPalette.getStateColor(flag, false);
         if (flag) {
            this.hoverTime = this.hoverTime + ScreenManager.getFrameDelta();
         } else {
            this.hoverTime = 0.0F;
         }

         String str = null;
         int n3 = 0;
         ArrayList<String> strings = new ArrayList<>();
         if (!this.visibilityConditions.isEmpty()) {
            for (Entry entry : this.visibilityConditions.entrySet()) {
               String stringIterator = (String)entry.getKey();
               Supplier supplier = (Supplier)entry.getValue();
               if (stringIterator.startsWith("unknown-")) {
                  n3++;
               } else if (!(Boolean)supplier.get()) {
                  strings.add(stringIterator);
               }
            }
         }

         if (!strings.isEmpty() || n3 != 0) {
            boolean empty = strings.isEmpty();
            StringBuilder stringBuilder = new StringBuilder("Option disabled by ");

            for (String str2 : strings) {
               stringBuilder.append("\"").append(str2).append("\", ");
            }

            stringBuilder = new StringBuilder(stringBuilder.substring(0, stringBuilder.length() - 2));
            if (n3 != 0) {
               if (empty) {
                  stringBuilder.append(" and ");
               }

               StringBuilder stringBuilder2 = stringBuilder.append(n3).append(" other option");
               StringBuilder stringBuilder3;
               String str3;
               if (n3 != 1) {
                  StringBuilder stringBuilder4 = stringBuilder2;
                  str3 = "s";
                  stringBuilder3 = stringBuilder4;
               } else {
                  str3 = "";
                  stringBuilder3 = stringBuilder2;
               }

               stringBuilder3.append(str3);
            }

            stringBuilder.append(".");
            str = stringBuilder.toString();
         }

         if (!this.tooltipText.trim().isEmpty()) {
            String tooltipText = this.tooltipText;
            Supplier supplier2 = this::getHoverAnimation;
            Consumer<Animation> consumer = this::setHoverAnimation;
            boolean tooltipHoveredLong = this.isTooltipHoveredLong();
            long l2;
            int n4;
            int n5;
            String str4;
            String str5;
            Supplier supplier3;
            Consumer consumer2;
            Object obj;
            boolean flag2;
            TooltipRenderer.HorizontalAlignment horizontalAlignment;
            if (!((float)WindowUtil.getFramebufferWidth() / 2.0F < renderContext.getMouseX())) {
               boolean flag3 = tooltipHoveredLong;
               Object obj2 = null;
               Consumer consumer3 = consumer;
               Supplier supplier4 = supplier2;
               String str6 = tooltipText;
               horizontalAlignment = TooltipRenderer.HorizontalAlignment.LEFT;
               flag2 = flag3;
               obj = obj2;
               consumer2 = consumer3;
               supplier3 = supplier4;
               str5 = str;
               str4 = str6;
               n5 = n2;
               n4 = n;
               l2 = l;
            } else {
               horizontalAlignment = TooltipRenderer.HorizontalAlignment.RIGHT;
               flag2 = tooltipHoveredLong;
               obj = null;
               consumer2 = consumer;
               supplier3 = supplier2;
               str5 = str;
               str4 = tooltipText;
               n5 = n2;
               n4 = n;
               l2 = l;
            }

            TooltipRenderer.renderTooltip(l2, n4, n5, str4, str5, supplier3, consumer2, (SvgIcon)obj, flag2, horizontalAlignment, renderContext);
         }
      }
   }

   @Deprecated
   public void addAnonymousCondition(Supplier supplier) {
      this.visibilityConditions.put("unknown-" + UUID.randomUUID(), supplier);
   }
}
