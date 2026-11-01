package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.HUD;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.hud.HudElement;
import dev.southside.hud.HudPosition;
import dev.southside.hud.TargetHudBarTextElement.BarTextTargetRenderer;
import dev.southside.hud.TargetHudCompactElement.CompactTargetRenderer;
import dev.southside.hud.TargetHudFlatElement.FlatTargetRenderer;
import dev.southside.hud.TargetHudImageElement.ImageTargetRenderer;
import dev.southside.hud.TargetHudLegacyElement.BlockRateTargetRenderer;
import dev.southside.hud.TargetHudListElement.TargetHudEntry;
import dev.southside.hud.TargetHudThemeCardElement.ThemeCardTargetRenderer;
import dev.southside.hud.TargetHudWideElement.OutlinedTargetRenderer;
import dev.southside.hud.targethud.PercentTargetHudElement.PercentTargetRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.WindowUtil;
import dev.southside.utils.render.MatrixStackWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;

public class TargetHUD extends Module {
   public final Dropdown mode = new Dropdown(
      "Mode", "Vanilla", "Vanilla", "Retro", "ModernVanilla", "Old", "Plus", "Myau", "New", "Southside", "Simple"
   );
   public final Switch multipleTargets = new Switch("Multiple Targets", true);
   public final HUD targetHUD = new HUD(
      "Target HUD", new TargetHudElement(100.0F, 0.0F, HudPosition.ScreenAnchor.MIDDLE_CENTER.ordinal(), 1.0F)
   );
   public final Map<UUID, TargetHudEntry> simpleTargets = new HashMap<>();

   private final Map<UUID, TrackedTarget> targets = new HashMap<>();
   private final AnimatedFloat selectionOffset = new AnimatedFloat(4.0F, 0.0F);

   public TargetHUD() {
      super(Category.Render, "TargetHUD", "目标显示");
   }

   @EventHandler
   public void onAttackEntity(AttackEntityEvent event) {
      trackTarget(event.entity);
   }

   @EventHandler(priority = -350234)
   public void onUpdate(RotationEvent event) {
      if (KillAura.targetList.isEmpty()) {
         clearTrackedTargets();
      }
      if (multipleTargets.getValue()) {
         KillAura.targetList.forEach(this::trackTarget);
      } else {
         trackTarget(KillAura.target);
      }
   }

   private void trackTarget(Entity entity) {
      if (!(entity instanceof AbstractClientPlayerEntity player)) {
         return;
      }
      UUID id = player.getUuid();
      TrackedTarget target = targets.computeIfAbsent(id, ignored -> new TrackedTarget(player));
      target.refresh(player);
      simpleTargets.put(id, target.vanilla);
   }

   private List<TrackedTarget> visibleTargets() {
      targets.entrySet().removeIf(entry -> {
         if (!entry.getValue().vanilla.lifeTimer.hasElapsed(10_000.0)) {
            return false;
         }
         simpleTargets.remove(entry.getKey());
         return true;
      });

      List<TrackedTarget> visible = new ArrayList<>();
      for (TrackedTarget target : targets.values()) {
         if (multipleTargets.getValue() || target.player == KillAura.target) {
            visible.add(target);
         }
      }
      return visible;
   }

   private void clearTrackedTargets() {
      targets.clear();
      simpleTargets.clear();
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      clearTrackedTargets();
   }

   @Override
   public void onDisable() {
      clearTrackedTargets();
      super.onDisable();
   }

   private Style selectedStyle() {
      return switch (mode.getCurrentValue()) {
         case "Vanilla" -> Style.VANILLA;
         case "Retro" -> Style.RETRO;
         case "ModernVanilla" -> Style.MODERN_VANILLA;
         case "Old" -> Style.OLD;
         case "Plus" -> Style.PLUS;
         case "Myau" -> Style.MYAU;
         case "New" -> Style.NEW;
         case "Simple" -> Style.SIMPLE;
         default -> Style.SOUTHSIDE;
      };
   }

