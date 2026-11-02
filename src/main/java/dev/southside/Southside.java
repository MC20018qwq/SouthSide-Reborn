package dev.southside;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.southside.auth.LoginService;
import dev.southside.manager.CommandManager;
import dev.southside.manager.ConfigManager;
import cc.polyfrost.oneconfig.internal.OneConfig;
import dev.southside.orbit.EventBus;
import cc.polyfrost.oneconfig.events.EventManager;
import dev.southside.orbit.IEventBus;
import dev.southside.render.ProgressBarOverlay;
import dev.southside.module.ModuleManager;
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
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.Generated;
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
   public static String NAME;
   public static String VERSION;
   public static Logger LOGGER;
   public static File DIRECTORY;
   public static Southside INSTANCE;
   public static Gson GSON;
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
   private LoginService loginService = LoginService.unavailable();

   public void shutdown() {
      if (!this.shutdownStarted.compareAndSet(false, true)) {
         return;
      }

      try {
         this.moduleManager.saveToFile();
      } catch (IOException exception) {
         exception.printStackTrace();
      }

      this.loginService.logout();
      WebsocketClient.getInstance().disconnect();
      NanoVgCleanup.shutdown();
      EventManager.INSTANCE.postShutdownEvent();
   }

   @Generated
   public ChestTracker getChestTracker() {
      return this.chestTracker;
   }

   @Generated
   public FriendManager getFriendManager() {
      return this.friendManager;
   }

   @Override
   public void onInitializeClient() {
      log("Loading Southside");
   }

   @Generated
   public StickerManager getStickerManager() {
      return this.stickerManager;
   }

   @Generated
   public ProgressBarOverlay getProgressBarOverlay() {
      return this.progressBarOverlay;
   }

   @Generated
   public ScheduledExecutorService getScheduler() {
      return this.scheduler;
   }

   public LoginService getLoginService() {
      return this.loginService;
   }

   public void setLoginService(LoginService replacement) {
      Objects.requireNonNull(replacement, "replacement");
      if (this.loginService != replacement) {
         this.loginService.logout();
         this.loginService = replacement;
      }
   }

   @Generated
   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   // Invoked from MixinMinecraftClient after Minecraft has created its rendering context.
   public void init() {
      log("Start Initializing");

      registerEventListeners();
      initializeRenderResources();
      initializeManagers();
      initializeClientUtilities();

      log("Finish Initializing");
      Runtime runtime = Runtime.getRuntime();
      Thread shutdownHook = new Thread(this::shutdown);
      Objects.requireNonNull(runtime).addShutdownHook(shutdownHook);
   }

   private void registerEventListeners() {
      Objects.requireNonNull(this.eventBus).registerListenerObject(this);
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

   private void initializeRenderResources() {
      ShaderStage vertexShader = ShaderRegistry.loadShader(
         Identifier.of("southside", "g/pos_color.vert"), "v_pos_color", ShaderType.VERTEX
      );
      ShaderStage fragmentShader = ShaderRegistry.loadShader(
         Identifier.of("southside", "g/pos_color.frag"), "f_pos_color", ShaderType.FRAGMENT
      );
      GlProgram positionColorProgram = ShaderRegistry.createProgram(vertexShader, fragmentShader);
      Render3D.quadBatch = new MeshBuilder(positionColorProgram, VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES);
      Render3D.lineBatch = new MeshBuilder(positionColorProgram, VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES);

      NanoVgCleanup.nvgContextHandle = NanoVGGL3.nvgCreate(3);
      NanoVG.nvgShapeAntiAlias(NanoVgCleanup.nvgContextHandle, true);
      GL.createCapabilities();
      FontHelper fontHelper = FontHelper.INSTANCE;
      long context = NanoVgCleanup.nvgContextHandle;
      Objects.requireNonNull(fontHelper).initialize(context);

      FontManager.defaultFont = new NanoVgFontRenderer("harmony", "harmony");
      List<NanoVgFontRenderer> fonts = FontManager.fonts;
      NanoVgFontRenderer defaultFont = FontManager.defaultFont;
      Objects.requireNonNull(fonts).add(defaultFont);
      log("Initializing GUI vertex buffer");
      RenderBuffers.guiQuadBuffer = new ImmediateVertexBuffer(16384);
      log("Initializing text vertex buffer");
      RenderBuffers.textBuffer = new ImmediateVertexBuffer(2097152);
   }

   private void initializeManagers() {
      this.moduleManager = new ModuleManager();
      Objects.requireNonNull(this.moduleManager).init();
      this.configManager = new ConfigManager();
      Objects.requireNonNull(this.configManager).refreshConfigList();
      this.commandManager = new CommandManager();
      Objects.requireNonNull(this.commandManager).init();
      this.friendManager = new FriendManager();
   }

   private void initializeClientUtilities() {
      new RotationUtils();
      new PlayerUtils().registerEvents();
      NameProtectManager.initialize();
      EventManager.INSTANCE.postInitEvent();
      Objects.requireNonNull(OneConfig.INSTANCE).init();
   }

   @Generated
   public boolean isInitialized() {
      return this.initialized;
   }

   public Southside() {
      super();
      this.eventBus = new Southside.EventBusProxy(this);
      this.initialized = false;
      this.scheduler = Executors.newSingleThreadScheduledExecutor();
      this.shutdownStarted = new AtomicBoolean(false);
      INSTANCE = this;
      if (!DIRECTORY.exists()) {
         DIRECTORY.mkdirs();
      }
   }

   static {
      NAME = "Southside";
      VERSION = "2.3.3";
      LOGGER = LogManager.getLogger("Southside");
      DIRECTORY = new File(MinecraftClient.getInstance().runDirectory, "Southside-nextgen");
      GSON = new GsonBuilder().setPrettyPrinting().create();
   }

   @Generated
   public void setInitialized(boolean initialized) {
      this.initialized = initialized;
   }

   @Generated
   public CommandManager getCommandManager() {
      return this.commandManager;
   }

   @Generated
   public ConfigManager getConfigManager() {
      return this.configManager;
   }

   @Generated
   public AtomicBoolean getShutdownStartedFlag() {
      return this.shutdownStarted;
   }

   @Generated
   public IEventBus getEventBus() {
      return this.eventBus;
   }

   private static void log(String message) {
      Objects.requireNonNull(LOGGER).info(message);
   }

   private static void subscribeEventListener(IEventBus bus, Object listener) {
      Objects.requireNonNull(bus).subscribe(listener);
   }

   public static class EventBusProxy extends EventBus {
      public static Lookup createPrivateLookup(Class<?> clazz) throws IllegalAccessException {
         return MethodHandles.privateLookupIn(clazz, MethodHandles.lookup());
      }

      EventBusProxy(Southside southside) {
         this.registerLambdaLookup(Southside.EventBusProxy::createPrivateLookup);
      }
   }
}
