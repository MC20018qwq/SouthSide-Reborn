package dev.southside.util.player;

import dev.southside.util.RandomUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.ArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class AimRotationUtil {
   public static float[] getRotationsTo(Vec3d vec3d, Vec3d vec3d2) {
      double d = vec3d2.x - vec3d.x;
      double d2 = vec3d2.y - vec3d.y;
      double d3 = vec3d2.z - vec3d.z;
      double d4 = Math.sqrt(d * d + d3 * d3);
      float f = (float)(Math.toDegrees(Math.atan2(d3, d)) - 90.0);
      float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
      f = MathHelper.wrapDegrees(f);
      return new float[]{f, f2};
   }

   public static Vec3d getUpperBodyCenter(Entity entity) {
      Box boundingBox = entity.getBoundingBox();
      double d = (boundingBox.minX + boundingBox.maxX) * 0.5;
      double d2 = (boundingBox.minZ + boundingBox.maxZ) * 0.5;
      double d3 = MathHelper.lerp(0.8, boundingBox.minY, boundingBox.maxY);
      return new Vec3d(d, d3, d2);
   }

   public static Rotation toRotation(AimRotationUtil.AimTarget aimTarget) {
      return new Rotation(aimTarget.targetYaw, aimTarget.pitch);
   }

   public static Vec3d clampToBox(Vec3d vec3d, Box box) {
      Vec3d vec3d2 = vec3d;
      Box box2 = box;
      double d = MathHelper.clamp(vec3d2.x, box2.minX, box2.maxX);
      double d2 = MathHelper.clamp(vec3d2.y, box2.minY, box2.maxY);
      double d3 = MathHelper.clamp(vec3d2.z, box2.minZ, box2.maxZ);
      return new Vec3d(d, d2, d3);
   }

   public static AimRotationUtil.AimTarget findBestRotation(ClientPlayerEntity clientPlayerEntity, Entity entity, float f) {
      Vec3d eyePos = BlockRaycastUtil.eyePos;
      Box boundingBox = entity.getBoundingBox();
      RandomUtil.getString();
      ArrayList<Vec3d> vec3ds = new ArrayList(4);
      Vec3d vec3d = clampToBox(eyePos, boundingBox);
      vec3ds.add(vec3d);
      Vec3d upperBodyCenter = getUpperBodyCenter(entity);
      vec3ds.add(upperBodyCenter);
      Vec3d center = getCenter(entity);
      vec3ds.add(center);
      Vec3d lowerBodyCenter = getLowerBodyCenter(entity);
      vec3ds.add(lowerBodyCenter);
      Vec3d vec3d2 = vec3d;
      float f2 = Float.MAX_VALUE;
      boolean flag = false;
      float yaw = clientPlayerEntity.getYaw(f);
      float pitch = clientPlayerEntity.getPitch(f);
      double d = 3.0;

      for (Vec3d vec3d3 : vec3ds) {
         float[] rotationsTo = getRotationsTo(eyePos, vec3d3);
         float f3 = rotationsTo[0];
         long l = 12426720327019L;
         float f4 = rotationsTo[1];
         double d2 = 3.0;
         float f5 = f4;
         float f6 = f3;
         Entity entity2 = entity;
         Box boundingBox2 = entity2.getBoundingBox();
         long l2 = 77434506859937L;
         Box box = boundingBox2;
         Box box2 = box;
         boolean flag2;
         if (box2 == null) {
            flag2 = false;
         } else {
            Vec3d eyePos2 = BlockRaycastUtil.eyePos;
            ClientWorld clientWorld = MinecraftClient.getInstance().world;
            Vec3d vec3d4 = Vec3d.fromPolar(f5, f6).normalize();
            if (vec3d4.lengthSquared() < 1.0E-12) {
               flag2 = false;
            } else {
               double d3 = BlockRaycastUtil.rayIntersectsBox(eyePos2, vec3d4, box2);
               if (Double.isFinite(d3) && !(d3 < 0.0) && !(d3 > d2)) {
                  ClientPlayerEntity player = BlockRaycastUtil.minecraftClient.player;
                  World world = clientWorld;
                  Vec3d vec3d5 = eyePos2;
                  Vec3d vec3d6 = vec3d4;
                  double d4 = d3;
                  Entity entity3 = player;
                  int n = MathHelper.floor(vec3d5.x);
                  int n2 = MathHelper.floor(vec3d5.y);
                  int n3 = MathHelper.floor(vec3d5.z);
                  byte b;
                  if (vec3d6.x > 0.0) {
                     b = 1;
                  } else if (vec3d6.x < 0.0) {
                     b = -1;
                  } else {
                     b = 0;
                  }

                  byte b2 = b;
                  byte b3;
                  if (vec3d6.y > 0.0) {
                     b3 = 1;
                  } else if (vec3d6.y < 0.0) {
                     b3 = -1;
                  } else {
                     b3 = 0;
                  }

                  byte b4 = b3;
                  byte b5;
                  if (vec3d6.z > 0.0) {
                     b5 = 1;
                  } else if (vec3d6.z < 0.0) {
                     b5 = -1;
                  } else {
                     b5 = 0;
                  }

                  byte b6 = b5;
                  double d5 = vec3d6.x;
                  double d6 = vec3d5.x;
                  double d7;
                  if (b == 0) {
                     d7 = Double.POSITIVE_INFINITY;
                  } else {
                     double d8;
                     if (b > 0) {
                        d8 = (double)(n + 1);
                     } else {
                        d8 = (double)n;
                     }

                     d7 = (d8 - d6) / d5;
                  }

                  double d9 = d7;
                  double d10 = vec3d6.y;
                  double d11 = vec3d5.y;
                  double d12;
                  if (b3 == 0) {
                     d12 = Double.POSITIVE_INFINITY;
                  } else {
                     double d13;
                     if (b3 > 0) {
                        d13 = (double)(n2 + 1);
                     } else {
                        d13 = (double)n2;
                     }

                     d12 = (d13 - d11) / d10;
                  }

                  double d14 = d12;
                  double d15 = vec3d6.z;
                  double d16 = vec3d5.z;
                  double d17;
                  if (b5 == 0) {
                     d17 = Double.POSITIVE_INFINITY;
                  } else {
                     double d18;
                     if (b5 > 0) {
                        d18 = (double)(n3 + 1);
                     } else {
                        d18 = (double)n3;
                     }

                     d17 = (d18 - d16) / d15;
                  }

                  double d19 = d17;
                  double d20;
                  if (b != 0) {
                     d20 = 1.0 / Math.abs(vec3d6.x);
                  } else {
                     d20 = Double.POSITIVE_INFINITY;
                  }

                  double d21 = d20;
                  double d22;
                  if (b3 != 0) {
                     d22 = 1.0 / Math.abs(vec3d6.y);
                  } else {
                     d22 = Double.POSITIVE_INFINITY;
                  }

                  double d23 = d22;
                  double d24;
                  if (b5 != 0) {
                     d24 = 1.0 / Math.abs(vec3d6.z);
                  } else {
                     d24 = Double.POSITIVE_INFINITY;
                  }

                  double d25 = d24;
                  double d26 = Math.min(d3, d2);
                  boolean flag3;
                  if (BlockRaycastUtil.canSeeBlock(world, vec3d5, vec3d6, new BlockPos(n, n2, n3), d3, entity3)) {
                     flag3 = true;
                  } else {
                     label182: {
                        while (true) {
                           if (d9 < d14) {
                              if (d9 < d19) {
                                 if (d9 > d26) {
                                    break;
                                 }

                                 n += b2;
                                 if (BlockRaycastUtil.canSeeBlock(world, vec3d5, vec3d6, new BlockPos(n, n2, n3), d4, entity3)) {
                                    flag3 = true;
                                    break label182;
                                 }

                                 d9 += d21;
                              } else {
                                 if (d19 > d26) {
                                    break;
                                 }

                                 n3 += b6;
                                 if (BlockRaycastUtil.canSeeBlock(world, vec3d5, vec3d6, new BlockPos(n, n2, n3), d4, entity3)) {
                                    flag3 = true;
                                    break label182;
                                 }

                                 d19 += d25;
                              }
                           } else if (d14 < d19) {
                              if (d14 > d26) {
                                 break;
                              }

                              n2 += b4;
                              if (BlockRaycastUtil.canSeeBlock(world, vec3d5, vec3d6, new BlockPos(n, n2, n3), d4, entity3)) {
                                 flag3 = true;
                                 break label182;
                              }

                              d14 += d23;
                           } else {
                              if (d19 > d26) {
                                 break;
                              }

                              n3 += b6;
                              if (BlockRaycastUtil.canSeeBlock(world, vec3d5, vec3d6, new BlockPos(n, n2, n3), d4, entity3)) {
                                 flag3 = true;
                                 break label182;
                              }

                              d19 += d25;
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

         float yawDifference = getYawDifference(yaw, rotationsTo[0]);
         float f7 = Math.abs(pitch - rotationsTo[1]);
         float f8 = yawDifference + f7;
         if (flag2) {
            if (!flag || f8 < f2) {
               flag = true;
               f2 = f8;
               vec3d2 = vec3d3;
            }
         } else if (!flag && f8 < f2) {
            f2 = f8;
            vec3d2 = vec3d3;
         }
      }

      float[] rotationsTo2 = getRotationsTo(eyePos, vec3d2);
      float yawDifference2 = getYawDifference(rotationsTo2[0], yaw);
      float f9 = Math.abs(rotationsTo2[1] - pitch);
      return new AimRotationUtil.AimTarget(rotationsTo2[0], rotationsTo2[1], vec3d2, flag, yawDifference2, f9);
   }

   public static Vec3d getLowerBodyCenter(Entity entity) {
      Box boundingBox = entity.getBoundingBox();
      double d = (boundingBox.minX + boundingBox.maxX) * 0.5;
      double d2 = (boundingBox.minZ + boundingBox.maxZ) * 0.5;
      double d3 = MathHelper.lerp(0.15, boundingBox.minY, boundingBox.maxY);
      return new Vec3d(d, d3, d2);
   }

   public static Vec3d getCenter(Entity entity) {
      Box boundingBox = entity.getBoundingBox();
      double d = (boundingBox.minX + boundingBox.maxX) * 0.5;
      double d2 = (boundingBox.minY + boundingBox.maxY) * 0.5;
      double d3 = (boundingBox.minZ + boundingBox.maxZ) * 0.5;
      return new Vec3d(d, d2, d3);
   }

   public static float getYawDifference(float f, float f2) {
      return Math.abs(MathHelper.wrapDegrees(f - f2));
   }

   public static final class AimTarget {
      public final float targetYaw;
      public final float pitch;
      public final Vec3d point;
      public final boolean visible;
      public final float yawDiff;
      public final float pitchDiff;

      public AimTarget(float f, float f2, Vec3d vec3d, boolean flag, float f3, float f4) {
         this.targetYaw = f;
         this.pitch = f2;
         this.point = vec3d;
         this.visible = flag;
         this.yawDiff = f3;
         this.pitchDiff = f4;
      }
   }
}
