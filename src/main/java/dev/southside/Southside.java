package dev.southside;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.southside.ai.DeepSeekChatClient;
import dev.southside.command.CommandManager;
import dev.southside.config.ConfigManager;
import dev.southside.config.ConfigSaveHandler;
import dev.southside.config.Configurable;
import dev.southside.event.EventBus;
import dev.southside.event.EventManager;
import dev.southside.event.IEventBus;
import dev.southside.gui.render.SvgIcon;
import dev.southside.hud.ProgressBarRenderer;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.ClientIdentitySync;
import dev.southside.netease.NelServerLauncher;
import dev.southside.player.FriendManager;
import dev.southside.render.FontManager;
import dev.southside.render.FontRenderer2;
import dev.southside.render.GlProgram;
import dev.southside.render.ImmediateVertexBuffer;
import dev.southside.render.RenderBuffers;
import dev.southside.render.ShaderRegistry;
import dev.southside.render.ShaderStage;
import dev.southside.render.ShaderType;
import dev.southside.render.StickerManager;
import dev.southside.render.nanovg.NanoVgCleanup;
import dev.southside.util.AttackCounter;
import dev.southside.util.IrcManager;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.NameProtectManager;
import dev.southside.util.OwnBedTracker;
import dev.southside.util.misc.FreecamBridge;
import dev.southside.util.network.BlinkPacketQueue;
import dev.southside.util.path.PathFinder;
import dev.southside.util.player.MovementUtil;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.render.MeshBuffers;
import dev.southside.util.render.MeshBuilder;
import dev.southside.util.render.NanoVg;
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
import wtf.southside.UserUUIDList;

public class Southside implements ClientModInitializer, MinecraftInstance {
   public static String NAME;
   public static String VERSION;
   public static Logger LOGGER;
   public static File DIRECTORY;
   public static Southside INSTANCE;
   public static Gson GSON;
   public static Configurable[] configurables;
   public IEventBus eventBus;
   public ModuleManager moduleManager;
   public CommandManager commandManager;
   public ConfigManager configManager;
   public FriendManager friendManager;
   public ProgressBarRenderer progressBarRenderer;
   public boolean initialized;
   public ChestTracker chestTracker;
   public StickerManager stickerManager;
   public ScheduledExecutorService scheduler;
   public AtomicBoolean shutdownStarted;

   public static Configurable[] getConfigurables() {
      return configurables;
   }

