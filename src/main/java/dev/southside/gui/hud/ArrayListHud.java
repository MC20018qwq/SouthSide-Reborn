package dev.southside.gui.hud;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.hud.Hud;
import cc.polyfrost.oneconfig.internal.gui.HudGui;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Font;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.southside.Southside;
import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Watermark;
import dev.southside.utils.render.ChromaJS;
import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.gui.GuiGraphics;

public class ArrayListHud extends Hud {
   public static final Dropdown modeSetting = new Dropdown("Style", "Southside", "Southside", "SigmaJello", "大香肠");
   public static final Switch removeShadow = new Switch("Remove Shadow", false);
   public static final Switch showSuffix = new Switch("Show Suffix", true);
   public static final Switch background = new Switch("Background", true);
   public static final Switch roundBackground = new Switch("Round Background", true);
   public static final String[] FONT_OPTIONS = {"Default", "Inter", "Jello-Light", "Vanilla"};
   public static final Dropdown fontMode = new Dropdown("Font", FONT_OPTIONS, "Choose which font will show", FONT_OPTIONS.length, 0);
   public final Switch noRenderModules = new Switch("No Render Modules", true);
   public final Switch onlyBoundModules = new Switch("Only Bound Modules", false);
   public final Dropdown color = new Dropdown("Color",
      new String[]{"Custom", "Rainbow", "LightRainbow", "Astolfo", "Weird", "Valentine"},
      "Choose which color will show in the Arraylist", 5, 1);
   public final cc.polyfrost.oneconfig.config.options.impl.Color customColorA =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Custom Color A", new OneColor(Color.WHITE));
   public final cc.polyfrost.oneconfig.config.options.impl.Color customColorB =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Custom Color B", new OneColor(Color.WHITE));
   public final Slider customSpeed = new Slider("Custom Speed", 10.0, 5.0, 20.0);
   private ArrayListRenderer entryRenderer;
   private ChromaJS.Scale gradient;
   private CopyOnWriteArrayList<ModuleEntry> entries = new CopyOnWriteArrayList<>();
   private final Map<Module, ModuleEntry> entryCache = new HashMap<>();
   private float renderScale = 1.0F;
   private float unscaledHeight = 50.0F;
   private float unscaledWidth = 50.0F;
   private int lastModuleCount = -1;

   public ArrayListHud(float x, float y, float scale) {
      super(x, y, 2, scale);
   }

   @Override
   public float getWidth(float scale, boolean editing) {
      return !modeSetting.isMode("Southside") && entryRenderer != null
         ? entryRenderer.getListWidth() : unscaledWidth * scale;
   }

   @Override
   public float getHeight(float scale, boolean editing) {
      return !modeSetting.isMode("Southside") && entryRenderer != null
         ? entryRenderer.getVisibleListHeight() : unscaledHeight * scale;
   }

   @Override
   public void draw(GuiGraphics context, UMatrixStack matrixStack, float x, float y, float scale, boolean editing) {
      switch (modeSetting.getCurrentValue()) {
         case "Southside" -> drawSouthsideList(context, x, y, scale);
         case "SigmaJello" -> {
            if (entryRenderer == null) {
               entryRenderer = new ArrayListRenderer();
            }
            entryRenderer.renderList(getFont());
         }
         default -> {
            int rowY = Southside.INSTANCE.getModuleManager().getModuleByClass(Watermark.class).isEnabled() ? 22 : 2;
            for (ModuleEntry entry : entries) {
               context.drawString(client.font, entry.module.getName(), 1, rowY, -1);
               rowY += 9;
            }
         }
      }
   }

   private void drawSouthsideList(GuiGraphics context, float x, float y, float scale) {
      if (gradient == null) {
         updateGradient();
      }
      renderScale = scale;
      refreshEntries();
      AtomicReference<ListMetrics> metrics = new AtomicReference<>();
      NanoVGHelper.INSTANCE.setupAndDraw(true, vg -> metrics.set(renderEntries(vg, x, y, scale)));
      if (useVanillaFont()) {
         for (ModuleEntry entry : entries) {
            entry.drawCachedText(context);
         }
      }
      ListMetrics size = metrics.get();
      if (size != null && size.hasEntries()) {
         if (client.screen instanceof HudGui hudGui && hudGui.isScaling) {
            return;
         }
         unscaledHeight = size.height() / scale;
         unscaledWidth = size.width() / scale;
      }
   }

