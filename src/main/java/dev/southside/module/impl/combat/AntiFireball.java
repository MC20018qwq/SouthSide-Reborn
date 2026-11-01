package dev.southside.module.impl.combat;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.movement.LongJump;
import java.util.Optional;
import java.util.stream.StreamSupport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.util.Hand;

public class AntiFireball extends Module {
   public final Switch antiVelocity = new Switch("Anti Velocity", false);
   public final Switch ignoreSelf = new Switch("Ignore Self", true);
   private boolean velocityEnabledByModule;

   public AntiFireball() {
      super(Category.Combat, "AntiFireball", "Prevents fireballs from damaging you");
   }

   private boolean isNearbyThreatFireball(Entity entity) {
      return entity instanceof FireballEntity fireball
         && minecraftClient.player.distanceTo(entity) < 6.0F
         && (!this.ignoreSelf.getValue() || fireball.getOwner() != minecraftClient.player);
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      if (minecraftClient.player == null || minecraftClient.world == null) {
         return;
      }
      if (Southside.INSTANCE.getModuleManager().getModuleByClass(LongJump.class).isEnabled() || event.getPhase() != Stage.PRE) {
         return;
      }
      Optional<FireballEntity> threat = StreamSupport.stream(minecraftClient.world.getEntities().spliterator(), true)
         .filter(this::isNearbyThreatFireball)
         .map(FireballEntity.class::cast)
         .findFirst();
      Velocity velocity = Southside.INSTANCE.getModuleManager().getModuleByClass(Velocity.class);
      boolean velocityEnabled = velocity.isEnabled();
      if (threat.isEmpty()) {
         if (velocityEnabled && this.velocityEnabledByModule) {
            velocity.setEnabled(false);
            this.velocityEnabledByModule = false;
         }
         return;
      }
      if (this.antiVelocity.getValue()) {
         if (!velocityEnabled) {
            velocity.setEnabled(true);
            this.velocityEnabledByModule = true;
         }
      } else {
         FireballEntity fireball = threat.get();
         if (minecraftClient.interactionManager != null) {
            minecraftClient.interactionManager.attackEntity(minecraftClient.player, fireball);
            minecraftClient.player.swingHand(Hand.MAIN_HAND);
         }
      }
   }
}