   public void shutdown() {
      if (getConfigurables() == null) {
         if (!this.shutdownStarted.compareAndSet(false, true)) {
            return;
         }
         EventManager.instance.postInitEvent();
      }

      try {
         this.moduleManager.saveToFile();
      } catch (IOException exception) {
         exception.printStackTrace();
      }

      NanoVgCleanup.shutdown();
      DeepSeekChatClient.resetHistory();
      EventManager.instance.postShutdownEvent();
      NelServerLauncher.getInstance().shutdown();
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
   public ProgressBarRenderer getProgressBarRenderer() {
      return this.progressBarRenderer;
   }

   @Generated
   public ScheduledExecutorService getScheduler() {
      return this.scheduler;
   }

   @Generated
   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   // Invoked from MinecraftClientMixin after Minecraft has created its rendering context.
   public void init() {
      log("Start Initializing");
      Configurable[] initialConfigurables = getConfigurables();

      registerEventListeners();
      initializeRenderResources();
      initializeManagers();
      initializeClientUtilities();

      log("Finish Initializing");
      UserUUIDList.startUuidSync();
      Runtime runtime = Runtime.getRuntime();
      Thread shutdownHook = new Thread(this::shutdown);
      Objects.requireNonNull(runtime).addShutdownHook(shutdownHook);
      if (initialConfigurables != null) {
         Configurable.setGlobalFlag(false);
      }
   }

   private void registerEventListeners() {
      Objects.requireNonNull(this.eventBus).registerListenerObject(this);
      subscribeEventListener(this.eventBus, OwnBedTracker.instance);
      subscribeEventListener(this.eventBus, FreecamBridge.INSTANCE);
      subscribeEventListener(this.eventBus, BlinkPacketQueue.instance);
      subscribeEventListener(this.eventBus, PathFinder.INSTANCE);
      subscribeEventListener(this.eventBus, AttackCounter.instance);
      subscribeEventListener(this.eventBus, ClientIdentitySync.INSTANCE);
      subscribeEventListener(this.eventBus, IrcManager.instance);

      this.chestTracker = new ChestTracker();
      subscribeEventListener(this.eventBus, this.chestTracker);
      this.stickerManager = new StickerManager();
      this.progressBarRenderer = new ProgressBarRenderer();
      subscribeEventListener(this.eventBus, this.progressBarRenderer);
   }

   private void initializeRenderResources() {
      ShaderStage vertexShader = ShaderRegistry.createShader(
         Identifier.of("southside", "g/pos_color.vert"), "v_pos_color", ShaderType.VERTEX
      );
      ShaderStage fragmentShader = ShaderRegistry.createShader(
         Identifier.of("southside", "g/pos_color.frag"), "f_pos_color", ShaderType.FRAGMENT
      );
      GlProgram positionColorProgram = ShaderRegistry.createShader(vertexShader, fragmentShader);
      MeshBuffers.quadBatch = new MeshBuilder(positionColorProgram, VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES);
      MeshBuffers.lineBatch = new MeshBuilder(positionColorProgram, VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES);

      NanoVgCleanup.nvgContextHandle = NanoVGGL3.nvgCreate(3);
      NanoVG.nvgShapeAntiAlias(NanoVgCleanup.nvgContextHandle, true);
      GL.createCapabilities();
      NanoVg fontManager = NanoVg.fontManager;
      long context = NanoVgCleanup.nvgContextHandle;
      Objects.requireNonNull(fontManager).init(context);

      FontManager.defaultFont = new FontRenderer2("harmony", "harmony");
      List<FontRenderer2> fonts = FontManager.fonts;
      FontRenderer2 defaultFont = FontManager.defaultFont;
      Objects.requireNonNull(fonts).add(defaultFont);
      log("Initializing GUI vertex buffer");
      RenderBuffers.guiQuadBuffer = new ImmediateVertexBuffer(16384);
      log("Initializing text vertex buffer");
      RenderBuffers.textBuffer = new ImmediateVertexBuffer(2097152);
   }

   private void initializeManagers() {
      this.moduleManager = new ModuleManager();
      Objects.requireNonNull(this.moduleManager).init(25836187916517L);
      this.configManager = new ConfigManager();
      Objects.requireNonNull(this.configManager).refreshConfigList();
      this.commandManager = new CommandManager();
      Objects.requireNonNull(this.commandManager).findCommand(39971904249615L);
      this.friendManager = new FriendManager();
   }

   private void initializeClientUtilities() {
      DeepSeekChatClient.initialize(new Object[]{12084954029496L});
      new RotationUtil();
      Objects.requireNonNull(new MovementUtil()).resetToDefaults();
      NameProtectManager.initialize();
      Objects.requireNonNull(ConfigSaveHandler.instance).onClientInit(117539022590551L);
   }

   @Generated
   public boolean isInitialized() {
      return this.initialized;
   }

   public Southside() {
      super();
      Configurable[] configurables = getConfigurables();
      this.eventBus = new Southside.EventBusProxy(this);
      this.initialized = false;
      this.scheduler = Executors.newSingleThreadScheduledExecutor();
      this.shutdownStarted = new AtomicBoolean(false);
      INSTANCE = this;
      if (configurables == null && !DIRECTORY.exists()) {
         DIRECTORY.mkdirs();
      }
   }

   static {
      if (getConfigurables() != null) {
         setConfigurables(new Configurable[3]);
      }

      NAME = "Southside";
      new SvgIcon(88077871408317L, "logo.svg");
      VERSION = "2.3.3";
      LOGGER = LogManager.getLogger("Southside");
      DIRECTORY = new File(MinecraftClient.getInstance().runDirectory, "Southside-nextgen");
      GSON = new GsonBuilder().setPrettyPrinting().create();
   }

   public static void setConfigurables(Configurable[] configurables2) {
      configurables = configurables2;
   }

   @Generated
   public void setInitialized(boolean flag) {
      this.initialized = flag;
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
