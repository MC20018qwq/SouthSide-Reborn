package dev.southside.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.Southside;
import dev.southside.config.Configurable;
import dev.southside.hud.ArrayListHud;
import dev.southside.module.impl.client.Account;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.module.impl.client.MCF;
import dev.southside.module.impl.client.Notification;
import dev.southside.module.impl.client.Renders;
import dev.southside.module.impl.client.TabGUI;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.client.Theme;
import dev.southside.module.impl.client.Watermark;
import dev.southside.module.impl.combat.AntiFireball;
import dev.southside.module.impl.combat.AutoClicker;
import dev.southside.module.impl.combat.AutoCrystal;
import dev.southside.module.impl.combat.AutoKnockBack;
import dev.southside.module.impl.combat.AutoRod;
import dev.southside.module.impl.combat.BackTrack;
import dev.southside.module.impl.combat.BedAura;
import dev.southside.module.impl.combat.BowAimAssist;
import dev.southside.module.impl.combat.BowSpammer;
import dev.southside.module.impl.combat.Criticals;
import dev.southside.module.impl.combat.HitBox;
import dev.southside.module.impl.combat.KBController;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.combat.SuperKnockBack;
import dev.southside.module.impl.combat.TimerRange;
import dev.southside.module.impl.combat.TriggerBot;
import dev.southside.module.impl.combat.Velocity;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.AntiExploit;
import dev.southside.module.impl.misc.AntiStaff;
import dev.southside.module.impl.misc.AutoPixelParty;
import dev.southside.module.impl.misc.AutoPlay;
import dev.southside.module.impl.misc.AutoReply;
import dev.southside.module.impl.misc.BlockHunter;
import dev.southside.module.impl.misc.BundleDupe;
import dev.southside.module.impl.misc.ChatBypass;
import dev.southside.module.impl.misc.ClientSpoof;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.module.impl.misc.DiscordPresence;
import dev.southside.module.impl.misc.FakeLag;
import dev.southside.module.impl.misc.FuckOffHand;
import dev.southside.module.impl.misc.GodItemDetector;
import dev.southside.module.impl.misc.HackerDetector;
import dev.southside.module.impl.misc.MatchingBypass;
import dev.southside.module.impl.misc.MineGame;
import dev.southside.module.impl.misc.MurderFinder;
import dev.southside.module.impl.misc.ServerCrasher;
import dev.southside.module.impl.misc.Teams;
import dev.southside.module.impl.movement.FastWeb;
import dev.southside.module.impl.movement.Flight;
import dev.southside.module.impl.movement.GrimFly;
import dev.southside.module.impl.movement.InventoryMove;
import dev.southside.module.impl.movement.KeepSprint;
import dev.southside.module.impl.movement.LongJump;
import dev.southside.module.impl.movement.NoJumpDelay;
import dev.southside.module.impl.movement.NoPush;
import dev.southside.module.impl.movement.NoSlow;
import dev.southside.module.impl.movement.NoSlowTest;
import dev.southside.module.impl.movement.Speed;
import dev.southside.module.impl.movement.Spider;
import dev.southside.module.impl.movement.Sprint;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.movement.Timer;
import dev.southside.module.impl.player.AntiVoid;
import dev.southside.module.impl.player.AntiWeb;
import dev.southside.module.impl.player.AutoBucket;
import dev.southside.module.impl.player.AutoOffhand;
import dev.southside.module.impl.player.AutoPot;
import dev.southside.module.impl.player.AutoSoup;
import dev.southside.module.impl.player.AutoTool;
import dev.southside.module.impl.player.AutoTotem;
import dev.southside.module.impl.player.AutoTrap;
import dev.southside.module.impl.player.Blink;
import dev.southside.module.impl.player.BlockIn;
import dev.southside.module.impl.player.Eagle;
import dev.southside.module.impl.player.GhostHand;
import dev.southside.module.impl.player.HealthBypass;
import dev.southside.module.impl.player.InvManager;
import dev.southside.module.impl.player.KeyPearl;
import dev.southside.module.impl.player.NoFall;
import dev.southside.module.impl.player.Stealer2;
import dev.southside.module.impl.player.Stuck;
import dev.southside.module.impl.render.BedShow;
import dev.southside.module.impl.render.Chatting;
import dev.southside.module.impl.render.ChestESP;
import dev.southside.module.impl.render.Compass;
import dev.southside.module.impl.render.CriticalParticle;
import dev.southside.module.impl.render.CustomFOV;
import dev.southside.module.impl.render.Detector;
import dev.southside.module.impl.render.ESP2D;
import dev.southside.module.impl.render.FakerVSBin;
import dev.southside.module.impl.render.FullBright;
import dev.southside.module.impl.render.Glow;
import dev.southside.module.impl.render.HUD;
import dev.southside.module.impl.render.InventoryHUD;
import dev.southside.module.impl.render.IronESP;
import dev.southside.module.impl.render.Item2D;
import dev.southside.module.impl.render.ItemHighlight;
import dev.southside.module.impl.render.ItemHud;
import dev.southside.module.impl.render.ItemPhysics;
import dev.southside.module.impl.render.ItemTag;
import dev.southside.module.impl.render.KillEffect;
import dev.southside.module.impl.render.LineBreakFormattor;
import dev.southside.module.impl.render.NameProtect;
import dev.southside.module.impl.render.NameTags;
import dev.southside.module.impl.render.NoRender;
import dev.southside.module.impl.render.OldHitting;
import dev.southside.module.impl.render.PlayerAppearance;
import dev.southside.module.impl.render.PotionEffects;
import dev.southside.module.impl.render.ScoreBoard;
import dev.southside.module.impl.render.TNTips;
import dev.southside.module.impl.render.TargetHUD;
import dev.southside.module.impl.render.Trajectories;
import dev.southside.module.impl.render.ViewClip;
import dev.southside.module.impl.render.WorldManager;
import dev.southside.module.impl.world.AntiLiquid;
import dev.southside.module.impl.world.ChestAura;
import dev.southside.module.impl.world.ChestWreck;
import dev.southside.module.impl.world.EntityEditor;
import dev.southside.module.impl.world.FastPlace;
import dev.southside.module.impl.world.LightningTracker;
import dev.southside.module.impl.world.Scaffold;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import lombok.Generated;
import lombok.SneakyThrows;
import net.minecraft.util.Formatting;

