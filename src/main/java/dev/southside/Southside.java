package dev.southside;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.southside.auth.LoginService;
import dev.southside.bridge.HoldScreen;
import dev.southside.bridge.LaunchBridge;
import dev.southside.manager.CommandManager;
import dev.southside.manager.ConfigManager;
import cc.polyfrost.oneconfig.internal.OneConfig;
import dev.southside.orbit.EventBus;
import cc.polyfrost.oneconfig.events.EventManager;
import dev.southside.orbit.IEventBus;
import dev.southside.render.ProgressBarOverlay;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.misc.AntiNick;
import dev.southside.player.FriendManager;
import dev.southside.render.FontManager;
import dev.southside.render.nanovg.NanoVgFontRenderer;
import dev.southside.render.GlProgram;
import cc.polyfrost.oneconfig.platform.impl.ImmediateVertexBuffer;
import cc.polyfrost.oneconfig.platform.impl.RenderBuffers;
import dev.southside.render.ShaderRegistry;
import dev.southside.render.ShaderStage;
import dev.southside.render.ShaderType;
import dev.southside.render.StickerManager;
import dev.southside.render.nanovg.NanoVgCleanup;
import dev.southside.utils.AttackCounter;
import dev.southside.manager.IrcManager;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.text.NameProtectManager;
import dev.southside.utils.OwnBedTracker;
import dev.southside.utils.player.MovementUtils;
import dev.southside.utils.misc.BlinkUtils;
import dev.southside.utils.path.PathFinder;
import dev.southside.utils.player.PlayerUtils;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.render.Render3D;
import dev.southside.utils.render.MeshBuilder;
import cc.polyfrost.oneconfig.renderer.font.FontHelper;
import dev.southside.world.ChestTracker;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL;
import wtf.southside.WebsocketClient;

public class Southside implements ClientModInitializer, MinecraftInstance {
   public static String NAME = "Southside";
   public static String VERSION = "2.3.3";
   public static Logger LOGGER = LogManager.getLogger("Southside");
   public static File DIRECTORY = new File(MinecraftClient.getInstance().runDirectory, "Southside-nextgen-reborn");
   public static Southside INSTANCE;
   public static Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public IEventBus eventBus;
   public ModuleManager moduleManager;
   public CommandManager commandManager;
   public ConfigManager configManager;
   public FriendManager friendManager;
   public ProgressBarOverlay progressBarOverlay;
   public boolean initialized;
   public ChestTracker chestTracker;
   public StickerManager stickerManager;
   public ScheduledExecutorService scheduler;
   public AtomicBoolean shutdownStarted;
   private final LoginService loginService = LaunchBridge.service();
   private boolean entryStarted;
   private boolean managersStarted;
   private boolean activating;
   private boolean startupFailed;
   private long nextSocketAttempt;

   public void shutdown() {
      if (!this.shutdownStarted.compareAndSet(false, true)) {
         return;
      }

      try {
         if (this.moduleManager != null) this.moduleManager.saveToFile();
      } catch (IOException exception) {
         Southside.LOGGER.error("Unexpected error in Southside", exception);
      }

      this.loginService.close();
      LaunchBridge.dispose();
      WebsocketClient.getInstance().disconnect();
      this.scheduler.shutdownNow();
      NanoVgCleanup.shutdown();
      if (this.managersStarted) EventManager.INSTANCE.postShutdownEvent();
   }

   public ChestTracker getChestTracker() {
      return this.chestTracker;
   }

   public FriendManager getFriendManager() {
      return this.friendManager;
   }

   @Override
   public void onInitializeClient() {
      log("Loading Southside");
      AntiNick.registerPayloadType();
   }

   public StickerManager getStickerManager() {
      return this.stickerManager;
   }

   public ProgressBarOverlay getProgressBarOverlay() {
      return this.progressBarOverlay;
   }

