package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import com.google.gson.JsonObject;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.world.MenuIslandVisitor;
import java.util.Map;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public final class RainLove extends Module {
   public final Slider amplitude = new Slider("Amplitude", 0.4F, 0.1F, 0.7F, 0.05F);
   public final Slider period = new Slider("Cycle Duration (s)", 1.2F, 0.4F, 3.0F, 0.1F);
   public final Switch allPlayers = new Switch("Affect Other Players", false);

   private boolean renderingWorld;

   public RainLove() {
      super(Category.Render, "RainLove", "雨爱：循环压扁、拉伸玩家模型，只改变外观。");
   }

   @Override
   public void load(JsonObject root) {
      loadWithLegacyLabels(root, Map.of(
         amplitude.getLabel(), "幅度",
         period.getLabel(), "周期 (秒)",
         allPlayers.getLabel(), "影响其他玩家"
      ));
   }

   public void setRenderingWorld(boolean renderingWorld) {
      this.renderingWorld = renderingWorld;
   }

   public void apply(PlayerEntityRenderState state, MatrixStack matrices) {
      if (!renderingWorld || mc.world == null || mc.player == null || state.spectator || MenuIslandVisitor.isSeated(state.id)
            || (!allPlayers.getValue() && state.id != mc.player.getId())) {
         return;
      }
      float phase = state.age / (20.0F * period.getValue().floatValue()) % 1.0F;
      float height = 1.0F + amplitude.getValue().floatValue() * MathHelper.sin(phase * MathHelper.TAU);
      float width = 1.0F / MathHelper.sqrt(height);
      matrices.scale(width, height, width);
   }
}
