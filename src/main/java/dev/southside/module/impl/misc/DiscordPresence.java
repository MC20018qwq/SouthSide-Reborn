package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.SetScreenEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.setting.TextSetting;
import dev.southside.util.RandomUtil;
import dev.southside.util.discord.DiscordActivity;
import dev.southside.util.discord.DiscordIpcClient;
import dev.southside.util.network.CustomPayloadManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.AddServerScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.DirectConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screen.option.ChatOptionsScreen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.option.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.option.SkinOptionsScreen;
import net.minecraft.client.gui.screen.option.SoundOptionsScreen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.EditGameRulesScreen;
import net.minecraft.client.gui.screen.world.EditWorldScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.realms.gui.screen.RealmsScreen;
import net.minecraft.util.Pair;

public class DiscordPresence extends Module {
   public final TextSetting line1Text1 = new TextSetting("Line 1 Text 1", "{player}", false, false, "First line message", 100, "{player}");
   public final TextSetting line1Text2 = new TextSetting("Line 1 Text 2", "{server}", false, false, "First line message", 100, "{server}");
   public final NumberSetting line1UpdateDelay = new NumberSetting("Line 1 Update Delay", 200, 80422696680799L, 50, 1000);
   public final ModeSetting line1SelectMode = new ModeSetting("Line 1 Select Mode", "Sequential", "Sequential", "Random");
   public final TextSetting line2Text1 = new TextSetting(
      "Line 2 Text 1", "Southside - {client.version}", false, false, "Second line message", 100, "Southside - {client.version}"
   );
   public final TextSetting line2Text2 = new TextSetting("Line 2 Text 2", "{player.mode} Mode", false, false, "Second line message", 100, "{player.mode} Mode");
   public final TextSetting line2Text3 = new TextSetting(
      "Line 2 Text 3", "Playing on {server.difficulty} difficulty.", false, false, "Second line message", 100, "Playing on {server.difficulty} difficulty."
   );
   public final TextSetting line2Text4 = new TextSetting(
      "Line 2 Text 4", "{server.player_count} Players online", false, false, "Second line message", 100, "{server.player_count} Players online"
   );
   public final NumberSetting line2UpdateDelay = new NumberSetting("Line 2 Update Delay", 200, 80422696680799L, 50, 1000);
   public final ModeSetting line2SelectMode = new ModeSetting("Line 2 Select Mode", "Sequential", "Sequential", "Random");
   public static final DiscordActivity activity = new DiscordActivity();
   public DiscordPresence.DiscordBadge currentBadge;
   public int badgeSwapTicks;
   public boolean forceRefresh;
   public boolean notInGameNotified;
   public final List<String> line1Texts = new ArrayList<>();
   public int line1UpdateTicks;
   public int line1SequentialIndex;
   public final List<String> line2Texts = new ArrayList<>();
   public int line2UpdateTicks;
   public int line2SequentialIndex;
   public static final List<Pair<String, String>> screenOverrides = new ArrayList<>();
   public static final String[] STRING_ARRAY = new String[]{
      "Changing options",
      "{server.player_count}",
      "{server.player_count} Players online",
      "First line message",
      "{server.player_count} Players online",
      "Second line message",
      "Loading world",
      "Singleplayer",
      "Line 1 Text 1",
      "Unknown",
      "me.jellysquid.mods.sodium.client",
      "Sequential",
      "Editing world",
      "{client.version}",
      "ru.vidtu.ias.screen.AccountScreen",
      "{player.mode}",
      "com.terraformersmc.modmenu.gui",
      "{server}",
      "Southside - {client.version}",
      "Discord Presence",
      "{server.difficulty}",
      "southside",
      "Line 2 Update Delay",
      "Creating world",
      "Playing on {server.difficulty} difficulty.",
      "Adding server",
      "Second line message",
      "Southside User",
      "Southside nextgen 1.20.4",
      "Selecting server",
      "Line 1 Select Mode",
      "南方Discord大王。",
      "Line 2 Text 4",
      "Main Menu",
      "Line 1 Text 2",
      "Southside User",
      "{server.difficulty}",
      "{player}",
      "Line 2 Text 1",
      "Playing on {server.difficulty} difficulty.",
      "Line 2 Text 2",
      "Survival",
      "Line 2 Select Mode",
      "Random",
      "Southside",
      "{server}",
      "{player}",
      "Browsing Realms",
      "Changing options",
      "Line 2 Text 3",
      "Switching account",
      "Spectator",
      "Looking at title screen",
      "{server.player_count}",
      "Sequential",
      "First line message",
      "Southside",
      "In main menu",
      "Line 1 Update Delay",
      "Reading credits",
      "Southside - {client.version}",
      "{player.mode} Mode",
      "Southside Next Generation",
      "Selecting world",
      "Connecting to server",
      "Random",
      "Browsing mods",
      "Creative",
      "{player.mode} Mode"
   };

