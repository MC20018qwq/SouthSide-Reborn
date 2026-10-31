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
import dev.southside.event.MethodListener;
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
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.Generated;
import lombok.SneakyThrows;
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

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   public void shutdown() {
      label29: {
         IOException ioException;
          {
              Configurable[] configurables = getConfigurables();
              if (configurables == null) {
                  if (!this.shutdownStarted.compareAndSet(false, true)) {
                      return;
                  }

                  EventManager.instance.postInitEvent();
              }

              try {
                  this.moduleManager.saveToFile();
                  break label29;
              } catch (IOException ioException2) {
                  ioException = ioException2;
                  boolean flag = false;
              }
          }

         IOException ioException3 = ioException;
         ioException3.printStackTrace();
      }

      NanoVgCleanup.shutdown();
      DeepSeekChatClient.resetHistory();
      EventManager.instance.postShutdownEvent();
      NelServerLauncher.bfv2().bfw$p();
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
      Logger logger = LOGGER;
      String str = "3<=8";
      Objects.requireNonNull(logger).info(str);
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

   @SneakyThrows
   public void init() {
      Logger logger = LOGGER;
      Objects.requireNonNull(logger).info("Start Initializing");
      Configurable[] configurables = getConfigurables();
      register$fa(bus(this), this, null);
      String[] strs = new String[]{"dev/southside/util/OwnBedTracker", "cht"};
      Object obj = bus(this);
      register$fb(obj, OwnBedTracker.instance, null);
      strs = new String[]{"dev/southside/util/misc/FreecamBridge", "ct"};
      obj = bus(this);
      register$fb(obj, FreecamBridge.INSTANCE, null);
      strs = new String[]{"dev/southside/util/network/BlinkPacketQueue", "bwr"};
      obj = bus(this);
      register$fb(obj, BlinkPacketQueue.instance, null);
      strs = new String[]{"dev/southside/util/path/PathFinder", "cid"};
      obj = bus(this);
      register$fb(obj, PathFinder.INSTANCE, null);
      Object obj2 = bus(this);
      register$fb(obj2, AttackCounter.instance, null);
      obj2 = bus(this);
      register$fb(obj2, ClientIdentitySync.INSTANCE, null);
      obj2 = bus(this);
      register$fb(obj2, IrcManager.instance, null);
      ChestTracker chestTracker = new ChestTracker();
      this.chestTracker = chestTracker;
      obj2 = bus(this);
      register$fb(obj2, this.chestTracker, null);
      StickerManager stickerManager = new StickerManager();
      this.stickerManager = stickerManager;
      ProgressBarRenderer progressBarRenderer = new ProgressBarRenderer();
      this.progressBarRenderer = progressBarRenderer;
      obj2 = bus(this);
      register$fb(obj2, this.progressBarRenderer, null);
      Identifier identifier = Identifier.of("southside", "g/pos_color.vert");
      ShaderStage shaderStage = ShaderRegistry.createShader(identifier, "v_pos_color", ShaderType.VERTEX);
      Identifier identifier2 = Identifier.of("southside", "g/pos_color.frag");
      ShaderStage shaderStage2 = ShaderRegistry.createShader(identifier2, "f_pos_color", ShaderType.FRAGMENT);
      ShaderStage[] shaderStages = new ShaderStage[]{shaderStage, shaderStage2};
      String str = "dev/southside/render/ShaderStage";
      Object obj3 = null;
      obj = ShaderRegistry.createShader(shaderStages);
      strs = new String[]{"asz", "TRIANGLES"};
      MeshBuilder meshBuilder = new MeshBuilder((GlProgram)obj, VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES);
      MeshBuffers.quadBatch = meshBuilder;
      strs = new String[]{"acw", "DEBUG_LINES"};
      meshBuilder = new MeshBuilder((GlProgram)obj, VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES);
      MeshBuffers.lineBatch = meshBuilder;
      long l = NanoVGGL3.nvgCreate(3);
      NanoVgCleanup.nvgContextHandle = l;
      l = NanoVgCleanup.nvgContextHandle;
      NanoVG.nvgShapeAntiAlias(l, true);
      GL.createCapabilities();
      NanoVg fontManager = NanoVg.fontManager;
      l = NanoVgCleanup.nvgContextHandle;
      NanoVg nanoVg = Objects.requireNonNull(fontManager);
      Long longValue = l;
      nanoVg.init(longValue);
      FontRenderer2 fontRenderer2 = new FontRenderer2("harmony", "harmony");
      FontManager.defaultFont = fontRenderer2;
      List fonts = FontManager.fonts;
      fontRenderer2 = FontManager.defaultFont;
      Objects.requireNonNull(fonts).add(fontRenderer2);
      log("aab");
      ImmediateVertexBuffer immediateVertexBuffer = new ImmediateVertexBuffer(16384);
      RenderBuffers.guiQuadBuffer = immediateVertexBuffer;
      log("dick");
      ImmediateVertexBuffer immediateVertexBuffer2 = new ImmediateVertexBuffer(2097152);
      RenderBuffers.textBuffer = immediateVertexBuffer2;
      ModuleManager moduleManager = new ModuleManager();
      this.moduleManager = moduleManager;
      ModuleManager moduleManager2 = Objects.requireNonNull(this.moduleManager);
      Long longValue2 = 25836187916517L;
      moduleManager2.init(longValue2);
      ConfigManager configManager = new ConfigManager();
      this.configManager = configManager;
      Objects.requireNonNull(this.configManager).loadConfigFiles();
      CommandManager commandManager = new CommandManager();
      this.commandManager = commandManager;
      CommandManager commandManager2 = Objects.requireNonNull(this.commandManager);
      Long longValue3 = 39971904249615L;
      commandManager2.findCommand(longValue3);
      FriendManager friendManager = new FriendManager();
      this.friendManager = friendManager;
      DeepSeekChatClient.initialize(new Object[]{12084954029496L});
      new RotationUtil();
      MovementUtil movementUtil = new MovementUtil();
      MovementUtil movementUtil2 = Objects.requireNonNull(movementUtil);
      obj3 = new Object[]{19204226880458L};
      movementUtil2.resetToDefaults();
      NameProtectManager.initialize();
      ConfigSaveHandler configSaveHandler = Objects.requireNonNull(ConfigSaveHandler.instance);
      Long longValue4 = 117539022590551L;
      configSaveHandler.onClientInit(longValue4);
      log("Finish Initializing");
      UserUUIDList.U();
      Runtime runtime = Runtime.getRuntime();
      Runnable runnable = this::shutdown;
      Thread thread = new Thread(runnable);
      Objects.requireNonNull(runtime).addShutdownHook(thread);
      if (configurables != null) {
         Configurable.setGlobalFlag(false);
      }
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
      Configurable[] configurables2 = configurables;
      this.scheduler = Executors.newSingleThreadScheduledExecutor();
      this.shutdownStarted = new AtomicBoolean(false);
      INSTANCE = this;
      if (configurables2 == null && !DIRECTORY.exists()) {
         boolean flag = DIRECTORY.mkdirs();
      }
   }

   static {
      Object[][] objs = new Object[51][9];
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
   public void setSelfMessageFlag(boolean flag) {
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
   public AtomicBoolean getInitializedFlag() {
      return this.shutdownStarted;
   }

   @Generated
   public IEventBus getEventBus() {
      return this.eventBus;
   }

   private static Object bus(Object obj) throws Throwable {
      return ((Southside)obj).eventBus;
   }

   private static void log(String str) throws Throwable {
      Logger logger = LOGGER;
      Objects.requireNonNull(logger).info(str);
   }

   private static void register$fa(Object obj, Object obj2, String str) throws Throwable {
      IEventBus iEventBus = Objects.requireNonNull((IEventBus)obj);
      Object[] objs = new Object[]{21858004223166L, obj2};
      Object obj3 = iEventBus;
      iEventBus = (IEventBus)obj3;
      Object[] objs2 = objs;
      iEventBus.registerListenerObject(objs2[1]);
   }

   private static void register$fb(Object obj, Object obj2, String str) throws Throwable {
      IEventBus iEventBus = Objects.requireNonNull((IEventBus)obj);
      Object[] objs = new Object[]{124473450299830L, obj2};
      Object obj3 = iEventBus;
      iEventBus = (IEventBus)obj3;
      Object[] objs2 = objs;
      iEventBus.postArray((Long)objs2[0], objs2[1]);
   }

   public static class EventBusProxy extends EventBus {
      @SneakyThrows
      public static Lookup byt(Method method, Class clazz) throws InvocationTargetException, IllegalAccessException {
         return (Lookup)method.invoke(null, clazz, MethodHandles.lookup());
      }

      EventBusProxy(Southside southside) {
         this.registerLambdaListener(new Object[]{"", (MethodListener.LambdaLookupProvider)Southside.EventBusProxy::byt});
      }
   }
}