public class ModuleManager {
   public static File MODULES_FILE = Southside.DIRECTORY.toPath().resolve("module.json").toFile();
   public static boolean firstLaunch;
   public static Object keySeed;
   public List<Module> modules = new ArrayList<>();

   @SneakyThrows
   public void init() {
      Southside.INSTANCE.getEventBus().subscribe(this);
      this.registerModule(new dev.southside.module.impl.client.ArrayList());
      this.registerModule(new ClientSettings());
      this.registerModule(new Notification());
      this.registerModule(new Watermark());
      this.registerModule(new Targets());
      this.registerModule(new Renders());
      this.registerModule(new TabGUI());
      this.registerModule(new Account());
      this.registerModule(new SuperKnockBack());
      this.registerModule(new KBController());
      this.registerModule(new AutoKnockBack());
      this.registerModule(new BowAimAssist());
      this.registerModule(new BowSpammer());
      this.registerModule(new AntiFireball());
      this.registerModule(new AutoClicker());
      this.registerModule(new AutoCrystal());
      this.registerModule(new TimerRange());
      this.registerModule(new TriggerBot());
      this.registerModule(new BedAura());
      this.registerModule(new Criticals());
      this.registerModule(new BackTrack());
      this.registerModule(new Velocity());
      this.registerModule(new KillAura());
      this.registerModule(new AutoSoup());
      this.registerModule(new AutoPot());
      this.registerModule(new AutoRod());
      this.registerModule(new HitBox());
      this.registerModule(new DiscordPresence());
      this.registerModule(new GodItemDetector());
      this.registerModule(new HackerDetector());
      this.registerModule(new AutoPixelParty());
      this.registerModule(new MatchingBypass());
      this.registerModule(new ServerCrasher());
      this.registerModule(new FuckOffHand());
      this.registerModule(new MurderFinder());
      this.registerModule(new AntiExploit());
      this.registerModule(new ClientSpoof());
      this.registerModule(new BundleDupe());
      this.registerModule(new ChatBypass());
      this.registerModule(new AutoReply());
      this.registerModule(new Disabler());
      this.registerModule(new AutoPlay());
      this.registerModule(new AntiStaff());
      this.registerModule(new FakeLag());
      this.registerModule(new AntiBot());
      this.registerModule(new Teams());
      this.registerModule(new MCF());
      this.registerModule(new MineGame());
      this.registerModule(new BlockHunter());
      this.registerModule(new InventoryMove());
      this.registerModule(new NoJumpDelay());
      this.registerModule(new KeepSprint());
      this.registerModule(new StrafeFix());
      this.registerModule(new LongJump());
      this.registerModule(new FastWeb());
      this.registerModule(new Flight());
      this.registerModule(new Spider());
      this.registerModule(new NoSlow());
      this.registerModule(new NoSlowTest());
      this.registerModule(new NoPush());
      this.registerModule(new Sprint());
      this.registerModule(new Speed());
      this.registerModule(new Timer());
      this.registerModule(new GrimFly());
      this.registerModule(new HealthBypass());
      this.registerModule(new AutoOffhand());
      this.registerModule(new InvManager());
      this.registerModule(new AutoBucket());
      this.registerModule(new GhostHand());
      this.registerModule(new AutoTotem());
      this.registerModule(new Stealer2());
      this.registerModule(new AutoTrap());
      this.registerModule(new AntiVoid());
      this.registerModule(new AutoTool());
      this.registerModule(new KeyPearl());
      this.registerModule(new AntiWeb());
      this.registerModule(new NoFall());
      this.registerModule(new Blink());
      this.registerModule(new Stuck());
      this.registerModule(new Eagle());
      this.registerModule(new BlockIn());
      this.registerModule(new LightningTracker());
      this.registerModule(new AntiLiquid());
      this.registerModule(new ChestWreck());
      this.registerModule(new ChestAura());
      this.registerModule(new FastPlace());
      this.registerModule(new Scaffold());
      this.registerModule(new EntityEditor());
      this.registerModule(new LineBreakFormattor());
      this.registerModule(new PlayerAppearance());
      this.registerModule(new PotionEffects());
      this.registerModule(new ItemHighlight());
      this.registerModule(new Trajectories());
      this.registerModule(new NameProtect());
      this.registerModule(new ItemPhysics());
      this.registerModule(new ScoreBoard());
      this.registerModule(new FullBright());
      this.registerModule(new OldHitting());
      this.registerModule(new KillEffect());
      this.registerModule(new CriticalParticle());
      this.registerModule(new WorldManager());
      this.registerModule(new TargetHUD());
      this.registerModule(new Chatting());
      this.registerModule(new ChestESP());
      this.registerModule(new IronESP());
      this.registerModule(new CustomFOV());
      this.registerModule(new NoRender());
      this.registerModule(new ViewClip());
      this.registerModule(new Detector());
      this.registerModule(new NameTags());
      this.registerModule(new ItemTag());
      this.registerModule(new Item2D());
      this.registerModule(new ItemHud());
      this.registerModule(new BedShow());
      this.registerModule(new Compass());
      this.registerModule(new ESP2D());
      this.registerModule(new Theme());
      this.registerModule(new Glow());
      this.registerModule(new HUD());
      this.registerModule(new TNTips());
      this.registerModule(new FakerVSBin());
      this.registerModule(new InventoryHUD());
      Iterator<Module> initializingModules = this.modules.iterator();

      while (initializingModules.hasNext()) {
         Module module = initializingModules.next();
         module.attachToDescriptor();
         boolean enabledByDefault = module.isEnabledByDefault();
         if (enabledByDefault) {
            module.setEnabled(true);
         }
      }

      this.loadFromFile();
      Iterator<Module> configuredModules = this.modules.iterator();

      while (configuredModules.hasNext()) {
         Module module = configuredModules.next();
         module.queueConfigReload();
         module.runCallbackAndRebuildOptions();
      }
   }

