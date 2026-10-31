package dev.southside.module.impl.combat;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.Stopwatch;
import dev.southside.util.misc.AttackAccessor;
import net.minecraft.item.BlockItem;
import org.apache.commons.lang3.RandomUtils;

public class AutoClicker extends Module {
   public BooleanSetting leftClick = new BooleanSetting("Left Click", true);
   public NumberSetting minLeftCPS = new NumberSetting("Min Left CPS", 8.0, 0.0, 20288, 6821, 10986, 20.0, 1.0);
   public NumberSetting maxLeftCPS = new NumberSetting("Max Left CPS", 10.0, 0.0, 20288, 6821, 10986, 20.0, 1.0);
   public BooleanSetting stopWhileBreak = new BooleanSetting("Stop While Break", true);
   public BooleanSetting rightClick = new BooleanSetting("Right Click", true);
   public NumberSetting minRightCPS = new NumberSetting("Min Right CPS", 8.0, 0.0, 20288, 6821, 10986, 20.0, 1.0);
   public NumberSetting maxRightCPS = new NumberSetting("Max Right CPS", 10.0, 0.0, 20288, 6821, 10986, 20.0, 1.0);
   public BooleanSetting onlyBlocks = new BooleanSetting("Only Blocks", true);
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
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.linkMinMax(this.minLeftCPS, this.maxLeftCPS);
      this.linkMinMax(this.minRightCPS, this.maxRightCPS);
   }
}
