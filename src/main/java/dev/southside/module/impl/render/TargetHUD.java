package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.HUD;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.hud.Hud;
import cc.polyfrost.oneconfig.hud.Position;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.libs.universal.UResolution;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.gui.animation.AnimatedFloat;
import dev.southside.gui.hud.targethud.ModernVanillaTargetRenderer;
import dev.southside.gui.hud.targethud.MyauTargetRenderer;
import dev.southside.gui.hud.targethud.NewTargetRenderer;
import dev.southside.gui.hud.targethud.OldTargetRenderer;
import dev.southside.gui.hud.targethud.PlusTargetRenderer;
import dev.southside.gui.hud.targethud.RetroTargetRenderer;
import dev.southside.gui.hud.targethud.SimpleTargetRenderer;
import dev.southside.gui.hud.targethud.SouthsideTargetRenderer;
import dev.southside.gui.hud.targethud.VanillaTargetRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.misc.TimerUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;

public class TargetHUD extends Module {
   public final Dropdown mode = new Dropdown(
      "Mode", "Vanilla", "Vanilla", "Retro", "ModernVanilla", "Old", "Plus", "Myau", "New", "Southside", "Simple"
   );
   public final Switch multipleTargets = new Switch("Multiple Targets", true);
   public final HUD targetHUD = new HUD(
      "Target HUD", new TargetHudElement(100.0F, 0.0F, Position.AnchorPosition.MIDDLE_CENTER.ordinal(), 1.0F)
   );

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
      if (!(entity instanceof AbstractClientPlayer player)) {
         return;
      }
      UUID id = player.getUUID();
      TrackedTarget target = targets.computeIfAbsent(id, ignored -> new TrackedTarget(player));
      target.refresh(player);
   }

   private List<TrackedTarget> visibleTargets() {
      targets.values().removeIf(target -> target.lastUpdate.hasElapsed(10_000.0));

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
      VANILLA(VanillaTargetRenderer.WIDTH, VanillaTargetRenderer.HEIGHT,
         VanillaTargetRenderer.HEIGHT + 5.0F, VanillaTargetRenderer.HEIGHT),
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
      private AbstractClientPlayer player;
      private final TimerUtil lastUpdate = new TimerUtil();
      private final VanillaTargetRenderer vanilla;
      private final RetroTargetRenderer retro;
      private final ModernVanillaTargetRenderer modernVanilla;
      private final OldTargetRenderer old;
      private final PlusTargetRenderer plus;
      private final MyauTargetRenderer myau;
      private final NewTargetRenderer newStyle;
      private final SouthsideTargetRenderer southside;
      private final SimpleTargetRenderer simple;

      private TrackedTarget(AbstractClientPlayer player) {
         vanilla = new VanillaTargetRenderer(player);
         retro = new RetroTargetRenderer(player);
         modernVanilla = new ModernVanillaTargetRenderer(player);
         old = new OldTargetRenderer(player);
         plus = new PlusTargetRenderer(player);
         myau = new MyauTargetRenderer(player);
         newStyle = new NewTargetRenderer(player);
         southside = new SouthsideTargetRenderer(player);
         simple = new SimpleTargetRenderer(player);
      }

      private void refresh(AbstractClientPlayer player) {
         this.player = player;
         vanilla.player = player;
         retro.player = player;
         modernVanilla.player = player;
         old.player = player;
         plus.player = player;
         myau.player = player;
         newStyle.player = player;
         southside.player = player;
         simple.player = player;
         lastUpdate.reset();
      }

      private AnimatedFloat offset(Style style) {
         return switch (style) {
            case VANILLA -> vanilla.slideOffset;
            case RETRO -> retro.offsetAnimation;
            case MODERN_VANILLA -> modernVanilla.offsetAnimation;
            case OLD -> old.offsetAnimation;
            case PLUS -> plus.offsetAnimation;
            case MYAU -> myau.offsetAnimation;
            case NEW -> newStyle.offsetAnimation;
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
            case NEW -> newStyle.render(vg, scale, x, y);
            case SOUTHSIDE -> southside.render(vg, scale, x, y);
            case SIMPLE -> simple.render(vg, scale, x, y);
         }
      }

      private void drawHead(Style style, GuiGraphics context, float scale, float x, float y) {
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

   private final class TargetHudElement extends Hud {
      private TargetHudElement(float x, float y, int anchor, float scale) {
         super(x, y, anchor, scale);
      }

      @Override
      public void draw(GuiGraphics context, UMatrixStack matrices,
                                float x, float y, float scale, boolean editing) {
         Style style = selectedStyle();
         List<TrackedTarget> visible = visibleTargets();
         NanoVGHelper.INSTANCE.setupAndDraw(true, vg -> drawPanels(vg, visible, style, x, y, scale));
         if (style.hasHeadPass()) {
            drawHeads(context, visible, style, x, y, scale);
         }
      }

      private void drawPanels(long vg, List<TrackedTarget> visible, Style style,
                              float x, float y, float scale) {
         ScissorHelper scissors = ScissorHelper.INSTANCE;
         Scissor previous = style.clipsPanels()
            ? scissors.scissor(vg, x - 5.0F * scale, y, UResolution.getScaledWidth(), UResolution.getScaledHeight())
            : null;
         try {
            float nextOffset = 0.0F;
            float selectedOffset = -50.0F * scale;
            for (TrackedTarget target : visible) {
               AnimatedFloat offset = target.offset(style);
               if (target.lastUpdate.hasElapsed(1000.0)) {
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

      private void drawHeads(GuiGraphics context, List<TrackedTarget> visible, Style style,
                             float x, float y, float scale) {
         float left = style.clipsPanels() ? x - 5.0F * scale : x;
         int right = style == Style.SIMPLE ? (int) (x + style.width * scale) : UResolution.getScaledWidth();
         int bottom = style == Style.SIMPLE ? (int) (y + 999.0F) : UResolution.getScaledHeight();
         context.pose().pushMatrix();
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
            context.pose().popMatrix();
         }
      }

      @Override
      public float getWidth(float scale, boolean editing) {
         return selectedStyle().width * scale;
      }

      @Override
      public float getHeight(float scale, boolean editing) {
         return selectedStyle().height * scale;
      }
   }
}
