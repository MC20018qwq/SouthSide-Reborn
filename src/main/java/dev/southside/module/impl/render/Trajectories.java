package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.events.Render2DEvent;
import dev.southside.event.events.Render3DEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.render.Render3D;
import dev.southside.utils.EnchantmentUtil;
import dev.southside.utils.render.WorldToScreen;
import dev.southside.utils.trajectory.ObjectPool;
import dev.southside.utils.trajectory.TrajectorySimulator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3d;

public class Trajectories extends Module {
   private static final double MULTISHOT_ANGLE = Math.toRadians(10.0);

   public final Switch otherPlayers = new Switch("Other Players", true);
   public final Switch firedProjectiles = new Switch("Fired Projectiles", false);
   public final Switch firedProjectilesOnlyPearl = new Switch("Fired Projectiles Only Pearl", false);
   public final Switch pearlLandingTag = new Switch("Pearl Landing Tag", true);
   public final Slider pearlTagScale = new Slider("Pearl Tag Scale", 0.8, 0.2, 2.0, 0.1);
   public final Slider pearlTagBgAlpha = new Slider("Pearl Tag Bg Alpha", 0.25, 0.05, 1.0, 0.05);
   public final Switch accurate = new Switch("Accurate", false);
   public final Switch tntTrajectories = new Switch("Tnt", true);
   public final Slider simulationSteps = new Slider("Simulation Steps", 500, 50, 5000, 1);
   public final cc.polyfrost.oneconfig.config.options.impl.Color sideColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Side Color", true, new OneColor(255, 0, 0, 35));
   public final cc.polyfrost.oneconfig.config.options.impl.Color lineColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Line Color", true, new OneColor(255, 0, 0, 35));

   private final TrajectorySimulator simulator = new TrajectorySimulator();
   private final ObjectPool<Vector3d> vectorPool = new ObjectPool<>(Vector3d::new);
   private final List<TrajectoryPath> paths = new ArrayList<>();
   private final List<PearlLandingMarker> landingMarkers = new ArrayList<>();
   private final Map<Integer, PearlLandingMarker> pearlMarkers = new HashMap<>();

   public Trajectories() {
      super(Category.Render, "Trajectories", "Projectile trajectory prediction.");
      hideIf(firedProjectilesOnlyPearl.getLabel(), () -> !firedProjectiles.getValue());
      hideIf(pearlTagScale.getLabel(), () -> !pearlLandingTag.getValue());
      hideIf(pearlTagBgAlpha.getLabel(), () -> !pearlLandingTag.getValue());
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      landingMarkers.clear();
      if (mc.world == null || mc.player == null) {
         clearPredictions();
         return;
      }

      for (PlayerEntity player : mc.world.getPlayers()) {
         if (otherPlayers.getValue() || player == mc.player) {
            simulateHeldItem(player, event.tickDelta);
            renderPaths(event);
         }
      }

      if (!firedProjectiles.getValue() && !pearlLandingTag.getValue()) {
         pearlMarkers.clear();
         return;
      }

      Set<Integer> activePearls = new HashSet<>();
      for (Entity entity : mc.world.getEntities()) {
         if (!(entity instanceof ProjectileEntity)) {
            continue;
         }
         boolean pearl = entity instanceof EnderPearlEntity;
         boolean drawPath = firedProjectiles.getValue() && (!firedProjectilesOnlyPearl.getValue() || pearl);
         boolean drawMarker = pearlLandingTag.getValue() && pearl;
         if (!drawPath && !drawMarker) {
            continue;
         }
         if (pearl) {
            activePearls.add(entity.getId());
         }

         PearlLandingMarker cachedMarker = drawMarker ? pearlMarkers.get(entity.getId()) : null;
         if (cachedMarker != null) {
            landingMarkers.add(cachedMarker);
            if (!drawPath) {
               continue;
            }
         }

         simulateProjectile(entity, event.tickDelta);
         if (drawPath) {
            renderPaths(event);
         }
         if (drawMarker && cachedMarker == null) {
            createPearlLandingMarker((EnderPearlEntity) entity);
         }
      }
      pearlMarkers.keySet().removeIf(id -> !activePearls.contains(id));
   }

   private void simulateProjectile(Entity entity, float tickDelta) {
      resetPaths();
      if (simulator.setupFromTrackedEntity(entity, tntTrajectories.getValue(), tickDelta)) {
         acquirePath().simulate();
      }
   }

