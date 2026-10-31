package dev.southside.config;

import dev.southside.util.ChatUtil;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.math.Rotation;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.entity.Entity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class ConfigurableHolder {
   public static Configurable[] configurableArray;

   public static void setConfigurables(Configurable[] configurables) {
      configurableArray = configurables;
   }

   public static Configurable[] get() {
      return configurableArray;
   }

   public static class LandingAssessor {
      public double startX;
      public double startY;
      public double startZ;
      public double minVelocityY;
      public double maxVelocityY;

      public double getBounceFactor(BlockPos blockPos) {
         for (int i = 0; i >= -5; i--) {
            BlockPos blockPos2 = blockPos.add(0, i, 0);
            BlockState blockState = MinecraftInstance.client.world.getBlockState(blockPos2);
            if (blockState.isSolidBlock(MinecraftInstance.client.world, blockPos2)) {
               double d;
               if (i == 0) {
                  d = 0.4;
               } else {
                  d = 1.0;
               }

               return d;
            }

            if (blockState.isOpaque()) {
               return 0.99;
            }
         }

         return 0.05;
      }

      public double evaluate(Rotation rotation, double d2, boolean flag) {
         if (rotation.pitch > 90.0F) {
            rotation.pitch = 90.0F;
         }

         if (rotation.pitch < -90.0F) {
            rotation.pitch = -90.0F;
         }

         float f = 1.5F;
         f = 0.03F;
         f = 0.25F;
         f = 0.99F;
         double d3 = this.startX - (double)(MathHelper.cos(rotation.yaw / 180.0F * (float) Math.PI) * 0.16F);
         double d4 = this.startY + (double)MinecraftInstance.client.player.getEyeHeight(MinecraftInstance.client.player.getPose()) - 0.1F;
         double d5 = this.startZ - (double)(MathHelper.sin(rotation.yaw / 180.0F * (float) Math.PI) * 0.16F);
         double d6 = (double)(-MathHelper.sin(rotation.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(rotation.pitch / 180.0F * (float) Math.PI)) * 0.4;
         double d7 = (double)(-MathHelper.sin(rotation.pitch / 180.0F * (float) Math.PI)) * 0.4;
         double d8 = (double)(MathHelper.cos(rotation.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(rotation.pitch / 180.0F * (float) Math.PI)) * 0.4;
         float f2 = MathHelper.sqrt((float)(d6 * d6 + d7 * d7 + d8 * d8));
         d6 /= (double)f2;
         d7 /= (double)f2;
         d8 /= (double)f2;
         d6 *= 1.5;
         d7 *= 1.5;
         d8 *= 1.5;
         d7 += d2;
         double d9 = 0.03F;
         double d10 = 0.25;
         double d11 = 0.99F;
         double d12 = d3;
         double d13 = d4;
         double d14 = d5;
         double d15 = d6;
         double d16 = d7;
         double d17 = d8;
         double d18 = d11;
         double d19 = d10;
         double d20 = d9;
         boolean flag2 = false;
         BlockHitResult blockHitResult = null;
         boolean flag3 = false;
         boolean flag4 = false;
         int n = 0;

         while (!flag3 && d13 > -60.0) {
            n++;
            Vec3d vec3d = new Vec3d(d12, d13, d14);
            Vec3d vec3d2 = new Vec3d(d12 + d15, d13 + d16, d14 + d17);
            BlockHitResult blockHitResult2 = MinecraftInstance.client
               .world
               .raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.ANY, MinecraftInstance.client.player));
            if (blockHitResult2 != null && blockHitResult2.getType() == Type.BLOCK) {
               flag3 = true;
               blockHitResult = blockHitResult2;
               vec3d2 = blockHitResult2.getPos();
            }

            Box box = new Box(d12 - d19, d13 - d19, d14 - d19, d12 + d19, d13 + d19, d14 + d19);

            for (Entity entity : MinecraftInstance.client.world.getOtherEntities(null, box.expand(d15, d16, d17).expand(1.0, 1.0, 1.0))) {
               if (entity.canHit() && entity != MinecraftInstance.client.player) {
                  Box box2 = entity.getBoundingBox().expand(d19, d19, d19);
                  Optional optional = box2.raycast(vec3d, vec3d2);
                  if (optional.isPresent()) {
                     flag4 = true;
                     flag3 = true;
                     blockHitResult = new BlockHitResult((Vec3d)optional.get(), null, BlockPos.ORIGIN, false);
                  }
               }
            }

            d12 += d15;
            d13 += d16;
            d14 += d17;
            BlockPos blockPos = new BlockPos((int)Math.floor(d12), (int)Math.floor(d13), (int)Math.floor(d14));
            BlockState blockState = MinecraftInstance.client.world.getBlockState(blockPos);
            if (blockState.isOf(Blocks.WATER)) {
               d15 *= 0.6;
               d16 *= 0.6;
               d17 *= 0.6;
            } else {
               d15 *= d18;
               d16 *= d18;
               d17 *= d18;
            }

            d16 -= d20;
         }

         ConfigurableHolder.ProjectileSimulationResult projectileSimulationResult = new ConfigurableHolder.ProjectileSimulationResult(
            d12, d13, d14, flag4, flag3, blockHitResult, n
         );
         if (!projectileSimulationResult.hasHitBlock()) {
            if (flag) {
               String steps = String.format(
                  "§7[assess] yaw=%.0f pitch=%.0f → §cNO LANDING§7 endPos=(%.0f, %.0f, %.0f) ticks=%d",
                  rotation.yaw,
                  rotation.pitch,
                  projectileSimulationResult.getEndX(),
                  projectileSimulationResult.getEndY(),
                  projectileSimulationResult.getEndZ(),
                  projectileSimulationResult.getSteps()
               );
               long l = 68720743407206L;
               Object[] objs = new Object[0];
               String str = steps;
               String str2 = str;
               Object[] objs2 = objs;
               String str3 = str2;
               Object[] objs3 = objs2;
               if (str3 != null && MinecraftClient.getInstance().inGameHud != null) {
                  ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                  MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                  ChatHud chatHud2 = chatHud;
                  String str4 = str3;
                  Object[] objs4 = objs3;
                  String str5 = str4;

                  for (Object obj : objs4) {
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

                  chatHud2.addMessage(mutableText.append(Text.literal(str5)));
               }
            }

            return 0.05;
         } else {
            BlockHitResult hitResult = projectileSimulationResult.getHitResult();
            if (hitResult instanceof BlockHitResult) {
               BlockPos blockPos2 = hitResult.getBlockPos();
               BlockPos blockPos3 = blockPos2.offset(hitResult.getSide());
               Direction side = hitResult.getSide();
               double d21;
               if (side == Direction.UP) {
                  d21 = this.getBounceFactor(blockPos3) * this.getTimeFactor((double)projectileSimulationResult.steps);
               } else {
                  double surfaceFactor = this.getSurfaceFactor(blockPos2, blockPos3);
                  d21 = surfaceFactor * this.getTimeFactor((double)projectileSimulationResult.steps);
               }

               if (flag) {
                  Object[] objs5 = new Object[]{rotation.yaw, rotation.pitch, null, null, null, null, null, null};
                  String str10;
                  Object[] objs6;
                  Object[] objs7;
                  byte b;
                  String str11;
                  if (side != Direction.UP) {
                     byte b2 = 2;
                     Object[] objs8 = objs5;
                     Object[] objs9 = objs5;
                     String str12 = "§7[assess] yaw=%.0f pitch=%.0f → §a%s§7 at (%d,%d,%d) ticks=%d finalScore=%.3f";
                     str11 = side.name();
                     b = b2;
                     objs7 = objs8;
                     objs6 = objs9;
                     str10 = str12;
                  } else {
                     str11 = "TOP";
                     b = 2;
                     objs7 = objs5;
                     objs6 = objs5;
                     str10 = "§7[assess] yaw=%.0f pitch=%.0f → §a%s§7 at (%d,%d,%d) ticks=%d finalScore=%.3f";
                  }

                  objs7[b] = str11;
                  objs6[3] = blockPos3.getX();
                  objs6[4] = blockPos3.getY();
                  objs6[5] = blockPos3.getZ();
                  objs6[6] = projectileSimulationResult.getSteps();
                  objs6[7] = d21;
                  String str13 = String.format(str10, objs6);
                  long l2 = 68720743407206L;
                  Object[] objs10 = new Object[0];
                  String str14 = str13;
                  String str15 = str14;
                  Object[] objs11 = objs10;
                  String str16 = str15;
                  Object[] objs12 = objs11;
                  if (str16 != null && MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText2 = Text.empty().append(ChatUtil.chatPrefix);
                     ChatHud chatHud4 = chatHud3;
                     String str17 = str16;
                     Object[] objs13 = objs12;
                     String str18 = str17;

                     for (Object obj2 : objs13) {
                        String str19;
                        String str20;
                        String str21;
                        if (obj2 != null) {
                           String str22 = "\\{}";
                           str21 = obj2.toString();
                           str20 = str22;
                           str19 = str18;
                        } else {
                           str21 = "null";
                           str20 = "\\{}";
                           str19 = str18;
                        }

                        str18 = str19.replaceFirst(str20, str21);
                     }

                     chatHud4.addMessage(mutableText2.append(Text.literal(str18)));
                  }
               }

               return d21;
            } else {
               if (flag) {
                  String str23 = String.format("§7[assess] yaw=%.0f pitch=%.0f → §eHIT ENTITY§7 ticks=%d", rotation.yaw, rotation.pitch, projectileSimulationResult.getSteps());
                  long l3 = 68720743407206L;
                  Object[] objs14 = new Object[0];
                  String str24 = str23;
                  String str25 = str24;
                  Object[] objs15 = objs14;
                  String str26 = str25;
                  Object[] objs16 = objs15;
                  if (str26 != null && MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
                     ChatHud chatHud6 = chatHud5;
                     String str27 = str26;
                     Object[] objs17 = objs16;
                     String str28 = str27;

                     for (Object obj3 : objs17) {
                        String str29;
                        String str30;
                        String str31;
                        if (obj3 != null) {
                           String str32 = "\\{}";
                           str31 = obj3.toString();
                           str30 = str32;
                           str29 = str28;
                        } else {
                           str31 = "null";
                           str30 = "\\{}";
                           str29 = str28;
                        }

                        str28 = str29.replaceFirst(str30, str31);
                     }

                     chatHud6.addMessage(mutableText3.append(Text.literal(str28)));
                  }
               }

               return 0.05 * this.getTimeFactor((double)projectileSimulationResult.steps);
            }
         }
      }

      public double evaluateQuiet(Rotation rotation, double d) {
         return this.evaluate(rotation, d, false);
      }

      public double getTimeFactor(double d) {
         double d2 = d / 1000.0;
         return (d2 + 3.0) / (d2 + 2.0) / 1.5;
      }

      public LandingAssessor(double d, double d2, double d3, double d4, double d5) {
         this.startX = d;
         this.startY = d2;
         this.startZ = d3;
         this.minVelocityY = d4;
         this.maxVelocityY = d5;
      }

      public double getSurfaceFactor(BlockPos blockPos, BlockPos blockPos2) {
         if (MinecraftInstance.client.world.getBlockState(blockPos).isSolidBlock(MinecraftInstance.client.world, blockPos)
            && MinecraftInstance.client.world.getBlockState(blockPos.up()).isAir()) {
            return 0.85;
         } else if (MinecraftInstance.client.world.getBlockState(blockPos).isSolidBlock(MinecraftInstance.client.world, blockPos)) {
            for (int i = 1; i <= 5; i++) {
               BlockPos blockPos3 = blockPos.up(i);
               if (MinecraftInstance.client.world.getBlockState(blockPos3).isAir()) {
                  return 0.75;
               }
            }

            return 0.6;
         } else {
            for (int j = 0; j >= -5; j--) {
               BlockPos blockPos4 = blockPos2.add(0, j, 0);
               if (MinecraftInstance.client.world.getBlockState(blockPos4).isSolidBlock(MinecraftInstance.client.world, blockPos4)) {
                  double d;
                  if (j == 0) {
                     d = 0.3;
                  } else {
                     d = 0.7;
                  }

                  return d;
               }
            }

            for (int k = -1; k <= 1; k++) {
               for (int l = -1; l <= 1; l++) {
                  if (k != 0 || l != 0) {
                     for (int m = -1; m <= 2; m++) {
                        BlockPos blockPos5 = blockPos2.add(k, m, l);
                        if (MinecraftInstance.client.world.getBlockState(blockPos5).isSolidBlock(MinecraftInstance.client.world, blockPos5)) {
                           return 0.55;
                        }
                     }
                  }
               }
            }

            return 0.4;
         }
      }

      public double evaluateRotationGrid(Rotation rotation) {
         double d = 0.0;
         int n = 0;

         for (int i = 0; i <= 3; i++) {
            double d2 = (double)i / 3.0;

            for (int j = -1; j <= 1; j++) {
               for (int k = -1; k <= 1; k++) {
                  Rotation rotation2 = new Rotation(rotation.yaw + (float)j * 0.5F, rotation.pitch + (float)k * 0.5F);
                  double maxVelocityY = this.maxVelocityY;
                  double minVelocityY = this.minVelocityY;
                  d += this.evaluateQuiet(rotation2, minVelocityY + (maxVelocityY - minVelocityY) * d2);
                  n++;
               }
            }

            if (this.minVelocityY == this.maxVelocityY) {
               break;
            }
         }

         return d / (double)n;
      }
   }

   public static record ProjectileSimulationResult(
      double endX, double endY, double endZ, boolean hitEntity, boolean hitBlock, BlockHitResult blockHitResult, int steps
   ) {

      public boolean hasHitEntity() {
         return this.hitEntity;
      }

      public int getSteps() {
         return this.steps;
      }

      public double getEndZ() {
         return this.endZ;
      }

      public boolean hasHitBlock() {
         return this.hitBlock;
      }

      public double getEndY() {
         return this.endY;
      }

      public BlockHitResult getHitResult() {
         return this.blockHitResult;
      }

      public double getEndX() {
         return this.endX;
      }
   }
}