   private enum Style {
      VANILLA(197.5F, 52.5F, 57.5F, 50.0F),
      RETRO(197.5F, 62.5F, 67.5F, 50.0F),
      MODERN_VANILLA(160.0F, 40.0F, 50.0F, 50.0F),
      OLD(200.0F, 40.0F, 50.0F, 50.0F),
      PLUS(200.0F, 40.0F, 50.0F, 50.0F),
      MYAU(160.0F, 40.0F, 50.0F, 50.0F),
      NEW(280.0F, 88.0F, 100.0F, 88.0F),
      SOUTHSIDE(120.0F, 42.0F, 50.0F, 50.0F),
      SIMPLE(170.0F, 44.0F, 48.0F, 50.0F);

      private final float width;
      private final float height;
      private final float rowSpacing;
      private final float exitDistance;

      Style(float width, float height, float rowSpacing, float exitDistance) {
         this.width = width;
         this.height = height;
         this.rowSpacing = rowSpacing;
         this.exitDistance = exitDistance;
      }

      private boolean clipsPanels() {
         return this == VANILLA || this == RETRO || this == SOUTHSIDE;
      }

      private boolean hasHeadPass() {
         return this != OLD && this != NEW;
      }
   }

   private static final class TrackedTarget {
      private AbstractClientPlayerEntity player;
      private final TargetHudEntry vanilla;
      private final ImageTargetRenderer retro;
      private final OutlinedTargetRenderer modernVanilla;
      private final CompactTargetRenderer old;
      private final BarTextTargetRenderer plus;
      private final FlatTargetRenderer myau;
      private final PercentTargetRenderer percent;
      private final BlockRateTargetRenderer southside;
      private final ThemeCardTargetRenderer simple;

      private TrackedTarget(AbstractClientPlayerEntity player) {
         vanilla = new TargetHudEntry(player);
         retro = new ImageTargetRenderer(player);
         modernVanilla = new OutlinedTargetRenderer(player);
         old = new CompactTargetRenderer(player);
         plus = new BarTextTargetRenderer(player);
         myau = new FlatTargetRenderer(player);
         percent = new PercentTargetRenderer(player);
         southside = new BlockRateTargetRenderer(player);
         simple = new ThemeCardTargetRenderer(player);
      }

      private void refresh(AbstractClientPlayerEntity player) {
         this.player = player;
         vanilla.abstractClientPlayerEntity = player;
         retro.abstractClientPlayerEntity = player;
         modernVanilla.abstractClientPlayerEntity = player;
         old.abstractClientPlayerEntity = player;
         plus.abstractClientPlayerEntity = player;
         myau.abstractClientPlayerEntity = player;
         percent.abstractClientPlayerEntity = player;
         southside.abstractClientPlayerEntity = player;
         simple.abstractClientPlayerEntity = player;
         vanilla.lifeTimer.reset();
         retro.timer.reset();
         modernVanilla.timer.reset();
         old.timer.reset();
         plus.timer.reset();
         myau.timer.reset();
         percent.timer.reset();
         southside.timer.reset();
         simple.timer.reset();
      }

      private AnimatedFloat offset(Style style) {
         return switch (style) {
            case VANILLA -> vanilla.slideOffset;
            case RETRO -> retro.offsetAnimation;
            case MODERN_VANILLA -> modernVanilla.offsetAnimation;
            case OLD -> old.offsetAnimation;
            case PLUS -> plus.offsetAnimation;
            case MYAU -> myau.offsetAnimation;
            case NEW -> percent.offsetAnimation;
            case SOUTHSIDE -> southside.offsetAnimation;
            case SIMPLE -> simple.offsetAnimation;
         };
      }

      private void drawPanel(Style style, long vg, float scale, float x, float y) {
         switch (style) {
            case VANILLA -> vanilla.drawPanel(vg, scale, x, y);
            case RETRO -> retro.render(vg, scale, x, y);
            case MODERN_VANILLA -> modernVanilla.render(vg, scale, x, y);
            case OLD -> old.render(vg, scale, x, y);
            case PLUS -> plus.render(vg, scale, x, y);
            case MYAU -> myau.render(vg, scale, x, y);
            case NEW -> percent.render(vg, scale, x, y);
            case SOUTHSIDE -> southside.render(vg, scale, x, y);
            case SIMPLE -> simple.render(vg, scale, x, y);
         }
      }

