package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.ItemUseEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.combat.Velocity;
import dev.southside.module.impl.movement.LongJump;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.StateFlags;
import dev.southside.util.player.MovementUtil;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShortPlantBlock;
import net.minecraft.block.SnowBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.world.World;

public class AutoBucket extends Module {
   public final BooleanSetting antiPause = new BooleanSetting("AntiPause", true);
   public final NumberSetting minDistance = new NumberSetting("MinDistance", 3, 80422696680799L, 3, 10);
   public final BooleanSetting autoMLG = new BooleanSetting("AutoMLG", false);
   public final BooleanSetting antiFire = new BooleanSetting("AntiFire", false);
   public final BooleanSetting macePriority = new BooleanSetting("Mace Priority", true);
   public final BooleanSetting fireballCooldown = new BooleanSetting("Fireball Cooldown", true);
   public int fireballCooldownTicks = 0;
   public boolean mlgRotationPending = false;
   public int previousSlot = -1;
   public boolean bucketThrown = false;
   public int unusedInt = 0;

   @Override
   public int getKey() {
      return 495;
   }

   @Override
   public int getKeyIndex() {
      if (this.macePriority.getValue()) {
         ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
         if (mainHandStack != null && mainHandStack.getItem() instanceof MaceItem && MaceItem.shouldDealAdditionalDamage(Module.minecraftClient.player)) {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<KillAura> clazz = KillAura.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            KillAura killAura = (KillAura)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
            return killAura.getKeyIndex() - 1;
         }
      }

      return 2 + this.getKey();
   }

   @EventTarget(
      priority = -200
   )
   public void onItemUse(ItemUseEvent itemUseEvent) {
      if (this.fireballCooldown.getValue()
         && !itemUseEvent.isCancelled()
         && Module.minecraftClient.player != null
         && (
            Module.minecraftClient.player.getOffHandStack().getItem().equals(Items.FIRE_CHARGE)
               || Module.minecraftClient.player.getMainHandStack().getItem().equals(Items.FIRE_CHARGE)
         )) {
         this.fireballCooldownTicks = 10;
      }
   }

   public static boolean isBlockHidden(BlockPos blockPos) {
      StealerB.getObfuscatedState();
      BlockPos blockPos2 = blockPos;
      StealerB.getObfuscatedState();
      Rotation rotation;
      if (Module.minecraftClient.player != null && blockPos2 != null) {
         Direction direction = Direction.UP;
         BlockPos blockPos3 = blockPos2;
         Direction direction2 = direction;
         ClientPlayerEntity player = RotationUtil.client.player;
         if (blockPos3 != null && direction2 != null && player != null) {
            Vec3d eyePos = player.getEyePos();
            Vec3d randomPointOnBlockFace = RotationUtil.getRandomPointOnBlockFace(blockPos3, direction2);
            Vec3d vec3d = eyePos;
            Vec3d vec3d2 = randomPointOnBlockFace;
            Vec3d vec3d3 = vec3d2.subtract(vec3d);
            double d = vec3d3.x;
            double d2 = vec3d3.y;
            double d3 = vec3d3.z;
            float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
            float f2 = (float)Math.toDegrees(-Math.atan2(d2, Math.sqrt(d * d + d3 * d3)));
            rotation = new Rotation(f, f2);
         } else {
            rotation = new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch());
         }
      } else {
         rotation = new Rotation(0.0F, 0.0F);
      }