   public String formatPlaceholders(String str) {
      if (str == null) {
         return "Southside";
      } else if (str.isEmpty()) {
         return "Southside";
      } else {
         String str2 = str;
         if (Southside.INSTANCE != null) {
            str2 = str.replace("{client.version}", Southside.VERSION);
         }

         if (Module.minecraftClient.getSession() != null) {
            str2 = str2.replace("{player}", Module.minecraftClient.getSession().getUsername());
         }

         if (Module.minecraftClient.player != null) {
            String str3;
            String str4;
            String str5;
            if (!Module.minecraftClient.player.isCreative()) {
               String str6 = "{player.mode}";
               if (!Module.minecraftClient.player.isSpectator()) {
                  String[] strs = STRING_ARRAY;
                  str5 = strs[41];
                  str4 = str6;
                  str3 = str2;
               } else {
                  str5 = "Spectator";
                  str4 = str6;
                  str3 = str2;
               }
            } else {
               str5 = "Creative";
               str4 = "{player.mode}";
               str3 = str2;
            }

            str2 = str3.replace(str4, str5);
         }

         if (Module.minecraftClient.getCurrentServerEntry() != null) {
            str2 = str2.replace("{server}", Module.minecraftClient.getCurrentServerEntry().name);
         } else if (Module.minecraftClient.isInSingleplayer()) {
            str2 = str2.replace("{server}", "Singleplayer");
         } else {
            str2 = str2.replace("{server}", "Main Menu");
         }

         if (Module.minecraftClient.getNetworkHandler() != null && Module.minecraftClient.getNetworkHandler().getPlayerList() != null) {
            int n = Module.minecraftClient.getNetworkHandler().getPlayerList().size();
            str2 = str2.replace("{server.player_count}", String.valueOf(n));
         } else {
            str2 = str2.replace("{server.player_count}", "0");
         }

         if (Module.minecraftClient.world != null) {
            str2 = str2.replace("{server.difficulty}", Module.minecraftClient.world.getDifficulty().getName());
         } else {
            str2 = str2.replace("{server.difficulty}", "Unknown");
         }

         return str2 != null && !str2.isEmpty() ? str2 : "Southside User";
      }
   }

   @Override
   public void onDisable() {
      DiscordIpcClient.disconnect();
   }

