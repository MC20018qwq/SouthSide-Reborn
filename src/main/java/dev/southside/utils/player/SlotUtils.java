/*
 * Slot mapping adapted from Meteor Client v0.5.8 SlotUtils.
 * Copyright (c) Meteor Development.
 * https://github.com/MeteorDevelopment/meteor-client
 */
package dev.southside.utils.player;

import dev.southside.utils.MinecraftInstance;

import dev.southside.mixin.CreativeInventoryScreenAccessor;
import dev.southside.mixin.HorseScreenHandlerAccessor;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CactusBlock;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ScaffoldingBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.entity.mob.SkeletonHorseEntity;
import net.minecraft.entity.mob.ZombieHorseEntity;
import net.minecraft.entity.passive.AbstractDonkeyEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.screen.BlastFurnaceScreenHandler;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.CartographyTableScreenHandler;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.HorseScreenHandler;
import net.minecraft.screen.LecternScreenHandler;
import net.minecraft.screen.LoomScreenHandler;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.SmokerScreenHandler;
import net.minecraft.screen.StonecutterScreenHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;

public class SlotUtils implements MinecraftInstance {
   public static final int HOTBAR_START = 0;
   public static final int HOTBAR_END = 8;
   public static final int OFFHAND = 45;
   public static final int MAIN_START = 9;
   public static final int MAIN_END = 35;
   public static final int ARMOR_START = 36;
   public static final int ARMOR_END = 39;

   public static int toScreenSlot(int inventorySlot) {
      if (client.player == null) {
         return -1;
      }
      ScreenHandler handler = client.player.currentScreenHandler;
      if (handler instanceof PlayerScreenHandler) {
         return mapPlayerInventorySlot(inventorySlot);
      } else if (handler instanceof CreativeInventoryScreen.CreativeScreenHandler) {
         return mapCreativeSlot(inventorySlot);
      } else if (handler instanceof GenericContainerScreenHandler container) {
         return mapContainerSlotByRows(inventorySlot, container.getRows());
      } else if (handler instanceof CraftingScreenHandler) {
         return mapCraftingSlot(inventorySlot);
      } else if (handler instanceof FurnaceScreenHandler || handler instanceof BlastFurnaceScreenHandler || handler instanceof SmokerScreenHandler) {
         return mapFurnaceLikeSlot(inventorySlot);
      } else if (handler instanceof Generic3x3ContainerScreenHandler) {
         return mapGeneric3x3Slot(inventorySlot);
      } else if (handler instanceof EnchantmentScreenHandler) {
         return mapEnchantmentSlot(inventorySlot);
      } else if (handler instanceof BrewingStandScreenHandler) {
         return mapBrewingStandSlot(inventorySlot);
      } else if (handler instanceof MerchantScreenHandler) {
         return mapMerchantSlot(inventorySlot);
      } else if (handler instanceof BeaconScreenHandler) {
         return mapBeaconSlot(inventorySlot);
      } else if (handler instanceof AnvilScreenHandler) {
         return mapAnvilSlot(inventorySlot);
      } else if (handler instanceof HopperScreenHandler) {
         return mapHopperSlot(inventorySlot);
      } else if (handler instanceof ShulkerBoxScreenHandler) {
         return mapContainerSlotByRows(inventorySlot, 3);
      } else if (handler instanceof HorseScreenHandler) {
         return mapHorseSlot(handler, inventorySlot);
      } else if (handler instanceof CartographyTableScreenHandler) {
         return mapCartographySlot(inventorySlot);
      } else if (handler instanceof GrindstoneScreenHandler) {
         return mapGrindstoneSlot(inventorySlot);
      } else if (handler instanceof LecternScreenHandler) {
         return -1;
      } else if (handler instanceof LoomScreenHandler) {
         return mapLoomSlot(inventorySlot);
      } else if (handler instanceof StonecutterScreenHandler) {
         return mapStonecutterSlot(inventorySlot);
      }
      return -1;
   }

   public static boolean isArmor(int slot) {
      return slot >= ARMOR_START && slot <= ARMOR_END;
   }

   private static int mapStorageSlots(int inventorySlot, int containerSlots) {
      if (isHotbar(inventorySlot)) {
         return containerSlots + 27 + inventorySlot;
      }
      return isMain(inventorySlot) ? containerSlots + inventorySlot - MAIN_START : -1;
   }

