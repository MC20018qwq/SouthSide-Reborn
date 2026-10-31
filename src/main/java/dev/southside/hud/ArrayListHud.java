package dev.southside.hud;

import dev.southside.Southside;
import dev.southside.data.OneColor;
import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Watermark;
import dev.southside.render.ColorGradients;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.WindowUtil;
import dev.southside.util.render.MatrixStackWrapper;
import dev.southside.util.render.ScissorStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import lombok.Generated;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

public class ArrayListHud extends HudElement {
   public static final ModeSetting modeSetting;
   public ArrayListRenderer entryRenderer = null;
   public final BooleanSetting noRenderModules;
   public final BooleanSetting onlyBoundModules;
   public static final BooleanSetting booleanSetting;
   public static final BooleanSetting showSuffix;
   public static final BooleanSetting background;
   public static final BooleanSetting roundBackground;
   public static final String[] STRING_ARRAY;
   public static final int INT_VALUE = 3;
   public static final ModeSetting fontMode;
   public final ModeSetting color;
   public final ColorSetting customColorA;
   public final ColorSetting customColorB;
   public ColorGradients.ColorGradient gradient;
   public final NumberSetting customSpeed;
   public CopyOnWriteArrayList<ArrayListHud.ModuleEntry> entries;
   public HashMap<Module, ArrayListHud.ModuleEntry> entryCache;
   public float scale;
   public float contentWidthRatio;
   public float listHeightRatio;
   public int lastModuleCount;
   public static final String[] STRING_ARRAY2 = new String[]{
      "Font",
      "Custom Color B",
      "Color",
      "Custom Speed",
      "Valentine",
      "Astolfo",
      "Custom Color A",
      "Inter",
      "Choose which color will show in the Arraylist",
      "Vanilla",
      "LightRainbow",
      "Background",
      "No Render Modules",
      "Custom",
      "大香肠",
      "Rainbow",
      "Jello-Light",
      "Show Suffix",
      "Southside",
      "Remove Shadow",
      "Only Bound Modules",
      "Style",
      "Default",
      "Round Background",
      "Southside",
      "SigmaJello",
      "Weird",
      "Choose which font will show",
      "SigmaJello"
   };

   public int colorAt(double d) {
      double d2 = d;
      if (d > 1.0) {
         double d3 = d % 1.0;
         long l = (long)d;
         double d4;
         if (l % 2L == 0L) {
            d4 = d3;
         } else {
            d4 = 1.0 - d3;
         }

         d2 = d4;
      }

      return this.gradient.getColorAt2(d2);
   }

   public static void drawVanillaEntry(DrawContext drawContext, AtomicInteger atomicInteger, ArrayListHud.ModuleEntry moduleEntry) {
      drawContext.drawTextWithShadow(client.textRenderer, moduleEntry.module.getName(), 1, atomicInteger.get(), -1);
      atomicInteger.addAndGet(9);
   }

   public boolean shouldShowModule(Module module) {
      ArrayList keys = module.getBind().getValue().getKeys();
      boolean flag;
      if (!keys.isEmpty() && (Integer)keys.get(0) != 0 && (Integer)keys.get(0) != -1) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag2;
      if (!module.isEnabled()
         || !module.cjb$p()
         || module.getCategory() == Category.Render && this.noRenderModules.getValue()
         || this.onlyBoundModules.getValue() && !flag) {
         flag2 = false;
      } else {
         flag2 = true;
      }

      return flag2;
   }

   public void sortEntries(NanoVGRenderer nanoVGRenderer, float f, long l) {
      this.entries.sort((var5, var6) -> this.compareEntries(nanoVGRenderer, l, f, var5, var6));
   }

   public int rainbowColor(int n, int n2, float f) {
      float f2 = (float)(((double)(System.currentTimeMillis() / 10L) * this.customSpeed.getValue().doubleValue() + (double)n2) % (double)n);
      f2 /= (float)n;
      return Color.getHSBColor(f2, f, 1.0F).getRGB();
   }