   public static void removeScreenOverride(String str) {
      screenOverrides.removeIf(var1 -> matchesScreenPrefix(str, var1));
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.fdx$0 == EventPhase.POST) {
         boolean flag = false;
         if (this.badgeSwapTicks < 200 && !this.forceRefresh) {
            this.badgeSwapTicks++;
         } else {
            this.currentBadge = this.currentBadge.opposite();
            this.currentBadge.applyToPresence();
            flag = true;
            this.badgeSwapTicks = 0;
         }

         if (CustomPayloadManager.isInGame()) {
            if (this.line1UpdateTicks < this.line1UpdateDelay.getValue().intValue() && !this.forceRefresh) {
               this.line1UpdateTicks++;
            } else {
               if (!this.line1Texts.isEmpty()) {
                  boolean flag2 = false;
                  int n = this.line1Texts.size();
                  long l = 111369695299358L;
                  int n2 = n;
                  int n3;
                  if (n2 - 0 <= 0) {
                     n3 = 0;
                  } else {
                     n3 = 0 + RandomUtil.random.nextInt(1, n2 - 0);
                  }

                  int n4 = n3;
                  ModeSetting line1SelectMode = this.line1SelectMode;
                  (new Object[1])[0] = "Sequential";
                  ModeSetting modeSetting = line1SelectMode;
                  String str = "Sequential";
                  if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
                     if (this.line1SequentialIndex >= this.line1Texts.size()) {
                        this.line1SequentialIndex = 0;
                     }

                     n4 = this.line1SequentialIndex++;
                  }

                  String str2 = this.line1Texts.get(n4);
                  str2 = this.formatPlaceholders(str2);
                  if (str2 != null && !str2.isEmpty()) {
                     activity.setDetails(str2);
                  } else {
                     activity.setDetails("Southside User");
                  }
               }

               flag = true;
               this.line1UpdateTicks = 0;
            }

            if (this.line2UpdateTicks < this.line2UpdateDelay.getValue().intValue() && !this.forceRefresh) {
               this.line2UpdateTicks++;
            } else {
               if (!this.line2Texts.isEmpty()) {
                  boolean flag3 = false;
                  int n5 = this.line2Texts.size();
                  long l2 = 111369695299358L;
                  int n6 = n5;
                  int n7;
                  if (n6 - 0 <= 0) {
                     n7 = 0;
                  } else {
                     n7 = 0 + RandomUtil.random.nextInt(1, n6 - 0);
                  }

                  int n8 = n7;
                  ModeSetting line2SelectMode = this.line2SelectMode;
                  (new Object[1])[0] = "Sequential";
                  ModeSetting modeSetting2 = line2SelectMode;
                  String str3 = "Sequential";
                  if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str3)) {
                     if (this.line2SequentialIndex >= this.line2Texts.size()) {
                        this.line2SequentialIndex = 0;
                     }

                     n8 = this.line2SequentialIndex++;
                  }

                  String str4 = this.line2Texts.get(n8);
                  str4 = this.formatPlaceholders(str4);
                  if (str4 != null && !str4.isEmpty()) {
                     activity.setState(str4);
                  } else {
                     activity.setState("Southside Next Generation");
                  }
               }

