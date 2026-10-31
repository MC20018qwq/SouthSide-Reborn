package dev.southside.module.impl.combat;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.AttackCounter;
import dev.southside.util.RandomUtil;
import dev.southside.util.TimerUtil;
import dev.southside.util.misc.AttackAccessor;
import dev.southside.util.player.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TriggerBot extends Module {
   public NumberSetting minCPS = new NumberSetting("Min CPS", 8, 0, 20, 1);
   public NumberSetting maxCPS = new NumberSetting("Max CPS", 10, 0, 20, 1);
   public final BooleanSetting attack19 = new BooleanSetting("Attack 1.9+", false);
   public static final TimerUtil attackTimer = new TimerUtil();
   public static Entity entity;
   public long attackDelay = 100L;

   public double distanceToHitbox(LivingEntity livingEntity) {
      if (Module.minecraftClient.player == null) {
         return 0.0;
      } else {
         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         Vec3d eyePos2 = Module.minecraftClient.player.getEyePos();
         Box box = livingEntity.getBoundingBox().expand((double)livingEntity.getTargetingMargin());
         Vec3d vec3d = eyePos2;
         Vec3d vec3d2 = vec3d;
         Box box2 = box;
         double d = MathHelper.clamp(vec3d2.x, box2.minX, box2.maxX);
         double d2 = MathHelper.clamp(vec3d2.y, box2.minY, box2.maxY);
         double d3 = MathHelper.clamp(vec3d2.z, box2.minZ, box2.maxZ);
         return eyePos.distanceTo(new Vec3d(d, d2, d3));
      }
   }

   public boolean canAttackTarget(LivingEntity livingEntity) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && livingEntity != null && !Module.minecraftClient.player.isUsingItem()) {
         Entity entity = livingEntity;
         float f;
         if (RotationUtil.client.player == null) {
            f = 0.0F;
         } else {
            Vec3d cameraPosVec = RotationUtil.client.player.getCameraPosVec(1.0F);
            Box boundingBox = entity.getBoundingBox();
            Vec3d vec3d = cameraPosVec;
            Box box = boundingBox;
            double[] ds = new double[]{vec3d.x, vec3d.y, vec3d.z};
            double[] ds2 = new double[]{box.minX, box.minY, box.minZ};
            double[] ds3 = new double[]{box.maxX, box.maxY, box.maxZ};

            for (int i = 0; i < 3; i++) {
               if (ds[i] > ds3[i]) {
                  ds[i] = ds3[i];
               } else if (ds[i] < ds2[i]) {
                  ds[i] = ds2[i];
               }
            }

            Vec3d vec3d2 = new Vec3d(ds[0], ds[1], ds[2]);
            double d = Math.abs(vec3d2.x - cameraPosVec.x);
            double d2 = Math.abs(vec3d2.y - cameraPosVec.y);
            double d3 = Math.abs(vec3d2.z - cameraPosVec.z);
            f = (float)Math.sqrt(Math.pow(d, 2.0) + Math.pow(d2, 2.0) + Math.pow(d3, 2.0));
         }

         if (f > 5.0F) {
            return false;
         } else {
            boolean flag;
            if (this.distanceToHitbox(livingEntity) <= 3.0) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         }
      } else {
         return false;
      }
   }

   public TriggerBot() {
      super(Category.Combat, "TriggerBot");
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && Module.minecraftClient.interactionManager != null) {
         if (Module.minecraftClient.crosshairTarget instanceof EntityHitResult entityHitResult && entityHitResult.getType().equals(Type.ENTITY)) {
            entity = entityHitResult.getEntity();
         }

         if (entity != null && this.canAttackTarget((LivingEntity)entity) && attackTimer.hasPassed(this.attackDelay)) {
            if (!this.attack19.getValue() || (double)Module.minecraftClient.player.getAttackCooldownProgress(0.0F) >= 1.0) {
               ((AttackAccessor)Module.minecraftClient).attack();
               AttackCounter.instance.recordAttack();
            }

            double d = (double)this.minCPS.getValue().intValue();
            double d2 = (double)this.maxCPS.getValue().intValue();
            double d3 = d;
            Double doubleValue = 1000.0;
            double d4;
            if (d3 != d2 && !(d2 - d3 <= 0.0)) {
               d4 = d3 + (d2 - d3) * RandomUtil.random.nextDouble();
            } else {
               d4 = d3;
            }

            Double doubleValue2 = d4;
            this.attackDelay = (long)(doubleValue / doubleValue2);
         }
      }
   }
}
