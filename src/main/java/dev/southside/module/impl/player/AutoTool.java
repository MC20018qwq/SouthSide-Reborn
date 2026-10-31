package dev.southside.module.impl.player;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.UpdateHeldItemsEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.AttackCounter;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.ItemUtil;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.network.PacketDispatcher;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public class AutoTool extends Module {
   public final BooleanSetting autoWeapon = new BooleanSetting("AutoWeapon", false);
   public final BooleanSetting shieldBreak = new BooleanSetting("ShieldBreak", false);
   public final BooleanSetting maceOnFall = new BooleanSetting("Mace on Fall", true);
   public final NumberSetting maceFallDistance = new NumberSetting("Mace Fall Distance", 4, 2, 10, 1);
   public final BooleanSetting checkGoldenAxe = new BooleanSetting("Check Golden Axe", true);
   public final BooleanSetting spoofItem = new BooleanSetting("Spoof Item", true);
   public final NumberSetting returnDelay = new NumberSetting("Return Delay", 2, 0, 10, 1);
   public int previousSlot = -1;
   public int currentToolSlot = -1;
   public int returnDelayTicks = 0;
   public boolean shieldBreakAttack;
   public boolean shieldBreakAttacked;
   public boolean miningToolSwitched = false;

   public int findMaceSlot() {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
         if (!stack.isEmpty() && stack.getItem() instanceof MaceItem) {
            return i;
         }
      }

      return -1;
   }

   public boolean hasShield(PlayerEntity playerEntity) {
      boolean flag;
      if (!(playerEntity.getMainHandStack().getItem() instanceof ShieldItem) && !(playerEntity.getOffHandStack().getItem() instanceof ShieldItem)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public void resetState() {
      this.previousSlot = -1;
      this.currentToolSlot = -1;
      this.returnDelayTicks = 0;
      this.miningToolSwitched = false;
   }

   public int getBestAxeSlot() {
      if (Module.minecraftClient.player == null) {
         return -1;
      } else {
         ItemStack bestAxe = this.getBestAxe();
         if (bestAxe == null) {
            return -1;
         } else {
            for (int i = 0; i <= 9; i++) {
               ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
               if (stack == bestAxe) {
                  return i;
               }
            }

            return -1;
         }
      }
   }

   public Boolean isMaceOnFallDisabled() {
      boolean flag;
      if (this.autoWeapon.getValue() && this.maceOnFall.getValue()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public void switchAutoWeapon() {
      if (this.autoWeapon.getValue() && Module.minecraftClient.player != null) {
         ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
         if (!this.isWeaponItem(mainHandStack)) {
            if (this.maceOnFall.getValue() && Module.minecraftClient.player.fallDistance > this.maceFallDistance.getValue().floatValue()) {
               int maceSlot = this.findMaceSlot();
               if (maceSlot != -1) {
                  if (Module.minecraftClient.player.getInventory().selectedSlot != maceSlot) {
                     Module.minecraftClient.player.getInventory().selectedSlot = maceSlot;
                  }

                  return;
               }
            }

            int bestWeaponSlot = this.findBestWeaponSlot();
            if (bestWeaponSlot != -1 && Module.minecraftClient.player.getInventory().selectedSlot != bestWeaponSlot) {
               Module.minecraftClient.player.getInventory().selectedSlot = bestWeaponSlot;
            }
         }
      }
   }

   public boolean isShieldBlocking(PlayerEntity playerEntity) {
      boolean flag;
      if (playerEntity.isBlocking() && this.hasShield(playerEntity)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public int findBestToolForBlock(BlockPos blockPos) {
      ClientPlayerEntity player = Module.minecraftClient.player;
      float f = 0.0F;
      int n = -1;

      for (int i = 0; i < 9; i++) {
         ItemStack stack = player.getInventory().getStack(i);
         if (!stack.isEmpty()) {
            if (this.checkGoldenAxe.getValue()) {
               ItemStack itemStack = stack;
               boolean flag;
               if (itemStack.isEmpty()) {
                  flag = false;
               } else {
                  String string = itemStack.getName().getString();
                  if (string.contains("一刀")) {
                     flag = true;
                  } else if (itemStack.getComponents() != null && itemStack.getComponents().toString().contains("一刀")) {
                     flag = true;
                  } else if (itemStack.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack) > 100) {
                     flag = true;
                  } else {
                     flag = false;
                  }
               }

               if (flag) {
                  continue;
               }
            }

            float f2 = stack.getMiningSpeedMultiplier(Module.minecraftClient.world.getBlockState(blockPos));
            if (f2 > f) {
               f = f2;
               n = i;
            }
         }
      }

      int n2;
      if (f > 1.0F) {
         n2 = n;
      } else {
         n2 = -1;
      }

      return n2;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.maceOnFall.getName(), this::isAutoWeaponDisabled);
      this.addOptionVisibilitySupplier(24850799458744L, this.maceFallDistance.getName(), this::isMaceOnFallDisabled);
   }

   public ItemStack getBestAxe() {
      if (Module.minecraftClient.player == null) {
         return null;
      } else {
         ItemStack itemStack = null;

         for (int i = 0; i <= 9; i++) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            if (stack.getItem() instanceof AxeItem) {
               ItemStack itemStack2 = itemStack;
               float f = 0.0F;
               float f2;
               if (itemStack2 == null) {
                  f2 = 0.0F;
               } else if (itemStack2.isEmpty()) {
                  f2 = 0.0F;
               } else {
                  if (itemStack2.getItem() instanceof AxeItem && ItemUtil.afp$p(itemStack2)) {
                     Hand hand = Hand.MAIN_HAND;
                     RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
                     Float floatValue = f;
                     ItemStack itemStack3 = itemStack2;
                     RegistryEntry registryEntry2 = registryEntry;
                     Hand hand2 = hand;
                     EquipmentSlot equipmentSlot;
                     if (hand2.equals(Hand.MAIN_HAND)) {
                        equipmentSlot = EquipmentSlot.MAINHAND;
                     } else {
                        equipmentSlot = EquipmentSlot.OFFHAND;
                     }

                     double d;
                     if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
                        d = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
                     } else {
                        d = 0.0;
                     }

                     AttributeModifiersComponent orDefault = itemStack3.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                     Double doubleValue = orDefault.applyOperations(d, equipmentSlot);
                     f = floatValue + (float)doubleValue.doubleValue();
                  }

                  int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2);
                  if (level > 0) {
                     f += 1.25F * (float)level;
                  }

                  f2 = f;
               }

               Float floatValue2 = f2;
               itemStack2 = stack;
               f = 0.0F;
               float f3;
               if (itemStack2 == null) {
                  f3 = 0.0F;
               } else if (itemStack2.isEmpty()) {
                  f3 = 0.0F;
               } else {
                  if (itemStack2.getItem() instanceof AxeItem && ItemUtil.afp$p(itemStack2)) {
                     Hand hand3 = Hand.MAIN_HAND;
                     RegistryEntry registryEntry3 = EntityAttributes.ATTACK_DAMAGE;
                     Float floatValue3 = f;
                     ItemStack itemStack4 = itemStack2;
                     RegistryEntry registryEntry4 = registryEntry3;
                     Hand hand4 = hand3;
                     EquipmentSlot equipmentSlot2;
                     if (hand4.equals(Hand.MAIN_HAND)) {
                        equipmentSlot2 = EquipmentSlot.MAINHAND;
                     } else {
                        equipmentSlot2 = EquipmentSlot.OFFHAND;
                     }

                     double d2;
                     if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry4)) {
                        d2 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry4);
                     } else {
                        d2 = 0.0;
                     }

                     AttributeModifiersComponent orDefault2 = itemStack4.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                     Double doubleValue2 = orDefault2.applyOperations(d2, equipmentSlot2);
                     f = floatValue3 + (float)doubleValue2.doubleValue();
                  }

                  int level2 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2);
                  if (level2 > 0) {
                     f += 1.25F * (float)level2;
                  }

                  f3 = f;
               }

               Float floatValue4 = f3;
               ItemStack itemStack5;
               if (floatValue2 > floatValue4) {
                  itemStack5 = itemStack;
               } else {
                  itemStack5 = stack;
               }

               itemStack = itemStack5;
            }
         }

         return itemStack;
      }
   }

   public BlockPos getTargetBlock() {
      return Module.minecraftClient.crosshairTarget instanceof BlockHitResult blockHitResult ? blockHitResult.getBlockPos() : null;
   }

   public int findBestWeaponSlot() {
      ClientPlayerEntity player = Module.minecraftClient.player;
      int n = -1;
      float f = -1.0F;

      for (int i = 0; i < 9; i++) {
         ItemStack stack = player.getInventory().getStack(i);
         if (!stack.isEmpty()) {
            float f2 = 0.0F;
            float f3;
            if (stack.getItem() instanceof SwordItem) {
               float f4 = 0.0F;
               float f5;
               if (stack == null) {
                  f5 = 0.0F;
               } else if (stack.isEmpty()) {
                  f5 = 0.0F;
               } else {
                  if (stack.getItem() instanceof SwordItem) {
                     Hand hand = Hand.MAIN_HAND;
                     RegistryEntry registryEntry = EntityAttributes.ATTACK_DAMAGE;
                     Float floatValue = f4;
                     ItemStack itemStack = stack;
                     RegistryEntry registryEntry2 = registryEntry;
                     Hand hand2 = hand;
                     EquipmentSlot equipmentSlot;
                     if (hand2.equals(Hand.MAIN_HAND)) {
                        equipmentSlot = EquipmentSlot.MAINHAND;
                     } else {
                        equipmentSlot = EquipmentSlot.OFFHAND;
                     }

                     double d;
                     if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry2)) {
                        d = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry2);
                     } else {
                        d = 0.0;
                     }

                     AttributeModifiersComponent orDefault = itemStack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                     Double doubleValue = orDefault.applyOperations(d, equipmentSlot);
                     f4 = floatValue + (float)doubleValue.doubleValue();
                  }

                  int level = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, stack);
                  if (level > 0) {
                     f4 += 1.25F * (float)level;
                  }

                  f5 = f4;
               }

               f3 = f5;
            } else {
               if (!(stack.getItem() instanceof AxeItem)) {
                  continue;
               }

               ItemStack itemStack2 = stack;
               boolean flag;
               if (itemStack2.isEmpty()) {
                  flag = false;
               } else {
                  String string = itemStack2.getName().getString();
                  if (string.contains("一刀")) {
                     flag = true;
                  } else if (itemStack2.getComponents() != null && itemStack2.getComponents().toString().contains("一刀")) {
                     flag = true;
                  } else if (itemStack2.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack2) > 100) {
                     flag = true;
                  } else {
                     flag = false;
                  }
               }

               if (flag || !ItemUtil.afp$p(stack)) {
                  continue;
               }

               ItemStack itemStack3 = stack;
               float f6 = 0.0F;
               float f7;
               if (itemStack3 == null) {
                  f7 = 0.0F;
               } else if (itemStack3.isEmpty()) {
                  f7 = 0.0F;
               } else {
                  if (itemStack3.getItem() instanceof AxeItem && ItemUtil.afp$p(itemStack3)) {
                     Hand hand3 = Hand.MAIN_HAND;
                     RegistryEntry registryEntry3 = EntityAttributes.ATTACK_DAMAGE;
                     Float floatValue2 = f6;
                     ItemStack itemStack4 = itemStack3;
                     RegistryEntry registryEntry4 = registryEntry3;
                     Hand hand4 = hand3;
                     EquipmentSlot equipmentSlot2;
                     if (hand4.equals(Hand.MAIN_HAND)) {
                        equipmentSlot2 = EquipmentSlot.MAINHAND;
                     } else {
                        equipmentSlot2 = EquipmentSlot.OFFHAND;
                     }

                     double d2;
                     if (MinecraftInstance.client.player.getAttributes().hasAttribute(registryEntry4)) {
                        d2 = MinecraftInstance.client.player.getAttributeBaseValue(registryEntry4);
                     } else {
                        d2 = 0.0;
                     }

                     AttributeModifiersComponent orDefault2 = itemStack4.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
                     Double doubleValue2 = orDefault2.applyOperations(d2, equipmentSlot2);
                     f6 = floatValue2 + (float)doubleValue2.doubleValue();
                  }

                  int level2 = EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack3);
                  if (level2 > 0) {
                     f6 += 1.25F * (float)level2;
                  }

                  f7 = f6;
               }

               f3 = f7;
            }

            if (f3 > f) {
               f = f3;
               n = i;
            }
         }
      }

      return n;
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (this.shieldBreak.getValue() && this.shieldBreakAttack && this.shieldBreakAttacked) {
            if (this.previousSlot != -1) {
               Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
               this.previousSlot = -1;
            }

            this.shieldBreakAttack = this.shieldBreakAttacked = false;
         }

         if (Module.minecraftClient.interactionManager != null && Module.minecraftClient.interactionManager.isBreakingBlock()) {
            BlockPos targetBlock = this.getTargetBlock();
            if (targetBlock == null) {
               return;
            }

            if (!this.miningToolSwitched) {
               this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
               this.miningToolSwitched = true;
               this.returnDelayTicks = 0;
            }

            int n = this.findBestToolForBlock(targetBlock);
            if (n != -1 && n != this.currentToolSlot) {
               this.currentToolSlot = n;
               if (Module.minecraftClient.player.getInventory().selectedSlot != n) {
                  Module.minecraftClient.player.getInventory().selectedSlot = n;
               }
            }
         } else if (this.miningToolSwitched) {
            this.returnDelayTicks++;
            if (this.returnDelayTicks >= this.returnDelay.getValue().intValue()) {
               if (this.previousSlot != -1 && Module.minecraftClient.player.getInventory().selectedSlot != this.previousSlot) {
                  Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
               }

               this.resetState();
            }
         }
      }
   }

   @EventTarget
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.interactionManager != null) {
         if (attackEntityEvent.fmv$1 == EventPhase.PRE) {
            if (this.shieldBreak.getValue() && attackEntityEvent.entity instanceof PlayerEntity playerEntity && this.isShieldBlocking(playerEntity) && this.getBestAxeSlot() != -1) {
               this.currentToolSlot = this.getBestAxeSlot();
            }

            if (this.shieldBreak.getValue() && this.currentToolSlot == this.getBestAxeSlot() && this.currentToolSlot != -1) {
               this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
               Module.minecraftClient.player.getInventory().selectedSlot = this.currentToolSlot;
            }

            if (this.shieldBreak.getValue() && Module.minecraftClient.player.getMainHandStack() == this.getBestAxe() && this.getBestAxeSlot() != -1) {
               attackEntityEvent.setCancelled(true);

               for (int i = 0; i < 2; i++) {
                  if (Module.minecraftClient.attackCooldown > 0) {
                     return;
                  }

                  if (Module.minecraftClient.crosshairTarget == null) {
                     if (Module.minecraftClient.interactionManager.hasLimitedAttackSpeed()) {
                        Module.minecraftClient.attackCooldown = 10;
                     }

                     return;
                  }

                  Module.minecraftClient.interactionManager.syncSelectedSlot();
                  PacketDispatcher.sendPacket(PlayerInteractEntityC2SPacket.attack(attackEntityEvent.entity, Module.minecraftClient.player.isSneaking()));
                  Module.minecraftClient.player.attack(attackEntityEvent.entity);
                  Module.minecraftClient.player.resetLastAttackedTicks();
                  Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
                  AttackCounter.instance.recordAttack();
                  this.shieldBreakAttack = true;
               }
            }

            if (attackEntityEvent.entity instanceof PlayerEntity) {
               this.switchAutoWeapon();
            }
         }
      }
   }

   @EventTarget
   public void onUpdateHeldItems(UpdateHeldItemsEvent updateHeldItemsEvent) {
      if (this.spoofItem.getValue() && updateHeldItemsEvent.getHand() == Hand.MAIN_HAND && this.miningToolSwitched && this.previousSlot != -1) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(this.previousSlot);
         if (!stack.isEmpty()) {
            updateHeldItemsEvent.setItemStack(stack);
         }
      }
   }

   public Boolean isAutoWeaponDisabled() {
      boolean flag;
      if (!this.autoWeapon.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (Module.minecraftClient.player != null) {
         if (packetEvent.getPacket() instanceof PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket
            && playerInteractEntityC2SPacket.type.getType() == InteractType.ATTACK
            && Module.minecraftClient.player.getMainHandStack() == this.getBestAxe()
            && this.shieldBreak.getValue()) {
            this.shieldBreakAttacked = true;
         }
      }
   }

   public boolean isWeaponItem(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return false;
      } else {
         ItemStack itemStack2 = itemStack;
         boolean flag;
         if (itemStack2.isEmpty()) {
            flag = false;
         } else if (itemStack2.getItem() == Items.END_CRYSTAL) {
            flag = true;
         } else {
            flag = false;
         }

         if (!flag) {
            ItemStack itemStack3 = itemStack;
            boolean flag2;
            if (itemStack3.isEmpty()) {
               flag2 = false;
            } else if (itemStack3.getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
               flag2 = true;
            } else {
               flag2 = false;
            }

            if (!flag2) {
               itemStack3 = itemStack;
               boolean flag3;
               if (itemStack3.isEmpty()) {
                  flag3 = false;
               } else {
                  String string = itemStack3.getName().getString();
                  if (string.contains("一刀")) {
                     flag3 = true;
                  } else if (itemStack3.getComponents() != null && itemStack3.getComponents().toString().contains("一刀")) {
                     flag3 = true;
                  } else if (itemStack3.getItem() == Items.GOLDEN_AXE && EnchantmentUtil.getLevel(Enchantments.SHARPNESS, itemStack3) > 100) {
                     flag3 = true;
                  } else {
                     flag3 = false;
                  }
               }

               if (!flag3) {
                  itemStack3 = itemStack;
                  boolean flag4;
                  if (itemStack3.isEmpty()) {
                     flag4 = false;
                  } else if (itemStack3.getItem() != Items.SLIME_BALL) {
                     flag4 = false;
                  } else if (!itemStack3.contains(DataComponentTypes.CUSTOM_NAME)) {
                     flag4 = true;
                  } else {
                     flag4 = false;
                  }

                  if (!flag4) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   public AutoTool() {
      super(Category.Player, "AutoTool", "自动打胶");
   }
}
