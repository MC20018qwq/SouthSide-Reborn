package dev.southside.util.entity;

import lombok.Generated;
import net.minecraft.entity.LivingEntity;

public class EntityRenderSnapshot {
   public static Object object = new Object[0][9];
   public LivingEntity entity;
   public float value1;
   public float value2;
   public float value3;
   public float value4;
   public float value5;
   public float value6;

   @Generated
   public void ajm(float f) {
      this.value4 = f;
   }

   @Generated
   public float ajn() {
      return this.value5;
   }

   @Generated
   public float ajj() {
      return this.value1;
   }

   @Generated
   public void ajo(float f) {
      this.value6 = f;
   }

   @Generated
   public LivingEntity getEntity() {
      return this.entity;
   }

   @Generated
   public float ajl() {
      return this.value3;
   }

   @Generated
   public void ajj(float f) {
      this.value1 = f;
   }

   @Generated
   public float ajk() {
      return this.value2;
   }

   @Generated
   public void setEntity(LivingEntity livingEntity) {
      this.entity = livingEntity;
   }

   @Generated
   public void ajk(float f) {
      this.value2 = f;
   }

   @Generated
   public float ajm() {
      return this.value4;
   }

   @Generated
   public void ajn(float f) {
      this.value5 = f;
   }

   @Generated
   public float ajo() {
      return this.value6;
   }

   @Generated
   public void ajl(float f) {
      this.value3 = f;
   }

   @Generated
   public EntityRenderSnapshot(LivingEntity livingEntity, float f, float f2, float f3, float f4, float f5, float f6) {
      this.entity = livingEntity;
      this.value1 = f;
      this.value2 = f2;
      this.value3 = f3;
      this.value4 = f4;
      this.value5 = f5;
      this.value6 = f6;
   }
}
