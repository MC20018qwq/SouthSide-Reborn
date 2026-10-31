package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.impl.ClientRenderEvent;
import dev.southside.event.impl.ClientRenderEvent2;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.DisconnectEvent;
import dev.southside.event.impl.HandleInputEventsEvent;
import dev.southside.event.impl.PreRunTasksEvent;
import dev.southside.event.impl.SetScreenEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.gui.SouthsideTitleScreen;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.render.OldHitting;
import dev.southside.player.ItemUseHandler;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.AttackAccessor;
import dev.southside.util.misc.StateFlags;
import dev.southside.util.misc.TimerSpeed;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.network.PacketDelayQueue;
import dev.southside.util.player.MovementUtil;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.RunArgs;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerWarningScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.realms.gui.screen.RealmsGenericErrorScreen;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.RenderTickCounter.Dynamic;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.toast.TutorialToast;
import net.minecraft.client.tutorial.TutorialManager;
import net.minecraft.client.util.NarratorManager;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.consume.UseAction;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MinecraftClient.class})
public abstract class MinecraftClientMixin implements AttackAccessor {
   @Shadow
   public Screen currentScreen;
   @Final
   @Shadow
   private static Logger LOGGER;
   @Shadow
   public int attackCooldown;
   @Shadow
   public int itemUseCooldown;
   @Shadow
   @Final
   private Window window;
   @Shadow
   Thread thread;
   @Shadow
   private boolean disconnecting;
   @Shadow
   public boolean skipGameRender;
   @Final
   @Shadow
   private SoundManager soundManager;
   @Shadow
   @Nullable
   public ClientPlayerEntity player;
   @Shadow
   @Nullable
   public HitResult crosshairTarget;
   @Shadow
   @Final
   public GameOptions options;
   @Shadow
   @Final
   public Dynamic renderTickCounter;
   @Shadow
   @Final
   public GameRenderer gameRenderer;
   @Shadow
   @Final
   public WorldRenderer worldRenderer;
   @Shadow
   @Final
   public InGameHud inGameHud;
   @Shadow
   @Final
   private static Text SOCIAL_INTERACTIONS_NOT_AVAILABLE;
   @Shadow
   @Final
   private NarratorManager narratorManager;
   @Shadow
   @Nullable
   private TutorialToast socialInteractionsToast;
   @Shadow
   @Final
   private TutorialManager tutorialManager;
   @Shadow
   @Nullable
   public ClientPlayerInteractionManager interactionManager;
   @Shadow
   @Nullable
   private Overlay overlay;
   @Shadow
   @Final
   public Mouse mouse;
   @Shadow
   @Nullable
   public ClientWorld world;
   @Unique
   private AtomicBoolean g;
   @Unique
   private AtomicBoolean F;
   @Unique
   private AtomicInteger j;

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;doItemUse()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onDoItemUseHead(CallbackInfo callbackInfo) {
      callbackInfo.cancel();
      ItemUseHandler.doItemUse();
   }

   @Redirect(
      method = {"Lnet/minecraft/client/MinecraftClient;tick()V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MinecraftClient;handleInputEvents()V"
      )
   )
   private void redirectTick(MinecraftClient minecraftClient) {
   }

   @Shadow
   public void setScreen(@Nullable Screen screen) {
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;<init>(Lnet/minecraft/client/RunArgs;)V"},
      at = {@At("TAIL")}
   )
   public void onInitTail(RunArgs runArgs, CallbackInfo callbackInfo) {
      Southside.INSTANCE.init();
   }