               flag = true;
               this.line2UpdateTicks = 0;
            }
         } else if (!this.notInGameNotified) {
            activity.setDetails(Module.minecraftClient.getSession().getUsername());
            if (Module.minecraftClient.currentScreen instanceof TitleScreen) {
               activity.setState("Looking at title screen");
            } else if (Module.minecraftClient.currentScreen instanceof SelectWorldScreen) {
               activity.setState("Selecting world");
            } else if (Module.minecraftClient.currentScreen instanceof CreateWorldScreen || Module.minecraftClient.currentScreen instanceof EditGameRulesScreen
               )
             {
               activity.setState("Creating world");
            } else if (Module.minecraftClient.currentScreen instanceof EditWorldScreen) {
               activity.setState("Editing world");
            } else if (Module.minecraftClient.currentScreen instanceof LevelLoadingScreen) {
               activity.setState("Loading world");
            } else if (Module.minecraftClient.currentScreen instanceof MultiplayerScreen) {
               activity.setState("Selecting server");
            } else if (Module.minecraftClient.currentScreen instanceof AddServerScreen) {
               activity.setState("Adding server");
            } else if (Module.minecraftClient.currentScreen instanceof ConnectScreen || Module.minecraftClient.currentScreen instanceof DirectConnectScreen) {
               activity.setState("Connecting to server");
            } else if (Module.minecraftClient.currentScreen instanceof OptionsScreen
               || Module.minecraftClient.currentScreen instanceof SkinOptionsScreen
               || Module.minecraftClient.currentScreen instanceof SoundOptionsScreen
               || Module.minecraftClient.currentScreen instanceof VideoOptionsScreen
               || Module.minecraftClient.currentScreen instanceof ControlsOptionsScreen
               || Module.minecraftClient.currentScreen instanceof LanguageOptionsScreen
               || Module.minecraftClient.currentScreen instanceof ChatOptionsScreen
               || Module.minecraftClient.currentScreen instanceof PackScreen
               || Module.minecraftClient.currentScreen instanceof AccessibilityOptionsScreen) {
               activity.setState("Changing options");
            } else if (Module.minecraftClient.currentScreen instanceof CreditsScreen) {
               activity.setState("Reading credits");
            } else if (Module.minecraftClient.currentScreen instanceof RealmsScreen) {
               activity.setState("Browsing Realms");
            } else {
               boolean flag4 = false;
               if (Module.minecraftClient.currentScreen != null) {
                  String name = Module.minecraftClient.currentScreen.getClass().getName();

                  for (Pair pair : screenOverrides) {
                     if (name.startsWith((String)pair.getLeft())) {
                        activity.setState((String)pair.getRight());
                        flag4 = true;
                        break;
                     }
                  }
               }

               if (!flag4) {
                  activity.setState("In main menu");
               }
            }

            flag = true;
         }

         if (flag) {
            DiscordIpcClient.setActivity(activity);
         }

         this.forceRefresh = false;
         boolean flag5;
         if (CustomPayloadManager.isInGame()) {
            flag5 = false;
         } else {
            flag5 = true;
         }

         this.notInGameNotified = flag5;
      }
   }

   public void replaceTextList(List list, List list2) {
      list2.clear();

      for (String str : (List<String>)list) {
         list2.add(str);
      }

      this.forceRefresh = true;
   }

   public DiscordPresence() {
      super(Category.Misc, "Discord Presence", "南方Discord大王。");
   }

   public void refreshLine1Texts() {
      ArrayList<String> strings;
      ArrayList arrayList;
      String str;
      label51: {
         strings = new ArrayList<>();
         ArrayList arrayList2;
         if (this.line2Text1.getValue() == null) {
            arrayList2 = strings;
         } else {
            if (!this.line2Text1.getValue().isEmpty()) {
               str = this.line2Text1.getValue();
               arrayList = strings;
               break label51;
            }

            arrayList2 = strings;
         }

         str = (String)this.line2Text1.azj$p();
         arrayList = arrayList2;
      }

      ArrayList arrayList3;
      String str2;
      label45: {
         arrayList.add(str);
         ArrayList arrayList4;
         if (this.line2Text2.getValue() == null) {
            arrayList4 = strings;
         } else {
            if (!this.line2Text2.getValue().isEmpty()) {
               str2 = this.line2Text2.getValue();
               arrayList3 = strings;
               break label45;
            }

            arrayList4 = strings;
         }

         str2 = (String)this.line2Text2.azj$p();
         arrayList3 = arrayList4;
      }

      ArrayList arrayList5;
      String str3;
      label39: {
         arrayList3.add(str2);
         ArrayList arrayList6;
         if (this.line2Text3.getValue() == null) {
            arrayList6 = strings;
         } else {
            if (!this.line2Text3.getValue().isEmpty()) {
               str3 = this.line2Text3.getValue();
               arrayList5 = strings;
               break label39;
            }

            arrayList6 = strings;
         }

         str3 = (String)this.line2Text3.azj$p();
         arrayList5 = arrayList6;
      }

      ArrayList arrayList7;
      String str4;
      label33: {
         arrayList5.add(str3);
         ArrayList arrayList8;
         if (this.line2Text4.getValue() == null) {
            arrayList8 = strings;
         } else {
            if (!this.line2Text4.getValue().isEmpty()) {
               str4 = this.line2Text4.getValue();
               arrayList7 = strings;
               break label33;
            }

            arrayList8 = strings;
         }

         str4 = (String)this.line2Text4.azj$p();
         arrayList7 = arrayList8;
      }

      arrayList7.add(str4);
      this.replaceTextList(strings, this.line2Texts);
   }

   public static boolean matchesScreenPrefix(String str, Pair pair) {
      return ((String)pair.getLeft()).equals(str);
   }

   @EventTarget
   public void onSetScreen(SetScreenEvent setScreenEvent) {
      if (!CustomPayloadManager.isInGame()) {
         this.notInGameNotified = false;
      }
   }

   @Override
   public void onEnable$k() {
      DiscordIpcClient.connect(null);
      activity.setStartTimestamp(System.currentTimeMillis() / 1000L);
      activity.setDefaultAssets();
      this.currentBadge = DiscordPresence.DiscordBadge.LecitronArts;
      this.refreshLine2Texts();
      this.refreshLine1Texts();
      this.badgeSwapTicks = 0;
      this.line1UpdateTicks = 0;
      this.line2UpdateTicks = 0;
      this.notInGameNotified = false;
      this.line1SequentialIndex = 0;
      this.line2SequentialIndex = 0;
   }

   public static void putScreenOverride(String str, String str2) {
      for (Pair pair : screenOverrides) {
         if (((String)pair.getLeft()).equals(str)) {
            pair.setRight(str2);
            return;
         }
      }

      screenOverrides.add(new Pair<>(str, str2));
   }

   static {
      String[] strs = STRING_ARRAY;
      putScreenOverride(strs[14], strs[50]);
      putScreenOverride(strs[16], strs[66]);
      putScreenOverride(strs[10], strs[0]);
   }

   public void refreshLine2Texts() {
      ArrayList<String> strings;
      ArrayList arrayList;
      String str;
      label27: {
         strings = new ArrayList<>();
         ArrayList arrayList2;
         if (this.line1Text1.getValue() == null) {
            arrayList2 = strings;
         } else {
            if (!this.line1Text1.getValue().isEmpty()) {
               str = this.line1Text1.getValue();
               arrayList = strings;
               break label27;
            }

            arrayList2 = strings;
         }

         str = (String)this.line1Text1.azj$p();
         arrayList = arrayList2;
      }

      ArrayList arrayList3;
      String str2;
      label21: {
         arrayList.add(str);
         ArrayList arrayList4;
         if (this.line1Text2.getValue() == null) {
            arrayList4 = strings;
         } else {
            if (!this.line1Text2.getValue().isEmpty()) {
               str2 = this.line1Text2.getValue();
               arrayList3 = strings;
               break label21;
            }

            arrayList4 = strings;
         }

         str2 = (String)this.line1Text2.azj$p();
         arrayList3 = arrayList4;
      }

      arrayList3.add(str2);
      this.replaceTextList(strings, this.line1Texts);
   }

   public static enum DiscordBadge {
      yige("yige", "yige"),
      LecitronArts("lecitronarts", "LecitronArts");

      public final String smallImageKey;
      public final String smallImageText;
      public static final DiscordPresence.DiscordBadge[] allValues = getAll();

      public static DiscordPresence.DiscordBadge fromName(String str) {
         return Enum.valueOf(DiscordPresence.DiscordBadge.class, str);
      }

      public DiscordPresence.DiscordBadge opposite() {
         return this == yige ? yige : LecitronArts;
      }

      private DiscordBadge(String str, String str2) {
         this.smallImageKey = str;
         this.smallImageText = str2;
      }

      public void applyToPresence() {
         DiscordPresence.activity.setSmallAsset(this.smallImageKey, this.smallImageText);
      }

      public static DiscordPresence.DiscordBadge[] getAll() {
         return new DiscordPresence.DiscordBadge[]{yige, LecitronArts};
      }
   }
}
