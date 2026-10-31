package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.player.Stealer2;
import dev.southside.util.render.WorldToScreen;
import dev.southside.world.ChestTracker;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.ScreenHandlerProvider;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GenericContainerScreen.class})
public abstract class GenericContainerScreenMixin
   extends HandledScreen<GenericContainerScreenHandler>
   implements ScreenHandlerProvider<GenericContainerScreenHandler> {
   @Unique
   private void c(DrawContext drawContext) {
      if (this.handler != null && Southside.INSTANCE.getModuleManager() != null) {
         ChestTracker chestTracker = Southside.INSTANCE.getChestTracker();
         BlockPos frontChestPos = chestTracker.getFrontChestPos();
         if (frontChestPos != null) {
            Vec3d centerPos = frontChestPos.toCenterPos();
            double d = centerPos.x;
            double d2 = centerPos.y;
            double d3 = centerPos.z;
            if (WorldToScreen.getBoxScreenCenter(d, d2, d3, 0.0, 0.0) != null) {
               centerPos = frontChestPos.toCenterPos();
               d = centerPos.x;
               d2 = centerPos.y;
               d3 = centerPos.z;
               int n = (int)WorldToScreen.getBoxScreenCenter(d, d2, d3, 0.0, 0.0).x;
               centerPos = frontChestPos.toCenterPos();
               d = centerPos.x;
               d2 = centerPos.y;
               d3 = centerPos.z;
               int n2 = (int)WorldToScreen.getBoxScreenCenter(d, d2, d3, 0.0, 0.0).y;
               int n3 = (this.handler.slots.size() / 9 + 1) * 18 + 10;
               drawContext.fill(n, n2, n + 172, n2 + n3, Integer.MIN_VALUE);
               String str = "Container Contents";
               drawContext.drawTextWithShadow(this.textRenderer, str, n + 5, n2 + 5, 16777215);
               int n4 = n2 + 20 + this.handler.getRows() * 18;
               drawContext.fill(n + 5, n4, n + 5 + 162, n4 + 1, -1);

               for (int i = 0; i < this.handler.slots.size(); i++) {
                  Slot slot = this.handler.slots.get(i);
                  ItemStack stack = slot.getStack();
                  if (!stack.isEmpty()) {
                     int n5 = i / 9;
                     int n6 = i % 9;
                     int n7 = n + 5 + n6 * 18;
                     int n8 = n2 + 20 + n5 * 18;
                     drawContext.drawItem(stack, n7, n8);
                     drawContext.drawStackOverlay(this.textRenderer, stack, n7, n8);
                  }
               }

               return;
            }
         }
      }
   }

   protected GenericContainerScreenMixin(GenericContainerScreenHandler genericContainerScreenHandler, PlayerInventory playerInventory, Text text) {
      super(genericContainerScreenHandler, playerInventory, text);
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/screen/ingame/GenericContainerScreen;render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderHead(DrawContext drawContext, int n, int n2, float f, CallbackInfo callbackInfo) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<Stealer2> clazz = Stealer2.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      Stealer2 stealer2 = (Stealer2)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (stealer2.isEnabled() && stealer2.silentlyStealing.getValue()) {
         callbackInfo.cancel();
         this.c(drawContext);
      }
   }
}