   public static void loadModuleFromJson(JsonObject configuration, Module module) {
      module.deserialize(configuration);
   }

   public static boolean hasExactClass(Class moduleClass, Module module) {
      return module.getClass().equals(moduleClass);
   }

   @SneakyThrows
   public void saveToFile() throws IOException {
      if (!MODULES_FILE.exists()) {
         MODULES_FILE.createNewFile();
      }

      JsonObject moduleConfigurations = new JsonObject();

      for (Module module : Southside.INSTANCE.getModuleManager().getConfigModules()) {
         JsonObject moduleConfiguration = module.serialize();
         moduleConfigurations.add(module.descriptor.name, moduleConfiguration);
      }

      PrintWriter writer = new PrintWriter(new FileWriter(MODULES_FILE));
      writer.println(Southside.GSON.toJson((JsonElement)moduleConfigurations));
      writer.close();
   }

   public static boolean matchesName(String name, Module module) {
      return module.getName().equalsIgnoreCase(name);
   }

   public String getArrayListLabelGradient(Module module) {
      if (ArrayListHud.showSuffix.getValue()) {
         return module.getInfoText().isEmpty() ? module.getName() : String.format("%s %s%s", module.getName(), Formatting.GRAY, module.getInfoText());
      } else {
         return module.getName();
      }
   }

