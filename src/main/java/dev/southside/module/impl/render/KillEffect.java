package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.Stage;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.RemoveEntityEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.orbit.EventHandler;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.math.Vec3d;

public class KillEffect extends Module {
   private static final long ATTACK_RECORD_LIFETIME_MS = 15_000L;
   private static final long LIGHTNING_COOLDOWN_MS = 5_000L;
   public final Switch all = new Switch("All", false);
   public final Switch mobs = new Switch("Mobs", false);
   private final ConcurrentMap<Integer, Long> attackedTimestamps = new ConcurrentHashMap<>();
   private final ConcurrentMap<Integer, Long> lightningTimestamps = new ConcurrentHashMap<>();

   public KillEffect() {
      super(Category.Render, "KillEffect", "Kill special effects");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      addOptionChangeListener(all.getLabel(), this::updateSuffix);
      updateSuffix();
   }

   private void updateSuffix() {
      setSuffix(all.getValue() ? "All" : "Attacked");
   }

   @Override
   public void onDisable() {
      clearState();
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      clearState();
   }

   private void clearState() {
      attackedTimestamps.clear();
      lightningTimestamps.clear();
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (event.getState() == Stage.POST && mc.world != null && mc.player != null) {
         long now = System.currentTimeMillis();
         attackedTimestamps.entrySet().removeIf(entry -> now - entry.getValue() > ATTACK_RECORD_LIFETIME_MS);
         lightningTimestamps.entrySet().removeIf(entry -> now - entry.getValue() > LIGHTNING_COOLDOWN_MS);
      }
   }

   @EventHandler
   public void onAttackEntity(AttackEntityEvent event) {
      if (event.phase == Stage.POST && isValidTarget(event.entity)) {
         attackedTimestamps.put(event.entity.getId(), System.currentTimeMillis());
      }
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (mc.world != null && event.getPacket() instanceof EntityStatusS2CPacket status && status.getStatus() == 3) {
         tryPlayKillEffect(status.getEntity(mc.world));
      }
   }

   @EventHandler
   public void onRemoveEntity(RemoveEntityEvent event) {
      tryPlayKillEffect(event.entity);
   }

   private boolean isValidTarget(Entity entity) {
      return mc.world != null && mc.player != null && entity instanceof LivingEntity && entity != mc.player
         && (mobs.getValue() || entity instanceof PlayerEntity)
         && (!(entity instanceof PlayerEntity) || !AntiBot.isBot(entity));
   }

   private void tryPlayKillEffect(Entity entity) {
      if (!isValidTarget(entity) || !all.getValue() && !attackedTimestamps.containsKey(entity.getId())) {
         return;
      }
      if (lightningTimestamps.putIfAbsent(entity.getId(), System.currentTimeMillis()) != null) {
         return;
      }
      ClientWorld world = mc.world;
      Vec3d position = entity.getPos();
      mc.execute(() -> {
         if (isEnabled() && mc.world == world) {
            LightningEntity lightning = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
            lightning.refreshPositionAfterTeleport(position.x, position.y, position.z);
            world.addEntity(lightning);
         }
      });
   }
}
