package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import dev.southside.util.Pair;
import dev.southside.util.math.RayBoxIntersection;
import dev.southside.util.math.Rotation;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.network.PacketWrapper;
import dev.southside.util.player.AimRotationUtil;
import dev.southside.util.player.MoveFixMode;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.world.BlockRaycastUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AutoCrystal extends Module {
   public NumberSetting range = new NumberSetting("Range", 3.0, 1.0, 20288, 6821, 10986, 8.0, 0.01);

   @Override
   public int getKey() {
      return 500;
   }

   public AutoCrystal() {
      super(Category.Combat, "AutoCrystal", "自动打水晶(无搜索/放置)");
   }

   @Override
   public int getKeyIndex() {
      return 2 + this.getKey();
   }

   @EventTarget(
      priority = 200
   )
   public void onUpdate(UpdateEvent updateEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         for (Entity entity : Module.minecraftClient.world.getEntities()) {
            if (entity instanceof EndCrystalEntity) {
               Vec3d vec3d = RayBoxIntersection.clampToBox(Module.minecraftClient.player.getEyePos(), entity.getBoundingBox());
               if (Module.minecraftClient.player.getEyePos().distanceTo(vec3d) <= this.range.asDouble()) {
                  Rotation rotation = AimRotationUtil.toRotation(AimRotationUtil.findBestRotation(Module.minecraftClient.player, entity, 1.0F));
                  long l = 12426720327019L;
                  double d = 3.0;
                  float pitch = rotation.pitch;
                  float yaw = rotation.yaw;
                  Entity entity2 = entity;
                  Box boundingBox = entity2.getBoundingBox();
                  long l2 = 77434506859937L;
                  Box box = boundingBox;
                  Box box2 = box;
                  boolean flag2;
                  if (box2 == null) {
                     flag2 = false;
                  } else {
                     Vec3d eyePos = BlockRaycastUtil.eyePos;
                     ClientWorld clientWorld = MinecraftClient.getInstance().world;
                     Vec3d vec3d2 = Vec3d.fromPolar(pitch, yaw).normalize();
                     if (vec3d2.lengthSquared() < 1.0E-12) {
                        flag2 = false;
                     } else {
                        double d2 = BlockRaycastUtil.rayIntersectsBox(eyePos, vec3d2, box2);
                        if (Double.isFinite(d2) && !(d2 < 0.0) && !(d2 > d)) {
                           ClientPlayerEntity player = BlockRaycastUtil.minecraftClient.player;
                           World world = clientWorld;
                           Vec3d vec3d3 = eyePos;
                           Vec3d vec3d4 = vec3d2;
                           double d3 = d2;
                           Entity entity3 = player;
                           int n = MathHelper.floor(vec3d3.x);
                           int n2 = MathHelper.floor(vec3d3.y);
                           int n3 = MathHelper.floor(vec3d3.z);
                           byte b;
                           if (vec3d4.x > 0.0) {
                              b = 1;
                           } else if (vec3d4.x < 0.0) {
                              b = -1;
                           } else {
                              b = 0;
                           }

                           byte b2 = b;
                           byte b3;
                           if (vec3d4.y > 0.0) {
                              b3 = 1;
                           } else if (vec3d4.y < 0.0) {
                              b3 = -1;
                           } else {
                              b3 = 0;
                           }

                           byte b4 = b3;
                           byte b5;
                           if (vec3d4.z > 0.0) {
                              b5 = 1;
                           } else if (vec3d4.z < 0.0) {
                              b5 = -1;
                           } else {
                              b5 = 0;
                           }

                           byte b6 = b5;
                           double d4 = vec3d4.x;
                           double d5 = vec3d3.x;
                           double d6;
                           if (b == 0) {
                              d6 = Double.POSITIVE_INFINITY;
                           } else {
                              double d7;
                              if (b > 0) {
                                 d7 = (double)(n + 1);
                              } else {
                                 d7 = (double)n;
                              }

                              d6 = (d7 - d5) / d4;
                           }

                           double d8 = d6;
                           double d9 = vec3d4.y;
                           double d10 = vec3d3.y;
                           double d11;
                           if (b3 == 0) {
                              d11 = Double.POSITIVE_INFINITY;
                           } else {
                              double d12;
                              if (b3 > 0) {
                                 d12 = (double)(n2 + 1);
                              } else {
                                 d12 = (double)n2;
                              }

                              d11 = (d12 - d10) / d9;
                           }

                           double d13 = d11;
                           double d14 = vec3d4.z;
                           double d15 = vec3d3.z;
                           double d16;
                           if (b5 == 0) {
                              d16 = Double.POSITIVE_INFINITY;
                           } else {
                              double d17;
                              if (b5 > 0) {
                                 d17 = (double)(n3 + 1);
                              } else {
                                 d17 = (double)n3;
                              }

                              d16 = (d17 - d15) / d14;
                           }

                           double d18 = d16;
                           double d19;
                           if (b != 0) {
                              d19 = 1.0 / Math.abs(vec3d4.x);
                           } else {
                              d19 = Double.POSITIVE_INFINITY;
                           }

                           double d20 = d19;
                           double d21;
                           if (b3 != 0) {
                              d21 = 1.0 / Math.abs(vec3d4.y);
                           } else {
                              d21 = Double.POSITIVE_INFINITY;
                           }

                           double d22 = d21;
                           double d23;
                           if (b5 != 0) {
                              d23 = 1.0 / Math.abs(vec3d4.z);
                           } else {
                              d23 = Double.POSITIVE_INFINITY;
                           }

                           double d24 = d23;
                           double d25 = Math.min(d2, d);
                           boolean flag3;
                           if (BlockRaycastUtil.canSeeBlock(world, vec3d3, vec3d4, new BlockPos(n, n2, n3), d2, entity3)) {
                              flag3 = true;
                           } else {
                              label205: {
                                 while (true) {
                                    if (d8 < d13) {
                                       if (d8 < d18) {
                                          if (d8 > d25) {
                                             break;
                                          }

                                          n += b2;
                                          if (BlockRaycastUtil.canSeeBlock(world, vec3d3, vec3d4, new BlockPos(n, n2, n3), d3, entity3)) {
                                             flag3 = true;
                                             break label205;
                                          }

                                          d8 += d20;
                                       } else {
                                          if (d18 > d25) {
                                             break;
                                          }

                                          n3 += b6;
                                          if (BlockRaycastUtil.canSeeBlock(world, vec3d3, vec3d4, new BlockPos(n, n2, n3), d3, entity3)) {
                                             flag3 = true;
                                             break label205;
                                          }

                                          d18 += d24;
                                       }
                                    } else if (d13 < d18) {
                                       if (d13 > d25) {
                                          break;
                                       }

                                       n2 += b4;
                                       if (BlockRaycastUtil.canSeeBlock(world, vec3d3, vec3d4, new BlockPos(n, n2, n3), d3, entity3)) {
                                          flag3 = true;
                                          break label205;
                                       }

                                       d13 += d22;
                                    } else {
                                       if (d18 > d25) {
                                          break;
                                       }

                                       n3 += b6;
                                       if (BlockRaycastUtil.canSeeBlock(world, vec3d3, vec3d4, new BlockPos(n, n2, n3), d3, entity3)) {
                                          flag3 = true;
                                          break label205;
                                       }

                                       d18 += d24;
                                    }
                                 }

                                 flag3 = false;
                              }
                           }

                           if (flag3) {
                              flag2 = false;
                           } else {
                              flag2 = true;
                           }
                        } else {
                           flag2 = false;
                        }
                     }
                  }

                  if (flag2) {
                     Rotation rotation2 = RotationUtil.getRotationToPoint(83660468427462L, Module.minecraftClient.player.getEyePos(), vec3d, false);
                     int keyIndex = this.getKeyIndex();
                     MoveFixMode moveFixMode = MoveFixMode.Silent;
                     int n4 = keyIndex;
                     Rotation rotation3 = rotation2;
                     Rotation rotation4 = rotation3;
                     MoveFixMode moveFixMode2 = moveFixMode;
                     Rotation rotation5 = rotation4;
                     RotationUtil.rotationCandidates.add(new Pair<>(rotation5, n4));
                     RotationUtil.ddr$3 = moveFixMode2;
                     PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack(entity, Module.minecraftClient.player.isSneaking());
                     if (PacketDispatcher.client.getNetworkHandler() != null) {
                        PacketDispatcher.client.getNetworkHandler().getConnection().send(playerInteractEntityC2SPacket, null);
                        Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerInteractEntityC2SPacket));
                     }

                     HandSwingC2SPacket handSwingC2SPacket = new HandSwingC2SPacket(Hand.MAIN_HAND);
                     if (PacketDispatcher.client.getNetworkHandler() != null) {
                        PacketDispatcher.client.getNetworkHandler().getConnection().send(handSwingC2SPacket, null);
                        Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(handSwingC2SPacket));
                     }
                  }
                  break;
               }
            }
         }
      }
   }
}