   private void simulateHeldItem(PlayerEntity player, float tickDelta) {
      resetPaths();
      ItemStack stack = player.getMainHandStack();
      if (stack.isEmpty() || !isTrackableItem(stack.getItem())) {
         stack = player.getOffHandStack();
      }
      if (stack.isEmpty() || !isTrackableItem(stack.getItem())
         || !simulateItem(player, stack, 0.0, tickDelta)) {
         return;
      }

      if (stack.getItem() instanceof CrossbowItem
         && EnchantmentUtil.getLevel(Enchantments.MULTISHOT, stack) > 0
         && simulateItem(player, stack, MULTISHOT_ANGLE, tickDelta)) {
         simulateItem(player, stack, -MULTISHOT_ANGLE, tickDelta);
      }
   }

   private boolean simulateItem(PlayerEntity player, ItemStack stack, double yawOffset, float tickDelta) {
      if (!simulator.setupFromItem(player, stack, yawOffset, accurate.getValue(),
         tntTrajectories.getValue(), false, tickDelta)) {
         return false;
      }
      acquirePath().simulate();
      return true;
   }

   private static boolean isTrackableItem(Item item) {
      return item instanceof BowItem || item instanceof CrossbowItem || item instanceof FishingRodItem
         || item instanceof TridentItem || item instanceof SnowballItem || item instanceof EggItem
         || item instanceof EnderPearlItem || item instanceof ExperienceBottleItem
         || item instanceof ThrowablePotionItem || item == Items.TNT;
   }

   private TrajectoryPath acquirePath() {
      for (TrajectoryPath path : paths) {
         if (path.points.isEmpty()) {
            return path;
         }
      }
      TrajectoryPath path = new TrajectoryPath();
      paths.add(path);
      return path;
   }

   private void renderPaths(Render3DEvent event) {
      for (TrajectoryPath path : paths) {
         path.render(event.tickDelta);
      }
   }

   private void resetPaths() {
      paths.forEach(TrajectoryPath::reset);
   }

   private void createPearlLandingMarker(EnderPearlEntity pearl) {
      if (paths.isEmpty() || paths.getFirst().impactPosition == null) {
         return;
      }
      Vector3d impact = paths.getFirst().impactPosition;
      Entity owner = pearl.getOwner();
      PearlLandingMarker marker = new PearlLandingMarker(
         owner == null ? "Unknown" : owner.getName().getString(),
         new Vec3d(impact.x, impact.y, impact.z),
         MathHelper.floor(impact.x), MathHelper.floor(impact.y), MathHelper.floor(impact.z)
      );
      pearlMarkers.put(pearl.getId(), marker);
      landingMarkers.add(marker);
   }

   @EventHandler
   public void onRender2D(Render2DEvent event) {
      if (!pearlLandingTag.getValue() || mc.world == null || mc.player == null) {
         return;
      }
      for (PearlLandingMarker marker : landingMarkers) {
         Vec3d position = marker.position;
         Vec2f screenPosition = WorldToScreen.getBoxScreenCenter(
            position.x, position.y + 0.25, position.z, 0.0, 0.0
         );
         if (screenPosition != null) {
            renderPearlLandingTag(event.getDrawContext(), screenPosition, marker);
         }
      }
   }

   private void renderPearlLandingTag(DrawContext context, Vec2f position, PearlLandingMarker marker) {
      String title = marker.ownerName + " Pearl";
      String coordinates = "XYZ: " + marker.blockX + ", " + marker.blockY + ", " + marker.blockZ;
      int width = Math.max(mc.textRenderer.getWidth(title), mc.textRenderer.getWidth(coordinates)) + 8;
      int left = -width / 2;
      float alpha = MathHelper.clamp(pearlTagBgAlpha.getValue().floatValue(), 0.0F, 1.0F);
      int background = (int) (alpha * 255.0F) << 24;
      float scale = pearlTagScale.getValue().floatValue();
      MatrixStack matrices = context.getMatrices();
      matrices.push();
      try {
         matrices.translate(position.x, position.y, 0.0F);
         matrices.scale(scale, scale, 1.0F);
         context.fill(left, -28, left + width, -2, background);
         context.drawText(mc.textRenderer, title,
            left + (width - mc.textRenderer.getWidth(title)) / 2, -26, -1, true);
         context.drawText(mc.textRenderer, coordinates,
            left + (width - mc.textRenderer.getWidth(coordinates)) / 2, -15, -1, true);
      } finally {
         matrices.pop();
      }
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      clearPredictions();
   }

   @Override
   public void onDisable() {
      clearPredictions();
      super.onDisable();
   }