      private void drawHead(Style style, DrawContext context, float scale, float x, float y) {
         switch (style) {
            case VANILLA -> vanilla.renderEntry(scale, x, y);
            case RETRO -> retro.renderHead(scale, x, y);
            case MODERN_VANILLA -> modernVanilla.drawHead(context, scale, x, y);
            case PLUS -> plus.drawHead(context, scale, x, y);
            case MYAU -> myau.drawHead(context, scale, x, y);
            case SOUTHSIDE -> southside.drawHead(context, scale, x, y);
            case SIMPLE -> simple.drawHead(context, scale, x, y);
            case OLD, NEW -> { }
         }
      }
   }

   private final class TargetHudElement extends HudElement {
      private TargetHudElement(float x, float y, int anchor, float scale) {
         super(x, y, anchor, scale);
      }

      @Override
      public void renderContent(DrawContext context, MatrixStackWrapper matrices,
                                float x, float y, float scale, boolean editing) {
         Style style = selectedStyle();
         List<TrackedTarget> visible = visibleTargets();
         NanoVGHelper.INSTANCE.beginFrame(true, vg -> drawPanels(vg, visible, style, x, y, scale));
         if (style.hasHeadPass()) {
            drawHeads(context, visible, style, x, y, scale);
         }
      }

      private void drawPanels(long vg, List<TrackedTarget> visible, Style style,
                              float x, float y, float scale) {
         ScissorHelper scissors = ScissorHelper.INSTANCE;
         Scissor previous = style.clipsPanels()
            ? scissors.scissor(vg, x - 5.0F * scale, y, WindowUtil.getScaledWidth(), WindowUtil.getScaledHeight())
            : null;
         try {
            float nextOffset = 0.0F;
            float selectedOffset = -50.0F * scale;
            for (TrackedTarget target : visible) {
               AnimatedFloat offset = target.offset(style);
               if (target.vanilla.lifeTimer.hasElapsed(1000.0)) {
                  offset.setTarget(-style.exitDistance * scale);
               } else {
                  offset.setTarget(nextOffset);
                  nextOffset += style.rowSpacing * scale;
               }
               if (target.player == KillAura.target) {
                  selectedOffset = offset.getValue();
               }
               target.drawPanel(style, vg, scale, x, y);
            }
            if (style == Style.SOUTHSIDE) {
               selectionOffset.setTarget(selectedOffset);
               float offset = selectionOffset.getValue();
               if (offset > -50.0F * scale) {
                  NanoVGHelper.INSTANCE.drawRoundedRect(
                     vg, x - 5.0F * scale, y + offset + 4.0F * scale,
                     2.0F * scale, Math.max(6.0F * scale, 34.0F * scale), -1, scale
                  );
               }
            }
         } finally {
            if (style.clipsPanels()) {
               scissors.resetScissor(vg, previous);
            }
         }
      }

      private void drawHeads(DrawContext context, List<TrackedTarget> visible, Style style,
                             float x, float y, float scale) {
         float left = style.clipsPanels() ? x - 5.0F * scale : x;
         int right = style == Style.SIMPLE ? (int) (x + style.width * scale) : WindowUtil.getScaledWidth();
         int bottom = style == Style.SIMPLE ? (int) (y + 999.0F) : WindowUtil.getScaledHeight();
         context.getMatrices().push();
         try {
            context.enableScissor((int) left, (int) y, right, bottom);
            try {
               for (TrackedTarget target : visible) {
                  target.drawHead(style, context, scale, x, y);
               }
            } finally {
               context.disableScissor();
            }
         } finally {
            context.getMatrices().pop();
         }
      }

      @Override
      public float getContentWidth(float scale, boolean editing) {
         return selectedStyle().width * scale;
      }

      @Override
      public float getContentHeight(float scale, boolean editing) {
         return selectedStyle().height * scale;
      }
   }
}