   @ModifyVariable(
      method = {"Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"},
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/client/MinecraftClient;currentScreen:Lnet/minecraft/client/gui/screen/Screen;",
         shift = Shift.AFTER
      ),
      ordinal = 0,
      argsOnly = true
   )
   private Screen modifySetScreen(Screen screen) {
      if (screen instanceof TitleScreen) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<ClientSettings> clazz = ClientSettings.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         if (((ClientSettings)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow())
            .mainMenuStyle
            .getCurrentValue()
            .equals("Southside")) {
            return new SouthsideTitleScreen();
         }
      }

      return screen;
   }

   @Shadow
   public abstract Window getWindow();

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/GameRenderer;updateCrosshairTarget(F)V",
         shift = Shift.BEFORE
      )}
   )
   public void onTickInvoke2(CallbackInfo callbackInfo) {
      if (BlockRaycastUtil.minecraftClient.player != null) {
         BlockRaycastUtil.eyePos = BlockRaycastUtil.minecraftClient.player.getEyePos();
      }

      if (RotationUtil.client.player != null) {
         RotationUtil.updateEvent.setPre(false);
         Southside.INSTANCE.getEventBus().getFromArray(RotationUtil.updateEvent);
         if (RotationUtil.rotationCandidates.isEmpty()) {
            Object obj = null;
            Rotation rotation = (Rotation)obj;
            Rotation rotation2 = rotation;
            RotationUtil.rotationCandidates.add(new Pair<>(rotation2, 0));
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<StrafeFix> clazz = StrafeFix.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            RotationUtil.ddr$3 = ((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow())
               .resolveMoveFixMode();
         }

         Rotation rotation3;
         if (RotationUtil.updateEvent.isPre()) {
            rotation3 = null;
         } else {
            rotation3 = RotationUtil.pickRotationByPriority(RotationUtil.rotationCandidates);
         }

         RotationUtil.currentRotation = rotation3;
         RotationUtil.rotationCandidates.clear();
      }
   }

   @Shadow
   protected abstract void openChatScreen(String str);

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;setWorld(Lnet/minecraft/client/world/ClientWorld;)V"},
      at = {@At("HEAD")}
   )
   public void onSetWorldHead(ClientWorld clientWorld, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().getFromArray(new SetWorldEvent(clientWorld));
      MovementUtil.sprinting = false;
      PacketDelayQueue.delayedPackets.clear();
      OutboundPacketQueue.releaseAll();
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSetScreenHead(Screen screen, CallbackInfo callbackInfo) {
      Screen currentScreen = this.currentScreen;
      if (screen == null
         && !(currentScreen instanceof CreateWorldScreen)
         && !(currentScreen instanceof MultiplayerScreen)
         && !(currentScreen instanceof MultiplayerWarningScreen)
         && !(currentScreen instanceof RealmsMainScreen)
         && !(currentScreen instanceof OptionsScreen)
         && !(currentScreen instanceof RealmsGenericErrorScreen)) {
         if (this.g == null) {
            this.g = new AtomicBoolean(true);
         }

         if (!this.g.get()) {
            this.g.set(true);
         }
      }

      if (((SetScreenEvent)Southside.INSTANCE.getEventBus().postCancellable(new SetScreenEvent(screen))).isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;handleInputEvents()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z",
         ordinal = 0,
         shift = Shift.BEFORE
      )},
      cancellable = true
   )
   private void onHandleInputEventsInvoke2(CallbackInfo callbackInfo) {
      if (Southside.INSTANCE != null && Southside.INSTANCE.getEventBus() != null) {
         HandleInputEventsEvent handleInputEventsEvent = new HandleInputEventsEvent();
         Southside.INSTANCE.getEventBus().postCancellable(handleInputEventsEvent);
         if (handleInputEventsEvent.isCancelled()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"Lnet/minecraft/client/MinecraftClient;stop()V"}
   )
   private void onStopHead(CallbackInfo callbackInfo) {
      try {
         Southside.INSTANCE.shutdown();
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Shadow
   public abstract boolean isConnectedToLocalServer();

   @Shadow
   @Nullable
   public abstract ClientPlayNetworkHandler getNetworkHandler();

   @Override
   public boolean Q() {
      return this.F.get();
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;disconnect(Lnet/minecraft/client/gui/screen/Screen;Z)V"},
      at = {@At("HEAD")}
   )
   private void onDisconnectHead(Screen screen, boolean flag, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().getFromArray(new DisconnectEvent());
   }

   @Shadow
   protected abstract void doItemPick();

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;tick()V"},
      at = {@At("TAIL")}
   )
   public void onTickTail(CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().getFromArray(new ClientTickPostEvent(EventPhase.POST));
      StateFlags.skipSlotSync = false;
      StateFlags.offhandSwapPending = false;
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;handleInputEvents()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z",
         shift = Shift.AFTER,
         ordinal = 0
      )}
   )
   private void onHandleInputEventsInvoke(CallbackInfo callbackInfo) {
      if (!this.player.hasVehicle() && this.crosshairTarget != null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<OldHitting> clazz = OldHitting.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         Class clazz3 = clazz2;
         if (moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
            UseAction useAction = this.player.getActiveItem().getUseAction();
            if ((
                  this.player.getActiveItem().getItem() instanceof SwordItem
                     || useAction.equals(UseAction.EAT)
                     || useAction.equals(UseAction.BOW)
                     || this.player.getActiveItem().getItem() instanceof PotionItem
               )
               && this.options.attackKey.isPressed()
               && this.crosshairTarget.getType() == Type.BLOCK) {
               this.player.swingHand(Hand.MAIN_HAND, false);
            }
         }
      }
   }

   @Shadow
   protected abstract boolean doAttack();

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;render(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/GameRenderer;render(Lnet/minecraft/client/render/RenderTickCounter;Z)V",
         shift = Shift.BEFORE
      )}
   )
   public void onRenderInvoke(CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().getFromArray(new ClientRenderEvent(EventPhase.PRE, this.renderTickCounter.getTickDelta(false)));
   }

   @Override
   public boolean L() {
      return this.g.get();
   }

   @Shadow
   @Nullable
   public abstract Entity getCameraEntity();

   @Override
   public void setAttackCooldown(int n) {
      this.attackCooldown = n;
   }

   @Shadow
   protected abstract void handleBlockBreaking(boolean flag);

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;render(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gl/Framebuffer;draw(II)V",
         shift = Shift.AFTER
      )}
   )
   public void onRenderInvoke3(CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().getFromArray(new ClientRenderEvent2(EventPhase.POST));
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MinecraftClient;handleInputEvents()V",
         shift = Shift.BEFORE
      )}
   )
   public void onTickInvoke3(CallbackInfo callbackInfo) {
      OutboundPacketQueue.flushAndHold();
      Southside.INSTANCE.getEventBus().postCancellable(new ClientTickInvokeEvent());
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/sound/MusicTracker;tick()V"
      )}
   )
   public void onTickInvoke(CallbackInfo callbackInfo) {
      if (this.F == null) {
         this.F = new AtomicBoolean(false);
      }

      if (this.j == null) {
         this.j = new AtomicInteger(0);
      }

      if (!this.F.get()) {
         this.F.set(true);
      }

      if (this.j.get() <= 50) {
         this.j.getAndIncrement();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;render(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MinecraftClient;runTasks()V",
         shift = Shift.BEFORE
      )}
   )
   private void onRenderInvoke5(CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().postCancellable(new PreRunTasksEvent());
   }

   @Shadow
   public void updateWindowTitle() {
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;render(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/GameRenderer;render(Lnet/minecraft/client/render/RenderTickCounter;Z)V",
         shift = Shift.AFTER
      )}
   )
   public void onRenderInvoke4(CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().getFromArray(new ClientRenderEvent(EventPhase.POST, this.renderTickCounter.getTickDelta(false)));
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;render(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gl/Framebuffer;draw(II)V",
         shift = Shift.BEFORE
      )}
   )
   public void onRenderInvoke2(CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().getFromArray(new ClientRenderEvent2(EventPhase.PRE));
   }

   @Override
   public void attack() {
      this.doAttack();
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;getWindowTitle()Ljava/lang/String;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetWindowTitleReturn(CallbackInfoReturnable<String> callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue("southside.exe - " + Southside.VERSION);
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;tick()V"},
      at = {@At("HEAD")}
   )
   public void onTickHead(CallbackInfo callbackInfo) {
      TimerSpeed.setSpeed(1.0F);
      Southside.INSTANCE.getEventBus().getFromArray(new ClientTickPostEvent(EventPhase.PRE));
      PacketDelayQueue.tick();
      OutboundPacketQueue.requestFlush();
   }

   @Override
   public void setEnabled(boolean flag) {
      this.g.set(flag);
   }

   @Override
   public int K() {
      return this.j.get();
   }
}
