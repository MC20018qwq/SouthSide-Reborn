package dev.southside.module.impl.render;

import dev.southside.data.OneColor;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.render.MeshBuffers;
import dev.southside.util.render.WorldToScreen;
import dev.southside.util.trajectory.ObjectPool;
import dev.southside.util.trajectory.TrajectorySimulator;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.ThrowablePotionItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3d;

public class Trajectories extends Module {
   public static final double DOUBLE_VALUE = Math.toRadians(10.0);
   public final List<Item> trackableItems = new ArrayList<>();
   public final BooleanSetting otherPlayers = new BooleanSetting("Other Players", true);
   public final BooleanSetting firedProjectiles = new BooleanSetting("Fired Projectiles", false);
   public final BooleanSetting firedProjectilesOnlyPearl = new BooleanSetting("Fired Projectiles Only Pearl", false);
   public final BooleanSetting pearlLandingTag = new BooleanSetting("Pearl Landing Tag", true);
   public final NumberSetting pearlTagScale = new NumberSetting("Pearl Tag Scale", 0.8, 0.2, 20288, 6821, 10986, 2.0, 0.1);
   public final NumberSetting pearlTagBgAlpha = new NumberSetting("Pearl Tag Bg Alpha", 0.25, 0.05, 20288, 6821, 10986, 1.0, 0.05);
   public final BooleanSetting accurate = new BooleanSetting("Accurate", false);
   public final BooleanSetting tntTrajectories = new BooleanSetting("Tnt", true);
   public final NumberSetting simulationSteps = new NumberSetting("Simulation Steps", 500, 50, 5000, 1);
   public final ColorSetting sideColor = new ColorSetting("Side Color", true, new OneColor(255, '\u0000', 0, 0, 35, 35638884458910L));
   public final ColorSetting lineColor = new ColorSetting("Line Color", true, new OneColor(255, '\u0000', 0, 0, 35, 35638884458910L));
   public final TrajectorySimulator simulator = new TrajectorySimulator();
   public final ObjectPool<Vector3d> vectorPool = new ObjectPool<>(Vector3d::new);
   public final List<Trajectories.TrajectoryPath> paths = new ArrayList<>();
   public final List<Trajectories.PearlLandingMarker> landingMarkers = new ArrayList<>();
   public final Map<Integer, Trajectories.PearlLandingMarker> pearlMarkers = new HashMap<>();

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         this.landingMarkers.clear();

         for (PlayerEntity entityIterator : Module.minecraftClient.world.getPlayers()) {
            if (this.otherPlayers.getValue() || entityIterator == Module.minecraftClient.player) {
               this.simulateHeldItem(entityIterator, render3DEvent.tickDelta);

               for (Trajectories.TrajectoryPath trajectoryPath : this.paths) {
                  trajectoryPath.render(render3DEvent);
               }
            }
         }

