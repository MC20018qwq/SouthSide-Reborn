package dev.southside.module.impl.render;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class OldHitting extends Module {
   public int animTick;
   public ModeSetting mode;
   public NumberSetting speed;
   public NumberSetting blockedX;
   public NumberSetting blockedY;
   public NumberSetting blockedZ;
   public NumberSetting mouseXOffset;
   public NumberSetting mouseYOffset;
   public NumberSetting mouseZOffset;
   public BooleanSetting axeItemTransform;

   public void rotateByAxisAngle(MatrixStack matrixStack, float f, float f2, float f3, float f4) {
      matrixStack.multiply(new Quaternionf().fromAxisAngleDeg(f2, f3, f4, f));
   }

   public void applyModeTransform(MatrixStack matrixStack, float f, float f2, float f3, Arm arm) {
      matrixStack.translate(this.blockedX.asDouble(), this.blockedY.asDouble(), this.blockedZ.asDouble());
      String currentValue = this.mode.getCurrentValue();
      switch (currentValue) {
         case "Vanilla":
            matrixStack.translate(f * 0.56F, -0.52F + f2 * -0.6F, -0.71999997F);
            float f4 = MathHelper.sin(f3 * f3 * (float) Math.PI);
            float f5 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * (45.0F + f4 * -20.0F)));
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * f5 * -20.0F));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f5 * -80.0F));
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * -45.0F));
            matrixStack.scale(0.9F, 0.9F, 0.9F);
            matrixStack.translate(-0.2F, 0.126F, 0.2F);
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-102.25F));
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * 15.0F));
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * 80.0F));
            break;
         case "ModernVanilla":
            matrixStack.translate(f * 0.48F, -0.55F, -0.71999997F);
            matrixStack.translate(0.0, (double)(f2 * -0.6F), 0.0);
            this.rotateByAxisAngle(matrixStack, 77.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -10.0F, 0.0F, 0.0F, 1.0F);
            float f6 = MathHelper.sin(f3 * f3 * (float) Math.PI);
            float f7 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            this.rotateByAxisAngle(matrixStack, f6 * -20.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, f7 * -20.0F, 0.0F, 0.0F, 1.0F);
            this.rotateByAxisAngle(matrixStack, f7 * -69.0F, 1.0F, 0.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -80.0F, 1.0F, 0.0F, 0.0F);
            matrixStack.scale(1.2F, 1.2F, 1.2F);
            break;
         case "OneSeven":
            matrixStack.translate(f * 0.56F, -0.52F + f2 * -0.6F, -0.71999997F);
            this.applyOneSevenArmSwing(matrixStack, arm, f3);
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-102.25F));
            MatrixStack matrixStack2;
            RotationAxis rotationAxis;
            if (arm != Arm.RIGHT) {
               rotationAxis = RotationAxis.NEGATIVE_Y;
               matrixStack2 = matrixStack;
            } else {
               rotationAxis = RotationAxis.POSITIVE_Y;
               matrixStack2 = matrixStack;
            }

            matrixStack2.multiply(rotationAxis.rotationDegrees(13.365F));
            MatrixStack matrixStack3;
            RotationAxis rotationAxis2;
            if (arm != Arm.RIGHT) {
               rotationAxis2 = RotationAxis.NEGATIVE_Z;
               matrixStack3 = matrixStack;
            } else {
               rotationAxis2 = RotationAxis.POSITIVE_Z;
               matrixStack3 = matrixStack;
            }

            matrixStack3.multiply(rotationAxis2.rotationDegrees(78.05F));
            break;
         case "Pushdown":
            matrixStack.translate(f * 0.56F, -0.52F + f2 * -0.6F, -0.71999997F);
            float f8 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            MatrixStack matrixStack4;
            RotationAxis rotationAxis3;
            byte b;
            if (arm != Arm.RIGHT) {
               RotationAxis rotationAxis4 = RotationAxis.POSITIVE_Z;
               b = -1;
               rotationAxis3 = rotationAxis4;
               matrixStack4 = matrixStack;
            } else {
               b = 1;
               rotationAxis3 = RotationAxis.POSITIVE_Z;
               matrixStack4 = matrixStack;
            }

            matrixStack4.multiply(rotationAxis3.rotationDegrees((float)b * f8 * 10.0F));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f8 * -35.0F));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-102.25F));
            MatrixStack matrixStack5;
            RotationAxis rotationAxis5;
            if (arm != Arm.RIGHT) {
               rotationAxis5 = RotationAxis.NEGATIVE_Y;
               matrixStack5 = matrixStack;
            } else {
               rotationAxis5 = RotationAxis.POSITIVE_Y;
               matrixStack5 = matrixStack;
            }

            matrixStack5.multiply(rotationAxis5.rotationDegrees(13.365F));
            MatrixStack matrixStack6;
            RotationAxis rotationAxis6;
            if (arm != Arm.RIGHT) {
               rotationAxis6 = RotationAxis.NEGATIVE_Z;
               matrixStack6 = matrixStack;
            } else {
               rotationAxis6 = RotationAxis.POSITIVE_Z;
               matrixStack6 = matrixStack;
            }

            matrixStack6.multiply(rotationAxis6.rotationDegrees(78.05F));
            break;
         case "Swang":
            matrixStack.translate(-0.1F, 0.15F, 0.0);
            this.applyBaseItemTransform(matrixStack, f, f2 / 2.0F, f3);
            float f9 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            matrixStack.multiply(new Quaternionf().fromAxisAngleDeg(-f9, -0.0F, 9.0F, f9 * 30.0F / 2.0F));
            matrixStack.multiply(new Quaternionf().fromAxisAngleDeg(1.0F, -f9 / 2.0F, -0.0F, f9 * 40.0F));
            this.le(matrixStack);
            break;
         case "Swank":
            matrixStack.translate(-0.1F, 0.15F, 0.0);
            this.applyBaseItemTransform(matrixStack, f, f2 / 2.0F, f3);
            float f10 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            matrixStack.multiply(new Quaternionf().fromAxisAngleDeg(-f10, -0.0F, 9.0F, f10 * 30.0F));
            matrixStack.multiply(new Quaternionf().fromAxisAngleDeg(1.0F, -f10, -0.0F, f10 * 40.0F));
            this.le(matrixStack);
            break;
         case "Swing":
            matrixStack.translate(-0.1F, 0.15F, 0.0);
            matrixStack.translate(0.1F, -0.15F, 0.0);
            this.applyBaseItemTransform(matrixStack, f, f2 / 2.0F, f3);
            this.le(matrixStack);
            break;
         case "Swong":
            this.applyBaseItemTransform(matrixStack, f, f2 / 2.0F, 0.0F);
            float f11 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            matrixStack.translate(0.0F, 0.3F, -0.0F);
            matrixStack.multiply(new Quaternionf().fromAxisAngleDeg(1.0F, 0.0F, 2.0F, -f11 * 30.0F));
            matrixStack.multiply(new Quaternionf().fromAxisAngleDeg(1.5F, (float)((double)f11 / 1.2), 0.0F, -f11 * 26.0F));
            this.le(matrixStack);
            break;
         case "SwAing":
            matrixStack.translate(-0.1F, 0.15F, 0.0);
            matrixStack.translate(0.1F, -0.2F, 0.0);
            this.applySwAingItemTransform(matrixStack, f3);
            this.le(matrixStack);
            break;
         case "Remix":
            this.applyBaseItemTransform(matrixStack, f, f2, 0.83F);
            this.le(matrixStack);
            float f12 = MathHelper.sin(MathHelper.sqrt(f3) * 3.83F);
            this.rotateByAxisAngle(matrixStack, -f12 * 0.0F, 0.0F, 0.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -f12 * 43.0F, 58.0F, 23.0F, 45.0F);
            break;
         case "Test":
            this.animTick++;
            matrixStack.translate(0.0F, -0.48F + f2 * -0.5F, -0.82F);
            float f13 = MathHelper.sin((float)this.animTick * 0.12F) * 0.15F;
            matrixStack.translate(0.0F, 0.0F, f13);
            float f14 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI) * 0.05F;
            matrixStack.translate(0.0F, f14 * -0.1F, f14 * 0.25F);
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-82.0F));
            matrixStack.scale(1.05F, 1.05F, 1.05F);
            break;
         case "Test1":
            this.applyBaseItemTransform(matrixStack, f, f2, 0.0F);
            this.le(matrixStack);
            float f15 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            this.rotateByAxisAngle(matrixStack, -f15 * 70.0F / 2.0F, -2.0F, -0.0F, 2.0F);
            this.rotateByAxisAngle(matrixStack, -f15 * 70.0F, 1.0F, -0.4F, -0.0F);
            break;
         case "Null":
            this.applyBaseItemTransform(matrixStack, f, f2, 0.0F);
            this.le(matrixStack);
            break;
         case "Jello":
            this.applyBaseItemTransform(matrixStack, f, f2, 0.0F);
            this.le(matrixStack);
            float f16 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            matrixStack.translate(-0.05F, 0.3F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -f16 * 70.0F / 2.0F, -8.0F, -0.0F, 9.0F);
            this.rotateByAxisAngle(matrixStack, -f16 * 70.0F, 1.0F, -0.4F, -0.0F);
            break;
         case "Punch":
            this.applyBaseItemTransform(matrixStack, f, f2, 0.0F);
            this.le(matrixStack);
            float f17 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            matrixStack.translate(0.1F, 0.2F, 0.3F);
            this.rotateByAxisAngle(matrixStack, -f17 * 30.0F, -5.0F, 0.0F, 9.0F);
            this.rotateByAxisAngle(matrixStack, -f17 * 10.0F, 1.0F, -0.4F, -0.5F);
            break;
         case "Rotate":
            this.animTick++;
            matrixStack.translate(0.7, -0.4F, -0.8F);
            this.rotateByAxisAngle(matrixStack, 50.0F, 1.0F, 0.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, 50.0F, 0.0F, 0.0F, -1.0F);
            this.rotateByAxisAngle(matrixStack, (float)((double)((float)this.animTick * 0.2F) * this.speed.asDouble()), 0.0F, 0.0F, 1.0F);
            this.rotateByAxisAngle(matrixStack, -25.0F, 1.0F, 0.0F, 0.0F);
            matrixStack.scale(0.9F, 0.9F, 0.9F);
            this.le(matrixStack);
            break;
         case "Winter":
            matrixStack.translate(0.56F, -0.52F, -0.71999997F);
            matrixStack.translate(0.0F, f2 * -0.6F, 0.0F);
            this.rotateByAxisAngle(matrixStack, 45.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI) * -35.0F, 1.0F, 0.0F, 0.0F);
            matrixStack.scale(0.9F, 0.9F, 0.9F);
            this.le(matrixStack);
            break;
         case "Circle":
            this.animTick += 2;
            matrixStack.translate(0.7F, -0.4F, -0.8F);
            this.rotateByAxisAngle(matrixStack, (float)((double)((float)this.animTick * 0.2F) * this.speed.asDouble()), 0.0F, 0.0F, 1.0F);
            this.rotateByAxisAngle(matrixStack, 40.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, 34.0F, 1.0F, 0.0F, 0.0F);
            matrixStack.scale(0.9F, 0.9F, 0.9F);
            this.le(matrixStack);
            break;
         case "Tap":
            matrixStack.translate(0.0, -3.5, 0.0);
            matrixStack.translate(f * 0.56F, -0.52F, -0.72F);
            matrixStack.translate(f * 0.56F, -0.22F, -0.71999997F);
            this.rotateByAxisAngle(matrixStack, 45.0F, 0.0F, 1.0F, 0.0F);
            float f18 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            this.rotateByAxisAngle(matrixStack, 0.0F, 0.0F, 0.0F, 1.0F);
            this.rotateByAxisAngle(matrixStack, f18 * -9.0F, 1.0F, 0.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -9.0F, 0.0F, 0.0F, 1.0F);
            matrixStack.translate(0.0, 3.2F, 0.0);
            this.rotateByAxisAngle(matrixStack, -80.0F, 1.0F, 0.0F, 0.0F);
            matrixStack.scale(2.7F, 2.7F, 2.7F);
            break;
         case "Tap2":
            matrixStack.translate(f * 0.648F, -0.55F, -0.71999997F);
            matrixStack.translate(0.0, (double)(f2 * -0.6F), 0.0);
            this.rotateByAxisAngle(matrixStack, 77.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -10.0F, 0.0F, 0.0F, 1.0F);
            float f19 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            this.rotateByAxisAngle(matrixStack, -80.0F, 1.0F, 0.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -f19 * 10.0F, 1.0F, -2.0F, 3.0F);
            matrixStack.scale(1.2F, 1.2F, 1.2F);
            break;
         case "Slide":
            matrixStack.translate(f * 0.648F, -0.55F, -0.71999997F);
            matrixStack.translate(0.0, (double)(f2 * -0.6F), 0.0);
            this.rotateByAxisAngle(matrixStack, 77.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -10.0F, 0.0F, 0.0F, 1.0F);
            float f20 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            this.rotateByAxisAngle(matrixStack, -80.0F, 1.0F, 0.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -f20 * 20.0F, 1.0F, 0.0F, 0.0F);
            matrixStack.scale(1.2F, 1.2F, 1.2F);
            break;
         case "Scale":
            matrixStack.translate(f * 0.48F, -0.55F, -0.71999997F);
            matrixStack.translate(0.0, (double)(f2 * -0.2F), 0.0);
            this.rotateByAxisAngle(matrixStack, 77.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -10.0F, 0.0F, 0.0F, 1.0F);
            float f21 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            this.rotateByAxisAngle(matrixStack, -80.0F, 1.0F, 0.0F, 0.0F);
            float f22 = 1.2F - f21 * 0.3F;
            matrixStack.scale(f22, f22, f22);
            break;
         case "Dekael":
            float f23 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            matrixStack.translate(f * 0.56F, -0.52F, -0.72F);
            matrixStack.translate(0.0, (double)(f2 * -0.6F), 0.0);
            this.rotateByNormalizedAxis(matrixStack, 77.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByNormalizedAxis(matrixStack, -10.0F, 0.0F, 0.0F, 1.0F);
            this.rotateByNormalizedAxis(matrixStack, -80.0F, 1.0F, 0.0F, 0.0F);
            this.rotateByNormalizedAxis(matrixStack, f23 * 10.0F, -4.0F, -2.0F, 5.0F);
            this.rotateByNormalizedAxis(matrixStack, f23 * 30.0F, 1.0F, 0.0F, -1.0F);
            break;
         case "Leaked":
            float f24 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            matrixStack.translate(f * 0.56F, -0.52F, -0.72F);
            matrixStack.translate(0.0, (double)(f2 * -0.6F), 0.0);
            this.rotateByNormalizedAxis(matrixStack, 77.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByNormalizedAxis(matrixStack, -10.0F, 0.0F, 0.0F, 1.0F);
            this.rotateByNormalizedAxis(matrixStack, -80.0F, 1.0F, 0.0F, 0.0F);
            this.rotateByNormalizedAxis(matrixStack, f24 * 10.0F, 4.0F, 2.0F, -5.0F);
            this.rotateByNormalizedAxis(matrixStack, f24 * 40.0F, -1.0F, 0.0F, 1.0F);
            break;
         case "Ninja":
            matrixStack.translate(f * 0.48F, -0.39F, -0.71999997F);
            matrixStack.translate(0.0, (double)(f2 * -0.6F), 0.0);
            this.rotateByAxisAngle(matrixStack, 100.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -50.0F, 0.0F, 0.0F, 1.0F);
            float f25 = MathHelper.sin(f3 * (float) Math.PI);
            float f26 = MathHelper.sin(f3 * (float) Math.PI);
            this.rotateByAxisAngle(matrixStack, f25 * -10.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, f26 * -30.0F, 0.0F, 0.0F, 1.0F);
            this.rotateByAxisAngle(matrixStack, f26 * 109.0F, 1.0F, 0.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -90.0F, 1.0F, 0.0F, 0.0F);
            matrixStack.scale(1.2F, 1.2F, 1.2F);
            break;
         case "Down":
            float f27 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
            matrixStack.translate(f * 0.48F, -0.55F, -0.71999997F);
            matrixStack.translate(0.0, (double)(f27 * -0.2F), 0.0);
            this.rotateByAxisAngle(matrixStack, 77.0F, 0.0F, 1.0F, 0.0F);
            this.rotateByAxisAngle(matrixStack, -10.0F, 0.0F, 0.0F, 1.0F);
            this.rotateByAxisAngle(matrixStack, -80.0F, 1.0F, 0.0F, 0.0F);
            matrixStack.scale(1.2F, 1.2F, 1.2F);
      }
   }

   public void applyOneSevenArmSwing(MatrixStack matrixStack, Arm arm, float f) {
      byte b;
      if (arm == Arm.RIGHT) {
         b = 1;
      } else {
         b = -1;
      }

      float f2 = MathHelper.sin(f * f * (float) Math.PI);
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)b * (45.0F + f2 * -20.0F)));
      float f3 = MathHelper.sin(MathHelper.sqrt(f) * (float) Math.PI);
      matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)b * f3 * -20.0F));
      matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f3 * -80.0F));
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)b * -45.0F));
   }

   public void applyBaseItemTransform(MatrixStack matrixStack, float f, float f2, float f3) {
      matrixStack.translate(f * 0.56F, -0.52F + f2 * -0.6F, -0.71999997F);
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotation(45.0F));
      float f4 = MathHelper.sin(f3 * f3 * (float) Math.PI);
      float f5 = MathHelper.sin(MathHelper.sqrt(f3) * (float) Math.PI);
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * (45.0F + f4 * -20.0F)));
      matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * f5 * -20.0F));
      matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f5 * -80.0F));
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * -45.0F));
      matrixStack.scale(0.9F, 0.9F, 0.9F);
   }

   public void applySwAingItemTransform(MatrixStack matrixStack, float f) {
      matrixStack.translate(0.6F, -0.48F, -0.79999995F);
      matrixStack.translate(0.0F, 0.0F, 0.0F);
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F));
      float f2 = MathHelper.sin(MathHelper.sqrt(f) * (float) Math.PI);
      matrixStack.multiply(new Quaternionf().fromAxisAngleDeg(1.0F, -0.2F, 0.2F, f2 * -40.0F));
      matrixStack.scale(0.9F, 0.9F, 0.9F);
   }

   public OldHitting() {
      super(Category.Render, "OldHitting", "重生之我在1.8。");
      this.mode = new ModeSetting(
         "Mode",
         "Vanilla",
         "Vanilla",
         "ModernVanilla",
         "OneSeven",
         "Pushdown",
         "Swang",
         "Swank",
         "Swing",
         "Swong",
         "SwAing",
         "Remix",
         "Test",
         "Test1",
         "Null",
         "Jello",
         "Punch",
         "Rotate",
         "Winter",
         "Circle",
         "Tap",
         "Tap2",
         "Slide",
         "Scale",
         "Dekael",
         "Leaked",
         "Ninja",
         "Down"
      );
      this.speed = new NumberSetting("Speed", 1.0, -10, 20288, 6821, 10986, 10, 0.1);
      this.blockedX = new NumberSetting("BlockedX", 0, -0.5, 20288, 6821, 10986, 0.5, 0.01);
      this.blockedY = new NumberSetting("BlockedY", 0, -0.5, 20288, 6821, 10986, 0.5, 0.01);
      this.blockedZ = new NumberSetting("BlockedZ", 0, -0.5, 20288, 6821, 10986, 0.5, 0.01);
      this.mouseXOffset = new NumberSetting("X", 0, -0.5, 20288, 6821, 10986, 0.5, 0.01);
      this.mouseYOffset = new NumberSetting("Y", 0, -0.5, 20288, 6821, 10986, 0.5, 0.01);
      this.mouseZOffset = new NumberSetting("Z", 0, -0.5, 20288, 6821, 10986, 0.5, 0.01);
      this.axeItemTransform = new BooleanSetting("Axe", false);
   }

   @Override
   public void onEnable$k() {
      this.animTick = 0;
   }

   public void rotateByNormalizedAxis(MatrixStack matrixStack, float f, float f2, float f3, float f4) {
      Quaternionf quaternionf = new Quaternionf().fromAxisAngleDeg(new Vector3f(f2, f3, f4).normalize(), f);
      matrixStack.multiply(quaternionf);
   }

   public void le(MatrixStack matrixStack) {
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(30.0F));
      matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F));
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(60.0F));
   }
}
