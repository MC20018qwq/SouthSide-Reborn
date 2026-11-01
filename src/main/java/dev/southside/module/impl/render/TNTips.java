package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.Stage;
import dev.southside.event.events.Render2DEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.render.WorldToScreen;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class TNTips extends Module {
   private static final int WARNING_DURATION_TICKS = 40;
   public final Switch tntWarning = new Switch("TNT Warning", true);
   public final Slider warningRange = new Slider("Warning Range", 30.0F, 1.0F, 10.0F, 1.0F);
   public final Switch warningSound = new Switch("Warning Sound", true);
   public final Switch tntCountdown = new Switch("TNT Countdown", true);
   public final Slider countdownScale = new Slider("Countdown Scale", 1.5F, 0.5F, 5.0F, 0.1F);
   private int warningTicks;
   private final Set<Integer> warnedTntIds = new HashSet<>();

   public TNTips() {
      super(Category.Render, "TNTips", "TNT warning & countdown");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      addOptionDependsOnOption(warningRange.getLabel(), tntWarning.getLabel());
      addOptionDependsOnOption(warningSound.getLabel(), tntWarning.getLabel());
      addOptionDependsOnOption(countdownScale.getLabel(), tntCountdown.getLabel());
   }

   @Override
   public void onEnable() {
      resetWarnings();
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      resetWarnings();
   }

   private void resetWarnings() {
      warningTicks = 0;
      warnedTntIds.clear();
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (event.getState() != Stage.PRE || mc.world == null || mc.player == null) {
         return;
      }
      if (warningTicks > 0) {
         warningTicks--;
      }
      if (!tntWarning.getValue()) {
         return;
      }
      double range = warningRange.getValue().doubleValue();
      warnedTntIds.removeIf(id -> mc.world.getEntityById(id) == null);
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof TntEntity && mc.player.squaredDistanceTo(entity) <= range * range
            && warnedTntIds.add(entity.getId())) {
            warningTicks = WARNING_DURATION_TICKS;
            if (warningSound.getValue()) {
               mc.player.playSound(SoundEvents.BLOCK_BELL_USE, 1.0F, 1.0F);
            }
         }
      }
   }

   @EventHandler
   public void onRender(Render2DEvent event) {
      if (mc.world == null || mc.player == null) {
         return;
      }
      DrawContext context = event.getDrawContext();
      if (tntWarning.getValue() && warningTicks > 0) {
         drawWarning(context);
      }
      if (tntCountdown.getValue()) {
         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof TntEntity tnt) {
               drawCountdown(context, event.getTickDelta(), tnt);
            }
         }
      }
   }

   private void drawCountdown(DrawContext context, float tickDelta, TntEntity tnt) {
      Vec3d position = tnt.getLerpedPos(tickDelta).add(0.0, tnt.getHeight() + 0.5, 0.0);
      Vec2f screen = WorldToScreen.getBoxScreenCenter(position.x, position.y, position.z, 0.0, 0.0);
      if (screen == null) {
         return;
      }
      float seconds = tnt.getFuse() / 20.0F;
      String text = String.format("%.1fs", seconds);
      int color = seconds > 2.0F ? 0xFF55FF55 : seconds > 1.0F ? 0xFFFFFF55 : 0xFFFF5555;
      MatrixStack matrices = context.getMatrices();
      matrices.push();
      try {
         matrices.translate(screen.x, screen.y, 0.0F);
         float scale = countdownScale.getValue().floatValue();
         matrices.scale(scale, scale, 1.0F);
         int width = mc.textRenderer.getWidth(text);
         int left = -width / 2;
         context.fill(left - 3, -11, left + width + 3, 2, 0x80000000);
         context.drawText(mc.textRenderer, text, left, -9, color, true);
      } finally {
         matrices.pop();
      }
   }

   private void drawWarning(DrawContext context) {
      String text = "TNT is coming!!!";
      int alpha = (int)(Math.min(1.0F, warningTicks / 10.0F) * 255.0F);
      MatrixStack matrices = context.getMatrices();
      matrices.push();
      try {
         matrices.translate(mc.getWindow().getScaledWidth() / 2.0F, mc.getWindow().getScaledHeight() / 4.0F, 0.0F);
         matrices.scale(4.0F, 4.0F, 1.0F);
         int left = -mc.textRenderer.getWidth(text) / 2;
         int top = -9 / 2;
         context.drawText(mc.textRenderer, text, left + 1, top + 1, alpha << 24 | 0x3F1515, false);
         context.drawText(mc.textRenderer, text, left, top, alpha << 24 | 0xFF5555, false);
      } finally {
         matrices.pop();
      }
   }
}