   public ScheduledExecutorService getScheduler() {
      return this.scheduler;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   // Invoked from MixinMinecraftClient after Minecraft has created its rendering context.
   public void beginEntry() {
      initializeRenderResources();
      this.entryStarted = true;
      this.loginService.onChanged(() -> MinecraftClient.getInstance().execute(this::checkEntry));
      LaunchBridge.callbacks(() -> MinecraftClient.getInstance().execute(this::enterClient),
         () -> MinecraftClient.getInstance().execute(() -> MinecraftClient.getInstance().scheduleStop()));
      if (this.loginService.ready()) enterClient();
      else checkEntry();
      Runtime.getRuntime().addShutdownHook(new Thread(this.loginService::close, "southside-stop"));
   }

   public LoginService getLoginService() { return this.loginService; }
   public boolean entryRequired() { return this.entryStarted && !isOperational(); }
   public boolean isOperational() { return this.managersStarted && this.loginService.ready() && !this.startupFailed; }
   public String entryMessage() {
      return this.startupFailed ? "客户端初始化失败，请查看日志并重新启动" : this.loginService.message();
   }

   public void enterClient() {
      if (!this.loginService.ready() || this.activating || this.startupFailed) return;
      if (!this.managersStarted) {
         this.activating = true;
         try {
            initializeGrantedResources();
            registerEventListeners();
            initializeManagers();
            initializeClientUtilities();
            this.managersStarted = true;
         } catch (RuntimeException exception) {
            this.startupFailed = true;
            LOGGER.error("Client initialization failed; restart required", exception);
            return;
         } finally { this.activating = false; }
      }
      if (!this.loginService.ready()) return;
      WebsocketClient.getInstance().connect();
      MinecraftClient.getInstance().setScreen(new net.minecraft.client.gui.screen.TitleScreen());
   }

   /** Runs on the client thread; never performs network or hardware I/O. */
   public void checkEntry() {
      if (!this.entryStarted || this.shutdownStarted.get()) return;
      MinecraftClient mc = MinecraftClient.getInstance();
      if (!isOperational()) {
         WebsocketClient.getInstance().disconnect();
         BlinkUtils.queuedPackets.clear();
         BlinkUtils.blinking = false;
         BlinkUtils.replaying = false;
         dev.southside.manager.ServerPacketManager.releaseAll();
         dev.southside.manager.PingSpoofManager.delayedPackets.clear();
         dev.southside.manager.PingSpoofManager.delaying = false;
         if (mc.world != null) mc.disconnect();
         if (!(mc.currentScreen instanceof HoldScreen)) {
            mc.setScreen(new HoldScreen());
            LaunchBridge.show();
         }
      } else if (!WebsocketClient.getInstance().isConnected() && System.nanoTime() >= this.nextSocketAttempt) {
         this.nextSocketAttempt = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(15);
         WebsocketClient.getInstance().connect();
      }
   }

   private void registerEventListeners() {
      this.eventBus.registerListenerObject(this);
      subscribeEventListener(this.eventBus, OwnBedTracker.INSTANCE);
      subscribeEventListener(this.eventBus, MovementUtils.INSTANCE);
      subscribeEventListener(this.eventBus, BlinkUtils.instance);
      subscribeEventListener(this.eventBus, PathFinder.INSTANCE);
      subscribeEventListener(this.eventBus, AttackCounter.instance);
      subscribeEventListener(this.eventBus, IrcManager.INSTANCE);

      this.chestTracker = new ChestTracker();
      subscribeEventListener(this.eventBus, this.chestTracker);
      this.stickerManager = new StickerManager();
      this.progressBarOverlay = new ProgressBarOverlay();
      subscribeEventListener(this.eventBus, this.progressBarOverlay);
   }

   private void initializeGrantedResources() {
      ShaderStage vertexShader = ShaderRegistry.compileShader(this.loginService.resource(true), "v_pos_color", ShaderType.VERTEX);
      ShaderStage fragmentShader = ShaderRegistry.compileShader(this.loginService.resource(false), "f_pos_color", ShaderType.FRAGMENT);
      if (vertexShader == null || fragmentShader == null) throw new IllegalStateException("Invalid startup resources");
      GlProgram positionColorProgram = ShaderRegistry.createProgram(vertexShader, fragmentShader);
      if (positionColorProgram == null) throw new IllegalStateException("Startup program unavailable");
      Render3D.quadBatch = new MeshBuilder(positionColorProgram, VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES);
      Render3D.lineBatch = new MeshBuilder(positionColorProgram, VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES);
   }

   private void initializeRenderResources() {
      NanoVgCleanup.nvgContextHandle = NanoVGGL3.nvgCreate(3);
      NanoVG.nvgShapeAntiAlias(NanoVgCleanup.nvgContextHandle, true);
      GL.createCapabilities();
      FontHelper.INSTANCE.initialize(NanoVgCleanup.nvgContextHandle);

      FontManager.defaultFont = new NanoVgFontRenderer("harmony", "harmony");
      FontManager.fonts.add(FontManager.defaultFont);
      log("Initializing GUI vertex buffer");
      RenderBuffers.guiQuadBuffer = new ImmediateVertexBuffer(16384);
      log("Initializing text vertex buffer");
      RenderBuffers.textBuffer = new ImmediateVertexBuffer(2097152);
   }

   private void initializeManagers() {
      this.moduleManager = new ModuleManager();
      this.moduleManager.init();
      this.configManager = new ConfigManager();
      this.configManager.refreshConfigList();
      this.commandManager = new CommandManager();
      this.commandManager.init();
      this.friendManager = new FriendManager();
   }

   private void initializeClientUtilities() {
      new RotationUtils();
      new PlayerUtils().registerEvents();
      NameProtectManager.initialize();
      EventManager.INSTANCE.postInitEvent();
      OneConfig.INSTANCE.init();
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public Southside() {
      this.eventBus = new Southside.EventBusProxy(this);
      this.initialized = false;
      this.scheduler = Executors.newSingleThreadScheduledExecutor();
      this.shutdownStarted = new AtomicBoolean(false);
      INSTANCE = this;
      if (!DIRECTORY.exists()) {
         DIRECTORY.mkdirs();
      }
   }

   public void setInitialized(boolean initialized) {
      this.initialized = initialized;
   }

   public CommandManager getCommandManager() {
      return this.commandManager;
   }

   public ConfigManager getConfigManager() {
      return this.configManager;
   }

   public AtomicBoolean getShutdownStartedFlag() {
      return this.shutdownStarted;
   }

   public IEventBus getEventBus() {
      return this.eventBus;
   }

   private static void log(String message) {
      LOGGER.info(message);
   }

   private static void subscribeEventListener(IEventBus bus, Object listener) {
      bus.subscribe(listener);
   }

   public static class EventBusProxy extends EventBus {
      private final Southside owner;
      @Override public Object dispatch(Object event) {
         return owner.loginService.ready() && (owner.managersStarted || owner.activating) ? super.dispatch(event) : event;
      }
      @Override public dev.southside.orbit.ICancellable postCancellableEvent(dev.southside.orbit.ICancellable event) {
         return owner.loginService.ready() && (owner.managersStarted || owner.activating) ? super.postCancellableEvent(event) : event;
      }
      public static Lookup createPrivateLookup(Class<?> clazz) throws IllegalAccessException {
         return MethodHandles.privateLookupIn(clazz, MethodHandles.lookup());
      }

      EventBusProxy(Southside southside) {
         this.owner = southside;
         this.registerLambdaLookup(Southside.EventBusProxy::createPrivateLookup);
      }
   }
}
