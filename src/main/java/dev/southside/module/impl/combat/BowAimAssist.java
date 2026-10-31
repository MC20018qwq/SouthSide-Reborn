package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.render.ColorUtil;
import dev.southside.util.render.MeshBuffers;
import java.awt.Color;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class BowAimAssist extends Module {
   public final NumberSetting fov = new NumberSetting("Fov", 180, 80422696680799L, 10, 360);
   public final NumberSetting range = new NumberSetting("Range", 100, 80422696680799L, 1, 200);
   public final ModeSetting priority = new ModeSetting("Priority", "Range", "Angle", "Range");
   public final BooleanSetting autoRelease = new BooleanSetting("AutoRelease", true);
   public final BooleanSetting rotationShot = new BooleanSetting("RotationShot", true);
   public final BooleanSetting prediction = new BooleanSetting("Prediction", true);
   public LivingEntity livingEntity;
   public Vec3d vec3d;
   public int shotTicks = 0;
   public boolean shotInProgress = false;
   public static final int INT_VALUE = 3;
   public static final double DOUBLE_VALUE = 0.99;

   public Vec3d predictTargetPos(LivingEntity livingEntity) {
      Vec3d lerpPos = this.getLerpPos(livingEntity);
      Vec3d vec3d = lerpPos.add(0.0, (double)livingEntity.getHeight() / 2.0, 0.0);
      Vec3d eyePos = Module.minecraftClient.player.getEyePos();
      double d = eyePos.distanceTo(vec3d);
      double d2 = 3.15;
      int n = this.predictTravelTicks(d, d2);
      Vec3d vec3d2 = new Vec3d(livingEntity.getX() - livingEntity.prevX, livingEntity.getY() - livingEntity.prevY, livingEntity.getZ() - livingEntity.prevZ);
      double d3 = lerpPos.x + vec3d2.x * (double)n;
      double d4 = lerpPos.y + vec3d2.y * (double)n;
      double d5 = lerpPos.z + vec3d2.z * (double)n;
      return new Vec3d(d3, d4 + (double)livingEntity.getHeight() / 2.0, d5);
   }

   public BowAimAssist() {
      super(Category.Combat, "BowAimAssist");
   }

   public static LivingEntity asLivingEntity(Entity entity) {
      return (LivingEntity)entity;
   }

   public boolean isInFov(LivingEntity livingEntity) {
      float f = this.fov.getValue().floatValue();
      Entity entity = livingEntity;
      float f2;
      if (Math.abs(RotationUtil.getRotationToEntityCenter(entity)[0] - RotationUtil.client.player.getYaw()) % 360.0F > 180.0F) {
         f2 = 360.0F - Math.abs(RotationUtil.getRotationToEntityCenter(entity)[0] - RotationUtil.client.player.getYaw()) % 360.0F;
      } else {
         f2 = Math.abs(RotationUtil.getRotationToEntityCenter(entity)[0] - RotationUtil.client.player.getYaw()) % 360.0F;
      }

      boolean flag;
      if (f2 <= f) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Rotation calcArrowRotation(LivingEntity livingEntity) {
      Vec3d lerpPos = this.getLerpPos(livingEntity);
      double d = (double)Module.minecraftClient.player.distanceTo(livingEntity);
      Vec3d vec3d = new Vec3d(livingEntity.getX() - livingEntity.lastRenderX, livingEntity.getY() - livingEntity.lastRenderY, livingEntity.getZ() - livingEntity.lastRenderZ);
      double d2 = lerpPos.x + vec3d.x * d * 0.8;
      double d3 = lerpPos.z + vec3d.z * d * 0.8;
      double x = d2 - Module.minecraftClient.player.getX();
      double z = d3 - Module.minecraftClient.player.getZ();
      double d4 = lerpPos.y
         + 1.0
         - (Module.minecraftClient.player.getY() + (double)Module.minecraftClient.player.getEyeHeight(Module.minecraftClient.player.getPose()));
      double d5 = Math.sqrt(x * x + z * z);
      float f = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)d5;
      float f3 = (float)d4;
      float f4 = 1.0F;
      float f5 = f3;
      float f6 = f2;
      float f7 = 0.006F;
      float f8 = f4 * f4 * f4 * f4 - f7 * (f7 * f6 * f6 + 2.0F * f5 * f4 * f4);
      float f9 = -((float)Math.toDegrees(Math.atan(((double)(f4 * f4) - Math.sqrt((double)f8)) / (double)(f7 * f6))));
      return new Rotation(f, f9);
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.livingEntity != null) {
         float health = this.livingEntity.getHealth();
         float f = 20.0F;
         float f2 = health;
         float f3 = f2 * (20.0F / f);
         float[] fs = new float[]{0.0F, 0.3F, 0.7F, 1.0F};
         Color[] colors = new Color[]{Color.RED, Color.RED, Color.YELLOW, Color.GREEN};
         float f4 = MathHelper.clamp(f3 / 20.0F, 0.0F, 1.0F);
         if (fs.length == colors.length) {
            int[] ns = ColorUtil.findGradientSegment(fs, f4);
            float[] fs2 = new float[]{fs[ns[0]], fs[ns[1]]};
            Color color = colors[ns[0]];
            Color color2 = colors[ns[1]];
            float f5 = fs2[1] - fs2[0];
            float f6 = f4 - fs2[0];
            float f7 = f6 / f5;
            Color color3 = ColorUtil.blend(color, color2, 1.0F - f7);
            Color color4 = color3.brighter();
            float tickDelta = render3DEvent.tickDelta;
            if (this.prediction.getValue() && this.vec3d != null) {
               double d = (double)this.livingEntity.getWidth() / 2.0;
               double height = (double)this.livingEntity.getHeight();
               Box box = new Box(this.vec3d.x - d, this.vec3d.y, this.vec3d.z - d, this.vec3d.x + d, this.vec3d.y + height, this.vec3d.z + d);
               Color color5 = new Color(100, 200, 255, 70);
               double maxZ = box.maxZ;
               double maxY = box.maxY;
               double maxX = box.maxX;
               double minZ = box.minZ;
               double minY = box.minY;
               double minX = box.minX;
               int n = MeshBuffers.quadBatch.addVertex(minX, minY, minZ).color(color5).vertex();
               int n2 = MeshBuffers.quadBatch.addVertex(minX, minY, maxZ).color(color5).vertex();
               int n3 = MeshBuffers.quadBatch.addVertex(maxX, minY, minZ).color(color5).vertex();
               int n4 = MeshBuffers.quadBatch.addVertex(maxX, minY, maxZ).color(color5).vertex();
               int n5 = MeshBuffers.quadBatch.addVertex(minX, maxY, minZ).color(color5).vertex();
               int n6 = MeshBuffers.quadBatch.addVertex(minX, maxY, maxZ).color(color5).vertex();
               int n7 = MeshBuffers.quadBatch.addVertex(maxX, maxY, minZ).color(color5).vertex();
               int n8 = MeshBuffers.quadBatch.addVertex(maxX, maxY, maxZ).color(color5).vertex();
               MeshBuffers.quadBatch.addQuad(n, n2, n6, n5);
               MeshBuffers.quadBatch.addQuad(n3, n7, n8, n4);
               MeshBuffers.quadBatch.addQuad(n, n5, n7, n3);
               MeshBuffers.quadBatch.addQuad(n2, n4, n8, n6);
               MeshBuffers.quadBatch.addQuad(n, n3, n4, n2);
               MeshBuffers.quadBatch.addQuad(n5, n6, n8, n7);
               Color color6 = new Color(100, 200, 255, 150);
               maxZ = box.maxZ;
               maxY = box.maxY;
               maxX = box.maxX;
               minZ = box.minZ;
               minY = box.minY;
               minX = box.minX;
               n = MeshBuffers.lineBatch.addVertex(minX, minY, minZ).color(color6).vertex();
               n2 = MeshBuffers.lineBatch.addVertex(minX, minY, maxZ).color(color6).vertex();
               n3 = MeshBuffers.lineBatch.addVertex(maxX, minY, minZ).color(color6).vertex();
               n4 = MeshBuffers.lineBatch.addVertex(maxX, minY, maxZ).color(color6).vertex();
               n5 = MeshBuffers.lineBatch.addVertex(minX, maxY, minZ).color(color6).vertex();
               n6 = MeshBuffers.lineBatch.addVertex(minX, maxY, maxZ).color(color6).vertex();
               n7 = MeshBuffers.lineBatch.addVertex(maxX, maxY, minZ).color(color6).vertex();
               n8 = MeshBuffers.lineBatch.addVertex(maxX, maxY, maxZ).color(color6).vertex();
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
            }

            double prevX = this.livingEntity.getX() - this.livingEntity.prevX;
            double prevY = this.livingEntity.getY() - this.livingEntity.prevY;
            double prevZ = this.livingEntity.getZ() - this.livingEntity.prevZ;
            Box box2 = this.livingEntity
               .getBoundingBox()
               .expand(0.2)
               .offset(-prevX + prevX * (double)tickDelta, -prevY + prevY * (double)tickDelta, -prevZ + prevZ * (double)tickDelta);
            Color color7 = new Color(color4.getRed(), color4.getGreen(), color4.getBlue(), 100);
            double maxZ2 = box2.maxZ;
            double maxY2 = box2.maxY;
            double maxX2 = box2.maxX;
            double minZ2 = box2.minZ;
            double minY2 = box2.minY;
            double minX2 = box2.minX;
            int n9 = MeshBuffers.quadBatch.addVertex(minX2, minY2, minZ2).color(color7).vertex();
            int n10 = MeshBuffers.quadBatch.addVertex(minX2, minY2, maxZ2).color(color7).vertex();
            int n11 = MeshBuffers.quadBatch.addVertex(maxX2, minY2, minZ2).color(color7).vertex();
            int n12 = MeshBuffers.quadBatch.addVertex(maxX2, minY2, maxZ2).color(color7).vertex();
            int n13 = MeshBuffers.quadBatch.addVertex(minX2, maxY2, minZ2).color(color7).vertex();
            int n14 = MeshBuffers.quadBatch.addVertex(minX2, maxY2, maxZ2).color(color7).vertex();
            int n15 = MeshBuffers.quadBatch.addVertex(maxX2, maxY2, minZ2).color(color7).vertex();
            int n16 = MeshBuffers.quadBatch.addVertex(maxX2, maxY2, maxZ2).color(color7).vertex();
            MeshBuffers.quadBatch.addQuad(n9, n10, n14, n13);
            MeshBuffers.quadBatch.addQuad(n11, n15, n16, n12);
            MeshBuffers.quadBatch.addQuad(n9, n13, n15, n11);
            MeshBuffers.quadBatch.addQuad(n10, n12, n16, n14);
            MeshBuffers.quadBatch.addQuad(n9, n11, n12, n10);
            MeshBuffers.quadBatch.addQuad(n13, n14, n16, n15);
            Color color8 = new Color(color4.getRed(), color4.getGreen(), color4.getBlue(), 150);
            maxZ2 = box2.maxZ;
            maxY2 = box2.maxY;
            maxX2 = box2.maxX;
            minZ2 = box2.minZ;
            minY2 = box2.minY;
            minX2 = box2.minX;
            n9 = MeshBuffers.lineBatch.addVertex(minX2, minY2, minZ2).color(color8).vertex();
            n10 = MeshBuffers.lineBatch.addVertex(minX2, minY2, maxZ2).color(color8).vertex();
            n11 = MeshBuffers.lineBatch.addVertex(maxX2, minY2, minZ2).color(color8).vertex();
            n12 = MeshBuffers.lineBatch.addVertex(maxX2, minY2, maxZ2).color(color8).vertex();
            n13 = MeshBuffers.lineBatch.addVertex(minX2, maxY2, minZ2).color(color8).vertex();
            n14 = MeshBuffers.lineBatch.addVertex(minX2, maxY2, maxZ2).color(color8).vertex();
            n15 = MeshBuffers.lineBatch.addVertex(maxX2, maxY2, minZ2).color(color8).vertex();
            n16 = MeshBuffers.lineBatch.addVertex(maxX2, maxY2, maxZ2).color(color8).vertex();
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
         } else {
            throw new IllegalArgumentException("Fractions and colours must have equal number of elements");
         }
      }
   }

   public static Boolean neverTick() {
      return false;
   }

   public Vec3d getLerpPos(LivingEntity livingEntity) {
      return new Vec3d(livingEntity.getLerpTargetX(), livingEntity.getLerpTargetY(), livingEntity.getLerpTargetZ());
   }

   public LivingEntity findTarget() {
      Stream stream = StreamSupport.stream(Module.minecraftClient.world.getEntities().spliterator(), false)
         .filter(BowAimAssist::isLiving)
         .map(BowAimAssist::asLivingEntity)
         .filter(BowAimAssist::isValidTarget)
         .filter(this::isInRange)
         .filter(Module.minecraftClient.player::canSee)
         .filter(this::isInFov);
      ModeSetting priority = this.priority;
      (new Object[1])[0] = "Range";
      ModeSetting modeSetting = priority;
      String str = "Range";
      if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         stream = stream.sorted(Comparator.comparingDouble(BowAimAssist::sortKeyDistance));
      } else {
         priority = this.priority;
         (new Object[1])[0] = "Angle";
         modeSetting = priority;
         str = "Angle";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            stream = stream.sorted(Comparator.comparingDouble(RotationUtil::getAngleDifferenceToEntity));
         }
      }

      List list = stream.toList();
      return list.isEmpty() ? null : (LivingEntity)list.get(0);
   }

   public static double sortKeyDistance(LivingEntity livingEntity) {
      return (double)livingEntity.distanceTo(Module.minecraftClient.player);
   }

   public static Boolean neverRelease() {
      return false;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.autoRelease.getName(), BowAimAssist::neverRelease);
      this.addOptionVisibilitySupplier(24850799458744L, this.rotationShot.getName(), BowAimAssist::neverTick);
      this.addOptionVisibilitySupplier(24850799458744L, this.prediction.getName(), BowAimAssist::neverPredict);
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
         boolean flag2;
         if (mainHandStack != null && mainHandStack.getItem() == Items.BOW && Module.minecraftClient.player.isUsingItem()) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         boolean flag3;
         if (mainHandStack != null && mainHandStack.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(mainHandStack)) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         if (!flag2 && !flag3) {
            this.livingEntity = null;
            this.vec3d = null;
            this.shotTicks = 0;
            this.shotInProgress = false;
         } else {
            this.livingEntity = this.findTarget();
            if (this.livingEntity == null) {
               this.vec3d = null;
               this.shotTicks = 0;
               this.shotInProgress = false;
            } else {
               if (flag2) {
                  Rotation rotation = this.calcArrowRotation(this.livingEntity);
                  this.vec3d = null;
                  Rotation rotation2 = rotation;
                  Rotation rotation3 = rotation2;
                  RotationUtil.rotationCandidates.add(new Pair<>(rotation3, 0));
                  ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                  Class<StrafeFix> clazz = StrafeFix.class;
                  ModuleManager moduleManager2 = moduleManager;
                  Class clazz2 = clazz;
                  RotationUtil.ddr$3 = ((StrafeFix)moduleManager2.modules
                        .stream()
                        .filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x))
                        .findFirst()
                        .orElseThrow())
                     .resolveMoveFixMode();
                  if (this.autoRelease.getValue() && Module.minecraftClient.player.getItemUseTime() >= 20) {
                     Module.minecraftClient.interactionManager.stopUsingItem(Module.minecraftClient.player);
                  }
               } else {
                  Rotation rotation4;
                  if (this.prediction.getValue()) {
                     this.vec3d = this.predictTargetPos(this.livingEntity);
                     Vec3d eyePos = Module.minecraftClient.player.getEyePos();
                     Vec3d vec3d = this.vec3d;
                     Vec3d vec3d2 = eyePos;
                     Vec3d vec3d3 = vec3d2;
                     Vec3d vec3d4 = vec3d;
                     double d = vec3d4.getX() - vec3d3.x;
                     double d2 = vec3d4.getY() - vec3d3.y;
                     double d3 = vec3d4.getZ() - vec3d3.z;
                     double d4 = Math.sqrt(d * d + d3 * d3);
                     float f = (float)(Math.atan2(d3, d) * 180.0 / Math.PI) - 90.0F;
                     float f2 = (float)(-(Math.atan2(d2, d4) * 180.0 / Math.PI));
                     rotation4 = new Rotation(f, f2);
                  } else {
                     this.vec3d = null;
                     rotation4 = this.calcArrowRotation(this.livingEntity);
                  }

                  if (this.rotationShot.getValue()) {
                     if (this.shotInProgress) {
                        this.shotTicks++;
                        Rotation rotation5 = rotation4;
                        Rotation rotation6 = rotation5;
                        RotationUtil.rotationCandidates.add(new Pair<>(rotation6, 0));
                        ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                        Class<StrafeFix> clazz3 = StrafeFix.class;
                        ModuleManager moduleManager4 = moduleManager3;
                        Class clazz4 = clazz3;
                        RotationUtil.ddr$3 = ((StrafeFix)moduleManager4.modules
                              .stream()
                              .filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x))
                              .findFirst()
                              .orElseThrow())
                           .resolveMoveFixMode();
                        Module.minecraftClient.options.useKey.setPressed(false);
                     }
                  } else {
                     Rotation rotation7 = rotation4;
                     Rotation rotation8 = rotation7;
                     RotationUtil.rotationCandidates.add(new Pair<>(rotation8, 0));
                     ModuleManager moduleManager5 = Southside.INSTANCE.getModuleManager();
                     Class<StrafeFix> clazz5 = StrafeFix.class;
                     ModuleManager moduleManager6 = moduleManager5;
                     Class clazz6 = clazz5;
                     RotationUtil.ddr$3 = ((StrafeFix)moduleManager6.modules
                           .stream()
                           .filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x))
                           .findFirst()
                           .orElseThrow())
                        .resolveMoveFixMode();
                  }
               }
            }
         }
      }
   }

   public static boolean isValidTarget(LivingEntity livingEntity) {
      Entity entity = livingEntity;
      boolean flag = true;
      boolean flag2 = true;
      boolean flag3;
      if (entity instanceof LivingEntity livingEntity2) {
         if (entity == MinecraftClient.getInstance().player) {
            flag3 = false;
         } else {
            boolean flag4;
            label169: {
               if (flag) {
                  Entity entity2 = entity;
                  boolean flag5;
                  if (entity2 != null && !(entity2 instanceof FakePlayerEntity)) {
                     Targets targets = Targets.targets;
                     if (entity2 instanceof PlayerEntity) {
                        flag5 = targets.players.getValue();
                     } else if (entity2 instanceof MobEntity && !(entity2 instanceof VillagerEntity) && !(entity2 instanceof AnimalEntity)) {
                        flag5 = targets.mobs.getValue();
                     } else if (entity2 instanceof VillagerEntity) {
                        flag5 = targets.villagers.getValue();
                     } else if (entity2 instanceof AnimalEntity) {
                        flag5 = targets.animals.getValue();
                     } else {
                        flag5 = false;
                     }
                  } else {
                     flag5 = false;
                  }

                  if (!flag5) {
                     flag4 = false;
                     break label169;
                  }
               }

               flag4 = true;
            }

            if (!flag4) {
               flag3 = false;
            } else if (entity instanceof PlayerEntity) {
               if (flag2) {
                  Entity entity3 = livingEntity2;
                  boolean flag6;
                  if (!(entity3 instanceof PlayerEntity)) {
                     flag6 = false;
                  } else if (Module.minecraftClient.player == null) {
                     flag6 = false;
                  } else {
                     ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                     Class<Teams> clazz = Teams.class;
                     ModuleManager moduleManager2 = moduleManager;
                     Class clazz2 = clazz;
                     Class clazz3 = clazz2;
                     if (!moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz3, var1)).findFirst().orElseThrow().isEnabled()) {
                        flag6 = false;
                     } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                        int teamColorValue = entity3.getTeamColorValue();
                        int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                        boolean flag7;
                        if (teamColorValue == teamColorValue2) {
                           flag7 = true;
                        } else {
                           flag7 = false;
                        }

                        flag6 = flag7;
                     } else {
                        String scoreboardTeamName = Teams.getScoreboardTeamName(entity3);
                        String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                        flag6 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                     }
                  }

                  if (flag6) {
                     flag3 = false;
                     return flag3;
                  }
               }

               Iterator<OnlineUser> onlineUserIterator = UserUUIDList.copyOnWriteArraySet.iterator();

               while (true) {
                  if (!onlineUserIterator.hasNext()) {
                     FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                     String string = livingEntity2.getName().getString();
                     FriendManager friendManager2 = friendManager;
                     String str = string;
                     if (friendManager2.friends.contains(str)) {
                        flag3 = false;
                     } else {
                        Entity entity4 = livingEntity2;
                        ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                        Class<AntiBot> clazz4 = AntiBot.class;
                        ModuleManager moduleManager4 = moduleManager3;
                        Class clazz5 = clazz4;
                        Class clazz6 = clazz5;
                        boolean flag8;
                        if (!moduleManager4.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz6, var1)).findFirst().orElseThrow().isEnabled()) {
                           flag8 = false;
                        } else if (entity4 instanceof PlayerEntity playerEntity) {
                           if (playerEntity.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                              flag8 = true;
                           } else {
                              label184: {
                                 if (AntiBot.checkLatestBot.getValue()) {
                                    if (AntiBot.latestBotList.contains(entity4)) {
                                       flag8 = false;
                                       break label184;
                                    }

                                    boolean flag9 = true;

                                    for (ItemStack itemStack : playerEntity.getInventory().armor) {
                                       if (!itemStack.isEmpty()) {
                                          flag9 = false;
                                          break;
                                       }
                                    }

                                    boolean flag10;
                                    if (playerEntity.getMainHandStack().isEmpty() && playerEntity.getOffHandStack().isEmpty()) {
                                       flag10 = true;
                                    } else {
                                       flag10 = false;
                                    }

                                    if (flag9 && flag10) {
                                       float f = Math.abs(MathHelper.wrapDegrees(playerEntity.getYaw()));
                                       boolean flag11;
                                       if (!(f <= 0.0F) && !(Math.abs(f - 90.0F) <= 0.0F) && !(Math.abs(f - 180.0F) <= 0.0F)) {
                                          flag11 = false;
                                       } else {
                                          flag11 = true;
                                       }

                                       if (flag11) {
                                          flag8 = true;
                                          break label184;
                                       }

                                       AntiBot.latestBotList.add(entity4);
                                    }
                                 }

                                 if (playerEntity.isAlive() && !playerEntity.isInvisible() && playerEntity.getHealth() != 0.0F) {
                                    flag8 = false;
                                 } else {
                                    flag8 = true;
                                 }
                              }
                           }
                        } else {
                           flag8 = true;
                        }

                        boolean flag12;
                        if (!flag8) {
                           flag12 = true;
                        } else {
                           flag12 = false;
                        }

                        flag3 = flag12;
                     }
                     break;
                  }

                  OnlineUser onlineUser = onlineUserIterator.next();
                  if (onlineUser.N().contains(entity.getUuid().toString())) {
                     flag3 = false;
                     break;
                  }
               }
            } else {
               flag3 = true;
            }
         }
      } else {
         flag3 = false;
      }

      return flag3;
   }

   public int predictTravelTicks(double d, double d2) {
      double d3 = 0.0;
      double d4 = d2;

      int n;
      for (n = 0; d3 < d && n < 100; n++) {
         d3 += d4;
         d4 *= 0.99;
      }

      return n;
   }

   public static Boolean neverPredict() {
      return false;
   }

   public boolean isInRange(LivingEntity livingEntity) {
      boolean flag;
      if ((double)Module.minecraftClient.player.distanceTo(livingEntity) <= this.range.getValue().doubleValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.PRE && Module.minecraftClient.player != null) {
         ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
         boolean flag;
         if (mainHandStack != null && mainHandStack.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(mainHandStack)) {
            flag = true;
         } else {
            flag = false;
         }

         if (this.rotationShot.getValue() && flag && Module.minecraftClient.options.useKey.isPressed() && this.livingEntity != null && !this.shotInProgress) {
            this.shotInProgress = true;
            this.shotTicks = 0;
            Module.minecraftClient.options.useKey.setPressed(false);
         }
      }
   }

   @EventTarget(
      priority = -200
   )
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (Module.minecraftClient.player != null) {
         ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
         if (mainHandStack != null) {
            if (this.shotInProgress && mainHandStack.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(mainHandStack) && this.shotTicks >= 3) {
               this.shotInProgress = false;
               this.shotTicks = 0;
               Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND);
            }
         }
      }
   }

   public static boolean isLiving(Entity entity) {
      return entity instanceof LivingEntity;
   }
}
