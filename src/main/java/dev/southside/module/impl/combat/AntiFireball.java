package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.MotionEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.LongJump;
import dev.southside.setting.BooleanSetting;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.util.Hand;

public class AntiFireball extends Module {
   public final BooleanSetting antiVelocity = new BooleanSetting("Anti Velocity", false);
   public final BooleanSetting ignoreSelf = new BooleanSetting("Ignore Self", true);
   public boolean velocitySuppressed = false;

   public static FireballEntity toFireball(Entity entity) {
      return (FireballEntity)entity;
   }

   public AntiFireball() {
      super(Category.Combat, "AntiFireball", "Prevents fireballs from damaging you");
   }

   public boolean isNearbyThreatFireball(Entity entity) {
      boolean flag;
      if (!(entity instanceof FireballEntity)
         || !(Module.minecraftClient.player.distanceTo(entity) < 6.0F)
         || this.ignoreSelf.getValue() && ((FireballEntity)entity).getOwner() == Module.minecraftClient.player) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<LongJump> clazz = LongJump.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         if (!((LongJump)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()
            && motionEvent.getPhase() == EventPhase.PRE) {
            Stream<Entity> entityStream = StreamSupport.stream(Module.minecraftClient.world.getEntities().spliterator(), true);
            Optional optional = entityStream.filter(this::isNearbyThreatFireball).map(AntiFireball::toFireball).findFirst();
            moduleManager = Southside.INSTANCE.getModuleManager();
            Class<Velocity> clazz3 = Velocity.class;
            moduleManager2 = moduleManager;
            Class clazz4 = clazz3;
            boolean flag = ((Velocity)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow())
               .isEnabled();
            if (optional.isEmpty()) {
               if (flag && this.velocitySuppressed) {
                  moduleManager = Southside.INSTANCE.getModuleManager();
                  Class<Velocity> clazz5 = Velocity.class;
                  moduleManager2 = moduleManager;
                  Class clazz6 = clazz5;
                  ((Velocity)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x)).findFirst().orElseThrow())
                     .setEnabledSilently(false);
                  this.velocitySuppressed = false;
               }

               return;
            }

            if (this.antiVelocity.getValue()) {
               if (!flag) {
                  moduleManager = Southside.INSTANCE.getModuleManager();
                  Class<Velocity> clazz7 = Velocity.class;
                  moduleManager2 = moduleManager;
                  Class clazz8 = clazz7;
                  ((Velocity)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz8, var1x)).findFirst().orElseThrow())
                     .setEnabledSilently(true);
                  this.velocitySuppressed = true;
               }
            } else {
               FireballEntity fireballEntity = (FireballEntity)optional.get();
               if (Module.minecraftClient.interactionManager != null) {
                  Module.minecraftClient.interactionManager.attackEntity(Module.minecraftClient.player, fireballEntity);
                  Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
               }
            }
         }
      }
   }
}