   public static int mapStonecutterSlot(int slot) {
      return mapStorageSlots(slot, 2);
   }

   public static int mapPlayerInventorySlot(int slot) {
      if (isHotbar(slot)) {
         return 36 + slot;
      }
      return isArmor(slot) ? 5 + slot - ARMOR_START : slot;
   }

   public static int mapBeaconSlot(int slot) {
      return mapStorageSlots(slot, 1);
   }

   public static boolean isFullCubeBlock(Block block) {
      BlockState defaultState = block.getDefaultState();
      if (!(block instanceof FallingBlock)
         && !(block instanceof AirBlock)
         && !(block instanceof FluidBlock)
         && !(block instanceof ScaffoldingBlock)
         && !(block instanceof TorchBlock)
         && !(block instanceof CarpetBlock)
         && !(block instanceof DoorBlock)
         && !(block instanceof TrapdoorBlock)
         && !(block instanceof FenceBlock)
         && !(block instanceof WallBlock)
         && !(block instanceof PaneBlock)
         && !(block instanceof SlabBlock)
         && !(block instanceof StairsBlock)
         && !(block instanceof PlantBlock)
         && !(block instanceof SugarCaneBlock)
         && !(block instanceof TntBlock)
         && !(block instanceof CactusBlock)
         && !(block instanceof CampfireBlock)) {
         VoxelShape collisionShape = defaultState.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
         return Block.isShapeFullCube(collisionShape);
      } else {
         return false;
      }
   }

   public static int mapCraftingSlot(int slot) {
      return mapStorageSlots(slot, 10);
   }

   public static boolean isGoodForBridging(Item item) {
      return item instanceof BlockItem blockItem && isFullCubeBlock(blockItem.getBlock());
   }

   public static int mapContainerSlotByRows(int slot, int rows) {
      return mapStorageSlots(slot, rows * 9);
   }

   public static boolean isHotbar(int slot) {
      return slot >= HOTBAR_START && slot <= HOTBAR_END;
   }

   public static int mapGrindstoneSlot(int slot) {
      return mapStorageSlots(slot, 3);
   }

   public static int mapAnvilSlot(int slot) {
      return mapStorageSlots(slot, 3);
   }

   public static int mapGeneric3x3Slot(int slot) {
      return mapStorageSlots(slot, 9);
   }

   public static int mapLoomSlot(int slot) {
      return mapStorageSlots(slot, 4);
   }

   public static int mapHopperSlot(int slot) {
      return mapStorageSlots(slot, 5);
   }

   public static int mapEnchantmentSlot(int slot) {
      return mapStorageSlots(slot, 2);
   }

   public static int mapCreativeSlot(int slot) {
      return client.currentScreen instanceof CreativeInventoryScreen
            && CreativeInventoryScreenAccessor.getSelectedTab() == Registries.ITEM_GROUP.get(ItemGroups.INVENTORY)
         ? mapPlayerInventorySlot(slot)
         : -1;
   }

   public static int mapFurnaceLikeSlot(int slot) {
      return mapStorageSlots(slot, 3);
   }

   public static int mapMerchantSlot(int slot) {
      return mapStorageSlots(slot, 3);
   }

   public static int mapBrewingStandSlot(int slot) {
      return mapStorageSlots(slot, 5);
   }

   public static boolean isMain(int slot) {
      return slot >= MAIN_START && slot <= MAIN_END;
   }

   public static int mapCartographySlot(int slot) {
      return mapStorageSlots(slot, 3);
   }

   public static int mapHorseSlot(ScreenHandler screenHandler, int slot) {
      AbstractHorseEntity entity = ((HorseScreenHandlerAccessor)screenHandler).getEntity();
      if (entity instanceof LlamaEntity llamaEntity) {
         return mapStorageSlots(slot, 3 + 3 * llamaEntity.getStrength());
      } else if (entity instanceof HorseEntity || entity instanceof SkeletonHorseEntity || entity instanceof ZombieHorseEntity) {
         return mapStorageSlots(slot, 2);
      } else if (entity instanceof AbstractDonkeyEntity donkey) {
         return mapStorageSlots(slot, donkey.hasChest() ? 17 : 2);
      }
      return -1;
   }
}
