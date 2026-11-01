package dev.southside.player;

import dev.southside.Southside;
import dev.southside.event.events.InteractItemEvent;
import dev.southside.event.events.ItemUseEvent;
import dev.southside.utils.MinecraftInstance;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult.Fail;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;

public class ItemUseHandler implements MinecraftInstance {
   public static boolean shouldCancelItemUse() {
      ItemUseEvent itemUseEvent = new ItemUseEvent();
      Southside.INSTANCE.getEventBus().postCancellable(itemUseEvent);
      return itemUseEvent.isCancelled();
   }

   public static void doItemUse() {
      if (!shouldCancelItemUse()) {
         if (!client.interactionManager.isBreakingBlock()) {
            client.itemUseCooldown = 4;
            if (!client.player.isRiding()) {
               for (Hand hand : Hand.values()) {
                  ItemStack stackInHand = client.player.getStackInHand(hand);
                  if (!stackInHand.isItemEnabled(client.world.getEnabledFeatures())) {
                     return;
                  }

                  if (client.crosshairTarget != null) {
                     if (client.crosshairTarget.getType().equals(Type.ENTITY)) {
                        EntityHitResult crosshairTarget = (EntityHitResult)client.crosshairTarget;
                        Entity entity = crosshairTarget.getEntity();
                        if (!client.world.getWorldBorder().contains(entity.getBlockPos())) {
                           return;
                        }

                        ActionResult actionResult = client.interactionManager.interactEntityAtLocation(client.player, entity, crosshairTarget, hand);
                        if (!actionResult.isAccepted()) {
                           actionResult = client.interactionManager.interactEntity(client.player, entity, hand);
                        }

                        if (actionResult instanceof Success success) {
                           if (success.swingSource() == SwingSource.CLIENT) {
                              client.player.swingHand(hand);
                           }

                           return;
                        }
                     }

                     if (client.crosshairTarget.getType().equals(Type.BLOCK)) {
                        BlockHitResult crosshairTarget2 = (BlockHitResult)client.crosshairTarget;
                        int count = stackInHand.getCount();
                        ActionResult actionResult2 = client.interactionManager.interactBlock(client.player, hand, crosshairTarget2);
                        if (actionResult2 instanceof Success success2) {
                           if (success2.swingSource() == SwingSource.CLIENT) {
                              client.player.swingHand(hand);
                              if (!stackInHand.isEmpty() && (stackInHand.getCount() != count || client.interactionManager.hasCreativeInventory())) {
                                 client.gameRenderer.firstPersonRenderer.resetEquipProgress(hand);
                              }
                           }

                           return;
                        }

                        if (actionResult2 instanceof Fail) {
                           return;
                        }
                     }
                  }

                  if (!stackInHand.isEmpty()
                     && !shouldCancelInteractItem(hand, stackInHand)
                     && client.interactionManager.interactItem(client.player, hand) instanceof Success success3) {
                     if (success3.swingSource() == SwingSource.CLIENT) {
                        client.player.swingHand(hand);
                     }

                     client.gameRenderer.firstPersonRenderer.resetEquipProgress(hand);
                     return;
                  }
               }
            }
         }
      }
   }

   public static boolean shouldCancelInteractItem(Hand hand, ItemStack itemStack) {
      InteractItemEvent interactItemEvent = new InteractItemEvent(hand, itemStack);
      Southside.INSTANCE.getEventBus().postCancellable(interactItemEvent);
      return interactItemEvent.isCancelled();
   }
}