   @Generated
   public List<Module> getConfigModules() {
      return this.modules;
   }

   static {
      setFirstLaunch(false);
   }

   public static boolean isInCategory(Category category, Module module) {
      return module.getCategory() == category;
   }

   public static void loadFromJsonElement(JsonElement configurationData, Module module) {
      JsonObject moduleConfigurations = configurationData.getAsJsonObject();
      if (moduleConfigurations.has(module.descriptor.name)) {
         module.load(moduleConfigurations);
      }
   }

   @SneakyThrows
   public void loadFromFile() throws IOException {
      if (!MODULES_FILE.exists()) {
         this.saveToFile();
      }

      JsonElement configurationData = JsonParser.parseReader(new BufferedReader(new FileReader(MODULES_FILE)));
      if (!(configurationData instanceof JsonNull)) {
         JsonObject moduleConfigurations = configurationData.getAsJsonObject();
         this.modules.forEach(module -> loadModuleFromJson(moduleConfigurations, module));
         this.saveToFile();
      }
   }

   public void registerModule(Module module) {
      String moduleName = module.getName();
      String capturedModuleName = moduleName;
      if (this.modules.stream().filter(existingModule -> matchesName(capturedModuleName, existingModule)).findFirst().orElse(null) != null) {
         Southside.LOGGER.warn("Duplicate module: {}", module.getName());
      }

      this.modules.add(module);
   }

   public String getArrayListLabelPlain(Module module) {
      if (ArrayListHud.showSuffix.getValue()) {
         return module.getInfoText().isEmpty() ? module.getName() : String.format("%s %s", module.getName(), module.getInfoText());
      } else {
         return module.getName();
      }
   }

   public List getEnabledModules() {
      return this.modules.stream().filter(Configurable::isEnabled).toList();
   }

   public static boolean isFirstLaunch() {
      return firstLaunch;
   }

   public static void setFirstLaunch(boolean firstLaunchValue) {
      firstLaunch = firstLaunchValue;
   }

   public static boolean needsSmartReset() {
      boolean firstLaunch = isFirstLaunch();
      return !firstLaunch;
   }

   @SneakyThrows
   public void loadModulesFromFile(List<Module> modules) throws IOException {
      JsonElement configurationData = JsonParser.parseReader(new BufferedReader(new FileReader(MODULES_FILE)));
      if (!(configurationData instanceof JsonNull)) {
         modules.forEach(module -> loadFromJsonElement(configurationData, module));
      }
   }
}
