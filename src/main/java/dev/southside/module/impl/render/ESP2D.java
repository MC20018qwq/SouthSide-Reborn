package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.render.FrustumUtil;
import dev.southside.util.render.WorldToScreen;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.GolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector4d;

public class ESP2D extends Module {
   public final BooleanSetting players = new BooleanSetting("Players", true);
   public final BooleanSetting animals = new BooleanSetting("Animals", true);
   public final BooleanSetting mobs = new BooleanSetting("Mobs", false);
   public final BooleanSetting invisible = new BooleanSetting("Invisible", false);
   public final BooleanSetting passives = new BooleanSetting("Passives", true);
   public final BooleanSetting droppedItems = new BooleanSetting("Dropped Items", false);
   public final BooleanSetting healthBar = new BooleanSetting("Health Bar", true);
   public final BooleanSetting tags = new BooleanSetting("Tags", true);
   public final BooleanSetting filled = new BooleanSetting("Filled", true);
   public final BooleanSetting box = new BooleanSetting("Box", true);
   public final ModeSetting boxMode = new ModeSetting("BoxMode", "Box", "Box", "Corners");
   public final NumberSetting tagSize = new NumberSetting("Tag Size", 5.0, 1.0, 20288, 6821, 10986, 20.0, 0.1);
   public final NumberSetting thickness = new NumberSetting("Thickness", 1.5F, 0.25F, 20288, 6821, 10986, 5.0F, 0.25F);
   public final int outlineColor = new Color(0, 0, 0, 150).getRGB();