   private boolean shouldShowModule(Module module) {
      List<Integer> keys = module.getBind().getValue().getKeyBinds();
      boolean hasBinding = !keys.isEmpty() && keys.getFirst() != 0 && keys.getFirst() != -1;
      return module.isEnabled() && module.isVisible()
         && (module.getCategory() != Category.Render || !noRenderModules.getValue())
         && (!onlyBoundModules.getValue() || hasBinding);
   }

   private void refreshEntries() {
      List<Module> modules = Southside.INSTANCE.getModuleManager().getConfigModules();
      if (lastModuleCount != modules.size()) {
         entryRenderer = new ArrayListRenderer();
         lastModuleCount = modules.size();
      }
      entries = new CopyOnWriteArrayList<>();
      for (Module module : modules) {
         ModuleEntry entry = entryCache.computeIfAbsent(module, key -> new ModuleEntry(this, key));
         if (shouldShowModule(module)) {
            entries.add(entry);
         }
      }
      float fontSize = 6.0F * renderScale;
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      renderer.setupAndDraw(true, vg -> entries.sort((first, second) -> compareEntries(renderer, vg, fontSize, first, second)));
   }

   private int compareEntries(NanoVGHelper renderer, long vg, float fontSize, ModuleEntry first, ModuleEntry second) {
      String secondLabel = Southside.INSTANCE.getModuleManager().getArrayListLabelPlain(second.module);
      String firstLabel = Southside.INSTANCE.getModuleManager().getArrayListLabelPlain(first.module);
      float secondWidth = useVanillaFont() ? client.font.width(secondLabel) * renderScale
         : renderer.getTextWidth(vg, secondLabel, fontSize, getFont());
      float firstWidth = useVanillaFont() ? client.font.width(firstLabel) * renderScale
         : renderer.getTextWidth(vg, firstLabel, fontSize, getFont());
      return (int) (10000.0F * secondWidth - 10000.0F * firstWidth);
   }

   private ListMetrics renderEntries(long vg, float x, float y, float scale) {
      float rowOffset = 0.0F;
      float maxWidth = 0.0F;
      boolean hasEntries = false;
      int verticalDirection = switch (position.getValue().anchor) {
         case BOTTOM_LEFT, BOTTOM_RIGHT, BOTTOM_CENTER -> -1;
         default -> 1;
      };
      int horizontalDirection = switch (position.getValue().anchor) {
         case TOP_LEFT, MIDDLE_LEFT, BOTTOM_LEFT -> -1;
         default -> 1;
      };
      for (ModuleEntry entry : entries) {
         entry.slideY.setTarget(verticalDirection * rowOffset);
         entry.slideY.freeze();
         entry.slideX.setTarget(0.0F);
         float width = entry.drawEntry(vg, x, y, background.getValue(), scale);
         rowOffset += entry.entryHeight;
         hasEntries = true;
         maxWidth = Math.max(maxWidth, width);
      }
      for (ModuleEntry entry : entryCache.values()) {
         if (!shouldShowModule(entry.module)) {
            entry.slideY.setTarget(0.0F);
            entry.slideX.setTarget(scale * horizontalDirection * 110.0F * 0.3F);
            entry.drawEntry(vg, x, y, background.getValue(), scale);
         }
      }
      return new ListMetrics(hasEntries, maxWidth, rowOffset);
   }

   public void updateGradient() {
      gradient = new ChromaJS.Scale(customColorA.getValue().toJavaColor(), customColorB.getValue().toJavaColor(), 8);
   }

   public static Font getFont() {
      return switch (fontMode.getValue()) {
         case 1 -> Fonts.REGULAR;
         case 2 -> Fonts.jelloLight;
         default -> Fonts.WQY;
      };
   }

   public static boolean useVanillaFont() {
      return fontMode.getValue() == 3;
   }

   private int rainbowColor(int period, int offset, float saturation) {
      float hue = (float) ((System.currentTimeMillis() / 10L * customSpeed.getValue().doubleValue() + offset) % period);
      hue /= period;
      return Color.getHSBColor(hue, saturation, 1.0F).getRGB();
   }