   public void renderArraylist() {
      int n = Southside.INSTANCE.getModuleManager().getConfigModules().size();
      if (this.lastModuleCount != n) {
         this.entryRenderer = new ArrayListRenderer();
         this.lastModuleCount = n;
      }

      float scale = 6.0F * this.scale;
      if (this.entryCache.isEmpty()) {
         for (int moduleIterator = 0; moduleIterator < Southside.INSTANCE.getModuleManager().getConfigModules().size(); moduleIterator++) {
            Module module = Southside.INSTANCE.getModuleManager().getConfigModules().get(moduleIterator);
            this.entryCache.put(module, new ArrayListHud.ModuleEntry(this, module));
         }
      }

      this.entries = new CopyOnWriteArrayList<>();

      for (Module module2 : Southside.INSTANCE.getModuleManager().getConfigModules()) {
         if (this.shouldShowModule(module2)) {
            this.entries.add(this.entryCache.get(module2));
         }
      }

      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(74081765030516L, true, var3 -> this.sortEntries(instance, scale, var3));
   }

   public static Font getFont() {
      return switch (fontMode.getValue()) {
         case 0 -> FontRegistry.wqyMicrohei;
         case 1 -> FontRegistry.interRegular;
         case 2 -> FontRegistry.jelloLight;
         case 3 -> FontRegistry.wqyMicrohei;
         default -> FontRegistry.wqyMicrohei;
      };
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      String currentValue = modeSetting.getCurrentValue();
      switch (currentValue) {
         case "Southside":
            if (this.gradient == null) {
               this.updateGradient();
            }

            this.renderArraylist();
            this.scale = f3;
            NanoVGRenderer instance = NanoVGRenderer.instance;
            ScissorStack instance2 = ScissorStack.instance;
            AtomicBoolean atomicBoolean = new AtomicBoolean(false);
            AtomicReference atomicReference = new AtomicReference<>(0.0F);
            AtomicReference atomicReference2 = new AtomicReference<>(0.0F);
            instance.beginFrame(74081765030516L, true, var9 -> this.renderEntries(f3, instance2, f, flag, f2, atomicBoolean, atomicReference2, atomicReference, var9));
            if (useVanillaFont()) {
               for (ArrayListHud.ModuleEntry moduleEntry : this.entries) {
                  moduleEntry.drawCachedText(drawContext);
               }
            }

            if (atomicBoolean.get()) {
               if (client.currentScreen instanceof HudEditorScreen hudEditorScreen && hudEditorScreen.resizing) {
                  return;
               }

               this.contentWidthRatio = (Float)atomicReference.get() / f3;
               this.listHeightRatio = (Float)atomicReference2.get() / f3;
            }
            break;
         case "SigmaJello":
            if (this.entryRenderer == null) {
               this.entryRenderer = new ArrayListRenderer();
            }

            this.entryRenderer.renderList(getFont());
            break;
         default:
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<Watermark> clazz = Watermark.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            AtomicInteger atomicInteger;
            if (((Watermark)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
               atomicInteger = new AtomicInteger(22);
            } else {
               atomicInteger = new AtomicInteger(2);
            }

            this.entries.forEach(var2x -> drawVanillaEntry(drawContext, atomicInteger, var2x));
      }
   }

   static {
      String[] strs = STRING_ARRAY2;
      modeSetting = new ModeSetting(strs[21], strs[18], strs[18], strs[28], strs[14]);
      booleanSetting = new BooleanSetting(strs[19], false);
      showSuffix = new BooleanSetting(strs[17], true);
      background = new BooleanSetting(strs[11], true);
      roundBackground = new BooleanSetting(strs[23], true);
      STRING_ARRAY = new String[]{strs[22], strs[7], strs[16], strs[9]};
      fontMode = new ModeSetting(strs[0], STRING_ARRAY, strs[27], STRING_ARRAY.length, 0);
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      ModeSetting modeSetting2 = modeSetting;
      (new Object[1])[0] = "Southside";
      ModeSetting modeSetting3 = modeSetting2;
      String str = "Southside";
      return !modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str) && this.entryRenderer != null
         ? this.entryRenderer.getEntryHeight()
         : this.listHeightRatio * f;
   }

   public void updateGradient() {
      this.gradient = new ColorGradients.ColorGradient(
         (short)0, '䔞', this.customColorA.getValue().toAwtColor(), -1926790709, this.customColorB.getValue().toAwtColor(), 8
      );
   }