   public void renderEsp2D(GameRendererRenderEvent gameRendererRenderEvent, NanoVGRenderer nanoVGRenderer, long l) {
      double scaleFactor = Module.minecraftClient.getWindow().getScaleFactor();
      Math.pow(scaleFactor, 2.0);

      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         if (this.shouldRenderEntity(entity) && FrustumUtil.isEntityVisible(entity)) {
            Vec3d vec3d = entity.getLerpedPos(gameRendererRenderEvent.getTickDelta());
            double d = vec3d.x;
            double d2 = vec3d.y;
            double d3 = vec3d.z;
            double d4 = (double)entity.getWidth() / 1.5;
            double height = (double)entity.getHeight();
            double d5;
            double d6;
            if (!entity.isSneaking()) {
               double d7 = height;
               d6 = 0.2;
               d5 = d7;
            } else {
               d6 = -0.3;
               d5 = height;
            }

            double d8 = d5 + d6;
            Box box = new Box(d - d4, d2, d3 - d4, d + d4, d2 + d8 + 0.05, d3 + d4);
            List<Vec3d> vec3ds = Arrays.asList(
               new Vec3d(box.minX, box.minY, box.minZ),
               new Vec3d(box.minX, box.maxY, box.minZ),
               new Vec3d(box.maxX, box.minY, box.minZ),
               new Vec3d(box.maxX, box.maxY, box.minZ),
               new Vec3d(box.minX, box.minY, box.maxZ),
               new Vec3d(box.minX, box.maxY, box.maxZ),
               new Vec3d(box.maxX, box.minY, box.maxZ),
               new Vec3d(box.maxX, box.maxY, box.maxZ)
            );
            Vector4d vector4d = null;

            for (Vec3d vec3d2 : vec3ds) {
               vec3d2 = WorldToScreen.worldToScreen(vec3d2);
               if (vec3d2 != null && vec3d2.z >= 0.0 && vec3d2.z < 1.0) {
                  if (vector4d == null) {
                     vector4d = new Vector4d(vec3d2.x, vec3d2.y, vec3d2.z, 0.0);
                  }

                  vector4d.x = Math.min(vec3d2.x, vector4d.x);
                  vector4d.y = Math.min(vec3d2.y, vector4d.y);
                  vector4d.z = Math.max(vec3d2.x, vector4d.z);
                  vector4d.w = Math.max(vec3d2.y, vector4d.w);
               }
            }

            if (!(Module.minecraftClient.player.distanceTo(entity) < 1.0F) && vector4d != null) {
               Color color = new Color(this.getOutlineColor());
               double d9 = vector4d.x;
               double d10 = vector4d.y;
               double d11 = vector4d.z;
               double d12 = vector4d.w;
               double d13 = this.thickness.getValue().doubleValue();
               if (this.healthBar.getValue() && entity instanceof LivingEntity livingEntity) {
                  double d14 = (double)(livingEntity.getHealth() / livingEntity.getMaxHealth());
                  if (d14 > 1.0) {
                     d14 = 1.0;
                  } else if (d14 < 0.0) {
                     d14 = 0.0;
                  }

                  float health = livingEntity.getHealth();
                  double d15 = (d12 - d10) * d14;
                  double d16 = d10 - d12 + 0.5;
                  if (health > 0.0F) {
                     double d17 = d9 - 4.0;
                     long l2 = 10675738666690L;
                     double d18 = d10 - 0.5;
                     double d19 = d12 - d10 + 0.5;
                     int outlineColor = this.outlineColor;
                     double d20 = 0.5;
                     double d21 = d19;
                     double d22 = 2.0;
                     double d23 = d18;
                     double d24 = d17;
                     nanoVGRenderer.strokeRoundedRectCornersD(l, d24, d23, d22, d21, d20, outlineColor);
                     nanoVGRenderer.strokeLineD(l, d9 - 4.0, d10 - 0.5, d9 - 2.0, d12 + 0.5, new Color(0, 0, 0, 70).getRGB());
                     nanoVGRenderer.strokeLineD(l, d9 - 3.5, d12 - d15, d9 - 2.5, d12, this.getHealthColor(livingEntity));
                  }

                  if (-d16 > 50.0) {
                     for (int i = 1; i < 10; i++) {
                        double d25 = d16 / 10.0 * (double)i;
                        nanoVGRenderer.strokeLineD(l, d9 - 3.5, d12 - 0.5 + d25, d9 - 2.5, d12 - 0.5 + d25 - 1.0, this.outlineColor);
                     }
                  }
               }

               int n = new Color(255, 255, 255).getRGB();
               if (this.tags.getValue()) {
                  Font wqyMicrohei = FontRegistry.wqyMicrohei;
                  float f = this.tagSize.getValue().floatValue();
                  double d26 = (d11 - d9) / 2.0;
                  String str;
                  if (entity instanceof ItemEntity itemEntity) {
                     str = itemEntity.getStack().getName().getString();
                  } else {
                     str = entity.getDisplayName().getString();
                  }

                  float f2 = (float)(d9 + d26) - nanoVGRenderer.getTextWidth(l, str, f, wqyMicrohei) / 2.0F;
                  float f3 = (float)(d10 - 12.0 + 2.0);
                  nanoVGRenderer.drawRect(
                     l,
                     f2,
                     47859392016180L,
                     f3,
                     nanoVGRenderer.getTextWidth(l, str, f, wqyMicrohei),
                     nanoVGRenderer.getLineHeight(l, f, wqyMicrohei),
                     new Color(0, 0, 0, 100).getRGB()
                  );
                  nanoVGRenderer.drawColorCodedText(l, str, f2, f3, -1, f, wqyMicrohei);
               }

               if (this.filled.getValue()) {
                  nanoVGRenderer.strokeLineD(l, d9, d10, d11, d12, new Color(color.getRed(), color.getGreen(), color.getBlue(), 120).getRGB());
               }

               if (this.box.getValue()) {
                  String currentValue = this.boxMode.getCurrentValue();
                  switch (currentValue) {
                     case "Box":
                        nanoVGRenderer.strokeLineD(l, d9 - 1.0, d10, d9 + d13, d12 + 0.5, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d9 - 1.0, d10 - 0.5, d11 + 0.5, d10 + 0.5 + d13, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d11 - 0.5 - d13, d10, d11 + 0.5, d12 + 0.5, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d9 - 1.0, d12 - d13 - 0.5, d11 + 0.5, d12 + 0.5, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d9 - 0.5, d10, d9 + d13 - 0.5, d12, n);
                        nanoVGRenderer.strokeLineD(l, d9, d12 - d13, d11, d12, n);
                        nanoVGRenderer.strokeLineD(l, d9 - 0.5, d10, d11, d10 + d13, n);
                        nanoVGRenderer.strokeLineD(l, d11 - d13, d10, d11, d12, n);
                        break;
                     case "Corners":
                        nanoVGRenderer.strokeLineD(l, d9 + 0.5, d10, d9 - 1.0, d10 + (d12 - d10) / 4.0 + 0.5, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d9 - 1.0, d12, d9 + 0.5, d12 - (d12 - d10) / 4.0 - 0.5, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d9 - 1.0, d10 - 0.5, d9 + (d11 - d9) / 3.0 + 0.5, d10 + 1.0, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d11 - (d11 - d9) / 3.0 - 0.5, d10 - 0.5, d11, d10 + 1.0, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d11 - 1.0, d10, d11 + 0.5, d10 + (d12 - d10) / 4.0 + 0.5, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d11 - 1.0, d12, d11 + 0.5, d12 - (d12 - d10) / 4.0 - 0.5, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d9 - 1.0, d12 - 1.0, d9 + (d11 - d9) / 3.0 + 0.5, d12 + 0.5, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d11 - (d11 - d9) / 3.0 - 0.5, d12 - 1.0, d11 + 0.5, d12 + 0.5, this.outlineColor);
                        nanoVGRenderer.strokeLineD(l, d9, d10, d9 - 0.5, d10 + (d12 - d10) / 4.0, n);
                        nanoVGRenderer.strokeLineD(l, d9, d12, d9 - 0.5, d12 - (d12 - d10) / 4.0, n);
                        nanoVGRenderer.strokeLineD(l, d9 - 0.5, d10, d9 + (d11 - d9) / 3.0, d10 + 0.5, n);
                        nanoVGRenderer.strokeLineD(l, d11 - (d11 - d9) / 3.0, d10, d11, d10 + 0.5, n);
                        nanoVGRenderer.strokeLineD(l, d11 - 0.5, d10, d11, d10 + (d12 - d10) / 4.0, n);
                        nanoVGRenderer.strokeLineD(l, d11 - 0.5, d12, d11, d12 - (d12 - d10) / 4.0, n);
                        nanoVGRenderer.strokeLineD(l, d9, d12 - 0.5, d9 + (d11 - d9) / 3.0, d12, n);
                        nanoVGRenderer.strokeLineD(l, d11 - (d11 - d9) / 3.0, d12 - 0.5, d11 - 0.5, d12, n);
                  }
               }
            }
         }
      }
   }

   public Boolean isTagSizeVisible() {
      boolean flag;
      if (!this.box.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public ESP2D() {
      super(Category.Render, "ESP2D", "啥都视奸 (2D版本)");
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.boxMode.getName(), this::isTagSizeVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.tagSize.getName(), this::isTagSizeEnabled);
   }

   public Boolean isTagSizeEnabled() {
      boolean flag;
      if (!this.tags.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean shouldRenderEntity(Entity entity) {
      if (entity instanceof LivingEntity livingEntity) {
         boolean flag;
         if (!this.matchesEntityFilter(livingEntity) || !entity.isAlive() || entity.isInvisible() && !this.invisible.getValue()) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      } else {
         boolean flag2;
         if (this.droppedItems.getValue() && entity instanceof ItemEntity) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         return flag2;
      }
   }

   public int getOutlineColor() {
      return new Color(255, 255, 255).getRGB();
   }

   public boolean matchesEntityFilter(LivingEntity livingEntity) {
      boolean flag;
      if ((!this.players.getValue() || !(livingEntity instanceof PlayerEntity))
         && (!this.mobs.getValue() || !(livingEntity instanceof MobEntity) && !(livingEntity instanceof SlimeEntity))
         && (!this.passives.getValue() || !(livingEntity instanceof VillagerEntity) && !(livingEntity instanceof GolemEntity))
         && (!this.animals.getValue() || !(livingEntity instanceof AnimalEntity))) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @EventTarget
   public final void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.beginFrame(74081765030516L, true, var3 -> this.renderEsp2D(gameRendererRenderEvent, instance, var3));
   }

   public int getHealthColor(LivingEntity livingEntity) {
      return Color.HSBtoRGB(Math.max(0.0F, Math.min(livingEntity.getHealth(), livingEntity.getMaxHealth()) / livingEntity.getMaxHealth()) / 3.0F, 1.0F, 0.8F) | 0xFF000000;
   }
}