   private static double mirroredPhase(double phase) {
      if (phase > 1.0) {
         double fraction = phase % 1.0;
         return (long) phase % 2L == 0L ? fraction : 1.0 - fraction;
      }
      return phase;
   }

   private static Color interpolateColor(Color start, Color end, double phase) {
      double amount = mirroredPhase(phase);
      double inverse = 1.0 - amount;
      return new Color(
         (int) (start.getRed() * inverse + end.getRed() * amount),
         (int) (start.getGreen() * inverse + end.getGreen() * amount),
         (int) (start.getBlue() * inverse + end.getBlue() * amount));
   }

   private double colorPhase(float y) {
      return Math.abs(System.currentTimeMillis() / 100.0 * customSpeed.getValue().doubleValue()) / 100.0 + y / 50.0F;
   }

   private int getEntryColor(float y) {
      return switch (color.getValue()) {
         case 0 -> gradient.getColorRGB(mirroredPhase(colorPhase(y)));
         case 1 -> rainbowColor(6000, (int) (y * 30.0F), 0.85F);
         case 2 -> rainbowColor(6000, (int) (y * 30.0F), 0.55F);
         case 3 -> interpolateColor(new Color(255, 60, 234), new Color(27, 179, 255), colorPhase(y)).getRGB();
         case 4 -> interpolateColor(new Color(128, 171, 255), new Color(160, 72, 255), colorPhase(y)).getRGB();
         case 5 -> interpolateColor(new Color(255, 129, 202), new Color(255, 15, 0), colorPhase(y)).getRGB();
         default -> -1;
      };
   }

   private record ListMetrics(boolean hasEntries, float width, float height) {
   }

   private static final class ModuleEntry {
      private static final float ENTRY_PADDING = 7.0F * 0.3F;
      private static final float HIDDEN_OFFSET = 100.0F * 0.3F;
      private final ArrayListHud parent;
      private final Module module;
      private final AnimatedFloat slideX = new AnimatedFloat(3.0F, 0.0F);
      private final AnimatedFloat slideY = new AnimatedFloat(3.0F, 0.0F);
      private float entryHeight;
      private float textX;
      private float textY;
      private float textScale;
      private int textColor;
      private String text = "";
      private boolean textDirty;

      private ModuleEntry(ArrayListHud parent, Module module) {
         this.parent = parent;
         this.module = module;
      }

      private void drawCachedText(GuiGraphics context) {
         if (!textDirty) {
            return;
         }
         var matrices = context.pose();
         matrices.pushMatrix();
         matrices.translate(textX, textY);
         matrices.scale(textScale, textScale);
         context.drawString(client.font, text, 0, 0, textColor, !removeShadow.getValue());
         matrices.popMatrix();
         textDirty = false;
      }

      private void cacheText(float x, float y, float rowHeight, int color, float scale, String label) {
         textX = x;
         textY = y + (rowHeight - 9.0F * scale) / 2.0F;
         textScale = scale;
         textColor = color;
         text = label;
         textDirty = true;
      }

