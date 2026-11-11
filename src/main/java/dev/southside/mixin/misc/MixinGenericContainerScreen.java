package dev.southside.mixin.misc;

import dev.southside.Southside;
import dev.southside.module.impl.player.Stealer;
import dev.southside.utils.render.WorldToScreen;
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
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GenericContainerScreen.class})
public abstract class MixinGenericContainerScreen
   extends HandledScreen<GenericContainerScreenHandler>
   implements ScreenHandlerProvider<GenericContainerScreenHandler> {
   @Unique
   private void renderContainerOverlay(DrawContext drawContext) {
      if (this.handler == null || Southside.INSTANCE.getModuleManager() == null) {
         return;
      }
      ChestTracker chestTracker = Southside.INSTANCE.getChestTracker();
      BlockPos chestPosition = chestTracker.getFrontChestPos();
      if (chestPosition == null) {
         return;
      }
      Vec3d center = chestPosition.toCenterPos();
      Vec2f screenPosition = WorldToScreen.getBoxScreenCenter(center.x, center.y, center.z, 0.0, 0.0);
      if (screenPosition == null) {
         return;
      }

      int x = (int)screenPosition.x;
      int y = (int)screenPosition.y;
      int height = (this.handler.slots.size() / 9 + 1) * 18 + 10;
      drawContext.fill(x, y, x + 172, y + height, 0x80000000);
      drawContext.drawTextWithShadow(this.textRenderer, "Container Contents", x + 5, y + 5, 0xFFFFFF);
      int dividerY = y + 20 + this.handler.getRows() * 18;
      drawContext.fill(x + 5, dividerY, x + 5 + 162, dividerY + 1, 0xFFFFFFFF);

      for (int slotIndex = 0; slotIndex < this.handler.slots.size(); slotIndex++) {
         Slot slot = this.handler.slots.get(slotIndex);
         ItemStack stack = slot.getStack();
         if (!stack.isEmpty()) {
            int row = slotIndex / 9;
            int column = slotIndex % 9;
            int itemX = x + 5 + column * 18;
            int itemY = y + 20 + row * 18;
            drawContext.drawItem(stack, itemX, itemY);
            drawContext.drawStackOverlay(this.textRenderer, stack, itemX, itemY);
         }
      }
   }

   protected MixinGenericContainerScreen(GenericContainerScreenHandler handler, PlayerInventory inventory, Text title) {
      super(handler, inventory, title);
   }

   @Inject(
      method = {"Lnet/minecraft/client/gui/screen/ingame/GenericContainerScreen;render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderHead(DrawContext drawContext, int mouseX, int mouseY, float delta, CallbackInfo callbackInfo) {
      Stealer stealer = Southside.INSTANCE.getModuleManager().getModuleByClass(Stealer.class);
      if (stealer.isEnabled() && stealer.silentlyStealing.getValue()) {
         callbackInfo.cancel();
         this.renderContainerOverlay(drawContext);
      }
   }
}
