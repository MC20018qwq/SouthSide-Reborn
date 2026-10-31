package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.impl.KeyboardInputPostEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.MoveFixMode;
import dev.southside.util.player.MovementUtil;
import dev.southside.util.player.RotationUtil;
import java.util.ArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class KeyboardInputMixin extends Input {
   @Unique
   private final ArrayList<Rotation> u = new ArrayList<>();
   @Shadow
   @Final
   private GameOptions settings;

   @Inject(
      method = {"Lnet/minecraft/client/input/KeyboardInput;tick()V"},
      at = {@At("TAIL")},
      allow = 1
   )
   private void onTickTail(CallbackInfo callbackInfo) {
      this.playerInput = new PlayerInput(
         this.settings.forwardKey.isPressed(),
         this.settings.backKey.isPressed(),
         this.settings.leftKey.isPressed(),
         this.settings.rightKey.isPressed(),
         this.settings.jumpKey.isPressed(),
         this.settings.sneakKey.isPressed(),
         this.settings.sprintKey.isPressed()
      );
      this.movementForward = getMovementMultiplier(this.playerInput.forward(), this.playerInput.backward());
      this.movementSideways = getMovementMultiplier(this.playerInput.left(), this.playerInput.right());
      KeyboardInputTickEvent keyboardInputTickEvent = (KeyboardInputTickEvent)Southside.INSTANCE
         .getEventBus()
         .postCancellableEvent(
            new KeyboardInputTickEvent(
               this.playerInput.forward(),
               this.playerInput.backward(),
               this.playerInput.left(),
               this.playerInput.right(),
               this.playerInput.sneak(),
               this.playerInput.jump(),
               this.playerInput.sprint(),
               false
            )
         );
      this.playerInput = new PlayerInput(keyboardInputTickEvent.isForward(), keyboardInputTickEvent.isBackward(), keyboardInputTickEvent.isLeft(), keyboardInputTickEvent.isRight(), keyboardInputTickEvent.isJump(), keyboardInputTickEvent.isSneak(), keyboardInputTickEvent.isSprint());
      this.movementForward = getMovementMultiplier(this.playerInput.forward(), this.playerInput.backward());
      this.movementSideways = getMovementMultiplier(this.playerInput.left(), this.playerInput.right());
      this.r(keyboardInputTickEvent);
      this.movementForward = getMovementMultiplier(this.playerInput.forward(), this.playerInput.backward());
      this.movementSideways = getMovementMultiplier(this.playerInput.left(), this.playerInput.right());
      Southside.INSTANCE.getEventBus().dispatch(new KeyboardInputPostEvent());
   }

   @Shadow
   private static float getMovementMultiplier(boolean flag, boolean flag2) {
      return 0.0F;
   }

   @Unique
   private void r(KeyboardInputTickEvent keyboardInputTickEvent) {
      if (!keyboardInputTickEvent.isModified()) {
         ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
         if (clientPlayerEntity != null) {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<StrafeFix> clazz = StrafeFix.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            boolean flag;
            if (!((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
               flag = false;
            } else if (RotationUtil.getMoveFixMode() == MoveFixMode.Off || RotationUtil.getMoveFixMode() == MoveFixMode.Silent) {
               flag = false;
            } else if (RotationUtil.getCurrentRotation() != null) {
               flag = true;
            } else {
               flag = false;
            }

            if (!flag) {
               moduleManager = Southside.INSTANCE.getModuleManager();
               Class<StrafeFix> clazz3 = StrafeFix.class;
               moduleManager2 = moduleManager;
               Class clazz4 = clazz3;
               boolean flag2;
               if (!((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).isEnabled()) {
                  flag2 = false;
               } else if (RotationUtil.getMoveFixMode() == MoveFixMode.Off || RotationUtil.getMoveFixMode() == MoveFixMode.Strict) {
                  flag2 = false;
               } else if (RotationUtil.getCurrentRotation() != null) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }

               if (flag2) {
                  if (RotationUtil.getCurrentRotation() != null) {
                     Rotation rotation = RotationUtil.client.player == null && RotationUtil.currentRotation != null
                        ? RotationUtil.currentRotation
                        : (
                           RotationUtil.client.player == null && RotationUtil.currentRotation == null
                              ? new Rotation(0.0F, 0.0F)
                              : (
                                 RotationUtil.currentRotation == null
                                    ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                                    : RotationUtil.currentRotation
                              )
                        );
                     float movementForward = this.movementForward;
                     float movementSideways = this.movementSideways;
                     float f = 22.5F;
                     float f2 = Math.max(Math.abs(movementForward), Math.abs(movementSideways));
                     double d = (double)MovementUtil.wrapDegrees(MovementUtil.getMovementYawFromInput(movementForward, movementSideways) - rotation.yaw);
                     double d2 = Math.abs(d);
                     movementForward = 0.0F;
                     movementSideways = 0.0F;
                     if (d2 <= (double)((float)45 + f)) {
                        movementForward++;
                     } else if (d2 >= (double)(180.0F - (float)45 - f)) {
                        movementForward--;
                     }

                     if (d >= (double)((float)45 - f) && d <= (double)(180.0F - (float)45 + f)) {
                        movementSideways--;
                     } else if (d <= (double)((float)-45 + f) && d >= (double)(-180.0F + (float)45 - f)) {
                        movementSideways++;
                     }

                     movementForward *= f2;
                     movementSideways *= f2;
                     boolean flag3;
                     boolean flag4;
                     if (movementForward == 1.0F) {
                        flag3 = true;
                        flag4 = false;
                     } else if (movementForward == 0.0F) {
                        flag3 = false;
                        flag4 = false;
                     } else {
                        flag3 = false;
                        flag4 = true;
                     }

                     boolean flag5;
                     boolean flag6;
                     if (movementSideways == 1.0F) {
                        flag5 = true;
                        flag6 = false;
                     } else if (movementSideways == 0.0F) {
                        flag5 = false;
                        flag6 = false;
                     } else {
                        flag5 = false;
                        flag6 = true;
                     }

                     this.playerInput = new PlayerInput(flag3, flag4, flag5, flag6, keyboardInputTickEvent.isJump(), keyboardInputTickEvent.isSneak(), keyboardInputTickEvent.isSprint());
                  }
               }
            }
         }
      }
   }
}
