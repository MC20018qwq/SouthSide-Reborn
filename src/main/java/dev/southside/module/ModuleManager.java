package dev.southside.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.Southside;
import dev.southside.config.Configurable;
import dev.southside.event.IEventBus;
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
   public void init(Object obj) {
      if (obj != null) {
         boolean flag = obj instanceof Long;
      }

      Object obj2 = keySeed;
      boolean flag2 = obj2 instanceof Number;
      Southside southside = Southside.INSTANCE;
      IEventBus eventBus = southside.getEventBus();
      Object[] objs = new Object[]{124473450299830L, this};
      IEventBus iEventBus = eventBus;
      Object[] objs2 = objs;
      iEventBus.postArray((Long)objs2[0], objs2[1]);
      register(this, new dev.southside.module.impl.client.ArrayList());
      register(this, new ClientSettings());
      register(this, new Notification());
      register(this, new Watermark());
      register(this, new Targets());
      register(this, new Renders());
      register(this, new TabGUI());
      register(this, new Account());
      register(this, new SuperKnockBack());
      register(this, new KBController());
      register(this, new AutoKnockBack());
      register(this, new BowAimAssist());
      register(this, new BowSpammer());
      register(this, new AntiFireball());
      register(this, new AutoClicker());
      register(this, new AutoCrystal());
      register(this, new TimerRange());
      register(this, new TriggerBot());
      register(this, new BedAura());
      register(this, new Criticals());
      register(this, new BackTrack());
      register(this, new Velocity());
      register(this, new KillAura());
      register(this, new AutoSoup());
      register(this, new AutoPot());
      register(this, new AutoRod());
      register(this, new HitBox());
      register(this, new DiscordPresence());
      register(this, new GodItemDetector());
      register(this, new HackerDetector());
      register(this, new AutoPixelParty());
      register(this, new MatchingBypass());
      register(this, new ServerCrasher());
      register(this, new FuckOffHand());
      register(this, new MurderFinder());
      register(this, new AntiExploit());
      register(this, new ClientSpoof());
      register(this, new BundleDupe());
      register(this, new ChatBypass());
      register(this, new AutoReply());
      register(this, new Disabler());
      register(this, new AutoPlay());
      register(this, new AntiStaff());
      register(this, new FakeLag());
      register(this, new AntiBot());
      register(this, new Teams());
      register(this, new MCF());
      register(this, new MineGame());
      register(this, new BlockHunter());
      register(this, new InventoryMove());
      register(this, new NoJumpDelay());
      register(this, new KeepSprint());
      register(this, new StrafeFix());
      register(this, new LongJump());
      register(this, new FastWeb());
      register(this, new Flight());
      register(this, new Spider());
      register(this, new NoSlow());
      register(this, new NoSlowTest());
      register(this, new NoPush());
      register(this, new Sprint());
      register(this, new Speed());
      register(this, new Timer());
      register(this, new GrimFly());
      register(this, new HealthBypass());
      register(this, new AutoOffhand());
      register(this, new InvManager());
      register(this, new AutoBucket());
      register(this, new GhostHand());
      register(this, new AutoTotem());
      register(this, new Stealer2());
      register(this, new AutoTrap());
      register(this, new AntiVoid());
      register(this, new AutoTool());
      register(this, new KeyPearl());
      register(this, new AntiWeb());
      register(this, new NoFall());
      register(this, new Blink());
      register(this, new Stuck());
      register(this, new Eagle());
      register(this, new BlockIn());
      register(this, new LightningTracker());
      register(this, new AntiLiquid());
      register(this, new ChestWreck());
      register(this, new ChestAura());
      register(this, new FastPlace());
      register(this, new Scaffold());
      register(this, new EntityEditor());
      register(this, new LineBreakFormattor());
      register(this, new PlayerAppearance());
      register(this, new PotionEffects());
      register(this, new ItemHighlight());
      register(this, new Trajectories());
      register(this, new NameProtect());
      register(this, new ItemPhysics());
      register(this, new ScoreBoard());
      register(this, new FullBright());
      register(this, new OldHitting());
      register(this, new KillEffect());
      register(this, new CriticalParticle());
      register(this, new WorldManager());
      register(this, new TargetHUD());
      register(this, new Chatting());
      register(this, new ChestESP());
      register(this, new IronESP());
      register(this, new CustomFOV());
      register(this, new NoRender());
      register(this, new ViewClip());
      register(this, new Detector());
      register(this, new NameTags());
      register(this, new ItemTag());
      register(this, new Item2D());
      register(this, new ItemHud());
      register(this, new BedShow());
      register(this, new Compass());
      register(this, new ESP2D());
      register(this, new Theme());
      register(this, new Glow());
      register(this, new HUD());
      register(this, new TNTips());
      register(this, new FakerVSBin());
      register(this, new InventoryHUD());
      Object obj3 = iterator(this);

      while (hasNext(obj3)) {
         Object obj4 = next(obj3);
         moduleCall$sf(obj4, null);
         boolean flag3 = ((Module)obj4).isEnabledByDefault();
         if (flag3) {
            moduleCall$sh(obj4, null, 56342872440412L, true);
         }
      }

      ModuleManager moduleManager = this;
      Object[] objs3 = new Object[]{37165307103083L};
      moduleManager.loadFromFile();
      Object obj5 = iterator(this);

      while (hasNext(obj5)) {
         Object obj6 = next(obj5);
         moduleCall$sg(obj6, null, 61779652137887L);
         moduleCall$cjf(obj6, null, 16963854564335L);
      }
   }

   public static void loadModuleFromJson(JsonObject jsonObject, Module module) {
      module.deserialize(jsonObject);
   }

   public static boolean isInstanceOfClass(Class clazz, Module module) {
      return module.getClass().equals(clazz);
   }

   @SneakyThrows
   public void saveToFile() throws IOException {
      if (!MODULES_FILE.exists()) {
         MODULES_FILE.createNewFile();
      }

      JsonObject jsonObject = new JsonObject();

      for (Module module : Southside.INSTANCE.getModuleManager().getConfigModules()) {
         JsonObject jsonObject2 = module.deserialize();
         jsonObject.add(module.descriptor.name, jsonObject2);
      }

      PrintWriter printWriter = new PrintWriter(new FileWriter(MODULES_FILE));
      printWriter.println(Southside.GSON.toJson((JsonElement)jsonObject));
      printWriter.close();
   }

   public static boolean matchesName(String str, Module module) {
      return module.getName().equalsIgnoreCase(str);
   }

   public String getArrayListLabelGradient(Module module) {
      if (ArrayListHud.showSuffix.getValue()) {
         String str;
         if (module.cja$p().isEmpty()) {
            str = module.getName();
         } else {
            str = String.format("%s %s%s", module.getName(), Formatting.GRAY, module.cja$p());
         }

         return str;
      } else {
         return module.getName();
      }
   }

   @Generated
   public List<Module> getConfigModules() {
      return this.modules;
   }

   static {
      Object[][] objs = new Object[126][9];
      setFirstLaunch(false);
   }

   public static boolean isInCategory(Category category, Module module) {
      boolean flag;
      if (module.getCategory() == category) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static void loadFromJsonElement(JsonElement jsonElement, Module module) {
      JsonObject asJsonObject = jsonElement.getAsJsonObject();
      if (asJsonObject.has(module.descriptor.name)) {
         module.load(asJsonObject);
      }
   }

   @SneakyThrows
   public void loadFromFile() throws IOException {
      if (!MODULES_FILE.exists()) {
         this.saveToFile();
      }

      JsonElement jsonElement = JsonParser.parseReader(new BufferedReader(new FileReader(MODULES_FILE)));
      if (!(jsonElement instanceof JsonNull)) {
         JsonObject asJsonObject = jsonElement.getAsJsonObject();
         this.modules.forEach(var1 -> loadModuleFromJson(asJsonObject, var1));
         this.saveToFile();
      }
   }

   public void registerModule(Module module2) {
      String str = module2.getName();
      String str2 = str;
      if (this.modules.stream().filter(var1x -> matchesName(str2, var1x)).findFirst().orElse(null) != null) {
         Southside.LOGGER.warn("Duplicate module: {}", module2.getName());
      }

      this.modules.add(module2);
   }

   public String getArrayListLabelPlain(Module module) {
      if (ArrayListHud.showSuffix.getValue()) {
         String str;
         if (module.cja$p().isEmpty()) {
            str = module.getName();
         } else {
            str = String.format("%s %s", module.getName(), module.cja$p());
         }

         return str;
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

   public static void setFirstLaunch(boolean flag) {
      firstLaunch = flag;
   }

   public static boolean needsSmartReset() {
      boolean flag = isFirstLaunch();
      return !flag;
   }

   @SneakyThrows
   public void loadModulesFromFile(List<Module> modules) throws IOException {
      JsonElement jsonElement = JsonParser.parseReader(new BufferedReader(new FileReader(MODULES_FILE)));
      if (!(jsonElement instanceof JsonNull)) {
         modules.forEach(var1x -> loadFromJsonElement(jsonElement, var1x));
      }
   }

   private static void register(Object obj, Object obj2) throws Throwable {
      ((ModuleManager)obj).registerModule((Module)obj2);
   }

   private static Object iterator(Object obj) throws Throwable {
      ModuleManager moduleManager = (ModuleManager)obj;
      List modules = moduleManager.modules;
      return modules.iterator();
   }

   private static boolean hasNext(Object obj) throws Throwable {
      return ((Iterator)obj).hasNext();
   }

   private static Object next(Object obj) throws Throwable {
      return (Module)((Iterator)obj).next();
   }

   private static void moduleCall$sf(Object obj, String str, Object... objs) throws Throwable {
      Object[] objs2 = new Object[]{objs};
      ((Module)obj).attachToDescriptor();
   }

   private static void moduleCall$sh(Object obj, String str, Object... objs) throws Throwable {
      Module module = (Module)obj;
      Object[] objs2 = objs;
      module.setEnabledSilently((Boolean)objs2[1]);
   }

   private static void moduleCall$sg(Object obj, String str, Object... objs) throws Throwable {
      ((Module)obj).queueConfigReload();
   }

   private static void moduleCall$cjf(Object obj, String str, Object... objs) throws Throwable {
      ((Module)obj).runCallbackAndRebuildOptions();
   }
}
