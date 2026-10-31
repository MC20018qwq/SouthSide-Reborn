package dev.southside.util.path;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.util.ChatUtil;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.MoveFixMode;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.render.MeshBuffers;
import java.awt.Color;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PathFinder {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static final LinkedList<BlockPos> pathQueue = new LinkedList<>();
   public static volatile boolean active = false;
   public static final PathFinder INSTANCE = new PathFinder();
   public static boolean autoRepathEnabled = false;
   public static boolean autoJumpEnabled = false;
   public static double maxLateralDeviation = 2.0;
   public static long repathIntervalMs = 1500L;
   public static long stuckTimeoutMs = 1000L;
   public static boolean jumpWhenBlocked = true;
   public static int jumpCheckDistance = 8;
   public static long pathStepDelayMs = 120L;
   public static int maxPathSegments = 3;
   public final ExecutorService executorService = Executors.newSingleThreadExecutor(PathFinder::newWorkerThread);
   public final AtomicBoolean cancelled = new AtomicBoolean(false);
   public volatile BlockPos targetPos = null;
   public volatile Future<?> pathTask = null;
   public Vec3d lastPosition = null;
   public long lastMovedTime = 0L;
   public long lastRepathTime = 0L;
   public final AtomicBoolean followInProgress = new AtomicBoolean(false);

   @SneakyThrows
   public void cancel() {
      this.cancelled.set(true);
      if (this.pathTask != null) {
         this.pathTask.cancel(true);
      }

      LinkedList linkedList = pathQueue;
      synchronized (linkedList) {
         pathQueue.clear();
      }

      active = false;
      if (minecraftClient.player != null) {
         minecraftClient.options.forwardKey.setPressed(false);
         minecraftClient.options.jumpKey.setPressed(false);
      }
   }

   public void notifyStitchFailed() {
      if (minecraftClient.player != null) {
         Object[] objs = new Object[]{83476882149184L, "[PathFinder] 最终拼接失败，尝试重新开始寻路", new Object[0]};
         String str = "[PathFinder] 最终拼接失败，尝试重新开始寻路";
         Object[] objs2 = (Object[])objs[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs3 = new Object[]{str, 6303195427365L, objs2};
            MutableText mutableText2 = mutableText;
            ChatHud chatHud2 = chatHud;
            String str2 = "[PathFinder] 最终拼接失败，尝试重新开始寻路";
            Object[] objs4 = (Object[])objs3[2];
            String str3 = str2;

            for (Object obj : objs4) {
               String str4;
               String str5;
               String str6;
               if (obj != null) {
                  String str7 = "\\{}";
                  str6 = obj.toString();
                  str5 = str7;
                  str4 = str3;
               } else {
                  str6 = "null";
                  str5 = "\\{}";
                  str4 = str3;
               }

               str3 = str4.replaceFirst(str5, str6);
            }

            chatHud2.addMessage(mutableText2.append(Text.literal(str3).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }
      }

      cia$k(this.targetPos);
   }

   public static void notifyNoPath() {
      if (minecraftClient.player != null) {
         Object[] objs = new Object[]{83476882149184L, "[PathFinder] 无法找到到达目标的路径", new Object[0]};
         String str = "[PathFinder] 无法找到到达目标的路径";
         Object[] objs2 = (Object[])objs[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs3 = new Object[]{str, 6303195427365L, objs2};
            MutableText mutableText2 = mutableText;
            ChatHud chatHud2 = chatHud;
            String str2 = "[PathFinder] 无法找到到达目标的路径";
            Object[] objs4 = (Object[])objs3[2];
            String str3 = str2;

            for (Object obj : objs4) {
               String str4;
               String str5;
               String str6;
               if (obj != null) {
                  String str7 = "\\{}";
                  str6 = obj.toString();
                  str5 = str7;
                  str4 = str3;
               } else {
                  str6 = "null";
                  str5 = "\\{}";
                  str4 = str3;
               }

               str3 = str4.replaceFirst(str5, str6);
            }

            chatHud2.addMessage(mutableText2.append(Text.literal(str3).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }
      }
   }

   public static void notifyError(Exception exception) {
      if (minecraftClient.player != null) {
         String message = "[PathFinder] 寻路异常: " + exception.getMessage();
         long l = 110596345490130L;
         Object[] objs = new Object[0];
         String str = message;
         String str2 = str;
         Object[] objs2 = objs;
         if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud2 = chatHud;
            String str3 = str2;
            Object[] objs3 = objs2;
            String str4 = str3;

            for (Object obj : objs3) {
               String str5;
               String str6;
               String str7;
               if (obj != null) {
                  String str8 = "\\{}";
                  str7 = obj.toString();
                  str6 = str8;
                  str5 = str4;
               } else {
                  str7 = "null";
                  str6 = "\\{}";
                  str5 = str4;
               }

               str4 = str5.replaceFirst(str6, str7);
            }

            chatHud2.addMessage(mutableText.append(Text.literal(str4).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }
      }
   }

   public boolean isBlockedAhead(Vec3d vec3d, double d, double d2) {
      double d3 = Math.sqrt(d * d + d2 * d2);
      if (d3 < 1.0E-6) {
         return false;
      } else {
         double d4 = d / d3;
         double d5 = d2 / d3;
         double d6 = vec3d.x + d4 * 0.6;
         double d7 = vec3d.z + d5 * 0.6;
         int n = (int)Math.floor(d6);
         int n2 = (int)Math.floor(vec3d.y);
         int n3 = (int)Math.floor(d7);
         BlockPos blockPos = new BlockPos(n, n2, n3);
         BlockPos blockPos2 = blockPos.up(1);
         boolean flag;
         if (!minecraftClient.world.getBlockState(blockPos).getCollisionShape(minecraftClient.world, blockPos).isEmpty()) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag2;
         if (!minecraftClient.world.getBlockState(blockPos2).getCollisionShape(minecraftClient.world, blockPos2).isEmpty()) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         boolean flag3;
         if (!flag && !flag2) {
            flag3 = false;
         } else {
            flag3 = true;
         }

         return flag3;
      }
   }

   @EventTarget
   @SneakyThrows
   public void onUpdate(UpdateEvent updateEvent) {
      if (active && minecraftClient.player != null && minecraftClient.world != null) {
         if (minecraftClient.currentScreen == null) {
            Vec3d pos = minecraftClient.player.getPos();
            BlockPos blockPos = null;
            double d = Double.MAX_VALUE;
            LinkedList linkedList = pathQueue;
            synchronized (linkedList) {
               if (pathQueue.isEmpty()) {
                  stop();
                  return;
               }

               for (BlockPos blockPos2 : pathQueue) {
                  double d2 = pos.squaredDistanceTo(blockPos2.toCenterPos());
                  if (d2 < d) {
                     d = d2;
                     blockPos = blockPos2;
                  }
               }

               double d3 = 0.2;

               while (!pathQueue.isEmpty()) {
                  double d4;
                  int n = (d4 = pos.squaredDistanceTo(pathQueue.peek().toCenterPos()) - d3) == 0.0 ? 0 : (d4 < 0.0 ? -1 : 1);
                  if (n >= 0) {
                     break;
                  }

                  Object obj = pathQueue.poll();
               }
            }

            if (blockPos != null) {
               double d5 = (double)blockPos.getX() + 0.5;
               double y = (double)blockPos.getY();
               double d6 = (double)blockPos.getZ() + 0.5;
               double d7 = d5 - pos.x;
               double d8 = d6 - pos.z;
               double d9 = y - pos.y;
               double d10 = Math.sqrt(d7 * d7 + d8 * d8);
               if (this.lastPosition == null) {
                  this.lastPosition = pos;
                  this.lastMovedTime = System.currentTimeMillis();
               } else if (pos.squaredDistanceTo(this.lastPosition) > 5.0E-4) {
                  this.lastPosition = pos;
                  this.lastMovedTime = System.currentTimeMillis();
               } else if (System.currentTimeMillis() - this.lastMovedTime > 1000L) {
                  this.throttledRepath();
                  return;
               }

               double d11 = Math.sqrt(d7 * d7 + d8 * d8);
               if (d11 > maxLateralDeviation && System.currentTimeMillis() - this.lastRepathTime > 1500L) {
                  this.lastRepathTime = System.currentTimeMillis();
                  this.throttledRepath();
               } else if (d10 < 0.35 && Math.abs(d9) < 1.2) {
                  LinkedList linkedList2 = pathQueue;
                  synchronized (linkedList2) {
                     pathQueue.poll();
                     if (!pathQueue.isEmpty()) {
                        minecraftClient.options.jumpKey.setPressed(false);
                        return;
                     }
                  }

                  boolean flag = this.isNearTarget(this.targetPos);
                  if (flag) {
                     active = false;
                     minecraftClient.options.forwardKey.setPressed(false);
                     minecraftClient.options.jumpKey.setPressed(false);
                     Object[] objs = new Object[]{"[PathFinder] 到达目标", 76290634169619L, new Object[0]};
                     String str = "[PathFinder] 到达目标";
                     Object[] objs2 = (Object[])objs[2];
                     if (MinecraftClient.getInstance().inGameHud != null) {
                        ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                        MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                        Object[] objs3 = new Object[]{str, 6303195427365L, objs2};
                        MutableText mutableText2 = mutableText;
                        ChatHud chatHud2 = chatHud;
                        String str2 = "[PathFinder] 到达目标";
                        Object[] objs4 = (Object[])objs3[2];
                        String str3 = str2;

                        for (Object obj2 : objs4) {
                           String str4;
                           String str5;
                           String str6;
                           if (obj2 != null) {
                              String str7 = "\\{}";
                              str6 = obj2.toString();
                              str5 = str7;
                              str4 = str3;
                           } else {
                              str6 = "null";
                              str5 = "\\{}";
                              str4 = str3;
                           }

                           str3 = str4.replaceFirst(str5, str6);
                        }

                        chatHud2.addMessage(mutableText2.append(Text.literal(str3).setStyle(Style.EMPTY.withColor(Formatting.GRAY))));
                     }
                  } else {
                     this.cid$p();
                     minecraftClient.options.forwardKey.setPressed(false);
                  }
               } else {
                  float f = (float)Math.toDegrees(Math.atan2(-d7, d8));
                  ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                  Class<StrafeFix> clazz = StrafeFix.class;
                  ModuleManager moduleManager2 = moduleManager;
                  Class clazz2 = clazz;
                  Class clazz3 = clazz2;
                  if (moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
                     Rotation rotation = new Rotation(f, minecraftClient.player.getPitch());
                     MoveFixMode moveFixMode = MoveFixMode.Strict;
                     Rotation rotation2 = rotation;
                     Rotation rotation3 = rotation2;
                     MoveFixMode moveFixMode2 = moveFixMode;
                     Rotation rotation4 = rotation3;
                     RotationUtil.rotationCandidates.add(new Pair<>(rotation4, 0));
                     RotationUtil.ddr$3 = moveFixMode2;
                  } else {
                     minecraftClient.player.setYaw(f);
                  }

                  if (this.isBlockedAhead(pos, d7, d8)) {
                     this.throttledRepath();
                  } else {
                     if (d9 > 0.5 && minecraftClient.player.isOnGround()) {
                        minecraftClient.player.jump();
                     }

                     minecraftClient.options.forwardKey.setPressed(true);
                  }
               }
            }
         }
      }
   }

   public static void notifyReplanFailed() {
      if (minecraftClient.player != null) {
         Object[] objs = new Object[]{83476882149184L, "[PathFinder] 重新规划未找到路径", new Object[0]};
         String str = "[PathFinder] 重新规划未找到路径";
         Object[] objs2 = (Object[])objs[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs3 = new Object[]{str, 6303195427365L, objs2};
            MutableText mutableText2 = mutableText;
            ChatHud chatHud2 = chatHud;
            String str2 = "[PathFinder] 重新规划未找到路径";
            Object[] objs4 = (Object[])objs3[2];
            String str3 = str2;

            for (Object obj : objs4) {
               String str4;
               String str5;
               String str6;
               if (obj != null) {
                  String str7 = "\\{}";
                  str6 = obj.toString();
                  str5 = str7;
                  str4 = str3;
               } else {
                  str6 = "null";
                  str5 = "\\{}";
                  str4 = str3;
               }

               str3 = str4.replaceFirst(str5, str6);
            }

            chatHud2.addMessage(mutableText2.append(Text.literal(str3).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }
      }
   }

   @SneakyThrows
   public static void setPath(List list) {
      LinkedList linkedList = pathQueue;
      synchronized (linkedList) {
         pathQueue.clear();
         pathQueue.addAll(list);
         active = true;
      }
   }

   public void throttledRepath() {
      if (System.currentTimeMillis() - this.lastRepathTime >= 1500L) {
         this.lastRepathTime = System.currentTimeMillis();
         if (this.targetPos != null) {
            this.cancel();
            this.cancelled.set(false);
            this.pathTask = this.executorService.submit(this::replanPath);
         }
      }
   }

   public boolean isNearTarget(BlockPos blockPos) {
      if (blockPos == null) {
         return true;
      } else {
         Vec3d pos = minecraftClient.player.getPos();
         double d = pos.x - ((double)blockPos.getX() + 0.5);
         double d2 = pos.z - ((double)blockPos.getZ() + 0.5);
         double d3 = Math.sqrt(d * d + d2 * d2);
         double d4 = Math.abs(pos.y - (double)blockPos.getY());
         double d5 = 0.7;
         double d6 = 0.9;
         boolean flag;
         if (d3 <= d5 && d4 <= d6) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public List computePathSegments(World world, BlockPos blockPos, BlockPos blockPos2, BlockPathFinder.PathfinderSettings pathfinderSettings) {
      if (world != null && blockPos != null && blockPos2 != null) {
         LinkedList linkedList = new LinkedList();
         BlockPos blockPos3 = blockPos;
         int n = 0;
         int n2 = 0;

         while (n < 8 && !this.cancelled.get()) {
            BlockPathFinder.PathResult pathResult = BlockPathFinder.findPath(world, blockPos3, blockPos2, pathfinderSettings);
            if (pathResult != null && pathResult.blockPath != null && !pathResult.blockPath.isEmpty()) {
               if (linkedList.isEmpty()) {
                  linkedList.addAll(pathResult.blockPath);
               } else if (!pathResult.blockPath.isEmpty()) {
                  if (((BlockPos)linkedList.get(linkedList.size() - 1)).equals(pathResult.blockPath.get(0))) {
                     for (int i = 1; i < pathResult.blockPath.size(); i++) {
                        linkedList.add(pathResult.blockPath.get(i));
                     }
                  } else {
                     linkedList.addAll(pathResult.blockPath);
                  }
               }

               n++;
               if (pathResult.reachedTarget && pathResult.endPos.equals(blockPos2)) {
                  return linkedList;
               }

               if (pathResult.endPos.equals(blockPos3)) {
                  if (++n2 > 3) {
                     break;
                  }

                  pathfinderSettings.allowUnloadedChunks = true;
                  pathfinderSettings.unloadedChunkPenalty = Math.max(1.0, pathfinderSettings.unloadedChunkPenalty / 2.0);

                  try {
                     Thread.sleep(120L);
                  } catch (InterruptedException interruptedException) {
                  }
               } else {
                  blockPos3 = pathResult.endPos;

                  try {
                     Thread.sleep(120L);
                  } catch (InterruptedException interruptedException2) {
                  }
               }
            } else {
               if (++n2 > 3) {
                  return linkedList.isEmpty() ? null : linkedList;
               }

               try {
                  Thread.sleep(120L);
               } catch (InterruptedException interruptedException3) {
               }
            }
         }

         if (!linkedList.isEmpty() && ((BlockPos)linkedList.get(linkedList.size() - 1)).equals(blockPos2)) {
            return linkedList;
         } else {
            return linkedList.isEmpty() ? null : linkedList;
         }
      } else {
         return null;
      }
   }

   public static void stop() {
      INSTANCE.cancel();
   }

   public static void cia$k(BlockPos blockPos) {
      INSTANCE.startPathingTo(blockPos);
   }

   @EventTarget
   @SneakyThrows
   public void onRender3D(Render3DEvent render3DEvent) {
      LinkedList blockPosIterator = pathQueue;
      LinkedList<BlockPos> blockPoses;
      synchronized (blockPosIterator) {
         blockPoses = new LinkedList<>(pathQueue);
      }

      if (!blockPoses.isEmpty()) {
         for (BlockPos blockPos : blockPoses) {
            Box box = new Box(blockPos);
            Color color = new Color(0, 200, 0, 120);
            double maxZ = box.maxZ;
            double maxY = box.maxY;
            double maxX = box.maxX;
            double minZ = box.minZ;
            double minY = box.minY;
            double minX = box.minX;
            int n = MeshBuffers.lineBatch.addVertex(minX, minY, minZ).color(color).vertex();
            int n2 = MeshBuffers.lineBatch.addVertex(minX, minY, maxZ).color(color).vertex();
            int n3 = MeshBuffers.lineBatch.addVertex(maxX, minY, minZ).color(color).vertex();
            int n4 = MeshBuffers.lineBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
            int n5 = MeshBuffers.lineBatch.addVertex(minX, maxY, minZ).color(color).vertex();
            int n6 = MeshBuffers.lineBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
            int n7 = MeshBuffers.lineBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
            int n8 = MeshBuffers.lineBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
            MeshBuffers.lineBatch.addLine(n, n5);
            MeshBuffers.lineBatch.addLine(n2, n6);
            MeshBuffers.lineBatch.addLine(n3, n7);
            MeshBuffers.lineBatch.addLine(n4, n8);
            MeshBuffers.lineBatch.addLine(n, n2);
            MeshBuffers.lineBatch.addLine(n3, n4);
            MeshBuffers.lineBatch.addLine(n, n3);
            MeshBuffers.lineBatch.addLine(n2, n4);
            MeshBuffers.lineBatch.addLine(n5, n6);
            MeshBuffers.lineBatch.addLine(n7, n8);
            MeshBuffers.lineBatch.addLine(n5, n7);
            MeshBuffers.lineBatch.addLine(n6, n8);
            color = new Color(0, 200, 0, 60);
            maxZ = box.maxZ;
            maxY = box.maxY;
            maxX = box.maxX;
            minZ = box.minZ;
            minY = box.minY;
            minX = box.minX;
            n = MeshBuffers.quadBatch.addVertex(minX, minY, minZ).color(color).vertex();
            n2 = MeshBuffers.quadBatch.addVertex(minX, minY, maxZ).color(color).vertex();
            n3 = MeshBuffers.quadBatch.addVertex(maxX, minY, minZ).color(color).vertex();
            n4 = MeshBuffers.quadBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
            n5 = MeshBuffers.quadBatch.addVertex(minX, maxY, minZ).color(color).vertex();
            n6 = MeshBuffers.quadBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
            n7 = MeshBuffers.quadBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
            n8 = MeshBuffers.quadBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
            MeshBuffers.quadBatch.addQuad(n, n2, n6, n5);
            MeshBuffers.quadBatch.addQuad(n3, n7, n8, n4);
            MeshBuffers.quadBatch.addQuad(n, n5, n7, n3);
            MeshBuffers.quadBatch.addQuad(n2, n4, n8, n6);
            MeshBuffers.quadBatch.addQuad(n, n3, n4, n2);
            MeshBuffers.quadBatch.addQuad(n5, n6, n8, n7);
         }

         BlockPos blockPos2 = blockPoses.get(blockPoses.size() - 1);
         Box box2 = new Box(blockPos2);
         Color color2 = new Color(255, 0, 0, 150);
         double maxZ2 = box2.maxZ;
         double maxY2 = box2.maxY;
         double maxX2 = box2.maxX;
         double minZ2 = box2.minZ;
         double minY2 = box2.minY;
         double minX2 = box2.minX;
         int n9 = MeshBuffers.lineBatch.addVertex(minX2, minY2, minZ2).color(color2).vertex();
         int n10 = MeshBuffers.lineBatch.addVertex(minX2, minY2, maxZ2).color(color2).vertex();
         int n11 = MeshBuffers.lineBatch.addVertex(maxX2, minY2, minZ2).color(color2).vertex();
         int n12 = MeshBuffers.lineBatch.addVertex(maxX2, minY2, maxZ2).color(color2).vertex();
         int n13 = MeshBuffers.lineBatch.addVertex(minX2, maxY2, minZ2).color(color2).vertex();
         int n14 = MeshBuffers.lineBatch.addVertex(minX2, maxY2, maxZ2).color(color2).vertex();
         int n15 = MeshBuffers.lineBatch.addVertex(maxX2, maxY2, minZ2).color(color2).vertex();
         int n16 = MeshBuffers.lineBatch.addVertex(maxX2, maxY2, maxZ2).color(color2).vertex();
         MeshBuffers.lineBatch.addLine(n9, n13);
         MeshBuffers.lineBatch.addLine(n10, n14);
         MeshBuffers.lineBatch.addLine(n11, n15);
         MeshBuffers.lineBatch.addLine(n12, n16);
         MeshBuffers.lineBatch.addLine(n9, n10);
         MeshBuffers.lineBatch.addLine(n11, n12);
         MeshBuffers.lineBatch.addLine(n9, n11);
         MeshBuffers.lineBatch.addLine(n10, n12);
         MeshBuffers.lineBatch.addLine(n13, n14);
         MeshBuffers.lineBatch.addLine(n15, n16);
         MeshBuffers.lineBatch.addLine(n13, n15);
         MeshBuffers.lineBatch.addLine(n14, n16);
         color2 = new Color(255, 0, 0, 100);
         maxZ2 = box2.maxZ;
         maxY2 = box2.maxY;
         maxX2 = box2.maxX;
         minZ2 = box2.minZ;
         minY2 = box2.minY;
         minX2 = box2.minX;
         n9 = MeshBuffers.quadBatch.addVertex(minX2, minY2, minZ2).color(color2).vertex();
         n10 = MeshBuffers.quadBatch.addVertex(minX2, minY2, maxZ2).color(color2).vertex();
         n11 = MeshBuffers.quadBatch.addVertex(maxX2, minY2, minZ2).color(color2).vertex();
         n12 = MeshBuffers.quadBatch.addVertex(maxX2, minY2, maxZ2).color(color2).vertex();
         n13 = MeshBuffers.quadBatch.addVertex(minX2, maxY2, minZ2).color(color2).vertex();
         n14 = MeshBuffers.quadBatch.addVertex(minX2, maxY2, maxZ2).color(color2).vertex();
         n15 = MeshBuffers.quadBatch.addVertex(maxX2, maxY2, minZ2).color(color2).vertex();
         n16 = MeshBuffers.quadBatch.addVertex(maxX2, maxY2, maxZ2).color(color2).vertex();
         MeshBuffers.quadBatch.addQuad(n9, n10, n14, n13);
         MeshBuffers.quadBatch.addQuad(n11, n15, n16, n12);
         MeshBuffers.quadBatch.addQuad(n9, n13, n15, n11);
         MeshBuffers.quadBatch.addQuad(n10, n12, n16, n14);
         MeshBuffers.quadBatch.addQuad(n9, n11, n12, n10);
         MeshBuffers.quadBatch.addQuad(n13, n14, n16, n15);
      }
   }

   public void startPathingTo(BlockPos blockPos) {
      if (minecraftClient.player != null && minecraftClient.world != null) {
         stop();
         this.targetPos = blockPos;
         this.cancelled.set(false);
         this.pathTask = this.executorService.submit(() -> this.computePathTo(blockPos));
      }
   }

   public void replanPath() {
      try {
         BlockPathFinder.PathfinderSettings pathfinderSettings = new BlockPathFinder.PathfinderSettings();
         pathfinderSettings.allowUnloadedChunks = true;
         pathfinderSettings.unloadedChunkPenalty = 6.0;
         pathfinderSettings.nearestSearchRadius = Math.max(pathfinderSettings.nearestSearchRadius, 12);
         List list = this.computePathSegments(minecraftClient.world, minecraftClient.player.getBlockPos(), this.targetPos, pathfinderSettings);
         if (list != null && !list.isEmpty()) {
            minecraftClient.execute(() -> setPath(list));
         } else {
            minecraftClient.execute(PathFinder::notifyReplanFailed);
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public void cid$p() {
      if (this.pathTask == null || this.pathTask.isDone()) {
         this.pathTask = this.executorService.submit(this::stitchPath);
      }
   }

   public static Thread newWorkerThread(Runnable runnable) {
      Thread thread = new Thread(runnable, "AIWalk-Stitcher");
      thread.setDaemon(true);
      return thread;
   }

   @SneakyThrows
   public static void setPath2(List list) {
      LinkedList linkedList = pathQueue;
      synchronized (linkedList) {
         pathQueue.clear();
         pathQueue.addAll(list);
         active = true;
      }
   }

   public void stitchPath() {
      try {
         BlockPathFinder.PathfinderSettings pathfinderSettings = new BlockPathFinder.PathfinderSettings();
         pathfinderSettings.allowUnloadedChunks = true;
         pathfinderSettings.unloadedChunkPenalty = 4.0;
         pathfinderSettings.nearestSearchRadius = Math.max(pathfinderSettings.nearestSearchRadius, 12);
         List list = this.computePathSegments(minecraftClient.world, minecraftClient.player.getBlockPos(), this.targetPos, pathfinderSettings);
         if (list != null && !list.isEmpty()) {
            minecraftClient.execute(() -> setPath2(list));
         } else {
            minecraftClient.execute(this::notifyStitchFailed);
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public void computePathTo(BlockPos blockPos) {
      try {
         BlockPathFinder.PathfinderSettings pathfinderSettings = new BlockPathFinder.PathfinderSettings();
         pathfinderSettings.allowUnloadedChunks = true;
         pathfinderSettings.unloadedChunkPenalty = 6.0;
         List list = this.computePathSegments(minecraftClient.world, minecraftClient.player.getBlockPos(), blockPos, pathfinderSettings);
         if (list == null || list.isEmpty()) {
            minecraftClient.execute(PathFinder::notifyNoPath);
            return;
         }

         minecraftClient.execute(() -> setPath3(list));
      } catch (Exception exception) {
         exception.printStackTrace();
         minecraftClient.execute(() -> notifyError(exception));
      }
   }

   @SneakyThrows
   public static void setPath3(List list) {
      LinkedList linkedList = pathQueue;
      synchronized (linkedList) {
         pathQueue.clear();
         pathQueue.addAll(list);
         active = true;
      }
   }
}