   private void clearPredictions() {
      resetPaths();
      landingMarkers.clear();
      pearlMarkers.clear();
   }

   private record PearlLandingMarker(String ownerName, Vec3d position, int blockX, int blockY, int blockZ) {
   }

   private final class TrajectoryPath {
      private final List<Vector3d> points = new ArrayList<>();
      private Vec3d[] impactFace;
      private Entity hitEntity;
      private Vector3d impactPosition;

      private void simulate() {
         addPoint();
         int maxSteps = MathHelper.clamp(simulationSteps.getValue().intValue(), 50, 5000);
         for (int step = 0; step < maxSteps; step++) {
            HitResult hit = simulator.step();
            if (hit != null) {
               applyHitResult(hit);
               return;
            }
            addPoint();
         }
      }

      private void applyHitResult(HitResult hit) {
         Vec3d position = hit.getPos();
         impactPosition = new Vector3d(position.x, position.y, position.z);
         if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            Direction.Axis axis = blockHit.getSide().getAxis();
            double minX = position.x - (axis == Direction.Axis.X ? 0.0 : 0.25);
            double minY = position.y - (axis == Direction.Axis.Y ? 0.0 : 0.25);
            double minZ = position.z - (axis == Direction.Axis.Z ? 0.0 : 0.25);
            double maxX = position.x + (axis == Direction.Axis.X ? 0.0 : 0.25);
            double maxY = position.y + (axis == Direction.Axis.Y ? 0.0 : 0.25);
            double maxZ = position.z + (axis == Direction.Axis.Z ? 0.0 : 0.25);
            impactFace = axis == Direction.Axis.Y
               ? new Vec3d[] {new Vec3d(minX, minY, minZ), new Vec3d(minX, minY, maxZ),
                  new Vec3d(maxX, minY, maxZ), new Vec3d(maxX, minY, minZ)}
               : new Vec3d[] {new Vec3d(minX, minY, minZ), new Vec3d(minX, maxY, minZ),
                  new Vec3d(maxX, maxY, maxZ), new Vec3d(maxX, minY, maxZ)};
            points.add(vectorPool.acquire().set(position.x, position.y, position.z));
         } else if (hit instanceof EntityHitResult entityHit) {
            hitEntity = entityHit.getEntity();
            points.add(vectorPool.acquire().set(position.x, position.y + hitEntity.getHeight() / 2.0, position.z));
         }
      }

      private void addPoint() {
         points.add(vectorPool.acquire().set(simulator.position));
      }

      private void render(float tickDelta) {
         int lineArgb = lineColor.getValue().getArgb();
         for (int index = 1; index < points.size(); index++) {
            Vector3d previous = points.get(index - 1);
            Vector3d current = points.get(index);
            Render3D.lineBatch.addLine(
               Render3D.lineBatch.addVertex(previous.x, previous.y, previous.z).color(lineArgb).vertex(),
               Render3D.lineBatch.addVertex(current.x, current.y, current.z).color(lineArgb).vertex()
            );
         }
         if (impactFace != null) {
            renderImpactFace(lineArgb);
         }
         if (hitEntity != null && hitEntity != mc.player) {
            Box box = hitEntity.getBoundingBox().offset(
               (hitEntity.getX() - hitEntity.prevX) * tickDelta,
               (hitEntity.getY() - hitEntity.prevY) * tickDelta,
               (hitEntity.getZ() - hitEntity.prevZ) * tickDelta
            );
            Render3D.boxLines(box, lineColor.getValue().toAwtColor());
            Render3D.boxSides(box, sideColor.getValue().toAwtColor());
         }
      }

      private void renderImpactFace(int lineArgb) {
         int[] outline = new int[4];
         int[] fill = new int[4];
         int fillArgb = sideColor.getValue().getArgb();
         for (int corner = 0; corner < 4; corner++) {
            Vec3d point = impactFace[corner];
            outline[corner] = Render3D.lineBatch.addVertex(point.x, point.y, point.z).color(lineArgb).vertex();
            fill[corner] = Render3D.quadBatch.addVertex(point.x, point.y, point.z).color(fillArgb).vertex();
         }
         for (int corner = 0; corner < 4; corner++) {
            Render3D.lineBatch.addLine(outline[corner], outline[(corner + 1) % 4]);
         }
         Render3D.quadBatch.addQuad(fill[0], fill[1], fill[2], fill[3]);
      }

      private void reset() {
         vectorPool.recycleAll(points);
         points.clear();
         impactFace = null;
         hitEntity = null;
         impactPosition = null;
      }
   }
}
