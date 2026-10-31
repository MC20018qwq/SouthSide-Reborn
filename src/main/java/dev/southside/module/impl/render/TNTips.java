package dev.southside.module.impl.render;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.render.WorldToScreen;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class TNTips extends Module {
   public final BooleanSetting TNTWarning = new BooleanSetting("TNT Warning", true);
   public final NumberSetting warningRange = new NumberSetting("Warning Range", 30.0F, 1.0F, 20288, 6821, 10986, 10.0F, 1.0F);
   public final BooleanSetting warningSound = new BooleanSetting("Warning Sound", true);
   public final BooleanSetting TNTCountdown = new BooleanSetting("TNT Countdown", true);
   public final NumberSetting countdownScale = new NumberSetting("Countdown Scale", 1.5F, 0.5F, 20288, 6821, 10986, 5.0F, 0.1F);
   public int warningTicks = 0;
   public static final int INT_VALUE = 40;
   public final Set<Integer> warnedTntIds = new HashSet<>();

   public void renderCountdowns(DrawContext drawContext, float f) {
      float f2 = this.countdownScale.getValue().floatValue();

      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         if (entity instanceof TntEntity) {
            TntEntity tntEntity = (TntEntity)entity;
            int fuse = tntEntity.getFuse();
            float f3 = (float)fuse / 20.0F;
            Vec3d vec3d = tntEntity.getLerpedPos(f).add(0.0, (double)tntEntity.getHeight() + 0.5, 0.0);
            double d = vec3d.x;
            double d2 = vec3d.y;
            double d3 = vec3d.z;
            Vec2f boxScreenCenter = WorldToScreen.getBoxScreenCenter(d, d2, d3, 0.0, 0.0);
            if (boxScreenCenter != null) {
               String str = String.format("%.1fs", f3);
               int n;
               if (f3 > 2.0F) {
                  n = -11141291;
               } else if (f3 > 1.0F) {
                  n = -171;
               } else {
                  n = -43691;
               }

               TextRenderer textRenderer = Module.minecraftClient.textRenderer;
               MatrixStack matrices = drawContext.getMatrices();
               matrices.push();
               matrices.translate(boxScreenCenter.x, boxScreenCenter.y, 0.0F);
               matrices.scale(f2, f2, 1.0F);
               int width = textRenderer.getWidth(str);
               int n2 = -width / 2;
               int n3 = n2 - 3;
               int n4 = n2 + width + 3;
               drawContext.fill(n3, -11, n4, 2, Integer.MIN_VALUE);
               drawContext.drawText(textRenderer, Text.literal(str), n2, -9, n, true);
               matrices.pop();
            }
         }
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         DrawContext drawContext = gameRendererRenderEvent.getDrawContext();
         if (this.TNTWarning.getValue() && this.warningTicks > 0) {
            this.renderWarningOverlay(drawContext);
         }

         if (this.TNTCountdown.getValue()) {
            this.renderCountdowns(drawContext, gameRendererRenderEvent.getTickDelta());
         }
      }
   }

   public static boolean isEntityGone(Integer integer) {
      boolean flag;
      if (Module.minecraftClient.world.getEntityById(integer) == null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void onEnable$k() {
      super.onEnable$k();
      this.warningTicks = 0;
      this.warnedTntIds.clear();
   }

   public void renderWarningOverlay(DrawContext drawContext) {
      TextRenderer textRenderer = Module.minecraftClient.textRenderer;
      int scaledWidth = Module.minecraftClient.getWindow().getScaledWidth();
      int scaledHeight = Module.minecraftClient.getWindow().getScaledHeight();
      String str = "TNT is coming!!!";
      float f = 4.0F;
      float f2;
      if (this.warningTicks > 10) {
         f2 = 1.0F;
      } else {
         f2 = (float)this.warningTicks / 10.0F;
      }

      int n = (int)(f2 * 255.0F);
      int n2 = n << 24 | 16733525;
      MatrixStack matrices = drawContext.getMatrices();
      matrices.push();
      float f3 = (float)scaledWidth / 2.0F;
      float f4 = (float)scaledHeight / 4.0F;
      matrices.translate(f3, f4, 0.0F);
      matrices.scale(f, f, 1.0F);
      int width = textRenderer.getWidth(str);
      int n3 = -width / 2;
      int n4 = -9 / 2;
      drawContext.drawText(textRenderer, Text.literal(str), n3 + 1, n4 + 1, n << 24 | 4134165, false);
      drawContext.drawText(textRenderer, Text.literal(str), n3, n4, n2, false);
      matrices.pop();
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
         if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
            if (this.warningTicks > 0) {
               this.warningTicks--;
            }

            if (this.TNTWarning.getValue()) {
               double d = this.warningRange.getValue().doubleValue();
               double d2 = d * d;
               this.warnedTntIds.removeIf(TNTips::isEntityGone);

               for (Entity entity : Module.minecraftClient.world.getEntities()) {
                  if (entity instanceof TntEntity && !this.warnedTntIds.contains(entity.getId())) {
                     double d3 = Module.minecraftClient.player.squaredDistanceTo(entity);
                     if (d3 <= d2) {
                        this.warnedTntIds.add(entity.getId());
                        this.warningTicks = 40;
                        if (this.warningSound.getValue()) {
                           Module.minecraftClient.player.playSound(SoundEvents.BLOCK_BELL_USE, 1.0F, 1.0F);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public TNTips() {
      super(Category.Render, "TNTips", "TNT warning & countdown");
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionDependsOnOption(124301206006595L, this.warningRange.getName(), this.TNTWarning.getName());
      this.addOptionDependsOnOption(124301206006595L, this.warningSound.getName(), this.TNTWarning.getName());
      this.addOptionDependsOnOption(124301206006595L, this.countdownScale.getName(), this.TNTCountdown.getName());
   }
}