      Rotation rotation2 = rotation;
      ClientPlayerEntity player2 = Module.minecraftClient.player;
      float yaw = rotation2.yaw;
      float pitch = rotation2.pitch;
      Direction direction3 = Direction.UP;
      Predicate<BlockState> blockStates2 = AutoBucket::isReplaceableState;
      Direction direction4 = direction3;
      float f3 = pitch;
      float f4 = yaw;
      ClientPlayerEntity clientPlayerEntity = player2;
      PlayerEntity playerEntity = clientPlayerEntity;
      BlockPos blockPos4 = blockPos;
      Direction direction5 = direction4;
      boolean flag = false;
      Predicate<BlockState> blockStates = blockStates2;
      boolean flag2;
      if (playerEntity != null && direction5 != null) {
         BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f4, f3, blockStates);
         if (blockHitResult != null
            && blockPos4.getX() == blockHitResult.getBlockPos().getX()
            && blockPos4.getY() == blockHitResult.getBlockPos().getY()
            && blockPos4.getZ() == blockHitResult.getBlockPos().getZ()
            && (direction5 == blockHitResult.getSide() || !flag)) {
            flag2 = true;
         } else {
            flag2 = false;
         }
      } else {
         flag2 = false;
      }

      boolean flag3;
      if (!flag2) {
         flag3 = true;
      } else {
         flag3 = false;
      }

      return flag3;
   }

   public AutoBucket() {
      super(Category.Player, "AutoBucket", "我会落地水，");
   }

   public static double getVerticalDistanceTo(Box box, AutoBucket.BucketTarget bucketTarget) {
      return Vec3d.of(bucketTarget.getTargetPos()).squaredDistanceTo(box.getCenter().withAxis(Axis.Y, box.minY));
   }

   public static double getTargetY(AutoBucket.BucketTarget bucketTarget) {
      return (double)bucketTarget.targetPos.getY();
   }

   @EventTarget
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (RotationUtil.getCurrentRotation() != null) {
         if (this.mlgRotationPending) {
            BlockHitResult blockHitResult = BlockRaycastUtil.raycast(
               RotationUtil.getCurrentRotation().yaw, RotationUtil.getCurrentRotation().pitch, AutoBucket::isReplaceableBlock
            );
            if (blockHitResult == null) {
               if (Module.minecraftClient
                  .player
                  .getInventory()
                  .getStack(Module.minecraftClient.player.getInventory().selectedSlot)
                  .getItem()
                  .equals(Items.BUCKET)) {
                  this.bucketThrown = true;
               }

               if (this.previousSlot != -1) {
                  Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
                  this.previousSlot = -1;
               }

               return;
            }

            this.mlgRotationPending = false;
            Module.minecraftClient.crosshairTarget = blockHitResult;
            ActionResult actionResult = Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND);
            StateFlags.skipSlotSync = true;
            if (actionResult.isAccepted()) {
               Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
            }

            if (Module.minecraftClient.player.getInventory().getStack(Module.minecraftClient.player.getInventory().selectedSlot).getItem().equals(Items.BUCKET)
               )
             {
               this.bucketThrown = true;
            }

            if (this.previousSlot != -1) {
               Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
               this.previousSlot = -1;
            }
         }
      }
   }

   public static boolean isReplaceableBlock(BlockState blockState) {
      if (blockState.getBlock() instanceof FluidBlock) {
         return false;
      } else {
         Block block = blockState.getBlock();
         boolean flag;
         if (!(block instanceof PlantBlock)
            && !(block instanceof SnowBlock)
            && !(block instanceof AirBlock)
            && !(block instanceof ShortPlantBlock)
            && !(block instanceof FluidBlock)) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   public static boolean hasDifferentY(AutoBucket.BucketTarget bucketTarget, AutoBucket.BucketTarget bucketTarget2) {
      boolean flag;
      if (bucketTarget2.targetPos.getY() != bucketTarget.getTargetPos().getY()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static Boolean isPlayerAboveTarget(AutoBucket.BucketTarget bucketTarget) {
      boolean flag;
      if (!bucketTarget.fluidBox.contains(Module.minecraftClient.player.getPos())) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isReplaceableState(BlockState blockState) {
      if (blockState.getBlock() instanceof FluidBlock) {
         return false;
      } else {
         Block block = blockState.getBlock();
         boolean flag;
         if (!(block instanceof PlantBlock)
            && !(block instanceof SnowBlock)
            && !(block instanceof AirBlock)
            && !(block instanceof ShortPlantBlock)
            && !(block instanceof FluidBlock)) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.player != null && MovementUtil.setbackTickCounter >= 3) {
         if (this.fireballCooldownTicks > 0) {
            this.fireballCooldownTicks--;
         }

         if (!Module.minecraftClient.player.isCreative()) {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<LongJump> clazz = LongJump.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            if (!((LongJump)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
               if (!Module.minecraftClient.player.isUsingItem() && Module.minecraftClient.currentScreen == null) {
                  boolean flag;
                  label311: {
                     if (this.autoMLG.getValue()) {
                        StealerB.getObfuscatedState();
                        float f = this.minDistance.getValue().floatValue();
                        if (Module.minecraftClient.player.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
                           StatusEffectInstance statusEffect = Module.minecraftClient.player.getStatusEffect(StatusEffects.JUMP_BOOST);
                           if (statusEffect != null) {
                              int n = statusEffect.getAmplifier() + 1;
                              f += (float)n;
                           }
                        }

                        boolean flag2;
                        if (Module.minecraftClient.player.fallDistance > f) {
                           flag2 = true;
                        } else {
                           flag2 = false;
                        }

                        if (flag2 && !Module.minecraftClient.player.isInsideWaterOrBubbleColumn()) {
                           int n2 = (int)Math.ceil(Module.minecraftClient.player.getVelocity().y * Module.minecraftClient.player.getVelocity().y);
                           long l = 7523263079124L;
                           int n3 = n2;
                           int n4 = n3;
                           StealerB.getObfuscatedState();
                           ArrayList bucketTargets = new ArrayList();

                           for (int i = -((int)Math.ceil(Module.minecraftClient.player.getVelocity().x * Module.minecraftClient.player.getVelocity().x));
                              i <= (int)Math.ceil(Module.minecraftClient.player.getVelocity().x * Module.minecraftClient.player.getVelocity().x);
                              i++
                           ) {
                              for (int j = -((int)Math.ceil(Module.minecraftClient.player.getVelocity().z * Module.minecraftClient.player.getVelocity().z));
                                 j <= (int)Math.ceil(Module.minecraftClient.player.getVelocity().z * Module.minecraftClient.player.getVelocity().z);
                                 j++
                              ) {
                                 for (int k = 0; k <= n4; k++) {
                                    BlockPos blockPoses = Module.minecraftClient.player.getBlockPos().add(i, 0, j).down(k);
                                    BlockState blockState = Module.minecraftClient.world.getBlockState(blockPoses);
                                    Box box = new Box(blockPoses).withMaxY((double)(blockPoses.getY() + 3));
                                    if (box.intersects(Module.minecraftClient.player.getBoundingBox()) && !blockState.isAir()) {
                                       bucketTargets.add(new AutoBucket.BucketTarget(blockPoses, box, new AtomicBoolean(false)));
                                    }
                                 }
                              }
                           }

                           if (!bucketTargets.isEmpty()) {
                              flag = true;
                              break label311;
                           }
                        }
                     }

                     flag = false;
                  }

                  boolean flag3;
                  label283: {
                     if (this.antiFire.getValue()
                        && Module.minecraftClient.player.isOnFire()
                        && !Module.minecraftClient.player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)
                        && !Module.minecraftClient.player.isInsideWaterOrBubbleColumn()) {
                        StealerB.getObfuscatedState();
                        boolean flag4;
                        if (!this.antiPause.getValue()) {
                           flag4 = false;
                        } else {
                           boolean flag5;
                           ModuleManager moduleManager3;
                           label275: {
                              moduleManager3 = Southside.INSTANCE.getModuleManager();
                              if (KillAura.entity != null) {
                                 double d = (double)Module.minecraftClient.player.distanceTo(KillAura.entity);
                                 Class<KillAura> clazz3 = KillAura.class;
                                 Class clazz4 = clazz3;
                                 if (d
                                    <= ((KillAura)moduleManager3.modules
                                          .stream()
                                          .filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x))
                                          .findFirst()
                                          .orElseThrow())
                                       .range
                                       .getValue()
                                       .doubleValue()) {
                                    flag5 = true;
                                    break label275;
                                 }
                              }

                              flag5 = false;
                           }

                           Class<Velocity> clazz5 = Velocity.class;
                           Class clazz6 = clazz5;
                           boolean flag6;
                           if (((Velocity)moduleManager3.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x)).findFirst().orElseThrow())
                                 .isEnabled()
                              && Velocity.velocityHeld) {
                              flag6 = true;
                           } else {
                              flag6 = false;
                           }

                           if (!flag5 && !flag6) {
                              flag4 = false;
                           } else {
                              flag4 = true;
                           }
                        }

                        if (!flag4 && this.fireballCooldownTicks <= 0) {
                           flag3 = true;
                           break label283;
                        }
                     }

                     flag3 = false;
                  }

                  boolean flag7;
                  if (!flag && !flag3) {
                     flag7 = false;
                  } else {
                     flag7 = true;
                  }

                  boolean flag8 = flag7;
                  if (flag7) {
                     Item item = Items.WATER_BUCKET;
                     Item item2 = item;
                     StealerB.getObfuscatedState();
                     int n5 = 0;

                     int n6;
                     while (true) {
                        if (n5 >= 9) {
                           n6 = -1;
                           break;
                        }

                        ItemStack stack = Module.minecraftClient.player.getInventory().getStack(n5);
                        if (stack != null && stack.getItem() == item2) {
                           n6 = n5;
                           break;
                        }

                        n5++;
                     }

                     if (n6 == -1) {
                        flag8 = false;
                     }

                     if (n6 != -1) {
                        this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
                        StealerB.getObfuscatedState();
                        ArrayList<AutoBucket.BucketTarget> bucketTargets2 = new ArrayList<>();
                        Box boundingBox = Module.minecraftClient.player.getBoundingBox();
                        boundingBox.offset(Module.minecraftClient.player.getVelocity());

                        for (int m = -((int)Math.ceil(Module.minecraftClient.player.getVelocity().x * Module.minecraftClient.player.getVelocity().x));
                           m <= (int)Math.ceil(Module.minecraftClient.player.getVelocity().x * Module.minecraftClient.player.getVelocity().x);
                           m++
                        ) {
                           for (int index = -((int)Math.ceil(Module.minecraftClient.player.getVelocity().z * Module.minecraftClient.player.getVelocity().z));
                              index <= (int)Math.ceil(Module.minecraftClient.player.getVelocity().z * Module.minecraftClient.player.getVelocity().z);
                              index++
                           ) {
                              for (int index2 = 0;
                                 index2 <= (int)Math.ceil(Module.minecraftClient.player.getVelocity().y * Module.minecraftClient.player.getVelocity().y);
                                 index2++
                              ) {
                                 BlockPos blockPos = Module.minecraftClient.player.getBlockPos().add(m, 0, index).down(index2);
                                 BlockState blockState2 = Module.minecraftClient.world.getBlockState(blockPos);
                                 Box box2 = new Box(blockPos).withMaxY((double)(blockPos.getY() + 3));
                                 if (box2.intersects(boundingBox) && !blockState2.isAir()) {
                                    bucketTargets2.add(new AutoBucket.BucketTarget(blockPos, box2, new AtomicBoolean(false)));
                                 }
                              }
                           }
                        }

                        bucketTargets2.sort(Comparator.comparingDouble(AutoBucket::getTargetY));
                        Collections.reverse(bucketTargets2);
                        AutoBucket.BucketTarget first = (AutoBucket.BucketTarget)bucketTargets2.getFirst();
                        bucketTargets2.removeIf(var1x -> hasDifferentY(first, var1x));
                        bucketTargets2.sort(Comparator.comparingDouble(var1x -> getVerticalDistanceTo(boundingBox, var1x)));
                        bucketTargets2.sort(Comparator.comparing(AutoBucket::isPlayerAboveTarget));
                        AutoBucket.BucketTarget first2 = (AutoBucket.BucketTarget)bucketTargets2.getFirst();
                        BlockPos targetPos = first2.getTargetPos();
                        BlockPos blockPos2 = targetPos;
                        StealerB.getObfuscatedState();
                        Rotation rotation;
                        if (Module.minecraftClient.player != null && blockPos2 != null) {
                           Direction direction = Direction.UP;
                           BlockPos blockPos3 = blockPos2;
                           Direction direction2 = direction;
                           ClientPlayerEntity player = RotationUtil.client.player;
                           if (blockPos3 != null && direction2 != null && player != null) {
                              Vec3d eyePos = player.getEyePos();
                              Vec3d randomPointOnBlockFace = RotationUtil.getRandomPointOnBlockFace(blockPos3, direction2);
                              Vec3d vec3d = eyePos;
                              Vec3d vec3d2 = randomPointOnBlockFace;
                              Vec3d vec3d3 = vec3d2.subtract(vec3d);
                              double d2 = vec3d3.x;
                              double d3 = vec3d3.y;
                              double d4 = vec3d3.z;
                              float f2 = (float)Math.toDegrees(Math.atan2(d4, d2)) - 90.0F;
                              float f3 = (float)Math.toDegrees(-Math.atan2(d3, Math.sqrt(d2 * d2 + d4 * d4)));
                              rotation = new Rotation(f2, f3);
                           } else {
                              rotation = new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch());
                           }
                        } else {
                           rotation = new Rotation(0.0F, 0.0F);
                        }

                        if (first2.getFlag().get()) {
                           rotation.setPitch(Module.minecraftClient.player.getYaw());
                           rotation.setYaw(90.0F);
                        }

                        Module.minecraftClient.player.getInventory().selectedSlot = n6;
                        Rotation rotation2 = rotation;
                        int keyIndex = this.getKeyIndex();
                        Rotation rotation3 = rotation2;
                        RotationUtil.rotationCandidates.add(new Pair<>(rotation3, keyIndex));
                        this.mlgRotationPending = true;
                        this.bucketThrown = true;
                     }
                  }

                  if (!flag8) {
                     StealerB.getObfuscatedState();
                     int n7 = 0;

                     boolean flag9;
                     while (true) {
                        if (n7 >= 9) {
                           flag9 = false;
                           break;
                        }

                        ItemStack stack2 = Module.minecraftClient.player.getInventory().getStack(n7);
                        if (stack2 != null && stack2.getItem() == Items.BUCKET) {
                           flag9 = true;
                           break;
                        }

                        n7++;
                     }

                     if (flag9 && this.bucketThrown) {
                        StealerB.getObfuscatedState();
                        this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
                        Item item3 = Items.BUCKET;
                        Item item4 = item3;
                        StealerB.getObfuscatedState();
                        int n8 = 0;

                        int n9;
                        while (true) {
                           if (n8 >= 9) {
                              n9 = -1;
                              break;
                           }

                           ItemStack stack3 = Module.minecraftClient.player.getInventory().getStack(n8);
                           if (stack3 != null && stack3.getItem() == item4) {
                              n9 = n8;
                              break;
                           }

                           n8++;
                        }

                        Integer integer = n9;
                        int n10 = integer;
                        if (n10 != -1) {
                           World world = Module.minecraftClient.player.getWorld();
                           BlockPos blockPos4 = Module.minecraftClient.player.getBlockPos();
                           double blockInteractionRange = Module.minecraftClient.player.getBlockInteractionRange();
                           int n11 = (int)Math.ceil(blockInteractionRange);
                           ArrayList<BlockPos> blockPoses = new ArrayList<>();
                           StealerB.getObfuscatedState();

                           for (int index3 = -n11; index3 <= n11; index3++) {
                              for (int index4 = -n11; index4 <= n11; index4++) {
                                 for (int index5 = -n11; index5 <= n11; index5++) {
                                    BlockPos blockPos5 = blockPos4.add(index3, index4, index5);
                                    FluidState fluidState = world.getFluidState(blockPos5);
                                    if (fluidState.isStill() && fluidState.getFluid() == Fluids.WATER) {
                                       blockPoses.add(blockPos5);
                                    }
                                 }
                              }
                           }

                           blockPoses.removeIf(AutoBucket::isBlockHidden);
                           BlockPos blockPos6;
                           if (blockPoses.isEmpty()) {
                              blockPos6 = null;
                           } else {
                              blockPos6 = blockPoses.getFirst();
                           }

                           if (blockPos6 != null) {
                              BlockPos blockPos7 = blockPos6;
                              StealerB.getObfuscatedState();
                              Rotation rotation4;
                              if (Module.minecraftClient.player != null && blockPos7 != null) {
                                 Direction direction3 = Direction.UP;
                                 BlockPos blockPos8 = blockPos7;
                                 Direction direction4 = direction3;
                                 ClientPlayerEntity player2 = RotationUtil.client.player;
                                 if (blockPos8 != null && direction4 != null && player2 != null) {
                                    Vec3d eyePos2 = player2.getEyePos();
                                    Vec3d randomPointOnBlockFace2 = RotationUtil.getRandomPointOnBlockFace(blockPos8, direction4);
                                    Vec3d vec3d4 = eyePos2;
                                    Vec3d vec3d5 = randomPointOnBlockFace2;
                                    Vec3d vec3d6 = vec3d5.subtract(vec3d4);
                                    double d5 = vec3d6.x;
                                    double d6 = vec3d6.y;
                                    double d7 = vec3d6.z;
                                    float f4 = (float)Math.toDegrees(Math.atan2(d7, d5)) - 90.0F;
                                    float f5 = (float)Math.toDegrees(-Math.atan2(d6, Math.sqrt(d5 * d5 + d7 * d7)));
                                    rotation4 = new Rotation(f4, f5);
                                 } else {
                                    rotation4 = new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch());
                                 }
                              } else {
                                 rotation4 = new Rotation(0.0F, 0.0F);
                              }

                              Module.minecraftClient.player.getInventory().selectedSlot = n10;
                              Rotation rotation5 = rotation4;
                              int keyIndex2 = this.getKeyIndex();
                              Rotation rotation6 = rotation5;
                              RotationUtil.rotationCandidates.add(new Pair<>(rotation6, keyIndex2));
                              this.mlgRotationPending = true;
                              this.bucketThrown = false;
                           }
                        }
                     }
                  }

                  return;
               }

               return;
            }
         }
      }
   }

   public static record BucketTarget(BlockPos targetPos, Box fluidBox, AtomicBoolean atomicBoolean) {

      public AtomicBoolean getFlag() {
         return this.atomicBoolean;
      }

      public BlockPos getTargetPos() {
         return this.targetPos;
      }

      public Box getFluidBox() {
         return this.fluidBox;
      }
   }
}