      private float drawEntry(long vg, float x, float y, boolean hasBackground, float scale) {
         float fontSize = 6.0F * scale;
         int horizontalDirection = switch (parent.position.getValue().anchor) {
            case TOP_LEFT, MIDDLE_LEFT, BOTTOM_LEFT -> -1;
            default -> 1;
         };
         String gradientLabel = Southside.INSTANCE.getModuleManager().getArrayListLabelGradient(module);
         String plainLabel = Southside.INSTANCE.getModuleManager().getArrayListLabelPlain(module);
         NanoVGHelper renderer = NanoVGHelper.INSTANCE;
         boolean vanillaFont = useVanillaFont();
         float textWidth = vanillaFont ? client.font.width(plainLabel) * scale
            : renderer.getTextWidth(vg, plainLabel, fontSize, getFont());
         float lineHeight = vanillaFont ? 9.0F * scale : renderer.getTextHeight(vg, fontSize, getFont());
         float rowHeight = lineHeight + 3.0F * scale;
         entryHeight = rowHeight;
         if (horizontalDirection == 1 && slideX.getValue() >= HIDDEN_OFFSET * scale) {
            return 0.0F;
         }
         if (horizontalDirection == -1 && slideX.getValue() <= -HIDDEN_OFFSET * scale) {
            return 0.0F;
         }

         float rowX = x + slideX.getValue() - textWidth;
         float rowY = y + slideY.getValue();
         switch (parent.position.getValue().anchor) {
            case TOP_LEFT, MIDDLE_LEFT -> rowX += textWidth + ENTRY_PADDING * scale;
            case BOTTOM_LEFT -> {
               rowX += textWidth + ENTRY_PADDING * scale;
               rowY += parent.getHeight(scale, false) - rowHeight;
            }
            case TOP_RIGHT, MIDDLE_RIGHT, TOP_CENTER, MIDDLE_CENTER -> rowX += parent.getWidth(scale, false);
            case BOTTOM_RIGHT, BOTTOM_CENTER -> {
               rowX += parent.getWidth(scale, false);
               rowY += parent.getHeight(scale, false) - rowHeight;
            }
         }
         if (hasBackground) {
            drawBackground(vg, renderer, rowX, rowY, textWidth, rowHeight, fontSize, scale);
         }
         float textCenterY = rowY + rowHeight / 2.0F + 0.3F * scale;
         int foregroundColor = parent.getEntryColor(textCenterY);
         if (vanillaFont) {
            cacheText(rowX - 0.6F * scale, rowY, rowHeight, foregroundColor, scale, gradientLabel);
         } else {
            renderer.drawTextWithFormatting(vg, gradientLabel, rowX - 0.6F * scale, textCenterY, foregroundColor, fontSize, getFont());
         }
         return textWidth + ENTRY_PADDING * scale;
      }

      private void drawBackground(long vg, NanoVGHelper renderer, float x, float y, float textWidth,
                                  float height, float fontSize, float scale) {
         float backgroundX = x - ENTRY_PADDING * scale;
         float width = textWidth + ENTRY_PADDING * scale;
         float topLeft = 0.0F;
         float topRight = 0.0F;
         float bottomRight = 0.0F;
         float bottomLeft = 0.0F;
         int entryCount = parent.entries.size();
         if (entryCount > 1) {
            int index = parent.entries.indexOf(this);
            boolean first = index == 0;
            boolean last = index == entryCount - 1;
            boolean hasNext = index < entryCount - 1;
            float nextWidth = 0.0F;
            if (hasNext) {
               ModuleEntry next = parent.entries.get(index + 1);
               nextWidth = renderer.getTextWidth(vg, Southside.INSTANCE.getModuleManager().getArrayListLabelPlain(next.module), fontSize, getFont())
                  + ENTRY_PADDING * scale;
            }
            switch (parent.position.getValue().anchor) {
               case TOP_LEFT -> {
                  if (first) {
                     topLeft = topRight = 3.0F;
                  }
                  if (last) {
                     bottomLeft = bottomRight = 3.0F;
                  } else if (hasNext) {
                     bottomRight = Math.min(3.0F, width - nextWidth);
                  }
               }
               case BOTTOM_LEFT -> {
                  if (first) {
                     bottomLeft = bottomRight = 3.0F;
                  }
                  if (last) {
                     topLeft = topRight = 3.0F;
                  } else if (hasNext) {
                     topRight = Math.min(3.0F, width - nextWidth);
                  }
               }
               case TOP_RIGHT, MIDDLE_RIGHT, TOP_CENTER -> {
                  if (first) {
                     topLeft = topRight = 3.0F;
                  }
                  if (last) {
                     bottomLeft = bottomRight = 3.0F;
                  } else if (hasNext) {
                     bottomLeft = Math.min(3.0F, width - nextWidth);
                  }
               }
               case BOTTOM_RIGHT, BOTTOM_CENTER -> {
                  if (first) {
                     bottomLeft = bottomRight = 3.0F;
                  }
                  if (last) {
                     topLeft = topRight = 3.0F;
                  } else if (hasNext) {
                     topLeft = Math.min(3.0F, width - nextWidth);
                  }
               }
               default -> { }
            }
         } else if (entryCount == 1) {
            topLeft = topRight = bottomLeft = bottomRight = 3.0F;
         }
         if (roundBackground.getValue()) {
            renderer.drawRoundedRectVaried(vg, backgroundX, y, width, height, 0x64202020,
               topLeft, topRight, bottomRight, bottomLeft);
         } else {
            renderer.drawRect(vg, backgroundX, y, width, height, 0x64202020);
         }
      }
   }
}
