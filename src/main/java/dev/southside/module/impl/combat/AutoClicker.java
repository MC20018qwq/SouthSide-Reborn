package dev.southside.module.impl.combat;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.util.Stopwatch;
import dev.southside.util.misc.AttackAccessor;
import net.minecraft.item.BlockItem;
import org.apache.commons.lang3.RandomUtils;

public class AutoClicker extends Module {
   public Switch leftClick = new Switch("Left Click", true);
   public Slider minLeftCPS = new Slider("Min Left CPS", 8.0, 0.0, 20.0, 1.0);
   public Slider maxLeftCPS = new Slider("Max Left CPS", 10.0, 0.0, 20.0, 1.0);
   public Switch stopWhileBreak = new Switch("Stop While Break", true);
   public Switch rightClick = new Switch("Right Click", true);
   public Slider minRightCPS = new Slider("Min Right CPS", 8.0, 0.0, 20.0, 1.0);
   public Slider maxRightCPS = new Slider("Max Right CPS", 10.0, 0.0, 20.0, 1.0);
   public Switch onlyBlocks = new Switch("Only Blocks", true);
   public final Stopwatch leftClickTimer = new Stopwatch();
   public final Stopwatch rightClickTimer = new Stopwatch();
   public long leftClickDelay;
   public long rightClickDelay;

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (Module.minecraftClient.player != null) {
         if (this.leftClick.getValue()
            && this.leftClickTimer.hasElapsed((double)this.leftClickDelay)
            && Module.minecraftClient.options.attackKey.isPressed()
            && (!this.stopWhileBreak.getValue() || !Module.minecraftClient.interactionManager.isBreakingBlock())) {
            this.leftClickTimer.reset();
            ((AttackAccessor)Module.minecraftClient).setAttackCooldown(0);
            ((AttackAccessor)Module.minecraftClient).attack();
            this.leftClickDelay = (long)(1000.0 / RandomUtils.nextDouble(this.minLeftCPS.getValue().doubleValue(), this.maxLeftCPS.getValue().doubleValue()));
         }

         if (this.rightClick.getValue()
            && this.rightClickTimer.hasElapsed((double)this.rightClickDelay)
            && Module.minecraftClient.options.useKey.isPressed()
            && (
               !this.onlyBlocks.getValue()
                  || Module.minecraftClient.player.getMainHandStack().getItem() instanceof BlockItem
                  || Module.minecraftClient.player.getOffHandStack().getItem() instanceof BlockItem
            )) {
            this.rightClickTimer.reset();
            ((AttackAccessor)Module.minecraftClient).useItem();
            this.rightClickDelay = (long)(1000.0 / RandomUtils.nextDouble(this.minRightCPS.getValue().doubleValue(), this.maxRightCPS.getValue().doubleValue()));
         }
      }
   }

   public AutoClicker() {
      super(Category.Combat, "AutoClicker", "Auto Simulation Click");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      this.linkMinMax(this.minLeftCPS, this.maxLeftCPS);
      this.linkMinMax(this.minRightCPS, this.maxRightCPS);
   }
}
