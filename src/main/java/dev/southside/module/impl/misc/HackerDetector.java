package dev.southside.module.impl.misc;

import com.mojang.authlib.GameProfile;
import dev.southside.Southside;
import dev.southside.detector.BlinkCheck;
import dev.southside.detector.DetectionCheck;
import dev.southside.detector.FastWebCheck;
import dev.southside.detector.HackerProfile;
import dev.southside.detector.PacketCheck;
import dev.southside.detector.PlayerCheck;
import dev.southside.detector.ScaffoldPlacementCheck;
import dev.southside.detector.ScaffoldRotationCheck;
import dev.southside.detector.ScaffoldTowerCheck;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ChatUtil;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class HackerDetector extends Module {
   public final BooleanSetting log = new BooleanSetting("Log", false);
   public final BooleanSetting notification = new BooleanSetting("Notification", true);
   public final BooleanSetting persist = new BooleanSetting("Persist", false);
   public final NumberSetting flagVL = new NumberSetting("Flag VL", 10.0, 80422696680799L, 1.0, 100.0);
   public final BooleanSetting fastWebCheck = new BooleanSetting("FastWeb Check", true);
   public final BooleanSetting blinkCheck = new BooleanSetting("Blink Check", true);
   public final BooleanSetting scaffoldCheck = new BooleanSetting("Scaffold Check", true);
   public final BooleanSetting testSelf = new BooleanSetting("Test (Self)", false);
   public final NumberSetting VLDecayS = new NumberSetting("VL Decay/s", 0.5, 0.0, 20288, 6821, 10986, 5.0, 0.1);
   public final List<DetectionCheck> checks = new ArrayList<>();
   public final ConcurrentHashMap<UUID, HackerProfile> concurrentHashMap = new ConcurrentHashMap<>();
   public List<PlayerEntity> flaggedPlayers = new ArrayList<>();
   public Map<UUID, Float> persistedProfiles;
   public List<PlayerEntity> onlineFlaggedPlayers = new ArrayList<>();
   public boolean active = false;

   @Override
   public void onEnable$k() {
      this.checks.clear();
      this.checks.add(new FastWebCheck());
      this.checks.add(new BlinkCheck());
      this.checks.add(new ScaffoldPlacementCheck());
      this.checks.add(new ScaffoldRotationCheck());
      this.checks.add(new ScaffoldTowerCheck());
      this.active = true;
      if (this.persist.getValue()) {
         this.persistedProfiles = (Map<UUID, Float>)(Map<?, ?>)loadProfilesFromFile();
      }

      super.onEnable$k();
   }

   public static Float violationLevelFromEntry(Entry entry) {
      return ((HackerProfile)entry.getValue()).getViolationLevel();
   }

   public static boolean isNotInUuidSet(Set set, PlayerEntity playerEntity) {
      boolean flag;
      if (!set.contains(playerEntity.getUuid())) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isCheckEnabled(DetectionCheck detectionCheck) {
      if (detectionCheck instanceof FastWebCheck) {
         return this.fastWebCheck.getValue();
      } else if (detectionCheck instanceof BlinkCheck) {
         return this.blinkCheck.getValue();
      } else if (detectionCheck instanceof ScaffoldPlacementCheck) {
         return this.scaffoldCheck.getValue();
      } else if (detectionCheck instanceof ScaffoldRotationCheck) {
         return this.scaffoldCheck.getValue();
      } else {
         return detectionCheck instanceof ScaffoldTowerCheck ? this.scaffoldCheck.getValue() : false;
      }
   }

   @SneakyThrows
   public static void saveProfilesToFile(Map map) {
      File file = new File(Southside.DIRECTORY, "hackers.dat");

      try (ObjectOutputStream objectOutputStream = new ObjectOutputStream(Files.newOutputStream(file.toPath()))) {
         objectOutputStream.writeObject(map);
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public HackerProfile getProfileByUuid(UUID uuid) {
      return this.concurrentHashMap.get(uuid);
   }

   @SneakyThrows
   public static Map<Object, Float> loadProfilesFromFile() {
      File file = new File(Southside.DIRECTORY, "hackers.dat");

      Map<Object, Float> floatMap;
      try (ObjectInputStream objectInputStream = new ObjectInputStream(Files.newInputStream(file.toPath()))) {
         floatMap = (Map<Object, Float>)objectInputStream.readObject();
      } catch (ClassNotFoundException | IOException ioException) {
         return null;
      }

      return floatMap;
   }

   public static boolean isAlivePlayer(PlayerEntity playerEntity) {
      boolean flag;
      if (playerEntity.getHealth() != 0.0F) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isFlaggedHacker(Entity entity) {
      HackerProfile hackerProfile = this.concurrentHashMap.get(entity.getUuid());
      boolean flag;
      if (hackerProfile != null && hackerProfile.getViolationLevel() > (float)this.flagVL.getValue().intValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public HackerDetector() {
      super(Category.Misc, "HackerDetector", "Detects hackers");
   }

   public static Float violationLevelFromEntry2(Entry entry) {
      return ((HackerProfile)entry.getValue()).getViolationLevel();
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (this.active) {
         for (DetectionCheck detectionCheck : this.checks) {
            if (detectionCheck instanceof PacketCheck) {
               PacketCheck packetCheck = (PacketCheck)detectionCheck;
               if (this.isCheckEnabled(detectionCheck)) {
                  packetCheck.handlePacket();
               }
            }
         }
      }
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (Module.minecraftClient.player.age > 10) {
            float f = this.VLDecayS.getValue().floatValue() / 20.0F;

            for (Entity entity : Module.minecraftClient.world.getEntities()) {
               if (entity instanceof PlayerEntity) {
                  PlayerEntity playerEntity = (PlayerEntity)entity;
                  if ((playerEntity != Module.minecraftClient.player || this.testSelf.getValue())
                     && (playerEntity == Module.minecraftClient.player || !this.testSelf.getValue())) {
                     HackerProfile hackerProfile;
                     if (this.concurrentHashMap.containsKey(playerEntity.getUuid())) {
                        hackerProfile = this.concurrentHashMap.get(playerEntity.getUuid());
                     } else {
                        hackerProfile = new HackerProfile(playerEntity);
                        if (this.persist.getValue() && this.persistedProfiles != null && this.persistedProfiles.containsKey(playerEntity.getUuid())) {
                           hackerProfile.setViolationLevel(this.persistedProfiles.get(playerEntity.getUuid()));
                        }

                        this.concurrentHashMap.put(playerEntity.getUuid(), hackerProfile);
                     }

                     if (f > 0.0F && hackerProfile.getViolationLevel() > 0.0F) {
                        hackerProfile.setViolationLevel(Math.max(0.0F, hackerProfile.getViolationLevel() - f));
                     }

                     for (DetectionCheck detectionCheck : this.checks) {
                        if (detectionCheck instanceof PlayerCheck) {
                           PlayerCheck playerCheck = (PlayerCheck)detectionCheck;
                           if (this.isCheckEnabled(detectionCheck)) {
                              playerCheck.checkPlayer(hackerProfile);
                           }
                        }
                     }

                     if (hackerProfile.getViolationLevel() > (float)this.flagVL.getValue().intValue() && hackerProfile.isLoggingEnabled()) {
                        String str = playerEntity.getName().getString() + " flagged as hacker (VL: " + String.format("%.1f", hackerProfile.getViolationLevel()) + ")";
                        long l = 83476882149184L;
                        Object[] objs = new Object[0];
                        String str2 = str;
                        String str3 = str2;
                        Object[] objs2 = objs;
                        if (str3 != null && MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                           ChatHud chatHud2 = chatHud;
                           String str4 = str3;
                           Object[] objs3 = objs2;
                           String str5 = str4;

                           for (Object obj : objs3) {
                              String str6;
                              String str7;
                              String str8;
                              if (obj != null) {
                                 String str9 = "\\{}";
                                 str8 = obj.toString();
                                 str7 = str9;
                                 str6 = str5;
                              } else {
                                 str8 = "null";
                                 str7 = "\\{}";
                                 str6 = str5;
                              }

                              str5 = str6.replaceFirst(str7, str8);
                           }

                           chatHud2.addMessage(mutableText.append(Text.literal(str5).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                        }

                        if (!this.flaggedPlayers.contains(playerEntity)) {
                           this.flaggedPlayers.add(playerEntity);
                        }

                        hackerProfile.setReportEnabled(false);
                     }

                     if (hackerProfile.getViolationLevel() <= (float)this.flagVL.getValue().intValue() * 0.5F) {
                        hackerProfile.setReportEnabled(true);
                     }
                  }
               }
            }

            Set set = Module.minecraftClient
               .getNetworkHandler()
               .getPlayerList()
               .stream()
               .map(PlayerListEntry::getProfile)
               .map(GameProfile::getId)
               .collect(Collectors.toSet());
            this.flaggedPlayers.removeIf(var1x -> isNotInUuidSet(set, var1x));
            this.onlineFlaggedPlayers = this.flaggedPlayers
               .stream()
               .filter(var1x -> isInUuidSet(set, var1x))
               .filter(HackerDetector::isAlivePlayer)
               .collect(Collectors.toList());
         }
      }
   }

   public static boolean isInUuidSet(Set set, PlayerEntity playerEntity) {
      return set.contains(playerEntity.getUuid());
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      if (Module.minecraftClient.world != null) {
         if (this.persist.getValue()) {
            saveProfilesToFile(this.concurrentHashMap.entrySet().stream().collect(Collectors.toMap(Entry::getKey, HackerDetector::violationLevelFromEntry)));
         }

         this.concurrentHashMap.clear();
         this.flaggedPlayers.clear();
         this.onlineFlaggedPlayers.clear();
      }
   }

   @Override
   public void onDisable() {
      if (this.persist.getValue()) {
         saveProfilesToFile(this.concurrentHashMap.entrySet().stream().collect(Collectors.toMap(Entry::getKey, HackerDetector::violationLevelFromEntry2)));
      }

      this.checks.clear();
      this.concurrentHashMap.clear();
      this.flaggedPlayers.clear();
      this.onlineFlaggedPlayers.clear();
      this.active = false;
      super.onDisable();
   }
}
