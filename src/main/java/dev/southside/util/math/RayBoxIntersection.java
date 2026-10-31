package dev.southside.util.math;

import dev.southside.config.Configurable;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RayBoxIntersection {
   public static double clampMax(double d, double d2, double d3) {
      return d <= d2 ? d2 : Math.min(d, d3);
   }

   public static Vec3d intersectPlaneZ(Vec3d vec3d, Vec3d vec3d2, double d) {
      double d2 = vec3d2.x - vec3d.x;
      double d3 = vec3d2.y - vec3d.y;
      double d4 = vec3d2.z - vec3d.z;
      if (d4 * d4 < 1.0E-7F) {
         return null;
      } else {
         double d5 = (d - vec3d.z) / d4;
         return d5 >= 0.0 && d5 <= 1.0 ? new Vec3d(vec3d.x + d2 * d5, vec3d.y + d3 * d5, vec3d.z + d4 * d5) : null;
      }
   }

   public static Vec3d intersectPlaneY(Vec3d vec3d, Vec3d vec3d2, double d) {
      double d2 = vec3d2.x - vec3d.x;
      double d3 = vec3d2.y - vec3d.y;
      double d4 = vec3d2.z - vec3d.z;
      if (d3 * d3 < 1.0E-7F) {
         return null;
      } else {
         double d5 = (d - vec3d.y) / d3;
         return d5 >= 0.0 && d5 <= 1.0 ? new Vec3d(vec3d.x + d2 * d5, vec3d.y + d3 * d5, vec3d.z + d4 * d5) : null;
      }
   }

   public static BlockHitResult raycastBox(Box box, Vec3d vec3d, Rotation rotation, double d) {
      Integer integer = 1;
      float f = MathHelper.cos(-rotation.yaw * (float) (Math.PI / 180.0));
      float f2 = MathHelper.sin(-rotation.yaw * (float) (Math.PI / 180.0));
      Rotation.getMarker();
      float f3 = MathHelper.cos(rotation.pitch * (float) (Math.PI / 180.0));
      float f4 = MathHelper.sin(rotation.pitch * (float) (Math.PI / 180.0));
      Vec3d vec3d2 = new Vec3d((double)(f2 * f3), (double)(-f4), (double)(f * f3));
      int n = integer;
      Vec3d vec3d3 = vec3d2;
      Vec3d vec3d4 = vec3d.add(vec3d3.x * d, vec3d3.y * d, vec3d3.z * d);
      Vec3d vec3d5 = intersectPlaneX(vec3d, vec3d4, box.minX);
      Vec3d vec3d6 = intersectPlaneX(vec3d, vec3d4, box.maxX);
      Vec3d vec3d7 = intersectPlaneY(vec3d, vec3d4, box.minY);
      int n2 = n;
      Vec3d vec3d8 = intersectPlaneY(vec3d, vec3d4, box.maxY);
      Vec3d vec3d9 = intersectPlaneZ(vec3d, vec3d4, box.minZ);
      Vec3d vec3d10 = intersectPlaneZ(vec3d, vec3d4, box.maxZ);
      boolean flag = isWithinYzBounds(box, vec3d5);
      boolean flag2;
      if (n2 == 0) {
         flag2 = flag;
      } else {
         if (!flag) {
            vec3d5 = null;
         }

         flag2 = isWithinYzBounds(box, vec3d6);
      }

      boolean flag3;
      if (n2 == 0) {
         flag3 = flag2;
      } else {
         if (!flag2) {
            vec3d6 = null;
         }

         flag3 = isWithinXzBounds(box, vec3d7);
      }

      boolean flag4;
      if (n2 == 0) {
         flag4 = flag3;
      } else {
         if (!flag3) {
            vec3d7 = null;
         }

         flag4 = isWithinXzBounds(box, vec3d8);
      }

      boolean flag5;
      if (n2 == 0) {
         flag5 = flag4;
      } else {
         if (!flag4) {
            vec3d8 = null;
         }

         flag5 = isWithinXyBounds(box, vec3d9);
      }

      boolean flag6;
      if (n2 == 0) {
         flag6 = flag5;
      } else {
         if (!flag5) {
            vec3d9 = null;
         }

         flag6 = isWithinXyBounds(box, vec3d10);
      }

      if (!flag6) {
         vec3d10 = null;
      }

      Vec3d vec3d11;
      label241: {
         vec3d11 = null;
         Vec3d vec3d12;
         if (n2 == 0) {
            vec3d12 = vec3d5;
         } else {
            if (vec3d5 == null) {
               break label241;
            }

            vec3d12 = vec3d5;
         }

         vec3d11 = vec3d12;
      }

      Vec3d vec3d13;
      if (n2 == 0) {
         vec3d13 = vec3d6;
      } else {
         label234: {
            label233:
            if (vec3d6 != null) {
               Vec3d vec3d14;
               if (n2 == 0) {
                  vec3d14 = vec3d11;
               } else {
                  if (vec3d11 != null) {
                     if (n2 == 0) {
                        vec3d13 = vec3d;
                        break label234;
                     }

                     if (!(vec3d.squaredDistanceTo(vec3d6) < vec3d.squaredDistanceTo(vec3d11))) {
                        break label233;
                     }
                  }

                  vec3d14 = vec3d6;
               }

               vec3d11 = vec3d14;
            }

            vec3d13 = vec3d7;
         }
      }

      Vec3d vec3d15;
      if (n2 == 0) {
         vec3d15 = vec3d13;
      } else {
         label221: {
            label220:
            if (vec3d13 != null) {
               Vec3d vec3d16;
               if (n2 == 0) {
                  vec3d16 = vec3d11;
               } else {
                  if (vec3d11 != null) {
                     if (n2 == 0) {
                        vec3d15 = vec3d;
                        break label221;
                     }

                     if (!(vec3d.squaredDistanceTo(vec3d7) < vec3d.squaredDistanceTo(vec3d11))) {
                        break label220;
                     }
                  }

                  vec3d16 = vec3d7;
               }

               vec3d11 = vec3d16;
            }

            vec3d15 = vec3d8;
         }
      }

      Vec3d vec3d17;
      if (n2 == 0) {
         vec3d17 = vec3d15;
      } else {
         label208: {
            label207:
            if (vec3d15 != null) {
               Vec3d vec3d18;
               if (n2 == 0) {
                  vec3d18 = vec3d11;
               } else {
                  if (vec3d11 != null) {
                     if (n2 == 0) {
                        vec3d17 = vec3d;
                        break label208;
                     }

                     if (!(vec3d.squaredDistanceTo(vec3d8) < vec3d.squaredDistanceTo(vec3d11))) {
                        break label207;
                     }
                  }

                  vec3d18 = vec3d8;
               }

               vec3d11 = vec3d18;
            }

            vec3d17 = vec3d9;
         }
      }

      Vec3d vec3d19;
      if (n2 == 0) {
         vec3d19 = vec3d17;
      } else {
         label195: {
            label194:
            if (vec3d17 != null) {
               Vec3d vec3d20;
               if (n2 == 0) {
                  vec3d20 = vec3d11;
               } else {
                  if (vec3d11 != null) {
                     if (n2 == 0) {
                        vec3d19 = vec3d;
                        break label195;
                     }

                     if (!(vec3d.squaredDistanceTo(vec3d9) < vec3d.squaredDistanceTo(vec3d11))) {
                        break label194;
                     }
                  }

                  vec3d20 = vec3d9;
               }

               vec3d11 = vec3d20;
            }

            vec3d19 = vec3d10;
         }
      }

      Vec3d vec3d21;
      if (n2 == 0) {
         vec3d21 = vec3d19;
      } else {
         label182: {
            label181:
            if (vec3d19 != null) {
               Vec3d vec3d22;
               if (n2 == 0) {
                  vec3d22 = vec3d11;
               } else {
                  if (vec3d11 != null) {
                     if (n2 == 0) {
                        vec3d21 = vec3d;
                        break label182;
                     }

                     if (!(vec3d.squaredDistanceTo(vec3d10) < vec3d.squaredDistanceTo(vec3d11))) {
                        break label181;
                     }
                  }

                  vec3d22 = vec3d10;
               }

               vec3d11 = vec3d22;
            }

            vec3d21 = vec3d11;
         }
      }

      if (vec3d21 == null) {
         return null;
      } else {
         Direction direction;
         label245: {
            Vec3d vec3d23;
            Vec3d vec3d24;
            if (n2 == 0) {
               vec3d24 = vec3d5;
               vec3d23 = vec3d11;
            } else {
               if (vec3d11 == vec3d5) {
                  direction = Direction.WEST;
                  break label245;
               }

               vec3d24 = vec3d6;
               vec3d23 = vec3d11;
            }

            Vec3d vec3d25;
            Vec3d vec3d26;
            if (n2 == 0) {
               vec3d26 = vec3d24;
               vec3d25 = vec3d23;
            } else {
               if (vec3d23 == vec3d24) {
                  direction = Direction.EAST;
                  break label245;
               }

               vec3d26 = vec3d7;
               vec3d25 = vec3d11;
            }

            Vec3d vec3d27;
            Vec3d vec3d28;
            if (n2 == 0) {
               vec3d28 = vec3d26;
               vec3d27 = vec3d25;
            } else {
               if (vec3d25 == vec3d26) {
                  direction = Direction.DOWN;
                  break label245;
               }

               vec3d28 = vec3d8;
               vec3d27 = vec3d11;
            }

            Vec3d vec3d29;
            Vec3d vec3d30;
            if (n2 == 0) {
               vec3d30 = vec3d28;
               vec3d29 = vec3d27;
            } else {
               if (vec3d27 == vec3d28) {
                  direction = Direction.UP;
                  break label245;
               }

               vec3d30 = vec3d9;
               vec3d29 = vec3d11;
            }

            if (vec3d29 == vec3d30) {
               direction = Direction.NORTH;
            } else {
               direction = Direction.SOUTH;
            }
         }

         BlockHitResult blockHitResult = new BlockHitResult(vec3d11, direction, BlockPos.ORIGIN, false);
         BlockHitResult blockHitResult2;
         if (n2 != 0) {
            blockHitResult2 = blockHitResult;
         } else {
            Configurable.setGlobalFlag(true);
            blockHitResult2 = blockHitResult;
         }

         return blockHitResult2;
      }
   }

   public static boolean isWithinXyBounds(Box box, Vec3d vec3d) {
      boolean flag;
      if (vec3d == null) {
         flag = false;
      } else if (vec3d.x >= box.minX && vec3d.x <= box.maxX && vec3d.y >= box.minY && vec3d.y <= box.maxY) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isWithinXzBounds(Box box, Vec3d vec3d) {
      boolean flag;
      if (vec3d == null) {
         flag = false;
      } else if (vec3d.x >= box.minX && vec3d.x <= box.maxX && vec3d.z >= box.minZ && vec3d.z <= box.maxZ) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static Vec3d clampToBox(Vec3d vec3d, Box box) {
      Vec3d vec3d2 = vec3d;
      Box box2 = box;
      double d = MathHelper.clamp(vec3d2.x, box2.minX, box2.maxX);
      double d2 = MathHelper.clamp(vec3d2.y, box2.minY, box2.maxY);
      double d3 = MathHelper.clamp(vec3d2.z, box2.minZ, box2.maxZ);
      return new Vec3d(d, d2, d3);
   }

   public static boolean isWithinYzBounds(Box box, Vec3d vec3d) {
      boolean flag;
      if (vec3d == null) {
         flag = false;
      } else if (vec3d.y >= box.minY && vec3d.y <= box.maxY && vec3d.z >= box.minZ && vec3d.z <= box.maxZ) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static Vec3d intersectPlaneX(Vec3d vec3d, Vec3d vec3d2, double d) {
      double d2 = vec3d2.x - vec3d.x;
      double d3 = vec3d2.y - vec3d.y;
      double d4 = vec3d2.z - vec3d.z;
      if (d2 * d2 < 1.0E-7F) {
         return null;
      } else {
         double d5 = (d - vec3d.x) / d2;
         return d5 >= 0.0 && d5 <= 1.0 ? new Vec3d(vec3d.x + d2 * d5, vec3d.y + d3 * d5, vec3d.z + d4 * d5) : null;
      }
   }
}