         if (this.firedProjectiles.getValue() || this.pearlLandingTag.getValue()) {
            ArrayList arrayList = new ArrayList();
            Iterator<Entity> entityIteratorx = Module.minecraftClient.world.getEntities().iterator();

            while (true) {
               boolean flag;
               boolean flag2;
               Entity entity;
               while (true) {
                  if (!entityIteratorx.hasNext()) {
                     this.pearlMarkers.keySet().removeIf(var1x -> isUnusedEntityId(arrayList, var1x));
                     return;
                  }

                  entity = entityIteratorx.next();
                  if (entity instanceof ProjectileEntity) {
                     boolean flag3 = entity instanceof EnderPearlEntity;
                     if (!this.firedProjectiles.getValue() || this.firedProjectilesOnlyPearl.getValue() && !flag3) {
                        flag = false;
                     } else {
                        flag = true;
                     }

                     if (this.pearlLandingTag.getValue() && flag3) {
                        flag2 = true;
                     } else {
                        flag2 = false;
                     }

                     if (flag || flag2) {
                        if (flag3) {
                           arrayList.add(entity.getId());
                        }

                        if (!flag2 || !this.pearlMarkers.containsKey(entity.getId())) {
                           break;
                        }

                        this.landingMarkers.add(this.pearlMarkers.get(entity.getId()));
                        if (flag) {
                           break;
                        }
                     }
                  }
               }

               this.simulateProjectile(entity, render3DEvent.tickDelta);
               if (flag) {
                  for (Trajectories.TrajectoryPath trajectoryPath2 : this.paths) {
                     trajectoryPath2.render(render3DEvent);
                  }
               }

               if (flag2 && !this.pearlMarkers.containsKey(entity.getId())) {
                  this.createPearlLandingMarker((EnderPearlEntity)entity);
               }
            }
         }
      }
   }

   public static boolean isUnusedEntityId(List list, Integer integer) {
      boolean flag;
      if (!list.contains(integer)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void simulateProjectile(Entity entity, float f) {
      NoRender.getConfigurables();
      this.resetPaths();
      TrajectorySimulator simulator = this.simulator;
      this.accurate.getValue();
      boolean tntTrajectories = this.tntTrajectories.getValue();
      long l = 113786123787452L;
      boolean flag = tntTrajectories;
      if (simulator.setupFromTrackedEntity(entity, flag, f)) {
         this.acquirePath().getSelf().simulate();
      }
   }

   public boolean isTrackableItem(Item item) {
      boolean flag;
      if (!(item instanceof BowItem)
         && !(item instanceof CrossbowItem)
         && !(item instanceof FishingRodItem)
         && !(item instanceof TridentItem)
         && !(item instanceof SnowballItem)
         && !(item instanceof EggItem)
         && !(item instanceof EnderPearlItem)
         && !(item instanceof ExperienceBottleItem)
         && !(item instanceof ThrowablePotionItem)
         && !Items.TNT.equals(item)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public void resetPaths() {
      for (Trajectories.TrajectoryPath trajectoryPath : this.paths) {
         trajectoryPath.reset();
      }
   }

   public Trajectories() {
      super(Category.Render, "Trajectories", "Projectile trajectory prediction.");
      this.addOptionVisibilitySupplier(28551660470871L, this.firedProjectilesOnlyPearl.getName(), this::isFiredProjectilesHidden);
      this.addOptionVisibilitySupplier(28551660470871L, this.pearlTagScale.getName(), this::isPearlTagVisibilityHidden);
      this.addOptionVisibilitySupplier(28551660470871L, this.pearlTagBgAlpha.getName(), this::isPearlTagHidden);
   }

   public void createPearlLandingMarker(EnderPearlEntity enderPearlEntity) {
      if (!this.paths.isEmpty()) {
         Trajectories.TrajectoryPath trajectoryPath = this.paths.get(0);
         if (trajectoryPath.hasImpact()) {
            Vector3d impactPos = trajectoryPath.getImpactPos();
            int n = MathHelper.floor(impactPos.x);
            int n2 = MathHelper.floor(impactPos.y);
            int n3 = MathHelper.floor(impactPos.z);
            String str = "Unknown";
            Entity owner = enderPearlEntity.getOwner();
            if (owner != null) {
               str = owner.getName().getString();
            }

            Trajectories.PearlLandingMarker pearlLandingMarker = new Trajectories.PearlLandingMarker(str, impactPos.x, impactPos.y, impactPos.z, n, n2, n3);
            this.pearlMarkers.put(enderPearlEntity.getId(), pearlLandingMarker);
            this.landingMarkers.add(pearlLandingMarker);
         }
      }
   }

   public Trajectories.TrajectoryPath acquirePath() {
      NoRender.getConfigurables();

      for (Trajectories.TrajectoryPath trajectoryPath : this.paths) {
         if (trajectoryPath.points.isEmpty()) {
            return trajectoryPath;
         }
      }

      Trajectories.TrajectoryPath trajectoryPath2 = new Trajectories.TrajectoryPath();
      this.paths.add(trajectoryPath2);
      return trajectoryPath2;
   }

   public Boolean isPearlTagHidden() {
      boolean flag;
      if (!this.pearlLandingTag.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void renderPearlLandingTag(DrawContext drawContext, Vec2f vec2f, Trajectories.PearlLandingMarker pearlLandingMarker) {
      String str = pearlLandingMarker.ownerName + " Pearl";
      int blockZ = pearlLandingMarker.blockZ;
      int blockY = pearlLandingMarker.blockY;
      int blockX = pearlLandingMarker.blockX;
      String str2 = "XYZ: " + blockX + ", " + blockY + ", " + blockZ;
      Objects.requireNonNull(Module.minecraftClient.textRenderer);
      int n = Math.max(Module.minecraftClient.textRenderer.getWidth(str), Module.minecraftClient.textRenderer.getWidth(str2));
      int n2 = n + 8;
      int n3 = -n2 / 2;
      int n4 = n3 + n2;
      float f = MathHelper.clamp(this.pearlTagBgAlpha.getValue().floatValue(), 0.0F, 1.0F);
      int n5 = ((int)(f * 255.0F) & 0xFF) << 24;
      float f2 = this.pearlTagScale.getValue().floatValue();
      MatrixStack matrices = drawContext.getMatrices();
      matrices.push();
      matrices.translate(vec2f.x, vec2f.y, 0.0F);
      matrices.scale(f2, f2, 1.0F);
      drawContext.fill(n3, -28, n4, -2, n5);
      drawContext.drawText(
         Module.minecraftClient.textRenderer, Text.literal(str), n3 + (n2 - Module.minecraftClient.textRenderer.getWidth(str)) / 2, -26, -1, true
      );
      drawContext.drawText(
         Module.minecraftClient.textRenderer, Text.literal(str2), n3 + (n2 - Module.minecraftClient.textRenderer.getWidth(str2)) / 2, -15, -1, true
      );
      matrices.pop();
   }

   public static MinecraftClient getClient() {
      return Module.minecraftClient;
   }

   public void simulateHeldItem(PlayerEntity playerEntity, float f) {
      NoRender.getConfigurables();
      this.resetPaths();
      ItemStack mainHandStack = playerEntity.getMainHandStack();
      if (mainHandStack == null || mainHandStack.isEmpty() || !this.trackableItems.contains(mainHandStack.getItem())) {
         mainHandStack = playerEntity.getOffHandStack();
      }

      if (mainHandStack != null && !mainHandStack.isEmpty()) {
         if (this.trackableItems.contains(mainHandStack.getItem())) {
            if (this.simulator.setupFromItem(playerEntity, mainHandStack, 0.0, this.accurate.getValue(), this.tntTrajectories.getValue(), false, f)) {
               this.acquirePath().simulate();
               if (mainHandStack.getItem() instanceof CrossbowItem && EnchantmentUtil.getLevel(Enchantments.MULTISHOT, mainHandStack) > 0) {
                  if (!this.simulator.setupFromItem(playerEntity, mainHandStack, DOUBLE_VALUE, this.accurate.getValue(), this.tntTrajectories.getValue(), false, f)) {
                     return;
                  }

                  this.acquirePath().simulate();
                  if (!this.simulator.setupFromItem(playerEntity, mainHandStack, -DOUBLE_VALUE, this.accurate.getValue(), this.tntTrajectories.getValue(), false, f)) {
                     return;
                  }

                  this.acquirePath().simulate();
               }
            }
         }
      }
   }

   public Boolean isPearlTagVisibilityHidden() {
      boolean flag;
      if (!this.pearlLandingTag.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (this.pearlLandingTag.getValue() && !this.landingMarkers.isEmpty()) {
         if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
            for (Trajectories.PearlLandingMarker pearlLandingMarker : this.landingMarkers) {
               Vec3d vec3d = new Vec3d(pearlLandingMarker.x, pearlLandingMarker.y + 0.25, pearlLandingMarker.z);
               double d = vec3d.x;
               double d2 = vec3d.y;
               double d3 = vec3d.z;
               Vec2f boxScreenCenter = WorldToScreen.getBoxScreenCenter(d, d2, d3, 0.0, 0.0);
               if (boxScreenCenter != null) {
                  this.renderPearlLandingTag(gameRendererRenderEvent.getDrawContext(), boxScreenCenter, pearlLandingMarker);
               }
            }
         }
      }
   }

   public Boolean isFiredProjectilesHidden() {
      boolean flag;
      if (!this.firedProjectiles.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public List collectTrackableItems() {
      ArrayList arrayList = new ArrayList();

      for (Item item : Registries.ITEM) {
         if (this.isTrackableItem(item)) {
            arrayList.add(item);
         }
      }

      return arrayList;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.trackableItems.clear();
      this.trackableItems.addAll(this.collectTrackableItems());
   }

   public static record PearlLandingMarker(String ownerName, double x, double y, double z, int blockX, int blockY, int blockZ) {

      public double getY() {
         return this.y;
      }

      public double getX() {
         return this.x;
      }

      public double getZ() {
         return this.z;
      }
   }

   public class TrajectoryPath {
      public final List<Vector3d> points = new ArrayList<>();
      public boolean hitBlock;
      public boolean horizontalFace;
      public double minX;
      public double minY;
      public double minZ;
      public double maxX;
      public double maxY;
      public double maxZ;
      public Entity hitEntity;
      public Vector3d impactPos;

      public void applyHitResult(HitResult hitResult) {
         this.impactPos = new Vector3d(hitResult.getPos().x, hitResult.getPos().y, hitResult.getPos().z);
         if (hitResult.getType() == Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            this.hitBlock = true;
            this.minX = blockHitResult.getPos().x;
            this.minY = blockHitResult.getPos().y;
            this.minZ = blockHitResult.getPos().z;
            this.maxX = blockHitResult.getPos().x;
            this.maxY = blockHitResult.getPos().y;
            this.maxZ = blockHitResult.getPos().z;
            if (blockHitResult.getSide() == Direction.UP || blockHitResult.getSide() == Direction.DOWN) {
               this.horizontalFace = true;
               this.minX -= 0.25;
               this.minZ -= 0.25;
               this.maxX += 0.25;
               this.maxZ += 0.25;
            } else if (blockHitResult.getSide() != Direction.NORTH && blockHitResult.getSide() != Direction.SOUTH) {
               this.horizontalFace = false;
               this.minZ -= 0.25;
               this.minY -= 0.25;
               this.maxZ += 0.25;
               this.maxY += 0.25;
            } else {
               this.horizontalFace = false;
               this.minX -= 0.25;
               this.minY -= 0.25;
               this.maxX += 0.25;
               this.maxY += 0.25;
            }

            this.points.add(((Vector3d)Trajectories.this.vectorPool.acquire()).set(Trajectories.this.simulator.toVector3d(hitResult.getPos())));
         } else if (hitResult.getType() == Type.ENTITY) {
            this.hitEntity = ((EntityHitResult)hitResult).getEntity();
            this.points
               .add(
                  ((Vector3d)Trajectories.this.vectorPool.acquire())
                     .set(Trajectories.this.simulator.toVector3d(hitResult.getPos()))
                     .add(0.0, (double)this.hitEntity.getHeight() / 2.0, 0.0)
               );
         }
      }

      private TrajectoryPath() {
      }

      public void simulate() {
         NoRender.getConfigurables();
         this.addPoint();
         int n = 0;

         while (true) {
            double d = (double)n;
            double d2;
            double d3;
            if (!(Trajectories.this.simulationSteps.asDouble() > 0.0)) {
               double d4 = d;
               d3 = 2.147483647E9;
               d2 = d4;
            } else {
               d3 = Trajectories.this.simulationSteps.asDouble();
               d2 = d;
            }

            if (!(d2 < d3)) {
               break;
            }

            HitResult hitResult = Trajectories.this.simulator.step();
            if (hitResult != null) {
               this.applyHitResult(hitResult);
               break;
            }

            this.addPoint();
            n++;
         }
      }

      public Vector3d getImpactPos() {
         return this.impactPos;
      }

      public void render(Render3DEvent render3DEvent) {
         Vector3d vector3d = null;

         for (Vector3d vector3d2 : this.points) {
            if (vector3d != null) {
               double d = vector3d.x;
               double d2 = vector3d.y;
               double d3 = vector3d.z;
               double d4 = vector3d2.x;
               double d5 = vector3d2.y;
               double d6 = vector3d2.z;
               int argb = Trajectories.this.lineColor.getValue().getArgb();
               double d7 = d6;
               double d8 = d5;
               double d9 = d4;
               double d10 = d3;
               double d11 = d2;
               double d12 = d;
               MeshBuffers.lineBatch
                  .addLine(
                     MeshBuffers.lineBatch.addVertex(d12, d11, d10).color(argb).vertex(),
                     MeshBuffers.lineBatch.addVertex(d9, d8, d7).color(argb).vertex()
                  );
            }

            vector3d = vector3d2;
         }

         if (this.hitBlock) {
            if (this.horizontalFace) {
               double minX = this.minX;
               double minY = this.minY;
               double minZ = this.minZ;
               double d13 = this.minX + 0.5;
               double d14 = this.minZ + 0.5;
               Color color = Trajectories.this.lineColor.getValue().toAwtColor();
               double d15 = d14;
               double d16 = d13;
               double d17 = minZ;
               double d18 = minY;
               double d19 = minX;
               int n = MeshBuffers.lineBatch.addVertex(d19, d18, d17).color(color).vertex();
               int n2 = MeshBuffers.lineBatch.addVertex(d19, d18, d15).color(color).vertex();
               int n3 = MeshBuffers.lineBatch.addVertex(d16, d18, d15).color(color).vertex();
               int n4 = MeshBuffers.lineBatch.addVertex(d16, d18, d17).color(color).vertex();
               MeshBuffers.lineBatch.addLine(n, n2);
               MeshBuffers.lineBatch.addLine(n2, n3);
               MeshBuffers.lineBatch.addLine(n3, n4);
               MeshBuffers.lineBatch.addLine(n4, n);
               minX = this.minX;
               minY = this.minY;
               minZ = this.minZ;
               d13 = this.minX + 0.5;
               d14 = this.minZ + 0.5;
               color = Trajectories.this.sideColor.getValue().toAwtColor();
               d15 = d14;
               d16 = d13;
               d17 = minZ;
               d18 = minY;
               d19 = minX;
               MeshBuffers.quadBatch
                  .addQuad(
                     MeshBuffers.quadBatch.addVertex(d19, d18, d17).color(color).vertex(),
                     MeshBuffers.quadBatch.addVertex(d19, d18, d15).color(color).vertex(),
                     MeshBuffers.quadBatch.addVertex(d16, d18, d15).color(color).vertex(),
                     MeshBuffers.quadBatch.addVertex(d16, d18, d17).color(color).vertex()
                  );
            } else {
               double minX2 = this.minX;
               double minY2 = this.minY;
               double minZ2 = this.minZ;
               double maxX = this.maxX;
               double maxY = this.maxY;
               double maxZ = this.maxZ;
               Color color2 = Trajectories.this.lineColor.getValue().toAwtColor();
               double d20 = maxZ;
               double d21 = maxY;
               double d22 = maxX;
               double d23 = minZ2;
               double d24 = minY2;
               double d25 = minX2;
               int n5 = MeshBuffers.lineBatch.addVertex(d25, d24, d23).color(color2).vertex();
               int n6 = MeshBuffers.lineBatch.addVertex(d25, d21, d23).color(color2).vertex();
               int n7 = MeshBuffers.lineBatch.addVertex(d22, d21, d20).color(color2).vertex();
               int n8 = MeshBuffers.lineBatch.addVertex(d22, d24, d20).color(color2).vertex();
               MeshBuffers.lineBatch.addLine(n5, n6);
               MeshBuffers.lineBatch.addLine(n6, n7);
               MeshBuffers.lineBatch.addLine(n7, n8);
               MeshBuffers.lineBatch.addLine(n8, n5);
               minX2 = this.minX;
               minY2 = this.minY;
               minZ2 = this.minZ;
               maxX = this.maxX;
               maxY = this.maxY;
               maxZ = this.maxZ;
               color2 = Trajectories.this.sideColor.getValue().toAwtColor();
               d20 = maxZ;
               d21 = maxY;
               d22 = maxX;
               d23 = minZ2;
               d24 = minY2;
               d25 = minX2;
               MeshBuffers.quadBatch
                  .addQuad(
                     MeshBuffers.quadBatch.addVertex(d25, d24, d23).color(color2).vertex(),
                     MeshBuffers.quadBatch.addVertex(d25, d21, d23).color(color2).vertex(),
                     MeshBuffers.quadBatch.addVertex(d22, d21, d20).color(color2).vertex(),
                     MeshBuffers.quadBatch.addVertex(d22, d24, d20).color(color2).vertex()
                  );
            }
         }

         if (this.hitEntity != null && this.hitEntity != Trajectories.getClient().player) {
            double tickDelta = (this.hitEntity.getX() - this.hitEntity.prevX) * (double)render3DEvent.tickDelta;
            double tickDelta2 = (this.hitEntity.getY() - this.hitEntity.prevY) * (double)render3DEvent.tickDelta;
            double tickDelta3 = (this.hitEntity.getZ() - this.hitEntity.prevZ) * (double)render3DEvent.tickDelta;
            Box boundingBox = this.hitEntity.getBoundingBox();
            double minX3 = tickDelta + boundingBox.minX;
            double minY3 = tickDelta2 + boundingBox.minY;
            double minZ3 = tickDelta3 + boundingBox.minZ;
            double maxX2 = tickDelta + boundingBox.maxX;
            double maxY2 = tickDelta2 + boundingBox.maxY;
            double maxZ2 = tickDelta3 + boundingBox.maxZ;
            Color color3 = Trajectories.this.lineColor.getValue().toAwtColor();
            double d26 = maxZ2;
            double d27 = maxY2;
            double d28 = maxX2;
            double d29 = minZ3;
            double d30 = minY3;
            double d31 = minX3;
            int n9 = MeshBuffers.lineBatch.addVertex(d31, d30, d29).color(color3).vertex();
            int n10 = MeshBuffers.lineBatch.addVertex(d31, d30, d26).color(color3).vertex();
            int n11 = MeshBuffers.lineBatch.addVertex(d28, d30, d29).color(color3).vertex();
            int n12 = MeshBuffers.lineBatch.addVertex(d28, d30, d26).color(color3).vertex();
            int n13 = MeshBuffers.lineBatch.addVertex(d31, d27, d29).color(color3).vertex();
            int n14 = MeshBuffers.lineBatch.addVertex(d31, d27, d26).color(color3).vertex();
            int n15 = MeshBuffers.lineBatch.addVertex(d28, d27, d29).color(color3).vertex();
            int n16 = MeshBuffers.lineBatch.addVertex(d28, d27, d26).color(color3).vertex();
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
            minX3 = tickDelta + boundingBox.minX;
            minY3 = tickDelta2 + boundingBox.minY;
            minZ3 = tickDelta3 + boundingBox.minZ;
            maxX2 = tickDelta + boundingBox.maxX;
            maxY2 = tickDelta2 + boundingBox.maxY;
            maxZ2 = tickDelta3 + boundingBox.maxZ;
            color3 = Trajectories.this.sideColor.getValue().toAwtColor();
            d26 = maxZ2;
            d27 = maxY2;
            d28 = maxX2;
            d29 = minZ3;
            d30 = minY3;
            d31 = minX3;
            n9 = MeshBuffers.quadBatch.addVertex(d31, d30, d29).color(color3).vertex();
            n10 = MeshBuffers.quadBatch.addVertex(d31, d30, d26).color(color3).vertex();
            n11 = MeshBuffers.quadBatch.addVertex(d28, d30, d29).color(color3).vertex();
            n12 = MeshBuffers.quadBatch.addVertex(d28, d30, d26).color(color3).vertex();
            n13 = MeshBuffers.quadBatch.addVertex(d31, d27, d29).color(color3).vertex();
            n14 = MeshBuffers.quadBatch.addVertex(d31, d27, d26).color(color3).vertex();
            n15 = MeshBuffers.quadBatch.addVertex(d28, d27, d29).color(color3).vertex();
            n16 = MeshBuffers.quadBatch.addVertex(d28, d27, d26).color(color3).vertex();
            MeshBuffers.quadBatch.addQuad(n9, n10, n14, n13);
            MeshBuffers.quadBatch.addQuad(n11, n15, n16, n12);
            MeshBuffers.quadBatch.addQuad(n9, n13, n15, n11);
            MeshBuffers.quadBatch.addQuad(n10, n12, n16, n14);
            MeshBuffers.quadBatch.addQuad(n9, n11, n12, n10);
            MeshBuffers.quadBatch.addQuad(n13, n14, n16, n15);
         }
      }

      public boolean hasImpact() {
         boolean flag;
         if (this.impactPos != null) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }

      public void addPoint() {
         this.points.add(((Vector3d)Trajectories.this.vectorPool.acquire()).set(Trajectories.this.simulator.position));
      }

      public Trajectories.TrajectoryPath getSelf() {
         return this;
      }

      public void reset() {
         Trajectories.this.vectorPool.recycleAll(this.points);
         this.points.clear();
         this.hitBlock = false;
         this.hitEntity = null;
         this.impactPos = null;
      }
   }
}
