package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.input.TextInputManager;
import dev.southside.event.Stage;
import cc.polyfrost.oneconfig.events.event.RenderEvent;
import cc.polyfrost.oneconfig.events.event.FramebufferRenderEvent;
import dev.southside.event.events.RotationAppliedEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.DisconnectEvent;
import dev.southside.event.events.PlaceEvent;
import dev.southside.event.events.PreRunTasksEvent;
import dev.southside.event.events.SetScreenEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.gui.menu.MenuScreens;
import dev.southside.module.impl.render.OldHitting;
import dev.southside.player.ItemUseHandler;
import dev.southside.mixininterfaces.IMinecraftClient;
import dev.southside.manager.PacketOrderManager;
import dev.southside.utils.MinecraftTickTimerUtils;
import dev.southside.manager.ServerPacketManager;
import dev.southside.manager.PingSpoofManager;
import dev.southside.utils.player.PlayerUtils;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.raytrace.ClientRayTraceUtil;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.RunArgs;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.Screen;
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
public abstract class MixinMinecraftClient implements IMinecraftClient {
   @Inject(method = "render", at = @At("HEAD"))
   private void beginTextInputFrame(boolean tick, CallbackInfo callback) {
      TextInputManager.INSTANCE.beginFrame();
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void endTextInputFrame(boolean tick, CallbackInfo callback) {
      TextInputManager.INSTANCE.endFrame();
   }

   @Inject(method = "setScreen", at = @At("RETURN"))
   private void updateTextInputScreen(Screen screen, CallbackInfo callback) {
      TextInputManager.INSTANCE.screenChanged();
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void closeTextInput(CallbackInfo callback) {
      TextInputManager.INSTANCE.close();
   }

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
   private AtomicBoolean screenCloseFlag;
   @Unique
   private AtomicBoolean tickObserved;
   @Unique
   private AtomicInteger initialTickCount;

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
      Southside.INSTANCE.beginEntry();
   }

   @ModifyVariable(
      method = {"Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private Screen modifySetScreen(Screen screen) {
      if (Southside.INSTANCE != null && Southside.INSTANCE.entryRequired()) {
         if (screen instanceof dev.southside.bridge.HoldScreen) return screen;
         if (this.currentScreen instanceof dev.southside.bridge.HoldScreen) return this.currentScreen;
         return new dev.southside.bridge.HoldScreen();
      }
      return MenuScreens.route(this.currentScreen, screen);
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
      if (net.minecraft.client.MinecraftClient.getInstance().player != null) {
         ClientRayTraceUtil.eyePos = net.minecraft.client.MinecraftClient.getInstance().player.getEyePos();
      }

      RotationUtils.choose();
   }

   @Shadow
   protected abstract void openChatScreen(String str);

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;setWorld(Lnet/minecraft/client/world/ClientWorld;)V"},
      at = {@At("HEAD")}, cancellable = true
   )
   public void onSetWorldHead(ClientWorld clientWorld, CallbackInfo callbackInfo) {
      if (clientWorld != null && Southside.INSTANCE.entryRequired()) {
         callbackInfo.cancel();
         return;
      }
      Southside.INSTANCE.getEventBus().post(new SetWorldEvent(clientWorld));
      PlayerUtils.sprinting = false;
      PingSpoofManager.delayedPackets.clear();
      ServerPacketManager.releaseAll();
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
         if (this.screenCloseFlag == null) {
            this.screenCloseFlag = new AtomicBoolean(true);
         }

         if (!this.screenCloseFlag.get()) {
            this.screenCloseFlag.set(true);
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
         PlaceEvent handleInputEventsEvent = new PlaceEvent();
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
         Southside.LOGGER.error("Unexpected error in MixinMinecraftClient", exception);
      }
   }

   @Shadow
   public abstract boolean isConnectedToLocalServer();

   @Shadow
   @Nullable
   public abstract ClientPlayNetworkHandler getNetworkHandler();

   @Override
   public boolean hasTicked() {
      return this.tickObserved.get();
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;disconnect(Lnet/minecraft/client/gui/screen/Screen;Z)V"},
      at = {@At("HEAD")}
   )
   private void onDisconnectHead(Screen disconnectionScreen, boolean transferring, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().post(new DisconnectEvent());
   }

   @Shadow
   protected abstract void doItemPick();

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;tick()V"},
      at = {@At("TAIL")}
   )
   public void onTickTail(CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().post(new TickEvent(Stage.POST));
      PacketOrderManager.rightClicking = false;
      PacketOrderManager.swap = false;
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
      if (this.player.hasVehicle() || this.crosshairTarget == null
         || !Southside.INSTANCE.getModuleManager().getModuleByClass(OldHitting.class).isEnabled()) {
         return;
      }
      UseAction useAction = this.player.getActiveItem().getUseAction();
      boolean canSwing = this.player.getActiveItem().getItem() instanceof SwordItem
         || useAction.equals(UseAction.EAT)
         || useAction.equals(UseAction.BOW)
         || this.player.getActiveItem().getItem() instanceof PotionItem;
      if (canSwing && this.options.attackKey.isPressed() && this.crosshairTarget.getType() == Type.BLOCK) {
         this.player.swingHand(Hand.MAIN_HAND, false);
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
   public void beforeGameRendererRender(CallbackInfo callback) {
      Southside.INSTANCE.getEventBus().post(new RenderEvent(Stage.PRE, this.renderTickCounter.getTickDelta(false)));
   }

   @Override
   public boolean getScreenCloseFlag() {
      return this.screenCloseFlag.get();
   }

   @Shadow
   @Nullable
   public abstract Entity getCameraEntity();

   @Override
   public void setAttackCooldown(int cooldownTicks) {
      this.attackCooldown = cooldownTicks;
   }

   @Shadow
   protected abstract void handleBlockBreaking(boolean breaking);

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;render(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gl/Framebuffer;draw(II)V",
         shift = Shift.AFTER
      )}
   )
   public void afterFramebufferDraw(CallbackInfo callback) {
      Southside.INSTANCE.getEventBus().post(new FramebufferRenderEvent(Stage.POST));
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MinecraftClient;handleInputEvents()V",
         shift = Shift.BEFORE
      )}
   )
   public void beforeInputTick(CallbackInfo callbackInfo) {
      ServerPacketManager.flushAndHold();
      Southside.INSTANCE.getEventBus().postCancellable(new RotationAppliedEvent());
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/sound/MusicTracker;tick()V"
      )}
   )
   public void onTickInvoke(CallbackInfo callbackInfo) {
      if (this.tickObserved == null) {
         this.tickObserved = new AtomicBoolean(false);
      }

      if (this.initialTickCount == null) {
         this.initialTickCount = new AtomicInteger(0);
      }

      if (!this.tickObserved.get()) {
         this.tickObserved.set(true);
      }

      if (this.initialTickCount.get() <= 50) {
         this.initialTickCount.getAndIncrement();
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
   private void beforeRenderTaskRun(CallbackInfo callback) {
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
   public void afterGameRendererRender(CallbackInfo callback) {
      Southside.INSTANCE.getEventBus().post(new RenderEvent(Stage.POST, this.renderTickCounter.getTickDelta(false)));
   }

   @Inject(
      method = {"Lnet/minecraft/client/MinecraftClient;render(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gl/Framebuffer;draw(II)V",
         shift = Shift.BEFORE
      )}
   )
   public void beforeFramebufferDraw(CallbackInfo callback) {
      Southside.INSTANCE.getEventBus().post(new FramebufferRenderEvent(Stage.PRE));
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
      Southside.INSTANCE.checkEntry();
      MinecraftTickTimerUtils.setMultiplier(1.0F);
      if (!Southside.INSTANCE.isOperational()) return;
      Southside.INSTANCE.getEventBus().post(new TickEvent(Stage.PRE));
      PingSpoofManager.tick();
      ServerPacketManager.tick();
   }

   @Override
   public void setScreenCloseFlag(boolean screenClosed) {
      this.screenCloseFlag.set(screenClosed);
   }

   @Override
   public int getInitialTickCount() {
      return this.initialTickCount.get();
   }

   @Inject(method = "handleInputEvents", at = @At("HEAD"), cancellable = true)
   private void gateInput(CallbackInfo callback) {
      if (Southside.INSTANCE.entryRequired()) callback.cancel();
   }
}
