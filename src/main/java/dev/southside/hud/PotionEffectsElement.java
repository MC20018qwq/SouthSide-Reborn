package dev.southside.hud;

import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.impl.render.PotionEffects;
import dev.southside.setting.ModeSetting;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.render.MatrixStackWrapper;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import java.awt.Color;
import java.util.Collection;
import java.util.HashMap;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.StatusEffectSpriteManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class PotionEffectsElement extends HudElement {
   public final HashMap<String, PotionEffectsElement.StatusEffectEntry> effectRows = new HashMap<>();
   public final AnimatedFloat listHeight = new AnimatedFloat(4.0F, 200.0F);

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      Collection statusEffects = client.player.getStatusEffects();
      if (!(this.listHeight.getValue() < 1.0F) || flag || !statusEffects.isEmpty()) {
         ScissorStack instance = ScissorStack.instance;
         NanoVGRenderer instance2 = NanoVGRenderer.instance;
         instance2.beginFrame(74081765030516L, true, var7 -> this.renderEffects(f3, instance, f, f2, flag, statusEffects, var7));
         if (!flag) {
            drawContext.enableScissor((int)f, (int)f2, (int)(f + 150.0F * f3), (int)(f2 + this.listHeight.getValue()));

            for (PotionEffectsElement.StatusEffectEntry statusEffectEntry : this.effectRows.values()) {
               statusEffectEntry.drawIcon(drawContext, f, f2, f3);
            }

            drawContext.disableScissor();
         }
      }
   }

   @Override
   public float getContentHeight(float f, boolean flag) {
      return this.listHeight == null ? 37.5F * f : this.listHeight.targetValue;
   }

   public void renderEffects(float f, ScissorStack scissorStack, float f2, float f3, boolean flag, Collection collection, long l) {
      float f4 = 0.0F;
      float f5 = 150.0F * f;
      Rect rect = scissorStack.pushScissor(l, f2, 123779087867067L, f3, f5, this.listHeight.getValue());
      if (!flag) {
         int n = collection.size();

         for (int statusEffectEntryIterator = 0; statusEffectEntryIterator < n; statusEffectEntryIterator++) {
            StatusEffectInstance statusEffectInstance = (StatusEffectInstance)collection.stream().toList().get(statusEffectEntryIterator);
            String string = statusEffectInstance.getEffectType().value().getName().getString();
            if (!this.effectRows.containsKey(string)) {
               this.effectRows.put(string, new PotionEffectsElement.StatusEffectEntry(statusEffectInstance, 90425768349044L, statusEffectInstance.getDuration()));
            }

            PotionEffectsElement.StatusEffectEntry statusEffectEntry = this.effectRows.get(string);
            statusEffectEntry.statusEffectInstance = statusEffectInstance;
            statusEffectEntry.slideOffset.setTarget(f4);
            statusEffectEntry.drawEntry(l, f2, f3, f);
            ModeSetting modeSetting = PotionEffects.modeSetting;
            (new Object[1])[0] = "Simple";
            ModeSetting modeSetting2 = modeSetting;
            String str = "Simple";
            float f6;
            float f7;
            if (!modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str)) {
               f7 = 37.5F;
               f6 = f4;
            } else {
               f7 = 46.0F;
               f6 = f4;
            }

            f4 = f6 + f7 * f;
         }

         for (PotionEffectsElement.StatusEffectEntry statusEffectEntry2 : this.effectRows.values()) {
            if (!collection.contains(statusEffectEntry2.statusEffectInstance)) {
               statusEffectEntry2.slideOffset.setTarget(-75.0F * f);
               statusEffectEntry2.drawEntry(l, f2, f3, f);
            }
         }

         if (f4 > 0.0F) {
            this.listHeight.setTarget(f4);
         } else {
            this.listHeight.setTarget(0.0F);
         }
      }

      scissorStack.removeScissor(l, rect);
   }

   public PotionEffectsElement(float f, float f2, float f3) {
      super(f, f2, 1, f3);
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      return 150.0F * f;
   }

   public static class StatusEffectEntry {
      public final AnimatedFloat slideOffset = new AnimatedFloat(3.0F, 0.0F);
      public static final float FLOAT_VALUE = 30.0F;
      public int totalDuration;
      public StatusEffectInstance statusEffectInstance;

      public void drawEntry(long l, float f, float f2, float f3) {
         if (!(this.slideOffset.getValue() < -30.0F) && MinecraftInstance.client.player != null) {
            float f4 = this.slideOffset.getValue() + f2;
            NanoVGRenderer instance = NanoVGRenderer.instance;
            String str = null;
            if (MinecraftInstance.client.world != null) {
               str = StatusEffectUtil.getDurationText(this.statusEffectInstance, 1.0F, MinecraftInstance.client.world.getTickManager().getTickRate())
                  .getString();
            }

            ModeSetting modeSetting = PotionEffects.modeSetting;
            (new Object[1])[0] = "Simple";
            ModeSetting modeSetting2 = modeSetting;
            String str2 = "Simple";
            if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
               this.drawSimpleEntry(l, instance, f, f4, f3, str);
            } else {
               float f5 = 150.0F * f3 * (1.0F * (float)this.statusEffectInstance.getDuration() / (float)this.totalDuration);
               float f6 = 36.5F * f3;
               if (MinecraftInstance.client.player.getStatusEffects().size() == 1) {
                  float f7 = 5.0F * f3;
                  ScissorStack instance2 = ScissorStack.instance;
                  Rect rect = instance2.pushScissor(l, f + f5, 123779087867067L, f4 + f3, 150.0F * f3 - f5, f6);
                  instance.drawRoundedRectVarying(
                     l, f, f4 + f3, 150.0F * f3, 36.5F * f3, new Color(0, 0, 0, 77).getRGB(), f7, f7, f7, f7
                  );
                  instance.drawTextLeftTop(
                     l,
                     this.getDisplayName(this.statusEffectInstance).getString(),
                     f + 32.5F * f3,
                     f4 + 18.75F * f3,
                     Color.WHITE.getRGB(),
                     11.25F * f3,
                     FontRegistry.interSemiBold
                  );
                  instance.drawTextLeftTop(
                     l,
                     str,
                     f + 147.5F * f3 - instance.getTextWidth(l, str, 8.75F * f3, FontRegistry.interRegular),
                     f4 + 31.25F * f3,
                     Color.WHITE.getRGB(),
                     8.75F * f3,
                     FontRegistry.interRegular
                  );
                  instance2.removeScissor(l, rect);
                  Rect rect2 = instance2.pushScissor(l, f, 123779087867067L, f4 + f3, f5, f6);
                  instance.drawRoundedRectVarying(
                     l, f, f4 + f3, 150.0F * f3, 36.5F * f3, new Color(255, 255, 255, 135).getRGB(), f7, f7, f7, f7
                  );
                  instance.drawTextLeftTop(
                     l,
                     this.getDisplayName(this.statusEffectInstance).getString(),
                     f + 32.5F * f3,
                     f4 + 18.75F * f3,
                     Color.BLACK.getRGB(),
                     11.25F * f3,
                     FontRegistry.interSemiBold
                  );
                  instance.drawTextLeftTop(
                     l,
                     str,
                     f + 147.5F * f3 - instance.getTextWidth(l, str, 8.75F * f3, FontRegistry.interRegular),
                     f4 + 31.25F * f3,
                     Color.BLACK.getRGB(),
                     8.75F * f3,
                     FontRegistry.interRegular
                  );
                  instance2.removeScissor(l, rect2);
               } else if (!(f4 + f6 >= f2 + 35.5F * f3 * (float)MinecraftInstance.client.player.getStatusEffects().size())
                  && !(f4 <= f2 + 35.5F * f3)) {
                  ScissorStack instance3 = ScissorStack.instance;
                  Rect rect3 = instance3.pushScissor(l, f + f5, 123779087867067L, f4 + f3, 150.0F * f3 - f5, f6);
                  instance.drawRect(l, f, 47859392016180L, f4 + f3, 150.0F * f3, 36.5F * f3, new Color(0, 0, 0, 77).getRGB());
                  instance.drawTextLeftTop(
                     l,
                     this.getDisplayName(this.statusEffectInstance).getString(),
                     f + 32.5F * f3,
                     f4 + 18.75F * f3,
                     Color.WHITE.getRGB(),
                     11.25F * f3,
                     FontRegistry.interSemiBold
                  );
                  instance.drawTextLeftTop(
                     l,
                     str,
                     f + 147.5F * f3 - instance.getTextWidth(l, str, 8.75F * f3, FontRegistry.interRegular),
                     f4 + 31.25F * f3,
                     Color.WHITE.getRGB(),
                     8.75F * f3,
                     FontRegistry.interRegular
                  );
                  instance3.removeScissor(l, rect3);
                  Rect rect4 = instance3.pushScissor(l, f, 123779087867067L, f4 + f3, f5, f6);
                  instance.drawRect(l, f, 47859392016180L, f4 + f3, 150.0F * f3, 36.5F * f3, new Color(255, 255, 255, 135).getRGB());
                  instance.drawTextLeftTop(
                     l,
                     this.getDisplayName(this.statusEffectInstance).getString(),
                     f + 32.5F * f3,
                     f4 + 18.75F * f3,
                     Color.BLACK.getRGB(),
                     11.25F * f3,
                     FontRegistry.interSemiBold
                  );
                  instance.drawTextLeftTop(
                     l,
                     str,
                     f + 147.5F * f3 - instance.getTextWidth(l, str, 8.75F * f3, FontRegistry.interRegular),
                     f4 + 31.25F * f3,
                     Color.BLACK.getRGB(),
                     8.75F * f3,
                     FontRegistry.interRegular
                  );
                  instance3.removeScissor(l, rect4);
               } else {
                  float f8 = 5.0F * f3;
                  boolean flag;
                  if (f4 + f6 <= f2 + 35.5F * f3 * (float)MinecraftInstance.client.player.getStatusEffects().size()) {
                     flag = true;
                  } else {
                     flag = false;
                  }

                  ScissorStack instance4 = ScissorStack.instance;
                  Rect rect5 = instance4.pushScissor(l, f + f5, 123779087867067L, f4 + f3, 150.0F * f3 - f5, f6);
                  float f9 = f4 + f3;
                  float f10 = 150.0F * f3;
                  float f11 = 36.5F * f3;
                  int n = new Color(0, 0, 0, 77).getRGB();
                  NanoVGRenderer nanoVGRenderer;
                  long l2;
                  float f12;
                  float f13;
                  float f14;
                  float f15;
                  int n2;
                  float f16;
                  if (!flag) {
                     int n3 = n;
                     float f17 = f11;
                     float f18 = f10;
                     float f19 = f9;
                     f16 = 0.0F;
                     n2 = n3;
                     f15 = f17;
                     f14 = f18;
                     f13 = f19;
                     f12 = f;
                     l2 = l;
                     nanoVGRenderer = instance;
                  } else {
                     f16 = f8;
                     n2 = n;
                     f15 = f11;
                     f14 = f10;
                     f13 = f9;
                     f12 = f;
                     l2 = l;
                     nanoVGRenderer = instance;
                  }

                  NanoVGRenderer nanoVGRenderer2;
                  long l3;
                  float f20;
                  float f21;
                  float f22;
                  float f23;
                  int n4;
                  float f24;
                  float f25;
                  if (!flag) {
                     f25 = 0.0F;
                     f24 = f16;
                     n4 = n2;
                     f23 = f15;
                     f22 = f14;
                     f21 = f13;
                     f20 = f12;
                     l3 = l2;
                     nanoVGRenderer2 = nanoVGRenderer;
                  } else {
                     f25 = f8;
                     f24 = f16;
                     n4 = n2;
                     f23 = f15;
                     f22 = f14;
                     f21 = f13;
                     f20 = f12;
                     l3 = l2;
                     nanoVGRenderer2 = nanoVGRenderer;
                  }

                  NanoVGRenderer nanoVGRenderer3;
                  long l4;
                  float f26;
                  float f27;
                  float f28;
                  float f29;
                  int n5;
                  float f30;
                  float f31;
                  float f32;
                  if (!flag) {
                     f32 = f8;
                     f31 = f25;
                     f30 = f24;
                     n5 = n4;
                     f29 = f23;
                     f28 = f22;
                     f27 = f21;
                     f26 = f20;
                     l4 = l3;
                     nanoVGRenderer3 = nanoVGRenderer2;
                  } else {
                     f32 = 0.0F;
                     f31 = f25;
                     f30 = f24;
                     n5 = n4;
                     f29 = f23;
                     f28 = f22;
                     f27 = f21;
                     f26 = f20;
                     l4 = l3;
                     nanoVGRenderer3 = nanoVGRenderer2;
                  }

                  NanoVGRenderer nanoVGRenderer4;
                  long l5;
                  float f33;
                  float f34;
                  float f35;
                  float f36;
                  int n6;
                  float f37;
                  float f38;
                  float f39;
                  float f40;
                  if (!flag) {
                     f40 = f8;
                     f39 = f32;
                     f38 = f31;
                     f37 = f30;
                     n6 = n5;
                     f36 = f29;
                     f35 = f28;
                     f34 = f27;
                     f33 = f26;
                     l5 = l4;
                     nanoVGRenderer4 = nanoVGRenderer3;
                  } else {
                     f40 = 0.0F;
                     f39 = f32;
                     f38 = f31;
                     f37 = f30;
                     n6 = n5;
                     f36 = f29;
                     f35 = f28;
                     f34 = f27;
                     f33 = f26;
                     l5 = l4;
                     nanoVGRenderer4 = nanoVGRenderer3;
                  }

                  nanoVGRenderer4.drawRoundedRectVarying(l5, f33, f34, f35, f36, n6, f37, f38, f39, f40);
                  instance.drawTextLeftTop(
                     l,
                     this.getDisplayName(this.statusEffectInstance).getString(),
                     f + 32.5F * f3,
                     f4 + 18.75F * f3,
                     Color.WHITE.getRGB(),
                     11.25F * f3,
                     FontRegistry.interSemiBold
                  );
                  instance.drawTextLeftTop(
                     l,
                     str,
                     f + 147.5F * f3 - instance.getTextWidth(l, str, 8.75F * f3, FontRegistry.interRegular),
                     f4 + 31.25F * f3,
                     Color.WHITE.getRGB(),
                     8.75F * f3,
                     FontRegistry.interRegular
                  );
                  instance4.removeScissor(l, rect5);
                  Rect rect6 = instance4.pushScissor(l, f, 123779087867067L, f4 + f3, f5, f6);
                  f9 = f4 + f3;
                  f10 = 150.0F * f3;
                  f11 = 36.5F * f3;
                  n = new Color(255, 255, 255, 135).getRGB();
                  NanoVGRenderer nanoVGRenderer5;
                  long l6;
                  float f41;
                  float f42;
                  float f43;
                  float f44;
                  int n7;
                  float f45;
                  if (!flag) {
                     int n8 = n;
                     float f46 = f11;
                     float f47 = f10;
                     float f48 = f9;
                     f45 = 0.0F;
                     n7 = n8;
                     f44 = f46;
                     f43 = f47;
                     f42 = f48;
                     f41 = f;
                     l6 = l;
                     nanoVGRenderer5 = instance;
                  } else {
                     f45 = f8;
                     n7 = n;
                     f44 = f11;
                     f43 = f10;
                     f42 = f9;
                     f41 = f;
                     l6 = l;
                     nanoVGRenderer5 = instance;
                  }

                  NanoVGRenderer nanoVGRenderer6;
                  long l7;
                  float f49;
                  float f50;
                  float f51;
                  float f52;
                  int n9;
                  float f53;
                  float f54;
                  if (!flag) {
                     f54 = 0.0F;
                     f53 = f45;
                     n9 = n7;
                     f52 = f44;
                     f51 = f43;
                     f50 = f42;
                     f49 = f41;
                     l7 = l6;
                     nanoVGRenderer6 = nanoVGRenderer5;
                  } else {
                     f54 = f8;
                     f53 = f45;
                     n9 = n7;
                     f52 = f44;
                     f51 = f43;
                     f50 = f42;
                     f49 = f41;
                     l7 = l6;
                     nanoVGRenderer6 = nanoVGRenderer5;
                  }

                  NanoVGRenderer nanoVGRenderer7;
                  long l8;
                  float f55;
                  float f56;
                  float f57;
                  float f58;
                  int n10;
                  float f59;
                  float f60;
                  float f61;
                  if (!flag) {
                     f61 = f8;
                     f60 = f54;
                     f59 = f53;
                     n10 = n9;
                     f58 = f52;
                     f57 = f51;
                     f56 = f50;
                     f55 = f49;
                     l8 = l7;
                     nanoVGRenderer7 = nanoVGRenderer6;
                  } else {
                     f61 = 0.0F;
                     f60 = f54;
                     f59 = f53;
                     n10 = n9;
                     f58 = f52;
                     f57 = f51;
                     f56 = f50;
                     f55 = f49;
                     l8 = l7;
                     nanoVGRenderer7 = nanoVGRenderer6;
                  }

                  NanoVGRenderer nanoVGRenderer8;
                  long l9;
                  float f62;
                  float f63;
                  float f64;
                  float f65;
                  int n11;
                  float f66;
                  float f67;
                  float f68;
                  float f69;
                  if (!flag) {
                     f69 = f8;
                     f68 = f61;
                     f67 = f60;
                     f66 = f59;
                     n11 = n10;
                     f65 = f58;
                     f64 = f57;
                     f63 = f56;
                     f62 = f55;
                     l9 = l8;
                     nanoVGRenderer8 = nanoVGRenderer7;
                  } else {
                     f69 = 0.0F;
                     f68 = f61;
                     f67 = f60;
                     f66 = f59;
                     n11 = n10;
                     f65 = f58;
                     f64 = f57;
                     f63 = f56;
                     f62 = f55;
                     l9 = l8;
                     nanoVGRenderer8 = nanoVGRenderer7;
                  }

                  nanoVGRenderer8.drawRoundedRectVarying(l9, f62, f63, f64, f65, n11, f66, f67, f68, f69);
                  instance.drawTextLeftTop(
                     l,
                     this.getDisplayName(this.statusEffectInstance).getString(),
                     f + 32.5F * f3,
                     f4 + 18.75F * f3,
                     Color.BLACK.getRGB(),
                     11.25F * f3,
                     FontRegistry.interSemiBold
                  );
                  instance.drawTextLeftTop(
                     l,
                     str,
                     f + 147.5F * f3 - instance.getTextWidth(l, str, 8.75F * f3, FontRegistry.interRegular),
                     f4 + 31.25F * f3,
                     Color.BLACK.getRGB(),
                     8.75F * f3,
                     FontRegistry.interRegular
                  );
                  instance4.removeScissor(l, rect6);
               }
            }
         }
      }

      public StatusEffectEntry(StatusEffectInstance statusEffectInstance, long l, int n) {
         this.statusEffectInstance = statusEffectInstance;
         this.totalDuration = n;
      }

      public void drawSimpleEntry(long l, NanoVGRenderer nanoVGRenderer, float f, float f2, float f3, String str) {
         float f4 = 150.0F * f3;
         float f5 = 40.0F * f3;
         nanoVGRenderer.drawRect(l, f, 47859392016180L, f2 + f3, f4, f5, new Color(0, 0, 0, 180).getRGB());
         String string = this.getDisplayName(this.statusEffectInstance).getString();
         float f6 = 11.25F * f3;
         nanoVGRenderer.getLineHeight(l, f6, FontRegistry.interSemiBold);
         float f7 = f2 + f3 + f5 / 2.0F;
         nanoVGRenderer.drawTextLeftTop(l, string, f + 32.5F * f3, f7, Color.WHITE.getRGB(), f6, FontRegistry.interSemiBold);
         if (str != null) {
            float f8 = 11.25F * f3;
            float textWidth = nanoVGRenderer.getTextWidth(l, str, f8, FontRegistry.interSemiBold);
            nanoVGRenderer.drawTextLeftTop(l, str, f + f4 - textWidth - 5.0F * f3, f7, new Color(180, 180, 180).getRGB(), f8, FontRegistry.interSemiBold);
         }

         float f9 = f2 + f3 + f5 - 2.0F * f3;
         float f10 = 2.0F * f3;
         float totalDuration = 1.0F * (float)this.statusEffectInstance.getDuration() / (float)this.totalDuration;
         int n = new Color(255, 255, 255, 30).getRGB();
         nanoVGRenderer.drawRect(l, f, 47859392016180L, f9, f4, f10, n);
         if (totalDuration > 0.0F) {
            float f11 = f4 * totalDuration;
            n = new Color(255, 255, 255, 220).getRGB();
            float f12 = f11;
            nanoVGRenderer.drawRect(l, f, 47859392016180L, f9, f12, f10, n);
         }
      }

      public void drawIcon(DrawContext drawContext, float f, float f2, float f3) {
         if (!(this.slideOffset.getValue() < -30.0F)) {
            float f4 = this.slideOffset.getValue() + f2;
            StatusEffectSpriteManager statusEffectSpriteManager = MinecraftInstance.client.getStatusEffectSpriteManager();
            RegistryEntry effectType = this.statusEffectInstance.getEffectType();
            Sprite sprite = statusEffectSpriteManager.getSprite(effectType);
            MatrixStack matrices = drawContext.getMatrices();
            matrices.push();
            matrices.translate(f, f4, 0.0F);
            matrices.scale(f3 * 1.25F, f3 * 1.25F, f3 * 1.25F);
            drawContext.drawSpriteStretched(RenderLayer::getGuiTextured, sprite, 5, 5, 18, 18);
            matrices.pop();
         }
      }

      public Text getDisplayName(StatusEffectInstance statusEffectInstance) {
         MutableText mutableText = statusEffectInstance.getEffectType().value().getName().copy();
         if (statusEffectInstance.getAmplifier() >= 1 && statusEffectInstance.getAmplifier() <= 9) {
            mutableText.append(ScreenTexts.SPACE).append(Text.translatable("enchantment.level." + (statusEffectInstance.getAmplifier() + 1)));
         }

         return mutableText;
      }
   }
}
