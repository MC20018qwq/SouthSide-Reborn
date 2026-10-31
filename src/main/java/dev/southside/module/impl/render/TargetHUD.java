package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.hud.HudElement;
import dev.southside.hud.HudPosition;
import dev.southside.hud.TargetHudBarTextElement;
import dev.southside.hud.TargetHudCompactElement;
import dev.southside.hud.TargetHudFlatElement;
import dev.southside.hud.TargetHudImageElement;
import dev.southside.hud.TargetHudLegacyElement;
import dev.southside.hud.TargetHudListElement;
import dev.southside.hud.TargetHudThemeCardElement;
import dev.southside.hud.TargetHudWideElement;
import dev.southside.hud.targethud.PercentTargetHudElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.obf.ZkmException;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.HudSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.util.WindowUtil;
import dev.southside.util.render.MatrixStackWrapper;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;

public class TargetHUD extends Module {
   public final ModeSetting mode = new ModeSetting("Mode", "Vanilla", "Vanilla", "Retro", "ModernVanilla", "Old", "Plus", "Myau", "New", "Southside", "Simple");
   public final BooleanSetting multipleTargets = new BooleanSetting("Multiple Targets", true);
   public final AnimatedFloat targetHudOffsetAnimation = new AnimatedFloat(4.0F, 0.0F);
   public final HudSetting targetHUD = new HudSetting(
      "Target HUD", new TargetHUD.TargetHudElement(100.0F, 0.0F, HudPosition.ScreenAnchor.MIDDLE_CENTER.ordinal(), 1.0F)
   );
   public final HashMap<UUID, TargetHudListElement.TargetHudEntry> simpleTargets = new HashMap<>();
   public final HashMap<UUID, TargetHudWideElement.OutlinedTargetRenderer> outlinedTargets = new HashMap<>();
   public final HashMap<UUID, TargetHudCompactElement.CompactTargetRenderer> compactTargets = new HashMap<>();
   public final HashMap<UUID, TargetHudBarTextElement.BarTextTargetRenderer> themeBarTargets = new HashMap<>();
   public final HashMap<UUID, TargetHudFlatElement.FlatTargetRenderer> flatTargets = new HashMap<>();
   public final HashMap<UUID, PercentTargetHudElement.PercentTargetRenderer> percentTargets = new HashMap<>();
   public final HashMap<UUID, TargetHudLegacyElement.BlockRateTargetRenderer> blockRateTargets = new HashMap<>();
   public final HashMap<UUID, TargetHudImageElement.ImageTargetRenderer> imageTargets = new HashMap<>();
   public final HashMap<UUID, TargetHudThemeCardElement.ThemeCardTargetRenderer> themeCardTargets = new HashMap<>();

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      if (attackEntityEvent.entity instanceof AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.up(abstractClientPlayerEntity);
      }
   }

   @EventTarget(
      priority = -350234
   )
   public void onUpdate(UpdateEvent updateEvent) {
      if (KillAura.targetList.isEmpty()) {
         this.clearTrackedTargets();
      }

      if (this.multipleTargets.getValue()) {
         KillAura.targetList.forEach(this::up);
      } else if (KillAura.entity instanceof AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.up(abstractClientPlayerEntity);
      }
   }

   public void up(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      if (!this.simpleTargets.containsKey(abstractClientPlayerEntity.getUuid())) {
         this.simpleTargets.put(abstractClientPlayerEntity.getUuid(), new TargetHudListElement.TargetHudEntry(abstractClientPlayerEntity));
      } else {
         this.simpleTargets.get(abstractClientPlayerEntity.getUuid()).abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      this.simpleTargets.get(abstractClientPlayerEntity.getUuid()).lifeTimer.reset();
      if (!this.outlinedTargets.containsKey(abstractClientPlayerEntity.getUuid())) {
         this.outlinedTargets.put(abstractClientPlayerEntity.getUuid(), new TargetHudWideElement.OutlinedTargetRenderer(abstractClientPlayerEntity));
      } else {
         this.outlinedTargets.get(abstractClientPlayerEntity.getUuid()).abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      this.outlinedTargets.get(abstractClientPlayerEntity.getUuid()).timer.reset();
      if (!this.compactTargets.containsKey(abstractClientPlayerEntity.getUuid())) {
         this.compactTargets.put(abstractClientPlayerEntity.getUuid(), new TargetHudCompactElement.CompactTargetRenderer(abstractClientPlayerEntity));
      } else {
         this.compactTargets.get(abstractClientPlayerEntity.getUuid()).abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      this.compactTargets.get(abstractClientPlayerEntity.getUuid()).timer.reset();
      if (!this.themeBarTargets.containsKey(abstractClientPlayerEntity.getUuid())) {
         this.themeBarTargets.put(abstractClientPlayerEntity.getUuid(), new TargetHudBarTextElement.BarTextTargetRenderer(abstractClientPlayerEntity));
      } else {
         this.themeBarTargets.get(abstractClientPlayerEntity.getUuid()).abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      this.themeBarTargets.get(abstractClientPlayerEntity.getUuid()).timer.reset();
      if (!this.flatTargets.containsKey(abstractClientPlayerEntity.getUuid())) {
         this.flatTargets.put(abstractClientPlayerEntity.getUuid(), new TargetHudFlatElement.FlatTargetRenderer(abstractClientPlayerEntity));
      } else {
         this.flatTargets.get(abstractClientPlayerEntity.getUuid()).abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      this.flatTargets.get(abstractClientPlayerEntity.getUuid()).timer.reset();
      if (!this.percentTargets.containsKey(abstractClientPlayerEntity.getUuid())) {
         this.percentTargets.put(abstractClientPlayerEntity.getUuid(), new PercentTargetHudElement.PercentTargetRenderer(abstractClientPlayerEntity));
      } else {
         this.percentTargets.get(abstractClientPlayerEntity.getUuid()).abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      this.percentTargets.get(abstractClientPlayerEntity.getUuid()).timer.reset();
      if (!this.blockRateTargets.containsKey(abstractClientPlayerEntity.getUuid())) {
         this.blockRateTargets.put(abstractClientPlayerEntity.getUuid(), new TargetHudLegacyElement.BlockRateTargetRenderer(abstractClientPlayerEntity));
      } else {
         this.blockRateTargets.get(abstractClientPlayerEntity.getUuid()).abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      this.blockRateTargets.get(abstractClientPlayerEntity.getUuid()).timer.reset();
      if (!this.imageTargets.containsKey(abstractClientPlayerEntity.getUuid())) {
         this.imageTargets.put(abstractClientPlayerEntity.getUuid(), new TargetHudImageElement.ImageTargetRenderer(abstractClientPlayerEntity));
      } else {
         this.imageTargets.get(abstractClientPlayerEntity.getUuid()).abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      this.imageTargets.get(abstractClientPlayerEntity.getUuid()).timer.reset();
      if (!this.themeCardTargets.containsKey(abstractClientPlayerEntity.getUuid())) {
         this.themeCardTargets.put(abstractClientPlayerEntity.getUuid(), new TargetHudThemeCardElement.ThemeCardTargetRenderer(abstractClientPlayerEntity));
      } else {
         this.themeCardTargets.get(abstractClientPlayerEntity.getUuid()).abstractClientPlayerEntity = abstractClientPlayerEntity;
      }

      this.themeCardTargets.get(abstractClientPlayerEntity.getUuid()).timer.reset();
   }

   public void clearTrackedTargets() {
      this.simpleTargets.clear();
      this.outlinedTargets.clear();
      this.compactTargets.clear();
      this.themeBarTargets.clear();
      this.flatTargets.clear();
      this.percentTargets.clear();
      this.blockRateTargets.clear();
      this.imageTargets.clear();
      this.themeCardTargets.clear();
   }

   public TargetHUD() {
      super(Category.Render, "TargetHUD", "目标显示");
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.clearTrackedTargets();
   }

   public void up(Entity entity) {
      if (entity instanceof AbstractClientPlayerEntity abstractClientPlayerEntity) {
         this.up(abstractClientPlayerEntity);
      }
   }

   public static ZkmException up(ZkmException zkmException) {
      return zkmException;
   }

   public class TargetHudElement extends HudElement {
      public void renderBlockRateList(DrawContext drawContext, float f, float f2, float f3) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         ScissorStack instance2 = ScissorStack.instance;
         instance.beginFrame(74081765030516L, true, var6 -> this.layoutBlockRateTargets(instance2, f, f3, f2, instance, var6));
         drawContext.getMatrices().push();
         drawContext.enableScissor((int)(f - 5.0F * f3), (int)f2, WindowUtil.getScaledWidth(), WindowUtil.getScaledHeight());

         for (TargetHudLegacyElement.BlockRateTargetRenderer blockRateTargetRenderer : new ArrayList<>(TargetHUD.this.blockRateTargets.values())) {
            if (TargetHUD.this.multipleTargets.getValue() || blockRateTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               blockRateTargetRenderer.drawHead(drawContext, f3, f, f2);
            }
         }

         drawContext.disableScissor();
         drawContext.getMatrices().pop();
      }

      public void layoutPercentTargets(float f, float f2, float f3, long l) {
         float f4 = 0.0F;
         ArrayList arrayList = new ArrayList<>(TargetHUD.this.percentTargets.values());

         for (int i = 0; i < arrayList.size(); i++) {
            PercentTargetHudElement.PercentTargetRenderer percentTargetRenderer = (PercentTargetHudElement.PercentTargetRenderer)arrayList.get(i);
            if (percentTargetRenderer.timer.hasElapsed(10000.0)) {
               arrayList.remove(i);
               i--;
            } else if (TargetHUD.this.multipleTargets.getValue() || percentTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               if (percentTargetRenderer.timer.hasElapsed(1000.0)) {
                  percentTargetRenderer.offsetAnimation.setTarget(-88.0F * f);
               } else {
                  percentTargetRenderer.offsetAnimation.setTarget(f4);
                  f4 += 100.0F * f;
               }

               percentTargetRenderer.render(l, f, f2, f3);
            }
         }
      }

      public void renderThemeList(DrawContext drawContext, float f, float f2, float f3) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var4x -> this.layoutThemeTargets(f3, f, f2, var4x));
         drawContext.getMatrices().push();
         drawContext.enableScissor((int)f, (int)f2, WindowUtil.getScaledWidth(), WindowUtil.getScaledHeight());

         for (TargetHudBarTextElement.BarTextTargetRenderer barTextTargetRenderer : new ArrayList<>(TargetHUD.this.themeBarTargets.values())) {
            if (TargetHUD.this.multipleTargets.getValue() || barTextTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               barTextTargetRenderer.drawHead(drawContext, f3, f, f2);
            }
         }

         drawContext.disableScissor();
         drawContext.getMatrices().pop();
      }

      public void renderImageList(DrawContext drawContext, float f, float f2, float f3) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         ScissorStack instance2 = ScissorStack.instance;
         NoRender.getConfigurables();
         instance.beginFrame(74081765030516L, true, var5 -> this.layoutImageTargets(instance2, f, f2, f3, var5));
         drawContext.getMatrices().push();
         drawContext.enableScissor((int)(f * f3), (int)f2, WindowUtil.getScaledWidth(), WindowUtil.getScaledHeight());

         for (TargetHudImageElement.ImageTargetRenderer imageTargetRenderer : new ArrayList<>(TargetHUD.this.imageTargets.values())) {
            if (TargetHUD.this.multipleTargets.getValue() || imageTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               imageTargetRenderer.renderHead(f3, f, f2);
            }
         }

         drawContext.disableScissor();
         drawContext.getMatrices().pop();
      }

      TargetHudElement(float f, float f2, int n, float f3) {
         super(f, f2, n, f3);
      }

      @Override
      public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
         String currentValue = TargetHUD.this.mode.getCurrentValue();
         switch (currentValue) {
            case "Vanilla":
               this.renderSimpleList(drawContext, f, f2, f3);
               break;
            case "Retro":
               this.renderImageList(drawContext, f, f2, f3);
               break;
            case "ModernVanilla":
               this.renderOutlinedList(drawContext, f, f2, f3);
               break;
            case "Old":
               this.renderCompactList(f, f2, f3);
               break;
            case "Plus":
               this.renderThemeList(drawContext, f, f2, f3);
               break;
            case "Myau":
               this.renderFlatList(drawContext, f, f2, f3);
               break;
            case "New":
               this.renderPercentList(f, f2, f3);
               break;
            case "Southside":
               this.renderBlockRateList(drawContext, f, f2, f3);
               break;
            case "Simple":
               this.renderThemeCardList(drawContext, f, f2, f3);
               break;
            default:
               this.renderBlockRateList(drawContext, f, f2, f3);
         }
      }

      @Override
      public float getContentHeight(float f, boolean flag) {
         String currentValue = TargetHUD.this.mode.getCurrentValue();

         return switch (currentValue) {
            case "Vanilla" -> 52.5F * f;
            case "Retro" -> 62.5F * f;
            case "ModernVanilla", "Old", "Plus", "Myau" -> 40.0F * f;
            case "Simple" -> 44.0F * f;
            case "New" -> 88.0F * f;
            case "Southside" -> 42.0F * f;
            default -> 42.0F * f;
         };
      }

      public void renderFlatList(DrawContext drawContext, float f, float f2, float f3) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         NoRender.getConfigurables();
         instance.beginFrame(74081765030516L, true, var4x -> this.layoutFlatTargets(f3, f, f2, var4x));
         drawContext.getMatrices().push();
         drawContext.enableScissor((int)f, (int)f2, WindowUtil.getScaledWidth(), WindowUtil.getScaledHeight());

         for (TargetHudFlatElement.FlatTargetRenderer flatTargetRenderer : new ArrayList<>(TargetHUD.this.flatTargets.values())) {
            if (TargetHUD.this.multipleTargets.getValue() || flatTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               flatTargetRenderer.drawHead(drawContext, f3, f, f2);
            }
         }

         drawContext.disableScissor();
         drawContext.getMatrices().pop();
      }

      public void layoutSimpleTargets(ScissorStack scissorStack, float f, float f2, float f3, long l) {
         NoRender.getConfigurables();
         Rect rect = scissorStack.pushScissor(l, f - 5.0F, 123779087867067L, f2, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight());
         float f4 = 0.0F;
         ArrayList arrayList = new ArrayList<>(TargetHUD.this.simpleTargets.values());

         for (int i = 0; i < arrayList.size(); i++) {
            TargetHudListElement.TargetHudEntry targetHudEntry = (TargetHudListElement.TargetHudEntry)arrayList.get(i);
            if (targetHudEntry.lifeTimer.hasElapsed(10000.0)) {
               arrayList.remove(i);
               i--;
            } else if (TargetHUD.this.multipleTargets.getValue() || targetHudEntry.abstractClientPlayerEntity == KillAura.entity) {
               if (targetHudEntry.lifeTimer.hasElapsed(1000.0)) {
                  targetHudEntry.slideOffset.setTarget(-50.0F * f3);
               } else {
                  targetHudEntry.slideOffset.setTarget(f4);
                  f4 += 57.5F * f3;
               }

               targetHudEntry.drawPanel(l, f3, f, f2);
            }
         }

         scissorStack.removeScissor(l, rect);
      }

      public void renderCompactList(float f, float f2, float f3) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var4 -> this.layoutCompactTargets(f3, f, f2, var4));
      }

      public void renderOutlinedList(DrawContext drawContext, float f, float f2, float f3) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         NoRender.getConfigurables();
         instance.beginFrame(74081765030516L, true, var4x -> this.layoutOutlinedTargets(f3, f, f2, var4x));
         drawContext.getMatrices().push();
         drawContext.enableScissor((int)f, (int)f2, WindowUtil.getScaledWidth(), WindowUtil.getScaledHeight());

         for (TargetHudWideElement.OutlinedTargetRenderer outlinedTargetRenderer : new ArrayList<>(TargetHUD.this.outlinedTargets.values())) {
            if (TargetHUD.this.multipleTargets.getValue() || outlinedTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               outlinedTargetRenderer.drawHead(drawContext, f3, f, f2);
            }
         }

         drawContext.disableScissor();
         drawContext.getMatrices().pop();
      }

      public void layoutFlatTargets(float f, float f2, float f3, long l) {
         float f4 = 0.0F;
         ArrayList arrayList = new ArrayList<>(TargetHUD.this.flatTargets.values());

         for (int i = 0; i < arrayList.size(); i++) {
            TargetHudFlatElement.FlatTargetRenderer flatTargetRenderer = (TargetHudFlatElement.FlatTargetRenderer)arrayList.get(i);
            if (flatTargetRenderer.timer.hasElapsed(10000.0)) {
               arrayList.remove(i);
               i--;
            } else if (TargetHUD.this.multipleTargets.getValue() || flatTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               if (flatTargetRenderer.timer.hasElapsed(1000.0)) {
                  flatTargetRenderer.offsetAnimation.setTarget(-50.0F * f);
               } else {
                  flatTargetRenderer.offsetAnimation.setTarget(f4);
                  f4 += 50.0F * f;
               }

               flatTargetRenderer.render(l, f, f2, f3);
            }
         }
      }

      public void layoutBlockRateTargets(ScissorStack scissorStack, float f, float f2, float f3, NanoVGRenderer nanoVGRenderer, long l) {
         NoRender.getConfigurables();
         Rect rect = scissorStack.pushScissor(
            l, f - 5.0F * f2, 123779087867067L, f3, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight()
         );
         float f4 = 0.0F;
         float f5 = -50.0F * f2;
         ArrayList arrayList = new ArrayList<>(TargetHUD.this.blockRateTargets.values());

         for (int i = 0; i < arrayList.size(); i++) {
            TargetHudLegacyElement.BlockRateTargetRenderer blockRateTargetRenderer = (TargetHudLegacyElement.BlockRateTargetRenderer)arrayList.get(i);
            if (blockRateTargetRenderer.timer.hasElapsed(10000.0)) {
               arrayList.remove(i);
               i--;
            } else if (TargetHUD.this.multipleTargets.getValue() || blockRateTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               if (blockRateTargetRenderer.timer.hasElapsed(1000.0)) {
                  blockRateTargetRenderer.offsetAnimation.setTarget(-50.0F * f2);
               } else {
                  blockRateTargetRenderer.offsetAnimation.setTarget(f4);
                  f4 += 50.0F * f2;
               }

               if (blockRateTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
                  f5 = blockRateTargetRenderer.offsetAnimation.getValue();
               }

               blockRateTargetRenderer.render(l, f2, f, f3);
            }
         }

         TargetHUD.this.targetHudOffsetAnimation.setTarget(f5);
         if (TargetHUD.this.targetHudOffsetAnimation.getValue() > -50.0F * f2) {
            float f6 = f - 5.0F * f2;
            float f7 = f3 + TargetHUD.this.targetHudOffsetAnimation.getValue() + 4.0F * f2;
            float f8 = Math.max(6.0F * f2, 42.0F * f2 - 8.0F * f2);
            nanoVGRenderer.drawRoundedRect(l, f6, f7, 2.0F * f2, 51467338689617L, f8, Color.WHITE.getRGB(), 1.0F * f2);
         }

         scissorStack.removeScissor(l, rect);
      }

      public void layoutCompactTargets(float f, float f2, float f3, long l) {
         float f4 = 0.0F;
         ArrayList arrayList = new ArrayList<>(TargetHUD.this.compactTargets.values());

         for (int i = 0; i < arrayList.size(); i++) {
            TargetHudCompactElement.CompactTargetRenderer compactTargetRenderer = (TargetHudCompactElement.CompactTargetRenderer)arrayList.get(i);
            if (compactTargetRenderer.timer.hasElapsed(10000.0)) {
               arrayList.remove(i);
               i--;
            } else if (TargetHUD.this.multipleTargets.getValue() || compactTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               if (compactTargetRenderer.timer.hasElapsed(1000.0)) {
                  compactTargetRenderer.offsetAnimation.setTarget(-50.0F * f);
               } else {
                  compactTargetRenderer.offsetAnimation.setTarget(f4);
                  f4 += 50.0F * f;
               }

               compactTargetRenderer.render(l, f, f2, f3);
            }
         }
      }

      public void layoutImageTargets(ScissorStack scissorStack, float f, float f2, float f3, long l) {
         NoRender.getConfigurables();
         Rect rect = scissorStack.pushScissor(l, f - 5.0F, 123779087867067L, f2, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight());
         float f4 = 0.0F;
         ArrayList arrayList = new ArrayList<>(TargetHUD.this.imageTargets.values());

         for (int i = 0; i < arrayList.size(); i++) {
            TargetHudImageElement.ImageTargetRenderer imageTargetRenderer = (TargetHudImageElement.ImageTargetRenderer)arrayList.get(i);
            if (imageTargetRenderer.timer.hasElapsed(10000.0)) {
               arrayList.remove(i);
               i--;
            } else if (TargetHUD.this.multipleTargets.getValue() || imageTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               if (imageTargetRenderer.timer.hasElapsed(1000.0)) {
                  imageTargetRenderer.offsetAnimation.setTarget(-50.0F * f3);
               } else {
                  imageTargetRenderer.offsetAnimation.setTarget(f4);
                  f4 += 67.5F * f3;
               }

               imageTargetRenderer.render(l, f3, f, f2);
            }
         }

         scissorStack.removeScissor(l, rect);
      }

      public void layoutOutlinedTargets(float f, float f2, float f3, long l) {
         float f4 = 0.0F;
         ArrayList arrayList = new ArrayList<>(TargetHUD.this.outlinedTargets.values());

         for (int i = 0; i < arrayList.size(); i++) {
            TargetHudWideElement.OutlinedTargetRenderer outlinedTargetRenderer = (TargetHudWideElement.OutlinedTargetRenderer)arrayList.get(i);
            if (outlinedTargetRenderer.timer.hasElapsed(10000.0)) {
               arrayList.remove(i);
               i--;
            } else if (TargetHUD.this.multipleTargets.getValue() || outlinedTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               if (outlinedTargetRenderer.timer.hasElapsed(1000.0)) {
                  outlinedTargetRenderer.offsetAnimation.setTarget(-50.0F * f);
               } else {
                  outlinedTargetRenderer.offsetAnimation.setTarget(f4);
                  f4 += 50.0F * f;
               }

               outlinedTargetRenderer.render(l, f, f2, f3);
            }
         }
      }

      public void renderPercentList(float f, float f2, float f3) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var4 -> this.layoutPercentTargets(f3, f, f2, var4));
      }

      @Override
      public float getContentWidth(float f, boolean flag) {
         String currentValue = TargetHUD.this.mode.getCurrentValue();

         return switch (currentValue) {
            case "Vanilla", "Retro" -> 197.5F * f;
            case "ModernVanilla", "Myau" -> 160.0F * f;
            case "Simple" -> 170.0F * f;
            case "Old", "Plus" -> 200.0F * f;
            case "New" -> 280.0F * f;
            case "Southside" -> 120.0F * f;
            default -> 120.0F * f;
         };
      }

      public void layoutThemeTargets(float f, float f2, float f3, long l) {
         float f4 = 0.0F;
         ArrayList arrayList = new ArrayList<>(TargetHUD.this.themeBarTargets.values());

         for (int i = 0; i < arrayList.size(); i++) {
            TargetHudBarTextElement.BarTextTargetRenderer barTextTargetRenderer = (TargetHudBarTextElement.BarTextTargetRenderer)arrayList.get(i);
            if (barTextTargetRenderer.timer.hasElapsed(10000.0)) {
               arrayList.remove(i);
               i--;
            } else if (TargetHUD.this.multipleTargets.getValue() || barTextTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               if (barTextTargetRenderer.timer.hasElapsed(1000.0)) {
                  barTextTargetRenderer.offsetAnimation.setTarget(-50.0F * f);
               } else {
                  barTextTargetRenderer.offsetAnimation.setTarget(f4);
                  f4 += 50.0F * f;
               }

               barTextTargetRenderer.render(l, f, f2, f3);
            }
         }
      }

      public void renderSimpleList(DrawContext drawContext, float f, float f2, float f3) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         ScissorStack instance2 = ScissorStack.instance;
         instance.beginFrame(74081765030516L, true, var5 -> this.layoutSimpleTargets(instance2, f, f2, f3, var5));
         drawContext.getMatrices().push();
         drawContext.enableScissor((int)(f - 5.0F * f3), (int)f2, WindowUtil.getScaledWidth(), WindowUtil.getScaledHeight());

         for (TargetHudListElement.TargetHudEntry targetHudEntry : new ArrayList<>(TargetHUD.this.simpleTargets.values())) {
            if (TargetHUD.this.multipleTargets.getValue() || targetHudEntry.abstractClientPlayerEntity == KillAura.entity) {
               targetHudEntry.renderEntry(f3, f, f2);
            }
         }

         drawContext.disableScissor();
         drawContext.getMatrices().pop();
      }

      public void renderThemeCardList(DrawContext drawContext, float f, float f2, float f3) {
         NoRender.getConfigurables();
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var4x -> this.layoutThemeCardTargets(f3, f, f2, var4x));
         drawContext.getMatrices().push();
         drawContext.enableScissor((int)f, (int)f2, (int)(f + 170.0F * f3), (int)(f2 + 999.0F));

         for (TargetHudThemeCardElement.ThemeCardTargetRenderer themeCardTargetRenderer : new ArrayList<>(TargetHUD.this.themeCardTargets.values())) {
            if (TargetHUD.this.multipleTargets.getValue() || themeCardTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               themeCardTargetRenderer.drawHead(drawContext, f3, f, f2);
            }
         }

         drawContext.disableScissor();
         drawContext.getMatrices().pop();
      }

      public void layoutThemeCardTargets(float f, float f2, float f3, long l) {
         float f4 = 0.0F;
         ArrayList arrayList = new ArrayList<>(TargetHUD.this.themeCardTargets.values());

         for (int i = 0; i < arrayList.size(); i++) {
            TargetHudThemeCardElement.ThemeCardTargetRenderer themeCardTargetRenderer = (TargetHudThemeCardElement.ThemeCardTargetRenderer)arrayList.get(i);
            if (themeCardTargetRenderer.timer.hasElapsed(10000.0)) {
               arrayList.remove(i);
               i--;
            } else if (TargetHUD.this.multipleTargets.getValue() || themeCardTargetRenderer.abstractClientPlayerEntity == KillAura.entity) {
               if (themeCardTargetRenderer.timer.hasElapsed(1000.0)) {
                  themeCardTargetRenderer.offsetAnimation.setTarget(-50.0F * f);
               } else {
                  themeCardTargetRenderer.offsetAnimation.setTarget(f4);
                  f4 += 48.0F * f;
               }

               themeCardTargetRenderer.render(l, f, f2, f3);
            }
         }
      }
   }
}
