package dev.southside.mixin.hud;
import dev.southside.Southside;
import dev.southside.module.impl.render.HUD;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.contextualbar.ExperienceBarRenderer;
import net.minecraft.util.profiling.Profiler;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ExperienceBarRenderer.class)
public abstract class MixinExperienceBar {
   @Shadow @Final private Minecraft minecraft;
   @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
   private void southside$bar(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      if (!Southside.INSTANCE.getModuleManager().getModuleByClass(HUD.class).hotbar.getValue()) return;
      ci.cancel();
      if (minecraft.player.getXpNeededForNextLevel() > 0) {
         int fill = (int)(minecraft.player.experienceProgress * 183);
         int level = minecraft.player.experienceLevel;
         renderCustomExperienceBar(graphics.guiWidth() / 2 - 91, graphics.guiHeight() - 32, fill, level);
      }
   }
   @Unique
   private void renderCustomExperienceBar(int x, int y, int filledWidth, int level) {
      NanoVGHelper.INSTANCE.setupAndDraw(true, context -> {
         NanoVGHelper.INSTANCE.drawRoundedRect(context, x, y, 182.0F, 4.0F, 0xFF333333, 1.0F);
         if (filledWidth > 0) {
            NanoVGHelper.INSTANCE.drawRoundedRect(context, x, y, filledWidth, 3.0F, 0xFF55CC55, 1.0F);
         }

         if (level > 0) {
            Profiler.get().push("expLevel");
            String text = String.valueOf(level);
            float textWidth = NanoVGHelper.INSTANCE.getTextWidth(context, text, 9.0F, Fonts.BOLD);
            float textX = x + (182.0F - textWidth) / 2.0F;
            float textY = y - 5;
            NanoVGHelper.INSTANCE.drawText(context, text, textX - 1.0F, textY, 0xFF000000, 9.0F, Fonts.BOLD);
            NanoVGHelper.INSTANCE.drawText(context, text, textX + 1.0F, textY, 0xFF000000, 9.0F, Fonts.BOLD);
            NanoVGHelper.INSTANCE.drawText(context, text, textX, textY - 1.0F, 0xFF000000, 9.0F, Fonts.BOLD);
            NanoVGHelper.INSTANCE.drawText(context, text, textX, textY + 1.0F, 0xFF000000, 9.0F, Fonts.BOLD);
            NanoVGHelper.INSTANCE.drawText(context, text, textX, textY, 0xFF55CC55, 9.0F, Fonts.BOLD);
            Profiler.get().pop();
         }
      });
   }

}