   public int compareEntries(NanoVGRenderer nanoVGRenderer, long l, float f, ArrayListHud.ModuleEntry moduleEntry, ArrayListHud.ModuleEntry moduleEntry2) {
      String arrayListLabelPlain = Southside.INSTANCE.getModuleManager().getArrayListLabelPlain(moduleEntry2.module);
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      String arrayListLabelPlain2 = Southside.INSTANCE.getModuleManager().getArrayListLabelPlain(moduleEntry.module);
      float f2;
      if (useVanillaFont()) {
         f2 = (float)client.textRenderer.getWidth(arrayListLabelPlain) * this.scale;
      } else {
         f2 = nanoVGRenderer.getTextWidth(l, arrayListLabelPlain, f, getFont());
      }

      float f3;
      if (useVanillaFont()) {
         f3 = (float)client.textRenderer.getWidth(arrayListLabelPlain2) * this.scale;
      } else {
         f3 = nanoVGRenderer.getTextWidth(l, arrayListLabelPlain2, f, getFont());
      }

      return (int)(10000.0F * f2 - 10000.0F * f3);
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      ModeSetting modeSetting2 = modeSetting;
      (new Object[1])[0] = "Southside";
      ModeSetting modeSetting3 = modeSetting2;
      String str = "Southside";
      return !modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str) && this.entryRenderer != null
         ? this.entryRenderer.getVisibleListHeight()
         : this.contentWidthRatio * f;
   }

   public ArrayListHud(float f, float f2, float f3) {
      super(f, f2, 2, f3);
      TargetHudThemeCardElement.ThemeCardTargetRenderer.getSharedIntArray();
      this.noRenderModules = new BooleanSetting("No Render Modules", true);
      this.onlyBoundModules = new BooleanSetting("Only Bound Modules", false);
      String[] strs = new String[]{"Custom", "Rainbow", "LightRainbow", "Astolfo", "Weird", "Valentine"};
      Integer integer = 1;
      String str = "Choose which color will show in the Arraylist";
      String[] strs2 = strs;
      this.color = new ModeSetting("Color", strs2, str, 5, integer);
      this.customColorA = new ColorSetting("Custom Color A", new OneColor(Color.WHITE));
      this.customColorB = new ColorSetting("Custom Color B", new OneColor(Color.WHITE));
      this.gradient = null;
      this.customSpeed = new NumberSetting("Custom Speed", 10.0, 80422696680799L, 5.0, 20.0);
      this.entries = new CopyOnWriteArrayList<>();
      this.entryCache = new HashMap<>();
      this.scale = 1.0F;
      this.contentWidthRatio = 50.0F;
      this.listHeightRatio = 50.0F;
      this.lastModuleCount = -1;
   }

   public void renderEntries(
      float f, ScissorStack scissorStack, float f2, boolean flag, float f3, AtomicBoolean atomicBoolean, AtomicReference atomicReference, AtomicReference atomicReference2, long l
   ) {
      float f4 = 0.0F;

      float f5 = 6.0F;
      byte b = switch (((HudPosition)this.positionSetting.getValue()).anchor) {
         case BOTTOM_LEFT, BOTTOM_RIGHT, BOTTOM_CENTER -> -1;
         default -> 1;
      };

      byte b2 = switch (((HudPosition)this.positionSetting.getValue()).anchor) {
         case TOP_LEFT, MIDDLE_LEFT, BOTTOM_LEFT -> -1;
         default -> 1;
      };

      for (ArrayListHud.ModuleEntry moduleEntry : this.entries) {
         moduleEntry.slideY.setTarget((float)b * f4);
         moduleEntry.slideY.freeze();
         moduleEntry.slideX.setTarget(0.0F);
         float f6 = moduleEntry.drawEntry(l, f2, f3, background.getValue(), f);
         f4 += moduleEntry.getEntryHeight();
         atomicBoolean.set(true);
         atomicReference.set(Math.max((Float)atomicReference.get(), f6));
      }

      atomicReference2.set(f4);

      for (ArrayListHud.ModuleEntry moduleEntry2 : this.entryCache.values()) {
         if (!this.shouldShowModule(moduleEntry2.module)) {
            moduleEntry2.slideY.setTarget(0.0F);
            moduleEntry2.slideX.setTarget(f * (float)b2 * 110.0F * 0.3F);
            moduleEntry2.drawEntry(l, f2, f3, background.getValue(), f);
         }
      }

      scissorStack.removeScissor(
         l,
         switch (((HudPosition)this.positionSetting.getValue()).anchor) {
            case TOP_LEFT, MIDDLE_LEFT, BOTTOM_LEFT -> scissorStack.pushScissor(
            l, f2, 123779087867067L, 0.0F, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight()
         );
            default -> scissorStack.pushScissor(l, 0.0F, 123779087867067L, 0.0F, f2 + this.getContentWidth(f, flag), (float)WindowUtil.getScaledHeight());
         }
      );
   }

   public static boolean useVanillaFont() {
      boolean flag;
      if (fontMode.getValue() == 3) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Color lerpColor(Color color, Color color2, double d) {
      double d2 = d;
      if (d > 1.0) {
         double d3 = d % 1.0;
         long l = (long)d;
         double d4;
         if (l % 2L == 0L) {
            d4 = d3;
         } else {
            d4 = 1.0 - d3;
         }

         d2 = d4;
      }

      double d5 = 1.0 - d2;
      int n = (int)((double)color.getRed() * d5 + (double)color2.getRed() * d2);
      int n2 = (int)((double)color.getGreen() * d5 + (double)color2.getGreen() * d2);
      int n3 = (int)((double)color.getBlue() * d5 + (double)color2.getBlue() * d2);
      return new Color(n, n2, n3);
   }

   public static class ModuleEntry {
      public ArrayListHud parent;
      public Module module;
      public final int index;
      public AnimatedFloat slideX = new AnimatedFloat(3.0F, 0.0F);
      public AnimatedFloat slideY = new AnimatedFloat(3.0F, 0.0F);
      public float entryHeight;
      public float textX;
      public float textY;
      public float textScale;
      public int textColor;
      public String text = "";
      public boolean textDirty = false;

      public void drawCachedText(DrawContext drawContext) {
         if (this.textDirty) {
            MatrixStack matrices = drawContext.getMatrices();
            matrices.push();
            matrices.translate(this.textX, this.textY, 0.0F);
            matrices.scale(this.textScale, this.textScale, 1.0F);
            TextRenderer textRenderer = ArrayListHud.client.textRenderer;
            String text = this.text;
            int textColor = this.textColor;
            DrawContext drawContext2;
            TextRenderer textRenderer2;
            String str;
            byte b;
            byte b2;
            int n;
            boolean flag;
            if (ArrayListHud.booleanSetting.getValue()) {
               int n2 = textColor;
               byte b3 = 0;
               byte b4 = 0;
               String str2 = text;
               TextRenderer textRenderer3 = textRenderer;
               flag = false;
               n = n2;
               b2 = b3;
               b = b4;
               str = str2;
               textRenderer2 = textRenderer3;
               drawContext2 = drawContext;
            } else {
               flag = true;
               n = textColor;
               b2 = 0;
               b = 0;
               str = text;
               textRenderer2 = textRenderer;
               drawContext2 = drawContext;
            }

            drawContext2.drawText(textRenderer2, str, b, b2, n, flag);
            matrices.pop();
            this.textDirty = false;
         }
      }

      @Generated
      public int getIndex() {
         return this.index;
      }

      public float getEntryHeight() {
         return this.entryHeight;
      }

      public ModuleEntry(ArrayListHud arrayListHud, Module module) {
         this.parent = arrayListHud;
         this.module = module;
         this.index = -1;
      }

      public void cacheText(float f, float f2, float f3, int n, float f4, String str) {
         float f5 = 9.0F * f4;
         float f6 = f2 + (f3 - f5) / 2.0F;
         this.textX = f;
         this.textY = f6;
         this.textScale = f4;
         this.textColor = n;
         this.text = str;
         this.textDirty = true;
      }

      public float drawEntry(long l, float f, float f2, boolean flag, float f3) {
         float f4 = 6.0F * f3;

         byte b = switch (((HudPosition)this.parent.positionSetting.getValue()).anchor) {
            case TOP_LEFT, MIDDLE_LEFT, BOTTOM_LEFT -> -1;
            default -> 1;
         };
         String arrayListLabelGradient = Southside.INSTANCE.getModuleManager().getArrayListLabelGradient(this.module);
         String arrayListLabelPlain = Southside.INSTANCE.getModuleManager().getArrayListLabelPlain(this.module);
         NanoVGRenderer instance = NanoVGRenderer.instance;
         boolean flag2 = ArrayListHud.useVanillaFont();
         float f5;
         if (flag2) {
            f5 = (float)ArrayListHud.client.textRenderer.getWidth(arrayListLabelPlain) * f3;
         } else {
            f5 = instance.getTextWidth(l, arrayListLabelPlain, f4, ArrayListHud.getFont());
         }

         float f6;
         if (flag2) {
            f6 = 9.0F * f3;
         } else {
            f6 = instance.getLineHeight(l, f4, ArrayListHud.getFont());
         }

         float f7 = f6 + 3.0F * f3;
         this.entryHeight = f7;
         if (b == 1 && this.slideX.getValue() >= 30.000002F * f3) {
            return 0.0F;
         } else if (b == -1 && this.slideX.getValue() <= -30.000002F * f3) {
            return 0.0F;
         } else {
            float f8 = f + this.slideX.getValue() - f5;
            float slideY = f2 + this.slideY.getValue();
            switch (((HudPosition)this.parent.positionSetting.getValue()).anchor) {
               case TOP_LEFT:
               case MIDDLE_LEFT:
                  f8 += f5 + 2.1000001F * f3;
                  break;
               case BOTTOM_LEFT:
                  f8 += f5 + 2.1000001F * f3;
                  slideY += this.parent.getContentHeight(f3, false) - f7;
                  break;
               case TOP_RIGHT:
               case MIDDLE_RIGHT:
               case TOP_CENTER:
               case MIDDLE_CENTER:
                  f8 += this.parent.getContentWidth(f3, false);
                  break;
               case BOTTOM_RIGHT:
               case BOTTOM_CENTER:
                  f8 += this.parent.getContentWidth(f3, false);
                  slideY += this.parent.getContentHeight(f3, false) - f7;
            }

            if (flag) {
               float f9 = f8 - 2.1000001F * f3;
               float f10 = f5 + 2.1000001F * f3;
               int n = new Color(32, 32, 32, 100).getRGB();
               int n2 = this.parent.entries.size();
               float f11 = 0.0F;
               float f12 = 0.0F;
               float f13 = 0.0F;
               float f14 = 0.0F;
               if (n2 > 1) {
                  int n3 = this.parent.entries.indexOf(this);
                  boolean flag3;
                  if (n3 == 0) {
                     flag3 = true;
                  } else {
                     flag3 = false;
                  }

                  boolean flag4;
                  if (n3 == n2 - 1) {
                     flag4 = true;
                  } else {
                     flag4 = false;
                  }

                  float f15 = 0.0F;
                  if (n3 < n2 - 1) {
                     ArrayListHud.ModuleEntry moduleEntry = this.parent.entries.get(n3 + 1);
                     f15 = instance.getTextWidth(l, Southside.INSTANCE.getModuleManager().getArrayListLabelPlain(moduleEntry.module), f4, ArrayListHud.getFont())
                        + 2.1000001F * f3;
                  }

                  switch (((HudPosition)this.parent.positionSetting.getValue()).anchor) {
                     case TOP_LEFT:
                        if (flag3) {
                           f12 = 3.0F;
                           f11 = f12;
                           f13 = Math.min(3.0F, f10 - f15);
                        }

                        if (flag4) {
                           f13 = 3.0F;
                           f14 = f13;
                        } else if (n3 < n2 - 1) {
                           f13 = Math.min(3.0F, f10 - f15);
                        }
                        break;
                     case MIDDLE_LEFT:
                     case MIDDLE_CENTER:
                     default:
                        f13 = 0.0F;
                        f14 = f13;
                        f12 = f13;
                        f11 = f13;
                        break;
                     case BOTTOM_LEFT:
                        if (flag3) {
                           f13 = 3.0F;
                           f14 = f13;
                           f12 = Math.min(3.0F, f10 - f15);
                        }

                        if (flag4) {
                           f12 = 3.0F;
                           f11 = f12;
                        } else if (n3 < n2 - 1) {
                           f12 = Math.min(3.0F, f10 - f15);
                        }
                        break;
                     case TOP_RIGHT:
                     case MIDDLE_RIGHT:
                     case TOP_CENTER:
                        if (flag3) {
                           f12 = 3.0F;
                           f11 = f12;
                           f14 = Math.min(3.0F, f10 - f15);
                        }

                        if (flag4) {
                           f13 = 3.0F;
                           f14 = f13;
                        } else if (n3 < n2 - 1) {
                           f14 = Math.min(3.0F, f10 - f15);
                        }
                        break;
                     case BOTTOM_RIGHT:
                     case BOTTOM_CENTER:
                        if (flag3) {
                           f13 = 3.0F;
                           f14 = f13;
                           f11 = Math.min(3.0F, f10 - f15);
                        }

                        if (flag4) {
                           f12 = 3.0F;
                           f11 = f12;
                        } else if (n3 < n2 - 1) {
                           f11 = Math.min(3.0F, f10 - f15);
                        }
                  }
               } else if (n2 == 1) {
                  f11 = 3.0F;
                  f12 = 3.0F;
                  f14 = 3.0F;
                  f13 = 3.0F;
               }

               if (ArrayListHud.roundBackground.getValue()) {
                  instance.drawRoundedRectVarying(l, f9, slideY, f10, f7, n, f11, f12, f13, f14);
               } else {
                  instance.drawRect(l, f8 - 2.1000001F * f3, 47859392016180L, slideY, f5 + 2.1000001F * f3, f7, new Color(32, 32, 32, 100).getRGB());
               }
            }

            float f16 = slideY + f7 / 2.0F + 0.3F * f3;

            int parent = switch (this.parent.color.getValue()) {
               case 0 -> this.parent
               .colorAt(
                  Math.abs((double)System.currentTimeMillis() / 100.0 * this.parent.customSpeed.getValue().doubleValue()) / 100.0 + (double)(f16 / 50.0F)
               );
               case 1 -> this.parent.rainbowColor(6000, (int)(f16 * 30.0F), 0.85F);
               case 2 -> this.parent.rainbowColor(6000, (int)(f16 * 30.0F), 0.55F);
               case 3 -> this.parent
               .lerpColor(
                  new Color(255, 60, 234),
                  new Color(27, 179, 255),
                  Math.abs((double)System.currentTimeMillis() / 100.0 * this.parent.customSpeed.getValue().doubleValue()) / 100.0 + (double)(f16 / 50.0F)
               )
               .getRGB();
               case 4 -> this.parent
               .lerpColor(
                  new Color(128, 171, 255),
                  new Color(160, 72, 255),
                  Math.abs((double)System.currentTimeMillis() / 100.0 * this.parent.customSpeed.getValue().doubleValue()) / 100.0 + (double)(f16 / 50.0F)
               )
               .getRGB();
               case 5 -> this.parent
               .lerpColor(
                  new Color(255, 129, 202),
                  new Color(255, 15, 0),
                  Math.abs((double)System.currentTimeMillis() / 100.0 * this.parent.customSpeed.getValue().doubleValue()) / 100.0 + (double)(f16 / 50.0F)
               )
               .getRGB();
               default -> -1;
            };
            if (ArrayListHud.booleanSetting.getValue()) {
               if (flag2) {
                  this.cacheText(f8 - 0.6F * f3, slideY, f7, parent, f3, arrayListLabelGradient);
               } else {
                  instance.drawTextCenteredTop(l, arrayListLabelGradient, f8 - 0.6F * f3, f16, parent, f4, ArrayListHud.getFont());
               }
            } else if (flag2) {
               this.cacheText(f8 - 0.6F * f3, slideY, f7, parent, f3, arrayListLabelGradient);
            } else {
               instance.drawTextCenteredTop(l, arrayListLabelGradient, f8 - 0.6F * f3, f16, parent, f4, ArrayListHud.getFont());
            }

            return f5 + 2.1000001F * f3;
         }
      }
   }
}
