package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.util.AutoReport;
import dev.southside.util.ChatUtil;
import dev.southside.util.OwnBedTracker;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class BedwarsHelper extends Module {
   public final BooleanSetting debug = new BooleanSetting("Debug", false);
   public final BooleanSetting autoINC = new BooleanSetting("AutoINC", false);
   public final BooleanSetting antiBreakBed = new BooleanSetting("AntiBreakBed", false);
   public final Set<String> reportedIntruders = new HashSet<>();
   public final Set<String> reportedBedBreakers = new HashSet<>();
   public static final int INT_VALUE = 3;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   public BedwarsHelper() {
      super(Category.Misc, "BedwarsHelper", "Bedwars helper");
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.reportedIntruders.clear();
      this.reportedBedBreakers.clear();
   }

   public static boolean isAirAt(BlockPos blockPos) {
      return Module.minecraftClient.world.getBlockState(blockPos).isAir();
   }

   public static boolean isPlayerNamed(String str, AbstractClientPlayerEntity abstractClientPlayerEntity) {
      return abstractClientPlayerEntity.getGameProfile().getName().equals(str);
   }

   static {
      clinit$body();
   }

   public Set<BlockPos> getProtectedPositions(BlockPos blockPos) {
      LinkedHashSet<BlockPos> blockPoses = new LinkedHashSet<>();
      BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
      if (!(blockState.getBlock() instanceof BedBlock)) {
         return blockPoses;
      } else {
         BlockPos blockPos2;
         BlockPos blockPos3;
         if (blockState.get(BedBlock.PART) == BedPart.HEAD) {
            blockPos2 = blockPos;
            Direction blockPoses2 = blockState.get(BedBlock.FACING);
            blockPos3 = blockPos.offset(blockPoses2.getOpposite());
         } else {
            blockPos3 = blockPos;
            Direction direction = blockState.get(BedBlock.FACING);
            blockPos2 = blockPos.offset(direction);
         }

         LinkedHashSet<BlockPos> blockPoses2 = new LinkedHashSet<>();
         blockPoses2.add(blockPos2.toImmutable());
         blockPoses2.add(blockPos3.toImmutable());

         for (BlockPos blockPos4 : blockPoses2) {
            BlockPos blockPos5 = blockPos4.up();
            if (!blockPoses2.contains(blockPos5)) {
               blockPoses.add(blockPos5.toImmutable());
            }

            for (int i = resolveConstant(17699); i <= 3; i++) {
               for (int j = -3; j <= 3; j++) {
                  if ((i != 0 || j != 0) && Math.max(Math.abs(i), Math.abs(j)) <= 3) {
                     BlockPos blockPos6 = blockPos4.add(i, 0, j);
                     if (!blockPoses2.contains(blockPos6)) {
                        blockPoses.add(blockPos6.toImmutable());
                     }
                  }
               }
            }
         }

         blockPoses.removeIf(BedwarsHelper::isAirAt);
         return blockPoses;
      }
   }

   public static int resolveConstant(int n) {
      int n2 = n ^ 24653 ^ 9580;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{14, 113, -106, 73, -75, 86, 96, 77};
         long l = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = cipherCache.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/Mz", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public static BlockPos getOwnBedPos() {
      return OwnBedTracker.instance.getBedPos();
   }

   @Override
   public void onDisable() {
      this.reportedIntruders.clear();
      this.reportedBedBreakers.clear();
   }

   public BlockPos getLookedAtBlock(PlayerEntity playerEntity) {
      Vec3d eyePos = playerEntity.getEyePos();
      Vec3d rotationVec = playerEntity.getRotationVec(1.0F);
      Vec3d vec3d = eyePos.add(rotationVec.multiply(4.5));
      BlockHitResult blockHitResult = Module.minecraftClient.world.raycast(new RaycastContext(eyePos, vec3d, ShapeType.OUTLINE, FluidHandling.NONE, playerEntity));
      return blockHitResult.getType() == Type.BLOCK ? blockHitResult.getBlockPos() : null;
   }

   public static boolean isPlayerAwayFrom(BlockPos blockPos, String str) {
      PlayerEntity playerEntity = Module.minecraftClient.world.getPlayers().stream().filter(var1x -> isPlayerNamed(str, var1x)).findFirst().orElse(null);
      boolean flag;
      if (playerEntity != null && playerEntity.getBlockPos().isWithinDistance(blockPos, 16.0)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static boolean isTrackingBed() {
      return OwnBedTracker.instance.isTracking();
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
            boolean tracking = OwnBedTracker.instance.isTracking();
            BlockPos bedPos = OwnBedTracker.instance.getBedPos();
            if (tracking && bedPos != null) {
               if (this.autoINC.getValue()) {
                  for (PlayerEntity playerEntity : Module.minecraftClient.world.getPlayers()) {
                     if (playerEntity != Module.minecraftClient.player) {
                        Entity entity = playerEntity;
                        boolean flag;
                        if (!(entity instanceof PlayerEntity)) {
                           flag = false;
                        } else if (Module.minecraftClient.player == null) {
                           flag = false;
                        } else {
                           ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                           Class<Teams> clazz = Teams.class;
                           ModuleManager moduleManager2 = moduleManager;
                           Class clazz2 = clazz;
                           Class clazz3 = clazz2;
                           if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
                              flag = false;
                           } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                              int teamColorValue = entity.getTeamColorValue();
                              int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                              boolean flag2;
                              if (teamColorValue == teamColorValue2) {
                                 flag2 = true;
                              } else {
                                 flag2 = false;
                              }

                              flag = flag2;
                           } else {
                              String scoreboardTeamName = Teams.getScoreboardTeamName(entity);
                              String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                              flag = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                           }
                        }

                        if (!flag) {
                           String name = playerEntity.getGameProfile().getName();
                           if (!this.reportedIntruders.contains(name) && playerEntity.getBlockPos().isWithinDistance(bedPos, 16.0)) {
                              this.reportedIntruders.add(name);
                              Module.minecraftClient.getNetworkHandler().sendChatMessage("inc! " + name + " 来我们家了!");
                              if (this.debug.getValue()) {
                                 String str = "[AutoINC] " + name + " entered bed range";
                                 long l = 68720743407206L;
                                 Object[] objs = new Object[0];
                                 String str2 = str;
                                 String str3 = str2;
                                 Object[] objs2 = objs;
                                 String str4 = str3;
                                 Object[] objs3 = objs2;
                                 if (str4 != null && MinecraftClient.getInstance().inGameHud != null) {
                                    ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                                    MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                                    ChatHud chatHud2 = chatHud;
                                    String str5 = str4;
                                    Object[] objs4 = objs3;
                                    String str6 = str5;

                                    for (Object obj : objs4) {
                                       String str7;
                                       String str8;
                                       String str9;
                                       if (obj != null) {
                                          String str10 = "\\{}";
                                          str9 = obj.toString();
                                          str8 = str10;
                                          str7 = str6;
                                       } else {
                                          str9 = "null";
                                          str8 = "\\{}";
                                          str7 = str6;
                                       }

                                       str6 = str7.replaceFirst(str8, str9);
                                    }

                                    chatHud2.addMessage(mutableText.append(Text.literal(str6)));
                                 }
                              }
                           }
                        }
                     }
                  }

                  this.reportedIntruders.removeIf(var1x -> isPlayerAwayFrom(bedPos, var1x));
               }

               if (this.antiBreakBed.getValue()) {
                  Set protectedPositions = this.getProtectedPositions(bedPos);

                  for (PlayerEntity playerEntity2 : Module.minecraftClient.world.getPlayers()) {
                     if (playerEntity2 != Module.minecraftClient.player) {
                        Entity entity2 = playerEntity2;
                        boolean flag3;
                        if (!(entity2 instanceof PlayerEntity)) {
                           flag3 = false;
                        } else if (Module.minecraftClient.player == null) {
                           flag3 = false;
                        } else {
                           ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                           Class<Teams> clazz4 = Teams.class;
                           ModuleManager moduleManager4 = moduleManager3;
                           Class clazz5 = clazz4;
                           Class clazz6 = clazz5;
                           if (!moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x)).findFirst().orElseThrow().isEnabled()) {
                              flag3 = false;
                           } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                              int teamColorValue3 = entity2.getTeamColorValue();
                              int teamColorValue4 = Module.minecraftClient.player.getTeamColorValue();
                              boolean flag4;
                              if (teamColorValue3 == teamColorValue4) {
                                 flag4 = true;
                              } else {
                                 flag4 = false;
                              }

                              flag3 = flag4;
                           } else {
                              String scoreboardTeamName3 = Teams.getScoreboardTeamName(entity2);
                              String scoreboardTeamName4 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                              flag3 = Objects.equals(scoreboardTeamName3, scoreboardTeamName4);
                           }
                        }

                        if (!flag3) {
                           String name2 = playerEntity2.getGameProfile().getName();
                           if (!this.reportedBedBreakers.contains(name2) && playerEntity2.handSwinging) {
                              BlockPos lookedAtBlock = this.getLookedAtBlock(playerEntity2);
                              if (lookedAtBlock != null && protectedPositions.contains(lookedAtBlock)) {
                                 this.reportedBedBreakers.add(name2);
                                 if (this.debug.getValue()) {
                                    String str11 = "[AntiBreakBed] " + name2 + " is breaking bed protection at " + lookedAtBlock.toShortString() + ", reporting...";
                                    long l2 = 68720743407206L;
                                    Object[] objs5 = new Object[0];
                                    String str12 = str11;
                                    String str13 = str12;
                                    Object[] objs6 = objs5;
                                    String str14 = str13;
                                    Object[] objs7 = objs6;
                                    if (str14 != null && MinecraftClient.getInstance().inGameHud != null) {
                                       ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
                                       MutableText mutableText2 = Text.empty().append(ChatUtil.chatPrefix);
                                       ChatHud chatHud4 = chatHud3;
                                       String str15 = str14;
                                       Object[] objs8 = objs7;
                                       String str16 = str15;

                                       for (Object obj2 : objs8) {
                                          String str17;
                                          String str18;
                                          String str19;
                                          if (obj2 != null) {
                                             String str20 = "\\{}";
                                             str19 = obj2.toString();
                                             str18 = str20;
                                             str17 = str16;
                                          } else {
                                             str19 = "null";
                                             str18 = "\\{}";
                                             str17 = str16;
                                          }

                                          str16 = str17.replaceFirst(str18, str19);
                                       }

                                       chatHud4.addMessage(mutableText2.append(Text.literal(str16)));
                                    }
                                 }

                                 AutoReport.startReport(name2);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{28095825034637167L, -912373078189745336L, 7033422208762219384L};
      INTEGER_ARRAY = new Integer[3];
   }
}
