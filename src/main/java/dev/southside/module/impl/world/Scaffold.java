package dev.southside.module.impl.world;

import dev.southside.Southside;
import dev.southside.data.OneColor;
import dev.southside.data.PlacementTarget;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.EntityUpdateVelocityInvokeEvent;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.GetFovMultiplierEvent;
import dev.southside.event.impl.HandleInputEventsEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.event.impl.TickMovementEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.event.impl.UpdateHeldItemsEvent;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ChatUtil;
import dev.southside.util.ContainerSlotMapper;
import dev.southside.util.Pair;
import dev.southside.util.RandomUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.FreecamBridge;
import dev.southside.util.misc.StateFlags;
import dev.southside.util.misc.TimerSpeed;
import dev.southside.util.network.BlinkPacketQueue;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.network.PacketWrapper;
import dev.southside.util.player.MoveFixMode;
import dev.southside.util.player.MovementPredictor;
import dev.southside.util.player.MovementUtil;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.render.MeshBuffers;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import dev.southside.util.world.BlockRaycastUtil;
import java.awt.Color;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Predicate;
import lombok.SneakyThrows;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShortPlantBlock;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Scaffold extends Module {
   public final ModeSetting mode = new ModeSetting("Mode", "Telly", "Telly", "Snap", "Normal");
   public final BooleanSetting alwaysUpdateRotation = new BooleanSetting("Always Update Rotation", false);
   public final NumberSetting placeTick = new NumberSetting("PlaceTick", 1, 1, 5, 1);
   public final NumberSetting rotationTick = new NumberSetting("RotationTick", 1, 1, 5, 1);
   public final BooleanSetting spoofItem = new BooleanSetting("Spoof Item", true);
   public final BooleanSetting noSwing = new BooleanSetting("No Swing", false);
   public final BooleanSetting eagle = new BooleanSetting("Eagle", false);
   public final BooleanSetting snap = new BooleanSetting("Snap", false);
   public final BooleanSetting noUptelly = new BooleanSetting("No Uptelly", true);
   public final BooleanSetting godBridge = new BooleanSetting("GodBridge", false);
   public final BooleanSetting heypixelUpTelly = new BooleanSetting("Heypixel UpTelly", true);
   public final BooleanSetting safeMode = new BooleanSetting("Safe Mode", false);
   public final BooleanSetting testOnGround = new BooleanSetting("Test OnGround", false);
   public final BooleanSetting fixRotation = new BooleanSetting("Fix Rotation", true);
   public final BooleanSetting slowUpTelly = new BooleanSetting("SlowUpTelly", false);
   public final BooleanSetting blockFly = new BooleanSetting("Block Fly", false);
   public final BooleanSetting abuseRotation = new BooleanSetting("Abuse Rotation", true);
   public final ModeSetting blockSlotMode = new ModeSetting("Block Slot Mode", "Farthest", "Farthest", "Most Blocks");
   public final ModeSetting jumpMode = new ModeSetting("Jump Mode", "Normal", "Parkour", "Normal", "None");
   public final NumberSetting clutchSafeDistance = new NumberSetting("Clutch Safe Distance", 4.5, 1.0, 20288, 6821, 10986, 5.0, 0.25);
   public final NumberSetting eagleTick = new NumberSetting("EagleTick", 1, 1, 5, 1);
   public final NumberSetting keepEagleTick = new NumberSetting("KeepEagleTick", 1, 1, 5, 1);
   public final BooleanSetting debug = new BooleanSetting("Debug", false);
   public final BooleanSetting keepFoV = new BooleanSetting("Keep FoV", true);
   public final NumberSetting fov = new NumberSetting("Fov", 1.1, 1.0, 20288, 6821, 10986, 2.1, 0.05);
   public final BooleanSetting mark = new BooleanSetting("Mark", true);
   public final BooleanSetting duplicateRotPlace = new BooleanSetting("DuplicateRotPlace", true);
   public final BooleanSetting interactItemBeforePlace = new BooleanSetting("Interact Item Before Place", false);
   public final ColorSetting markSideColor = new ColorSetting("Mark Side Color", true, new OneColor(255, '\u0000', 255, 255, 70, 35638884458910L));
   public final ColorSetting markLineColor = new ColorSetting("Mark Line Color", true, new OneColor(255, '\u0000', 255, 255, 150, 35638884458910L));
   public final BooleanSetting blockCount = new BooleanSetting("BlockCount", "BlockCount", true);
   public final ModeSetting blockCountStyle = new ModeSetting("BlockCount Style", "Retro", "Retro", "Old");
   public final NumberSetting blockCountYOffset = new NumberSetting("BlockCount Y Offset", 0, 0, 200, 1);
   public static final List<Block> excludedBlocks = Arrays.asList(
      Blocks.ENCHANTING_TABLE,
      Blocks.OAK_SIGN,
      Blocks.CHEST,
      Blocks.ENDER_CHEST,
      Blocks.TRAPPED_CHEST,
      Blocks.ANVIL,
      Blocks.SAND,
      Blocks.COBWEB,
      Blocks.TORCH,
      Blocks.CRAFTING_TABLE,
      Blocks.FURNACE,
      Blocks.WATER_CAULDRON,
      Blocks.DISPENSER,
      Blocks.STONE_PRESSURE_PLATE,
      Blocks.BAMBOO_PRESSURE_PLATE,
      Blocks.NOTE_BLOCK,
      Blocks.DROPPER,
      Blocks.TNT,
      Blocks.REDSTONE_TORCH,
      Blocks.DAYLIGHT_DETECTOR,
      Blocks.OAK_SIGN,
      Blocks.BIRCH_SIGN,
      Blocks.SPRUCE_SIGN,
      Blocks.JUNGLE_SIGN,
      Blocks.ACACIA_SIGN,
      Blocks.DARK_OAK_SIGN,
      Blocks.MANGROVE_SIGN,
      Blocks.CHERRY_SIGN,
      Blocks.BAMBOO_SIGN,
      Blocks.CRIMSON_SIGN,
      Blocks.WARPED_SIGN,
      Blocks.OAK_HANGING_SIGN,
      Blocks.BIRCH_HANGING_SIGN,
      Blocks.SPRUCE_HANGING_SIGN,
      Blocks.JUNGLE_HANGING_SIGN,
      Blocks.ACACIA_HANGING_SIGN,
      Blocks.DARK_OAK_HANGING_SIGN,
      Blocks.MANGROVE_HANGING_SIGN,
      Blocks.CHERRY_HANGING_SIGN,
      Blocks.BAMBOO_HANGING_SIGN,
      Blocks.CRIMSON_HANGING_SIGN,
      Blocks.WARPED_HANGING_SIGN
   );
   public Scaffold.ScaffoldBlockSource blockSourceDefault;
   public Scaffold.ScaffoldBlockSource blockSource;
   public int blockCountOldValue;
   public int blockCountLastDisplayed = 0;
   public int maxBlockCount = 1;
   public boolean shouldPlace;
   public PlacementTarget currentTarget;
   public PlacementTarget lastTarget;
   public int noPlaceTicks = 0;
   public double placeY;
   public BlockPos blockPos = null;
   public int eagleTickCounter;
   public boolean eagleActive;
   public Rotation lastRotation;
   public Rotation targetRotation;
   public double fovJitter = 0.15;
   public int restoreSlot;
   public int placeCount = 0;
   public int slowUpTellyTick = 0;
   public static int[] intValueArray;
   public static final long[] LONG_VALUE_ARRAY = new long[]{
      -4458892889098354946L,
      5237866877087138976L,
      -6872225513421854266L,
      4412411376397391720L,
      1113546925109213531L,
      -4820524161770251838L,
      3005020603697379530L,
      -1036486255010672669L,
      6147249891606695383L,
      -2641226814807935653L,
      -2732087657796366794L,
      -5114786902068033979L,
      2324088664688118694L,
      4538214513852996260L,
      -6597211969119999639L,
      1909974364233274013L,
      5905718980846264014L,
      3808743870394490098L,
      -4494290292466928271L,
      6427295604167385765L,
      2161933913085355266L,
      2895297483821415452L,
      5832164762658286265L,
      -3195430157698175519L,
      -3398368581457683144L,
      -8201308290464121264L,
      535197630827706075L,
      -4832689128075406638L,
      4584249319290740409L,
      -6102964517778039256L,
      3514872996154434896L,
      7709897403636219130L,
      -5303565173127361264L,
      -7212310451717005911L,
      5150150666633594790L,
      8170364528158569268L,
      -4478022710522939716L,
      4035752388499246712L,
      -7590399943588181447L,
      -5548622621324774803L,
      666893822548696520L,
      -4215461842145888669L,
      -7327104810704213247L,
      5919894904142977681L,
      -8326016870493511906L,
      -7973846740261023343L,
      -3939833916810735273L,
      -7141040222844760496L,
      -6223273970858853374L,
      -2811992943378478630L,
      8839498132597773706L,
      358341835509079527L,
      4631224620783245612L,
      3395084005566893377L,
      -2269486717201951877L,
      6923753042482499296L,
      413559787224888466L,
      7353240802083311694L,
      -6554269249042200362L,
      6952556984852574276L,
      3602128072631563648L,
      -9144016570637250064L,
      -3182743426634761428L,
      1687932632258987990L,
      4710602266783112681L,
      -4234339000596453603L,
      8962530611147806614L,
      7086304611527087619L,
      2358708731704710952L,
      855749961967392612L,
      -236116280733625993L,
      -932344661834355811L,
      -8404085062223629012L,
      7024403955798516848L,
      -2424855993715982483L,
      1528474854380238405L,
      -7928198747610938535L,
      1333404481735869762L,
      92026252819104797L
   };
   public static final Integer[] INTEGER_ARRAY = new Integer[79];
   public static final Map<Object, Object[]> decodeCipherCache = new HashMap<>(13);

   public boolean canReplaceAt(BlockPos blockPos) {
      BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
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

   public PlacementTarget findNeighborSupport(BlockPos blockPos) {
      if (this.canPlaceAgainst(blockPos.add(-1, 0, 0))) {
         return new PlacementTarget(blockPos.add(-1, 0, 0), Direction.EAST);
      } else if (this.canPlaceAgainst(blockPos.add(1, 0, 0))) {
         return new PlacementTarget(blockPos.add(1, 0, 0), Direction.WEST);
      } else if (this.canPlaceAgainst(blockPos.add(0, 0, 1))) {
         return new PlacementTarget(blockPos.add(0, 0, 1), Direction.NORTH);
      } else if (this.canPlaceAgainst(blockPos.add(0, 0, -1))) {
         return new PlacementTarget(blockPos.add(0, 0, -1), Direction.SOUTH);
      } else {
         return this.canPlaceAgainst(blockPos.add(0, -1, 0)) ? new PlacementTarget(blockPos.add(0, -1, 0), Direction.UP) : null;
      }
   }

   public int findBlockSlotMostBlocks() {
      ModeSetting blockSlotMode = this.blockSlotMode;
      (new Object[1])[0] = "Most Blocks";
      ModeSetting modeSetting = blockSlotMode;
      String str = "Most Blocks";
      if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         return this.findBlockSlotMostBlocksInHotbar();
      } else {
         int n = -1;

         for (int i = 0; i <= 8; i++) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            ItemStack itemStack = stack;
            Item item = itemStack.getItem();
            boolean flag;
            if (item instanceof BlockItem) {
               flag = true;
            } else {
               flag = false;
            }

            if (flag && this.isUsableBlockItem(stack.getItem())) {
               n = i;
            }
         }

         return n;
      }
   }

   @EventTarget
   public void onTickMovement(TickMovementEvent tickMovementEvent) {
      if (MovementUtil.groundTicks == 1
         && this.testOnGround.getValue()
         && this.heypixelUpTelly.getValue()
         && !this.noUptelly.getValue()
         && this.safeMode.getValue()
         && Module.minecraftClient.options.jumpKey.isPressed()) {
         Module.minecraftClient.player.input.movementForward *= 0.2F;
         Module.minecraftClient.player.input.movementSideways *= 0.2F;
      }
   }

   public static boolean isNotBelow(BlockPos blockPos, BlockPos blockPos2) {
      boolean flag;
      if (blockPos2.getY() >= blockPos.getY()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isUsableBlockStack(ItemStack itemStack) {
      return itemStack != null && !itemStack.isEmpty() ? this.isUsableBlockItem(itemStack.getItem()) : false;
   }

   public Boolean isNotTellyMode() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Telly";
      ModeSetting modeSetting = mode;
      String str = "Telly";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public int getKeyIndex() {
      return 5;
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (this.blockPos != null && this.mark.getValue()) {
         Box box = new Box(this.blockPos);
         Color color = this.markLineColor.getValue().toAwtColor();
         double maxZ = box.maxZ;
         double maxY = box.maxY;
         double maxX = box.maxX;
         double minZ = box.minZ;
         double minY = box.minY;
         double minX = box.minX;
         int n = MeshBuffers.lineBatch.addVertex(minX, minY, minZ).color(color).vertex();
         int n2 = MeshBuffers.lineBatch.addVertex(minX, minY, maxZ).color(color).vertex();
         int n3 = MeshBuffers.lineBatch.addVertex(maxX, minY, minZ).color(color).vertex();
         int n4 = MeshBuffers.lineBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
         int n5 = MeshBuffers.lineBatch.addVertex(minX, maxY, minZ).color(color).vertex();
         int n6 = MeshBuffers.lineBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
         int n7 = MeshBuffers.lineBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
         int n8 = MeshBuffers.lineBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
         MeshBuffers.lineBatch.addLine(n, n5);
         MeshBuffers.lineBatch.addLine(n2, n6);
         MeshBuffers.lineBatch.addLine(n3, n7);
         MeshBuffers.lineBatch.addLine(n4, n8);
         MeshBuffers.lineBatch.addLine(n, n2);
         MeshBuffers.lineBatch.addLine(n3, n4);
         MeshBuffers.lineBatch.addLine(n, n3);
         MeshBuffers.lineBatch.addLine(n2, n4);
         MeshBuffers.lineBatch.addLine(n5, n6);
         MeshBuffers.lineBatch.addLine(n7, n8);
         MeshBuffers.lineBatch.addLine(n5, n7);
         MeshBuffers.lineBatch.addLine(n6, n8);
         color = this.markSideColor.getValue().toAwtColor();
         maxZ = box.maxZ;
         maxY = box.maxY;
         maxX = box.maxX;
         minZ = box.minZ;
         minY = box.minY;
         minX = box.minX;
         n = MeshBuffers.quadBatch.addVertex(minX, minY, minZ).color(color).vertex();
         n2 = MeshBuffers.quadBatch.addVertex(minX, minY, maxZ).color(color).vertex();
         n3 = MeshBuffers.quadBatch.addVertex(maxX, minY, minZ).color(color).vertex();
         n4 = MeshBuffers.quadBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
         n5 = MeshBuffers.quadBatch.addVertex(minX, maxY, minZ).color(color).vertex();
         n6 = MeshBuffers.quadBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
         n7 = MeshBuffers.quadBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
         n8 = MeshBuffers.quadBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
         MeshBuffers.quadBatch.addQuad(n, n2, n6, n5);
         MeshBuffers.quadBatch.addQuad(n3, n7, n8, n4);
         MeshBuffers.quadBatch.addQuad(n, n5, n7, n3);
         MeshBuffers.quadBatch.addQuad(n2, n4, n8, n6);
         MeshBuffers.quadBatch.addQuad(n, n3, n4, n2);
         MeshBuffers.quadBatch.addQuad(n5, n6, n8, n7);
      }
   }

   public Boolean isKeepFovDisabled() {
      boolean flag;
      if (!this.keepFoV.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static MinecraftClient getClientInstance() {
      return Module.minecraftClient;
   }

   @EventTarget
   public void onGetFovMultiplier(GetFovMultiplierEvent getFovMultiplierEvent) {
      if (this.keepFoV.getValue()) {
         boolean flag;
         if (MovementUtil.client.player == null) {
            flag = false;
         } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
            flag = false;
         } else {
            flag = true;
         }

         if (flag) {
            Float floatValue = this.fov.getValue().floatValue();
            int n;
            if (MovementUtil.client.player.hasStatusEffect(StatusEffects.SPEED)) {
               n = MovementUtil.client.player.getStatusEffect(StatusEffects.SPEED).getAmplifier() + 1;
            } else {
               n = 0;
            }

            Integer integer = n;
            getFovMultiplierEvent.setFovMultiplier(floatValue + (float)integer.intValue() * 0.13F);
         }
      }
   }

   public int countBlockItemsInMainInventory() {
      int n = 0;

      for (int i = 9; i < 45; i++) {
         if (Module.minecraftClient.player == null) {
            return -1;
         }

         if (Module.minecraftClient.player.getInventory().getStack(i).isStackable()) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem blockItem && this.isUsableBlockItem(blockItem)) {
               n += stack.getCount();
            }
         }
      }

      return n;
   }

   public static MinecraftClient getMinecraftClient() {
      return Module.minecraftClient;
   }

   public static Vec3d getHitVec(BlockPos blockPos, Direction direction) {
      double d = (double)blockPos.getX() + 0.5;
      double d2 = (double)blockPos.getY() + 0.5;
      double d3 = (double)blockPos.getZ() + 0.5;
      if (direction != Direction.UP && direction != Direction.DOWN) {
         double d4 = -0.3;
         double d5 = 0.3;
         Double doubleValue = d2;
         SecureRandom secureRandom = new SecureRandom();
         double d6;
         if (d5 == d4) {
            d6 = d5;
         } else {
            d6 = secureRandom.nextDouble() * (d4 - d5) + d5;
         }

         Double doubleValue2 = d6;
         d2 = doubleValue + doubleValue2;
      } else {
         double d7 = -0.3;
         double d8 = 0.3;
         Double doubleValue3 = d;
         SecureRandom secureRandom2 = new SecureRandom();
         double d9;
         if (d8 == d7) {
            d9 = d8;
         } else {
            d9 = secureRandom2.nextDouble() * (d7 - d8) + d8;
         }

         Double doubleValue4 = d9;
         d = doubleValue3 + doubleValue4;
         double d10 = -0.3;
         double d11 = 0.3;
         Double doubleValue5 = d3;
         secureRandom2 = new SecureRandom();
         double d12;
         if (d11 == d10) {
            d12 = d11;
         } else {
            d12 = secureRandom2.nextDouble() * (d10 - d11) + d11;
         }

         Double doubleValue6 = d12;
         d3 = doubleValue5 + doubleValue6;
      }

      if (direction == Direction.WEST || direction == Direction.EAST) {
         double d13 = -0.3;
         double d14 = 0.3;
         Double doubleValue7 = d3;
         SecureRandom secureRandom3 = new SecureRandom();
         double d15;
         if (d14 == d13) {
            d15 = d14;
         } else {
            d15 = secureRandom3.nextDouble() * (d13 - d14) + d14;
         }

         Double doubleValue8 = d15;
         d3 = doubleValue7 + doubleValue8;
      }

      if (direction == Direction.SOUTH || direction == Direction.NORTH) {
         double d16 = -0.3;
         double d17 = 0.3;
         Double doubleValue9 = d;
         SecureRandom secureRandom4 = new SecureRandom();
         double d18;
         if (d17 == d16) {
            d18 = d17;
         } else {
            d18 = secureRandom4.nextDouble() * (d16 - d17) + d17;
         }

         Double doubleValue10 = d18;
         d = doubleValue9 + doubleValue10;
      }

      return new Vec3d(d, d2, d3);
   }

   public int findBlockSlotMostBlocksInHotbar() {
      int n = Module.minecraftClient.player.getInventory().selectedSlot;
      int n2 = -1;
      int n3 = -1;
      ItemStack stack = Module.minecraftClient.player.getInventory().getStack(n);
      ItemStack itemStack = stack;
      Item item = itemStack.getItem();
      boolean flag;
      if (item instanceof BlockItem) {
         flag = true;
      } else {
         flag = false;
      }

      if (flag && this.isUsableBlockItem(stack.getItem())) {
         n2 = n;
         n3 = stack.getCount();
      }

      for (int i = 0; i <= 8; i++) {
         ItemStack stack2 = Module.minecraftClient.player.getInventory().getStack(i);
         itemStack = stack2;
         item = itemStack.getItem();
         boolean flag2;
         if (item instanceof BlockItem) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         if (flag2 && this.isUsableBlockItem(stack2.getItem()) && stack2.getCount() > n3) {
            n2 = i;
            n3 = stack2.getCount();
         }
      }

      return n2;
   }

   public static double getSquaredDistanceToTarget(BlockPos blockPos, PlacementTarget placementTarget) {
      return placementTarget.getPos().getSquaredDistance(blockPos);
   }

   public Boolean isBlockCountStyleHidden() {
      boolean flag;
      if (!this.blockCount.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onEntityUpdateVelocityInvoke(EntityUpdateVelocityInvokeEvent entityUpdateVelocityInvokeEvent) {
      getDecodeScratchArray();
      this.setInfoText(this.mode.getCurrentValue());
      if (this.blockSource != null && !this.blockSource.isInvalid()) {
         int n;
         byte b;
         label74: {
            int groundTicks = MovementUtil.groundTicks;
            int n2;
            if (!this.heypixelUpTelly.getValue()) {
               n2 = groundTicks;
            } else if (!this.safeMode.getValue()) {
               n2 = groundTicks;
            } else {
               if (!this.testOnGround.getValue()) {
                  b = 1;
                  n = groundTicks;
                  break label74;
               }

               n2 = groundTicks;
            }

            b = 0;
            n = n2;
         }

         if (n > b && !Module.minecraftClient.options.jumpKey.isPressed()) {
            boolean flag;
            if (MovementUtil.client.player == null) {
               flag = false;
            } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
               flag = false;
            } else {
               flag = true;
            }

            if (flag) {
               ModeSetting mode = this.mode;
               (new Object[1])[0] = "Telly";
               ModeSetting modeSetting = mode;
               String str = "Telly";
               if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
                  String currentValue = this.jumpMode.getCurrentValue();
                  switch (currentValue) {
                     case "None":
                     default:
                        break;
                     case "Normal":
                        Module.minecraftClient.player.jump();
                        break;
                     case "Parkour":
                        double d = Math.toRadians((double)Module.minecraftClient.player.getYaw());
                        double d2 = -Math.sin(d);
                        double d3 = Math.cos(d);
                        BlockPos blockPos = new BlockPos(
                           (int)(Module.minecraftClient.player.getX() + d2),
                           (int)(Module.minecraftClient.player.getY() - 0.1),
                           (int)(Module.minecraftClient.player.getZ() + d3)
                        );
                        BlockPos blockPos2 = new BlockPos(
                           (int)(Module.minecraftClient.player.getX() + d2 * 2.0),
                           (int)(Module.minecraftClient.player.getY() - 0.1),
                           (int)(Module.minecraftClient.player.getZ() + d3 * 2.0)
                        );
                        if (Module.minecraftClient.world.getBlockState(blockPos).getBlock() instanceof AirBlock
                           || Module.minecraftClient.world.getBlockState(blockPos2).getBlock() instanceof AirBlock) {
                           Module.minecraftClient.player.jump();
                        }
                  }

                  if (this.eagle.getValue()) {
                     mode = this.mode;
                     (new Object[1])[0] = "Telly";
                     modeSetting = mode;
                     str = "Telly";
                     if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
                        this.eagleActive = true;
                        this.eagleTickCounter = 0;
                     }
                  }
               }
            }
         }
      }
   }

   public int countBlockItemsIncludingOffhand() {
      if (Module.minecraftClient.player == null) {
         return 0;
      } else {
         int n = 0;

         for (int i = 0; i <= 8; i++) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
               Item item = stack.getItem();
               if (item instanceof BlockItem) {
                  BlockItem blockItem = (BlockItem)item;
                  if (this.isUsableBlockItem(blockItem)) {
                     n += stack.getCount();
                  }
               }
            }
         }

         ItemStack offHandStack = Module.minecraftClient.player.getOffHandStack();
         if (!offHandStack.isEmpty() && offHandStack.getItem() instanceof BlockItem blockItem2 && this.isUsableBlockItem(blockItem2)) {
            n += offHandStack.getCount();
         }

         return n;
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      this.blockSource = null;
      ItemStack offHandStack = Module.minecraftClient.player.getOffHandStack();
      ItemStack itemStack = offHandStack;
      TimerSpeed.getMarker();
      Item item = itemStack.getItem();
      boolean flag;
      if (item instanceof BlockItem) {
         flag = true;
      } else {
         flag = false;
      }

      if (flag && this.isUsableBlockItem(Module.minecraftClient.player.getOffHandStack().getItem())) {
         this.blockSource = new Scaffold.ScaffoldBlockSource(45, Hand.OFF_HAND);
      }

      if (this.blockSource == null) {
         ModeSetting blockSlotMode = this.blockSlotMode;
         (new Object[1])[0] = "Most Blocks";
         ModeSetting modeSetting = blockSlotMode;
         String str = "Most Blocks";
         if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
            itemStack = mainHandStack;
            TimerSpeed.getMarker();
            item = itemStack.getItem();
            boolean flag2;
            if (item instanceof BlockItem) {
               flag2 = true;
            } else {
               flag2 = false;
            }

            if (flag2 && this.isUsableBlockItem(Module.minecraftClient.player.getMainHandStack().getItem())) {
               this.blockSource = new Scaffold.ScaffoldBlockSource(Module.minecraftClient.player.getInventory().selectedSlot, Hand.MAIN_HAND);
            }
         }
      }

      if (this.blockSource == null) {
         int blockSlotMostBlocks = this.findBlockSlotMostBlocks();
         if (blockSlotMostBlocks != -1) {
            this.blockSource = new Scaffold.ScaffoldBlockSource(blockSlotMostBlocks, Hand.MAIN_HAND);
         }
      }

      if (this.blockSource != null && !this.blockSource.isInvalid()) {
         int keyIndex = this.getKeyIndex();
         long l = 30219663336665L;
         int n = keyIndex;
         int n2 = RotationUtil.rotationCandidates.stream().mapToInt(p -> (Integer) p.getSecond()).max().orElse(Integer.MIN_VALUE);
         boolean flag3;
         if (n >= n2) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         if (flag3) {
            if (Module.minecraftClient.player.isOnGround()) {
               this.placeY = Math.floor(Module.minecraftClient.player.getY() - 1.0);
            }

            if (Module.minecraftClient.options.jumpKey.isPressed()) {
               this.placeY = (double)(Module.minecraftClient.player.getBlockY() - 1);
            }

            BlockState blockState = Module.minecraftClient
               .world
               .getBlockState(
                  new BlockPos(
                     (int)Math.floor(Module.minecraftClient.player.getX()),
                     (int)Math.floor(Module.minecraftClient.player.getY()),
                     (int)Math.floor(Module.minecraftClient.player.getZ())
                  )
               );
            BlockRaycastUtil.getAnchorMarker();
            Block block = blockState.getBlock();
            boolean flag4;
            if (!(block instanceof PlantBlock)
               && !(block instanceof SnowBlock)
               && !(block instanceof AirBlock)
               && !(block instanceof ShortPlantBlock)
               && !(block instanceof FluidBlock)) {
               flag4 = false;
            } else {
               flag4 = true;
            }

            PlacementTarget placementTarget = null;
            label530:
            if (flag4) {
               BlockPos blockPos = new BlockPos(
                  (int)Math.floor(Module.minecraftClient.player.getX()), (int)this.placeY, (int)Math.floor(Module.minecraftClient.player.getZ())
               );
               BlockPos blockPos2 = blockPos;
               PlacementTarget placementTarget2;
               if (this.findNeighborSupport(blockPos2) == null) {
                  BlockPos nearestPlaceablePos = this.findNearestPlaceablePos();
                  if (nearestPlaceablePos == null) {
                     placementTarget = null;
                     break label530;
                  }

                  Direction direction = this.findPlaceFaceTo(nearestPlaceablePos);
                  if (direction == null) {
                     placementTarget = null;
                     break label530;
                  }

                  placementTarget2 = new PlacementTarget(nearestPlaceablePos, direction);
               } else {
                  placementTarget2 = this.findNeighborSupport(blockPos2);
               }

               BlockState blockState2 = Module.minecraftClient.world.getBlockState(placementTarget2.getPos().offset(placementTarget2.getFace()));
               BlockRaycastUtil.getAnchorMarker();
               Block blockStates = blockState2.getBlock();
               boolean flag5;
               if (!(blockStates instanceof PlantBlock)
                  && !(blockStates instanceof SnowBlock)
                  && !(blockStates instanceof AirBlock)
                  && !(blockStates instanceof ShortPlantBlock)
                  && !(blockStates instanceof FluidBlock)) {
                  flag5 = false;
               } else {
                  flag5 = true;
               }

               placementTarget = flag5 ? placementTarget2 : null;
            } else {
               placementTarget = null;
            }

            PlacementTarget placementTarget3 = placementTarget;
            if (placementTarget3 != null) {
               this.currentTarget = placementTarget3;
            }

            this.lastTarget = placementTarget3;
            ModeSetting mode = this.mode;
            (new Object[1])[0] = "Normal";
            ModeSetting modeSetting2 = mode;
            String str2 = "Normal";
            if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
               this.shouldPlace = true;
            } else {
               ModeSetting mode2 = this.mode;
               (new Object[1])[0] = "Snap";
               ModeSetting modeSetting3 = mode2;
               str2 = "Snap";
               if (modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str2)) {
                  this.shouldPlace = this.isBelowHeadBlockTransparent();
               } else {
                  boolean flag6;
                  if (MovementUtil.airTicks < this.placeTick.getValue().intValue()) {
                     flag6 = false;
                  } else {
                     flag6 = true;
                  }

                  this.shouldPlace = flag6;
                  if (this.safeMode.getValue() && this.testOnGround.getValue() && !this.shouldPlace && Module.minecraftClient.options.jumpKey.isPressed()) {
                     boolean flag7;
                     if (MovementUtil.groundTicks != 1) {
                        flag7 = false;
                     } else {
                        flag7 = true;
                     }

                     this.shouldPlace = flag7;
                  }
               }
            }

            if (this.blockSource.getHand().equals(Hand.MAIN_HAND)) {
               Module.minecraftClient.player.getInventory().selectedSlot = this.blockSource.slot;
            }

            MovementPredictor movementPredictor = new MovementPredictor(Module.minecraftClient.player);
            boolean flag8 = true;
            new Object[]{null, 1}[0] = 112447172555624L;
            MovementPredictor movementPredictor2 = movementPredictor;

            for (int i = 0; i < 1; i++) {
               float f = 0.91F;
               float f2 = 0.98F;
               float acceleration = movementPredictor2.acceleration;
               movementPredictor2.applyMovementInput(acceleration, new Vec3d((double)movementPredictor2.movementSideways, 0.0, (double)movementPredictor2.movementForward));
               movementPredictor2.posX = movementPredictor2.posX + movementPredictor2.velocity.x;
               movementPredictor2.posY = movementPredictor2.posY + movementPredictor2.velocity.y;
               movementPredictor2.posZ = movementPredictor2.posZ + movementPredictor2.velocity.z;
               movementPredictor2.updateOnGround();
               double d = 0.08;
               movementPredictor2.velocity = movementPredictor2.velocity.add(0.0, -d, 0.0);
               movementPredictor2.eyePos = new Vec3d(movementPredictor2.posX, movementPredictor2.posY + (double)movementPredictor2.minecraftClient.player.dimensions.eyeHeight(), movementPredictor2.posZ);
               movementPredictor2.velocity = new Vec3d(movementPredictor2.velocity.x * (double)f, movementPredictor2.velocity.y * (double)f2, movementPredictor2.velocity.z * (double)f);
            }

            Vec3d eyePosition = movementPredictor.getEyePosition();
            new Object[]{null, 1}[0] = 112447172555624L;
            MovementPredictor movementPredictor3 = movementPredictor;

            for (int j = 0; j < 1; j++) {
               float f3 = 0.91F;
               float f4 = 0.98F;
               float acceleration2 = movementPredictor3.acceleration;
               movementPredictor3.applyMovementInput(acceleration2, new Vec3d((double)movementPredictor3.movementSideways, 0.0, (double)movementPredictor3.movementForward));
               movementPredictor3.posX = movementPredictor3.posX + movementPredictor3.velocity.x;
               movementPredictor3.posY = movementPredictor3.posY + movementPredictor3.velocity.y;
               movementPredictor3.posZ = movementPredictor3.posZ + movementPredictor3.velocity.z;
               movementPredictor3.updateOnGround();
               double d2 = 0.08;
               movementPredictor3.velocity = movementPredictor3.velocity.add(0.0, -d2, 0.0);
               movementPredictor3.eyePos = new Vec3d(movementPredictor3.posX, movementPredictor3.posY + (double)movementPredictor3.minecraftClient.player.dimensions.eyeHeight(), movementPredictor3.posZ);
               movementPredictor3.velocity = new Vec3d(movementPredictor3.velocity.x * (double)f3, movementPredictor3.velocity.y * (double)f4, movementPredictor3.velocity.z * (double)f3);
            }

            PlacementTarget placementTarget4 = null;
            label594: {
               BlockPos blockPos3 = new BlockPos(
                  (int)Math.floor(Module.minecraftClient.player.getX()),
                  Module.minecraftClient.player.getBlockY() - 1,
                  (int)Math.floor(Module.minecraftClient.player.getZ())
               );
               BlockPos blockPos4 = blockPos3;
               PlacementTarget placementTarget5;
               if (this.findNeighborSupport(blockPos4) == null) {
                  BlockPos nearestPlaceablePos2 = this.findNearestPlaceablePos();
                  if (nearestPlaceablePos2 == null) {
                     placementTarget4 = null;
                     break label594;
                  }

                  Direction direction2 = this.findPlaceFaceTo(nearestPlaceablePos2);
                  if (direction2 == null) {
                     placementTarget4 = null;
                     break label594;
                  }

                  placementTarget5 = new PlacementTarget(nearestPlaceablePos2, direction2);
               } else {
                  placementTarget5 = this.findNeighborSupport(blockPos4);
               }

               BlockState blockState3 = Module.minecraftClient.world.getBlockState(placementTarget5.getPos().offset(placementTarget5.getFace()));
               BlockRaycastUtil.getAnchorMarker();
               Block block2 = blockState3.getBlock();
               boolean flag9;
               if (!(block2 instanceof PlantBlock)
                  && !(block2 instanceof SnowBlock)
                  && !(block2 instanceof AirBlock)
                  && !(block2 instanceof ShortPlantBlock)
                  && !(block2 instanceof FluidBlock)) {
                  flag9 = false;
               } else {
                  flag9 = true;
               }

               placementTarget4 = flag9 ? placementTarget5 : null;
            }

            PlacementTarget placementTarget6 = placementTarget4;
            boolean flag10 = false;
            if (placementTarget6 != null) {
               if (this.safeMode.getValue()
                  && this.testOnGround.getValue()
                  && MovementUtil.groundTicks == 1
                  && Module.minecraftClient.options.jumpKey.isPressed()) {
                  flag10 = true;
               }

               double d3 = eyePosition.distanceTo(placementTarget6.getPos().toCenterPos());
               if (d3 >= this.clutchSafeDistance.asDouble() || (double)placementTarget6.getPos().getY() > movementPredictor.getY()) {
                  this.shouldPlace = true;
                  flag8 = false;
                  this.currentTarget = this.lastTarget = placementTarget6;
               }
            }

            if (this.currentTarget != null) {
               Box box = new Box(this.currentTarget.getPos())
                  .withMinY((double)(this.currentTarget.getPos().getY() - 1))
                  .withMaxY((double)(this.currentTarget.getPos().getY() + 1));
               if ((double)this.currentTarget.getPos().getY() > movementPredictor.getY() && !box.contains(Module.minecraftClient.player.getPos())) {
                  PlacementTarget placementTarget7 = null;
                  label595: {
                     this.shouldPlace = true;
                     flag8 = false;
                     this.placeY = (double)(Module.minecraftClient.player.getBlockY() - 1);
                     BlockPos blockPos5 = new BlockPos(
                        (int)Math.floor(Module.minecraftClient.player.getX()),
                        (int)Math.floor(this.placeY),
                        (int)Math.floor(Module.minecraftClient.player.getZ())
                     );
                     BlockPos blockPos6 = blockPos5;
                     PlacementTarget placementTarget8;
                     if (this.findNeighborSupport(blockPos6) == null) {
                        BlockPos nearestPlaceablePos3 = this.findNearestPlaceablePos();
                        if (nearestPlaceablePos3 == null) {
                           placementTarget7 = null;
                           break label595;
                        }

                        Direction direction3 = this.findPlaceFaceTo(nearestPlaceablePos3);
                        if (direction3 == null) {
                           placementTarget7 = null;
                           break label595;
                        }

                        placementTarget8 = new PlacementTarget(nearestPlaceablePos3, direction3);
                     } else {
                        placementTarget8 = this.findNeighborSupport(blockPos6);
                     }

                     BlockState blockState4 = Module.minecraftClient.world.getBlockState(placementTarget8.getPos().offset(placementTarget8.getFace()));
                     BlockRaycastUtil.getAnchorMarker();
                     Block block3 = blockState4.getBlock();
                     boolean flag11;
                     if (!(block3 instanceof PlantBlock)
                        && !(block3 instanceof SnowBlock)
                        && !(block3 instanceof AirBlock)
                        && !(block3 instanceof ShortPlantBlock)
                        && !(block3 instanceof FluidBlock)) {
                        flag11 = false;
                     } else {
                        flag11 = true;
                     }

                     placementTarget7 = flag11 ? placementTarget8 : null;
                  }

                  PlacementTarget placementTarget9 = placementTarget7;
                  this.currentTarget = this.lastTarget = placementTarget9;
               }
            }

            if (!flag8 && this.noPlaceTicks < 8) {
               if (this.debug.getValue() && this.noPlaceTicks == 1) {
                  Object[] objs = new Object[]{68720743407206L, "working", new Object[0]};
                  String str3 = "working";
                  Object[] objs2 = (Object[])objs[2];
                  Object[] objs3 = new Object[]{12982386259513L, str3, objs2};
                  String str4 = "working";
                  Object[] objs4 = (Object[])objs3[2];
                  TimerSpeed.getMarker();
                  if (MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                     Object[] objs5 = new Object[]{str4, 6303195427365L, objs4};
                     MutableText mutableText2 = mutableText;
                     ChatHud chatHud2 = chatHud;
                     String str5 = "working";
                     Object[] objs6 = (Object[])objs5[2];
                     String str6 = str5;

                     for (Object obj : objs6) {
                        String str7;
                        String str8;
                        String str9;
                        if (obj != null) {
                           String str10 = "\\{}";
                           str9 = obj.toString();
                           str8 = str10;
                           str7 = str6;
                        } else {
                           str9 = "null";
                           str8 = "\\{}";
                           str7 = str6;
                        }

                        str6 = str7.replaceFirst(str8, str9);
                     }

                     chatHud2.addMessage(mutableText2.append(Text.literal(str6)));
                  }
               }

               boolean flag12;
               if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
                  flag12 = false;
               } else {
                  flag12 = true;
               }

               if (!flag12
                  && FreecamBridge.minecraftClient.player.getVelocity() != null
                  && !FreecamBridge.externalOverride
                  && FreecamBridge.minecraftClient.player != null
                  && !FreecamBridge.velocityHeld) {
                  FreecamBridge.velocityHeld = true;
                  FreecamBridge.cameraOffset = FreecamBridge.minecraftClient.player.getVelocity();
                  FreecamBridge.savedFallDistance = FreecamBridge.minecraftClient.player.fallDistance;
               }

               this.noPlaceTicks++;
            } else {
               this.noPlaceTicks = 0;
            }

            getDecodeScratchArray();
            Rotation rotation;
            if (this.currentTarget != null) {
               rotation = RotationUtil.getRotationTowardBlock(
                  this.currentTarget.getPos(), this.currentTarget.getFace(), RotationUtil.getServerRotation().yaw, RotationUtil.getServerRotation().pitch
               );
            } else {
               rotation = null;
            }

            Rotation rotation2 = rotation;
            if (rotation == null) {
               float f5 = Module.minecraftClient.player.getYaw() + 100.0F;
               float f6 = RotationUtil.getServerRotation().yaw;
               float f7 = f5;
               double d4 = (double)(f7 - f6);
               double d5 = Math.abs(((d4 + 180.0) % 360.0 + 360.0) % 360.0 - 180.0);
               float f8 = Module.minecraftClient.player.getYaw() - 100.0F;
               float f9 = RotationUtil.getServerRotation().yaw;
               float f10 = f8;
               d4 = (double)(f10 - f9);
               if (d5 < Math.abs(((d4 + 180.0) % 360.0 + 360.0) % 360.0 - 180.0)) {
                  rotation2 = new Rotation(Module.minecraftClient.player.getYaw() + 100.0F, RotationUtil.getServerRotation().pitch);
               } else {
                  rotation2 = new Rotation(Module.minecraftClient.player.getYaw() - 100.0F, RotationUtil.getServerRotation().pitch);
               }
            }

            Rotation rotation3;
            if (FreecamBridge.velocityHeld) {
               rotation3 = RotationUtil.getRotationTowardBlock(
                  this.currentTarget.getPos(), this.currentTarget.getFace(), RotationUtil.getServerRotation().yaw, RotationUtil.getServerRotation().pitch
               );
            } else {
               label604: {
                  float yaw = rotation2.yaw;
                  float f11 = RotationUtil.getServerRotation().yaw;
                  float f12 = yaw;
                  double d6 = (double)(f12 - f11);
                  double d7 = ((d6 + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
                  ModeSetting mode3 = this.mode;
                  (new Object[1])[0] = "Telly";
                  ModeSetting modeSetting4 = mode3;
                  String str11 = "Telly";
                  if (modeSetting4.options[modeSetting4.getValue()].equalsIgnoreCase(str11)) {
                     if (Module.minecraftClient.options.jumpKey.isPressed() && this.noUptelly.getValue()) {
                        rotation3 = rotation2;
                        break label604;
                     }

                     if (Module.minecraftClient.options.jumpKey.isPressed() && this.slowUpTelly.getValue()) {
                        this.slowUpTellyTick++;
                        if (this.slowUpTellyTick % 2 == 0) {
                           rotation3 = rotation2;
                           break label604;
                        }
                     }

                     if (!this.heypixelUpTelly.getValue() || MovementUtil.airTicks >= this.rotationTick.getValue().intValue() && !this.safeMode.getValue()) {
                        if (this.snap.getValue() && Module.minecraftClient.options.jumpKey.isPressed()) {
                           if (this.lastTarget == null || MovementUtil.airTicks < this.rotationTick.getValue().intValue()) {
                              rotation3 = new Rotation(Module.minecraftClient.player.getYaw(), 85.0F + (float)Math.random());
                              break label604;
                           }
                        } else if (MovementUtil.airTicks < this.rotationTick.getValue().intValue()) {
                           rotation3 = new Rotation(Module.minecraftClient.player.getYaw(), 85.0F + (float)Math.random());
                           break label604;
                        }
                     } else if (MovementUtil.groundTicks > 0) {
                        if (!this.safeMode.getValue() || this.testOnGround.getValue() && !Module.minecraftClient.options.jumpKey.isPressed()) {
                           rotation3 = new Rotation(Module.minecraftClient.player.getYaw(), 75.5F);
                           break label604;
                        }

                        switch (MovementUtil.groundTicks) {
                           case 1:
                              if (!flag10) {
                                 float yaw2 = RotationUtil.getServerRotation().getYaw();
                                 float f13 = (float)d7;
                                 long l2 = 90944600438961L;
                                 float f14 = (float)(d7 / 2.0);
                                 float f15 = f13;
                                 rotation2.yaw = yaw2 + RotationUtil.clampAngleOffset(f15, f14);
                                 rotation2.pitch = 75.5F;
                              } else {
                                 rotation2 = RotationUtil.getRotationTowardBlock(
                                    this.currentTarget.getPos(),
                                    this.currentTarget.getFace(),
                                    Module.minecraftClient.player.getYaw(),
                                    RotationUtil.getServerRotation().pitch
                                 );
                              }

                              Module.minecraftClient.player.jumpingCooldown = 2;
                              break;
                           case 2:
                              rotation3 = new Rotation(Module.minecraftClient.player.getYaw(), 75.5F);
                              break label604;
                        }
                     } else {
                        float f16 = switch (MovementUtil.airTicks) {
                           case 1 -> 80.0F;
                           default -> 50.0F;
                        } - RandomUtil.randomOffset(0.001F, 0.005F);
                        float yaw3 = RotationUtil.getServerRotation().getYaw();
                        float f17 = (float)d7;
                        long l3 = 90944600438961L;
                        float f18 = f17;
                        rotation2.yaw = yaw3 + RotationUtil.clampAngleOffset(f18, f16);
                     }
                  }

                  if (this.lastRotation != null && this.currentTarget != null) {
                     ClientPlayerEntity player = Module.minecraftClient.player;
                     float yaw4 = this.lastRotation.yaw;
                     float pitch = this.lastRotation.pitch;
                     BlockPos pos = this.currentTarget.getPos();
                     Direction face = this.currentTarget.getFace();
                     long l4 = 48227507606373L;
                     Direction direction4 = face;
                     BlockPos blockPos7 = pos;
                     float f19 = pitch;
                     float f20 = yaw4;
                     ClientPlayerEntity clientPlayerEntity = player;
                     PlayerEntity playerEntity = clientPlayerEntity;
                     BlockPos blockPos8 = blockPos7;
                     Direction direction5 = direction4;
                     boolean flag13 = true;
                     Predicate<BlockState> blockStates2 = BlockRaycastUtil::isReplaceableBlock;
                     PlayerEntity playerEntity2 = playerEntity;
                     BlockPos blockPos9 = blockPos8;
                     Direction direction6 = direction5;
                     Predicate<BlockState> blockStates4 = blockStates2;
                     BlockRaycastUtil.getAnchorMarker();
                     boolean flag14;
                     if (playerEntity2 != null && direction6 != null) {
                        BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f20, f19, blockStates4);
                        if (blockHitResult != null
                           && blockPos9.getX() == blockHitResult.getBlockPos().getX()
                           && blockPos9.getY() == blockHitResult.getBlockPos().getY()
                           && blockPos9.getZ() == blockHitResult.getBlockPos().getZ()
                           && (direction6 == blockHitResult.getSide() || !flag13)) {
                           flag14 = true;
                        } else {
                           flag14 = false;
                        }
                     } else {
                        flag14 = false;
                     }

                     if (flag14) {
                        rotation3 = this.lastRotation;
                        break label604;
                     }
                  }

                  if (this.currentTarget != null && !this.alwaysUpdateRotation.getValue() && MovementUtil.airTicks >= this.rotationTick.getValue().intValue()) {
                     ClientPlayerEntity player2 = Module.minecraftClient.player;
                     float yaw5 = rotation2.yaw;
                     float pitch2 = rotation2.pitch;
                     BlockPos pos2 = this.currentTarget.getPos();
                     Direction face2 = this.currentTarget.getFace();
                     long l5 = 48227507606373L;
                     Direction direction7 = face2;
                     BlockPos blockPos10 = pos2;
                     float f21 = pitch2;
                     float f22 = yaw5;
                     ClientPlayerEntity clientPlayerEntity2 = player2;
                     PlayerEntity playerEntity3 = clientPlayerEntity2;
                     BlockPos blockPos11 = blockPos10;
                     Direction direction8 = direction7;
                     boolean flag15 = true;
                     Predicate<BlockState> blockStates3 = BlockRaycastUtil::isReplaceableBlock;
                     PlayerEntity playerEntity4 = playerEntity3;
                     BlockPos blockPos12 = blockPos11;
                     Direction direction9 = direction8;
                     Predicate<BlockState> blockStates = blockStates3;
                     BlockRaycastUtil.getAnchorMarker();
                     boolean flag16;
                     if (playerEntity4 != null && direction9 != null) {
                        BlockHitResult blockHitResult2 = BlockRaycastUtil.raycast(f22, f21, blockStates);
                        if (blockHitResult2 != null
                           && blockPos12.getX() == blockHitResult2.getBlockPos().getX()
                           && blockPos12.getY() == blockHitResult2.getBlockPos().getY()
                           && blockPos12.getZ() == blockHitResult2.getBlockPos().getZ()
                           && (direction9 == blockHitResult2.getSide() || !flag15)) {
                           flag16 = true;
                        } else {
                           flag16 = false;
                        }
                     } else {
                        flag16 = false;
                     }

                     if (!flag16 && MovementUtil.airTicks >= this.rotationTick.getValue().intValue()) {
                        this.lastRotation.yaw = this.lastRotation.yaw + (float)Math.random();
                        rotation3 = this.lastRotation;
                        break label604;
                     }
                  }

                  this.lastRotation = rotation2;
                  rotation3 = rotation2;
               }
            }

            Rotation rotation4 = rotation3;
            this.targetRotation = rotation4;
            if (this.duplicateRotPlace.getValue()) {
               this.targetRotation.pitch = this.targetRotation.pitch - RandomUtil.randomOffset(0.001F, 0.003F);
               this.targetRotation.yaw = this.targetRotation.yaw - RandomUtil.randomOffset(1.0E-4F, 3.0E-4F);

               do {
                  this.targetRotation.pitch = this.targetRotation.pitch - RandomUtil.randomOffset(0.001F, 0.003F);
               } while (this.targetRotation.pitch > 90.0F);

               if (this.targetRotation.pitch < -90.0F) {
                  this.targetRotation.pitch = -90.0F;
               }
            }

            if (isRotationOffTarget(this.currentTarget, this.targetRotation)) {
               FreecamBridge.releaseVelocity();
               this.noPlaceTicks = 0;
            }

            if (this.fixRotation.getValue() && this.targetRotation != null) {
               Rotation targetRotation = this.targetRotation;
               float f23 = Module.minecraftClient.options.getMouseSensitivity().getValue().floatValue();
               Rotation rotation5 = targetRotation;
               float f24 = f23 * 0.6F + 0.2F;
               float f25 = f24 * f24 * f24 * 1.2F;
               rotation5.yaw = rotation5.yaw - rotation5.yaw % f25;
               rotation5.pitch = rotation5.pitch - rotation5.pitch % f25;
            }

            Rotation targetRotation2 = this.targetRotation;
            keyIndex = this.getKeyIndex();
            MoveFixMode moveFixMode = MoveFixMode.Silent;
            int n3 = keyIndex;
            Rotation rotation6 = targetRotation2;
            Rotation rotation7 = rotation6;
            MoveFixMode moveFixMode2 = moveFixMode;
            Rotation rotation8 = rotation7;
            RotationUtil.rotationCandidates.add(new Pair<>(rotation8, n3));
            RotationUtil.ddr$3 = moveFixMode2;
            if (this.currentTarget != null) {
               if (Module.minecraftClient.player.isSpectator()) {
                  this.setEnabledSilently(false);
               }

               ModeSetting mode4 = this.mode;
               (new Object[1])[0] = "Telly";
               ModeSetting modeSetting5 = mode4;
               str2 = "Telly";
               if (!modeSetting5.options[modeSetting5.getValue()].equalsIgnoreCase(str2)) {
                  if (this.eagleActive) {
                     this.eagleTickCounter++;
                     if (this.eagleTickCounter == this.eagleTick.getValue().intValue() && !Module.minecraftClient.options.sneakKey.isPressed()) {
                        Module.minecraftClient.options.sneakKey.setPressed(true);
                     }

                     if (this.eagleTickCounter == this.eagleTick.getValue().intValue() + this.keepEagleTick.getValue().intValue()) {
                        Module.minecraftClient.options.sneakKey.setPressed(false);
                        this.eagleActive = false;
                        this.eagleTickCounter = 0;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (Module.minecraftClient.player != null) {
         Module.minecraftClient.player.getInventory().selectedSlot = this.blockSourceDefault.getSlot();
         Module.minecraftClient.player.getInventory().selectedSlot = this.restoreSlot;
         Module.minecraftClient.options.sneakKey.setPressed(false);
         FreecamBridge.releaseVelocity();
         super.onDisable();
      }
   }

   public ItemStack getHeldBlockStack() {
      if (Module.minecraftClient.player == null) {
         return ItemStack.EMPTY;
      } else {
         ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
         if (this.isUsableBlockStack(mainHandStack)) {
            return mainHandStack;
         } else {
            ItemStack offHandStack = Module.minecraftClient.player.getOffHandStack();
            return this.isUsableBlockStack(offHandStack) ? offHandStack : ItemStack.EMPTY;
         }
      }
   }

   public Boolean isMarkDisabled() {
      boolean flag;
      if (!this.mark.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Map<BlockPos, Object> getNearbyBlockMap() {
      HashMap<BlockPos, Object> valueMap = new HashMap<>();
      ClientPlayerEntity player = Module.minecraftClient.player;
      if (player == null) {
         return valueMap;
      } else {
         for (int i = 5; i >= -4; i--) {
            for (int j = 5; j >= -4; j--) {
               for (int k = 5; k >= -4; k--) {
                  BlockPos blockPos = new BlockPos(player.getBlockX() + i, player.getBlockY() + j, player.getBlockZ() + k);
                  Block blockAt = this.getBlockAt(blockPos);
                  if (blockAt != null) {
                     valueMap.put(blockPos, blockAt);
                  }
               }
            }
         }

         return valueMap;
      }
   }

   public static boolean isRotationOffTarget(PlacementTarget placementTarget, Rotation rotation) {
      if (placementTarget != null) {
         BlockPos pos = placementTarget.getPos();
         long l = 94890901455098L;
         Direction face = placementTarget.getFace();
         BlockPos blockPos = pos;
         Rotation rotation2 = rotation;
         BlockPos blockPos2 = blockPos;
         Direction direction = face;
         boolean flag = true;
         ClientPlayerEntity player = BlockRaycastUtil.minecraftClient.player;
         float yaw = rotation2.yaw;
         float pitch = rotation2.pitch;
         Predicate<BlockState> blockStates2 = BlockRaycastUtil::isReplaceableBlock;
         float f = pitch;
         float f2 = yaw;
         ClientPlayerEntity clientPlayerEntity = player;
         PlayerEntity playerEntity = clientPlayerEntity;
         BlockPos blockPos3 = blockPos2;
         Direction direction2 = direction;
         Predicate<BlockState> blockStates = blockStates2;
         boolean flag2;
         if (playerEntity != null && direction2 != null) {
            BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f2, f, blockStates);
            if (blockHitResult != null
               && blockPos3.getX() == blockHitResult.getBlockPos().getX()
               && blockPos3.getY() == blockHitResult.getBlockPos().getY()
               && blockPos3.getZ() == blockHitResult.getBlockPos().getZ()
               && (direction2 == blockHitResult.getSide() || !flag)) {
               flag2 = true;
            } else {
               flag2 = false;
            }
         } else {
            flag2 = false;
         }

         if (flag2) {
            return false;
         }
      }

      return true;
   }

   public Block getBlockAt(BlockPos blockPos) {
      return Module.minecraftClient.world.getBlockState(blockPos).getBlock();
   }

   @EventTarget
   public void onUpdateHeldItems(UpdateHeldItemsEvent updateHeldItemsEvent) {
      if (this.spoofItem.getValue() && updateHeldItemsEvent.getHand() == Hand.MAIN_HAND) {
         updateHeldItemsEvent.setItemStack(Module.minecraftClient.player.getInventory().getStack(this.restoreSlot));
      }
   }

   public int getBlockCountColorOld(int n) {
      if (n < 16) {
         return new Color(255, 80, 80).getRGB();
      } else {
         return n < 32 ? new Color(255, 220, 80).getRGB() : Color.WHITE.getRGB();
      }
   }

   @SneakyThrows
   @Override
   public void onEnable$k() {
      this.placeCount = 0;
      this.slowUpTellyTick = 0;
      if (Module.minecraftClient.player != null) {
         if (this.blockFly.getValue()) {
            boolean flag = true;

            try {
               if (OutboundPacketQueue.client.getNetworkHandler() == null) {
                  OutboundPacketQueue.releaseAll();
               } else {
                  while (true) {
                     LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
                     Packet packet;
                     synchronized (packetQueue) {
                        Object obj = OutboundPacketQueue.packetQueue.poll();
                        if (obj instanceof Packet packet2) {
                           packet = packet2;
                        } else {
                           if (obj instanceof Runnable runnable) {
                              runnable.run();
                              continue;
                           }

                           packet = null;
                        }

                        if (packet == null) {
                           OutboundPacketQueue.holding = false;
                           OutboundPacketQueue.flushRequested = 0;
                           break;
                        }
                     }

                     if (!(packet instanceof KeepAliveC2SPacket)) {
                        if (flag) {
                           PacketEvent packetEvent = new PacketEvent(PacketDirection.RECEIVE, packet, OutboundPacketQueue.client.getNetworkHandler().getConnection());
                           Southside.INSTANCE.getEventBus().postCancellable(packetEvent);
                           if (packetEvent.isCancelled()) {
                              continue;
                           }
                        }

                        FreecamBridge.onPacketReceived(packet);

                        try {
                           packet.apply(OutboundPacketQueue.client.getNetworkHandler());
                        } catch (Exception exception) {
                           exception.printStackTrace();
                        }
                     }
                  }
               }
            } catch (Exception exception2) {
            }
         }

         double d = 0.2;
         double d2 = 0.1;
         double d3;
         if (d2 != d && !(d - d2 <= 0.0)) {
            d3 = d2 + (d - d2) * RandomUtil.random.nextDouble();
         } else {
            d3 = d2;
         }

         Double doubleValue = d3;
         this.fovJitter = doubleValue;
         this.lastRotation = new Rotation(Module.minecraftClient.player.getYaw(), Module.minecraftClient.player.getPitch());
         this.blockSourceDefault = new Scaffold.ScaffoldBlockSource(Module.minecraftClient.player.getInventory().selectedSlot, Hand.MAIN_HAND);
         this.restoreSlot = Module.minecraftClient.player.getInventory().selectedSlot;
         this.blockSource = null;
         this.maxBlockCount = Math.max(1, this.countBlockItemsIncludingOffhand());
         this.currentTarget = null;
         this.shouldPlace = true;
         this.blockPos = null;
         this.eagleTickCounter = 0;
         this.eagleActive = false;
         this.targetRotation = null;
         super.onEnable$k();
      }
   }

   public static MinecraftClient getClient() {
      return Module.minecraftClient;
   }

   public void rotateAndInteractItem(float f, float f2) {
      getDecodeScratchArray();
      float f3 = RotationUtil.getPreviousRotation().yaw;
      double d = (double)(f3 - f2);
      double d2 = ((d + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
      int n = (int)(Math.abs(d2) / (double)f);
      float f4 = RotationUtil.getPreviousRotation().yaw;

      for (int i = 0; i < n; i++) {
         float f5 = (float)d2;
         long l = 90944600438961L;
         float f6 = f5;
         float f7;
         if (Math.abs(f6) < f) {
            f7 = f6;
         } else if (f6 > 0.0F) {
            f7 = f;
         } else if (f6 < 0.0F) {
            f7 = -f;
         } else {
            f7 = 0.0F;
         }

         f4 += f7;
         RotationUtil.currentRotation.yaw = f4;
         Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND);
         StateFlags.skipSlotSync = true;
      }

      RotationUtil.currentRotation.yaw = f2;
   }

   public Scaffold() {
      super(Category.World, "Scaffold", "自动打撸");
   }

   public boolean isBelowHeadBlockTransparent() {
      return MovementUtil.getRelativeBlock(0.0, (double)-1, 0.0).getDefaultState().isTransparent();
   }

   public boolean canPlaceAgainst(BlockPos blockPos) {
      Block block = Module.minecraftClient.world.getBlockState(blockPos).getBlock();
      if (!(block instanceof TrapdoorBlock) && !(block instanceof DoorBlock) && !(block instanceof FenceGateBlock)) {
         if (!Arrays.asList(
               Blocks.ANVIL,
               Blocks.AIR,
               Blocks.WATER,
               Blocks.FIRE,
               Blocks.LAVA,
               Blocks.SKELETON_SKULL,
               Blocks.OAK_SIGN,
               Blocks.TRAPPED_CHEST,
               Blocks.CHEST,
               Blocks.ENCHANTING_TABLE,
               Blocks.ENDER_CHEST,
               Blocks.CRAFTING_TABLE,
               Blocks.DAYLIGHT_DETECTOR,
               Blocks.COBWEB,
               Blocks.SHORT_GRASS,
               Blocks.FLOWER_POT,
               Blocks.CHORUS_FLOWER,
               Blocks.SUNFLOWER,
               Blocks.CORNFLOWER,
               Blocks.TORCHFLOWER,
               Blocks.OAK_BUTTON,
               Blocks.ACACIA_BUTTON,
               Blocks.BIRCH_BUTTON,
               Blocks.CRIMSON_BUTTON,
               Blocks.CHERRY_BUTTON,
               Blocks.DARK_OAK_BUTTON,
               Blocks.JUNGLE_BUTTON,
               Blocks.STONE_BUTTON,
               Blocks.WARPED_BUTTON,
               Blocks.SPRUCE_BUTTON,
               Blocks.NOTE_BLOCK,
               Blocks.PLAYER_HEAD
            )
            .contains(block)) {
            BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
            Block block2 = blockState.getBlock();
            boolean flag;
            if (!(block2 instanceof PlantBlock)
               && !(block2 instanceof SnowBlock)
               && !(block2 instanceof AirBlock)
               && !(block2 instanceof ShortPlantBlock)
               && !(block2 instanceof FluidBlock)) {
               flag = false;
            } else {
               flag = true;
            }

            if (!flag) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public Boolean isNotNormalMode() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Normal";
      ModeSetting modeSetting = mode;
      String str = "Normal";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isTellyOrSnapMode() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Telly";
      ModeSetting modeSetting = mode;
      String str = "Telly";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isUsableBlockItem(Item item) {
      boolean flag;
      if (item instanceof BlockItem && !excludedBlocks.contains(((BlockItem)item).getBlock()) && ContainerSlotMapper.isFullCubeBlockItem(item)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Telly";
      ModeSetting modeSetting = mode;
      String str = "Telly";
      if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str) && this.eagle.getValue()) {
         KeyboardInputTickEvent keyboardInputTickEvent2;
         boolean flag;
         if (this.placeCount % 4 != 0) {
            flag = false;
            keyboardInputTickEvent2 = keyboardInputTickEvent;
         } else {
            flag = true;
            keyboardInputTickEvent2 = keyboardInputTickEvent;
         }

         keyboardInputTickEvent2.setSneak(flag);
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase().equals(EventPhase.POST)) {
         this.blockFly.getValue();
      }
   }

   public Rotation getRotationTo(Vec3d vec3d, Vec3d vec3d2) {
      double d = vec3d.x - vec3d2.x;
      double d2 = vec3d.y - vec3d2.y;
      double d3 = vec3d.z - vec3d2.z;
      return new Rotation(
         MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F),
         MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(d2, Math.sqrt(d * d + d3 * d3)))))
      );
   }

   public int getBlockCountColor(int n) {
      if (n < 16) {
         return new Color(255, 80, 80).getRGB();
      } else {
         return n < 32 ? new Color(255, 220, 80).getRGB() : Color.BLACK.getRGB();
      }
   }

   public static MinecraftClient getMinecraft() {
      return Module.minecraftClient;
   }

   public Boolean isMarkHidden() {
      boolean flag;
      if (!this.mark.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (this.abuseRotation.getValue() && RotationUtil.currentRotation != null) {
         this.rotateAndInteractItem(30.0F, RotationUtil.currentRotation.yaw);
      }

      if (this.currentTarget != null
         && !BlinkPacketQueue.lagging
         && RotationUtil.getCurrentRotation() != null
         && Module.minecraftClient.interactionManager != null
         && this.shouldPlace) {
         float f = RotationUtil.getCurrentRotation().yaw;
         long l = 73405108277363L;
         float f2 = RotationUtil.getCurrentRotation().pitch;
         float f3 = f;
         BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f3, f2, BlockRaycastUtil::isReplaceableBlock);
         ClientPlayerEntity player = Module.minecraftClient.player;
         float f4 = RotationUtil.getCurrentRotation().yaw;
         float f5 = RotationUtil.getCurrentRotation().pitch;
         BlockPos pos = this.currentTarget.getPos();
         Direction face = this.currentTarget.getFace();
         long l2 = 48227507606373L;
         Direction direction = face;
         BlockPos blockPos = pos;
         float f6 = f5;
         float f7 = f4;
         ClientPlayerEntity clientPlayerEntity = player;
         PlayerEntity playerEntity = clientPlayerEntity;
         BlockPos blockPos2 = blockPos;
         Direction direction2 = direction;
         boolean flag = true;
         Predicate<BlockState> blockStates = BlockRaycastUtil::isReplaceableBlock;
         PlayerEntity playerEntity2 = playerEntity;
         BlockPos blockPos3 = blockPos2;
         Direction direction3 = direction2;
         Predicate<BlockState> blockStates2 = blockStates;
         boolean flag2;
         if (playerEntity2 != null && direction3 != null) {
            BlockHitResult blockHitResult2 = BlockRaycastUtil.raycast(f7, f6, blockStates2);
            if (blockHitResult2 != null
               && blockPos3.getX() == blockHitResult2.getBlockPos().getX()
               && blockPos3.getY() == blockHitResult2.getBlockPos().getY()
               && blockPos3.getZ() == blockHitResult2.getBlockPos().getZ()
               && (direction3 == blockHitResult2.getSide() || !flag)) {
               flag2 = true;
            } else {
               flag2 = false;
            }
         } else {
            flag2 = false;
         }

         if (flag2) {
            if (this.blockSource.getHand().equals(Hand.MAIN_HAND)) {
               Module.minecraftClient.player.getInventory().selectedSlot = this.blockSource.getSlot();
            }

            if (this.duplicateRotPlace.getValue() && MovementUtil.lastPitchDelta > 2.0) {
               double d = Math.abs(MovementUtil.lastPitchDelta - MovementUtil.previousPitchDelta);
               if (d < 1.0E-4) {
                  return;
               }
            }

            if (this.blockFly.getValue()) {
               if (!OutboundPacketQueue.holding) {
                  OutboundPacketQueue.startHolding();
               }

               if (this.placeCount == 0) {
                  PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, new BlockPos(0, 0, 0), Direction.DOWN);
                  if (PacketDispatcher.client.getNetworkHandler() != null) {
                     PacketDispatcher.client.getNetworkHandler().getConnection().send(playerActionC2SPacket, null);
                     Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(playerActionC2SPacket));
                  }

                  StateFlags.offhandSwapPending = true;
               }
            }

            if (this.interactItemBeforePlace.getValue()) {
               Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND);
            }

            ActionResult actionResult = Module.minecraftClient.interactionManager.interactBlock(Module.minecraftClient.player, this.blockSource.getHand(), blockHitResult);
            StateFlags.skipSlotSync = true;
            if (actionResult == ActionResult.SUCCESS) {
               this.placeCount++;
               this.blockPos = this.currentTarget.getPos().offset(this.currentTarget.getFace());
               if (MovementUtil.lastPitchDelta > 0.0) {
                  MovementUtil.previousPitchDelta = MovementUtil.lastPitchDelta;
               }

               if (this.noSwing.getValue()) {
                  PacketDispatcher.sendPacket(new HandSwingC2SPacket(this.blockSource.getHand()));
               } else {
                  Module.minecraftClient.player.swingHand(this.blockSource.getHand());
               }
            }
         }
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (this.isEnabled() && Module.minecraftClient.player != null && this.blockCount.getValue()) {
         int n = Math.max(0, this.countBlockItemsIncludingOffhand());
         if (n > this.maxBlockCount) {
            this.maxBlockCount = n;
         }

         float f = MathHelper.clamp((float)n / (float)this.maxBlockCount, 0.0F, 1.0F);
         float f2 = (float)Module.minecraftClient.getWindow().getScaledWidth() / 2.0F;
         float f3 = (float)Module.minecraftClient.getWindow().getScaledHeight() / 2.0F;
         float f4 = f3 + 15.0F + this.blockCountYOffset.getValue().floatValue();
         ModeSetting blockCountStyle = this.blockCountStyle;
         (new Object[1])[0] = "Old";
         ModeSetting modeSetting = blockCountStyle;
         String str = "Old";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            String str2 = n + " Blocks";
            int n2 = Math.round(f2 - (float)Module.minecraftClient.textRenderer.getWidth(str2) / 2.0F);
            gameRendererRenderEvent.getDrawContext().drawText(Module.minecraftClient.textRenderer, str2, n2, Math.round(f4), this.getBlockCountColorOld(n), true);
            this.blockCountLastDisplayed = n;
            this.blockCountOldValue = n;
         } else {
            blockCountStyle = this.blockCountStyle;
            (new Object[1])[0] = "Retro";
            modeSetting = blockCountStyle;
            str = "Retro";
            if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
               ItemStack heldBlockStack = this.getHeldBlockStack();
               float f5 = 1.0F;
               float f6 = 26.0F * f5;
               float f7 = 5.0F * f5;
               float f8 = 5.0F * f5;
               float f9 = 18.0F * f5;
               float f10 = 4.0F * f5;
               float f11 = 10.0F * f5;
               float f12 = 10.0F * f5;
               float f13 = 0.0F * f5;
               NanoVGRenderer instance = NanoVGRenderer.instance;
               ScissorStack instance2 = ScissorStack.instance;
               float[] fs = new float[]{0.0F};
               String str3 = "Blocks";
               String str4 = String.valueOf(n);
               float f14 = 3.0F * f5;
               instance.beginFrame(
                  74081765030516L,
                  true,
                  var19x -> this.drawBlockCountBar(
                        instance, str3, f12, str4, f11, fs, f14, f10, f9, f8, f2, n, f4, f6, f13, instance2, f, f7, var19x
                     )
               );
               if (!heldBlockStack.isEmpty()) {
                  float f15 = f10 + f9 + f8 + fs[0] + f8;
                  float f16 = f2 - f15 / 2.0F;
                  float f17 = f16 + f10;
                  float f18 = f4 + (f6 - f9) / 2.0F;
                  float f19 = f9 / 16.0F;
                  MatrixStack matrices = gameRendererRenderEvent.getDrawContext().getMatrices();
                  matrices.push();
                  matrices.translate(f17, f18, 0.0F);
                  matrices.scale(f19, f19, 1.0F);
                  gameRendererRenderEvent.getDrawContext().drawItem(heldBlockStack, 0, 0);
                  matrices.pop();
               }
            }

            this.blockCountLastDisplayed = n;
            this.blockCountOldValue = n;
         }
      }
   }

   public void drawBlockCountBar(
      NanoVGRenderer nanoVGRenderer,
      String str,
      float f,
      String str2,
      float f2,
      float[] fs,
      float f3,
      float f4,
      float f5,
      float f6,
      float f7,
      int n,
      float f8,
      float f9,
      float f10,
      ScissorStack scissorStack,
      float f11,
      float f12,
      long l
   ) {
      float textWidth = nanoVGRenderer.getTextWidth(l, str, f, FontRegistry.interRegular);
      float textWidth2 = nanoVGRenderer.getTextWidth(l, str2, f2, FontRegistry.interSemiBold);
      fs[0] = textWidth + f3 + textWidth2;
      float f13 = f4 + f5 + f6 + fs[0] + f6;
      float f14 = f7 - f13 / 2.0F;
      int n2 = new Color(0, 0, 0, 90).getRGB();
      int n3 = new Color(255, 255, 255, 90).getRGB();
      int blockCountColorOld = this.getBlockCountColorOld(n);
      int blockCountColor = this.getBlockCountColor(n);
      textWidth = nanoVGRenderer.getTextWidth(l, str, f, FontRegistry.interRegular);
      float f15 = f14 + f4 + f5 + f6;
      float f16 = f14 + f13 - f6;
      float f17 = Math.max(0.0F, f16 - f15);
      float f18 = fs[0];
      float f19 = f15 + Math.max(0.0F, (f17 - f18) / 2.0F);
      float f20 = f8 + f9 / 2.0F + f10;
      float f21 = f8 + f9 / 2.0F + f10;
      Rect rect = scissorStack.pushScissor(l, f14 + f13 * f11, 123779087867067L, f8, f13 - f13 * f11, f9);
      nanoVGRenderer.drawRoundedRect(l, f14, f8, f13, 51467338689617L, f9, n2, f12);
      nanoVGRenderer.drawTextLeftTop(l, str, f19, f20, new Color(220, 220, 220).getRGB(), f, FontRegistry.interRegular);
      nanoVGRenderer.drawTextLeftTop(l, str2, f19 + textWidth + f3, f21, blockCountColorOld, f2, FontRegistry.interSemiBold);
      scissorStack.removeScissor(l, rect);
      Rect rect2 = scissorStack.pushScissor(l, f14, 123779087867067L, f8, f13 * f11, f9);
      nanoVGRenderer.drawRoundedRect(l, f14, f8, f13, 51467338689617L, f9, n3, f12);
      nanoVGRenderer.drawTextLeftTop(l, str, f19, f20, new Color(0, 0, 0, 204).getRGB(), f, FontRegistry.interRegular);
      nanoVGRenderer.drawTextLeftTop(l, str2, f19 + textWidth + f3, f21, blockCountColor, f2, FontRegistry.interSemiBold);
      scissorStack.removeScissor(l, rect2);
   }

   public static boolean isTargetBlocked(PlacementTarget placementTarget) {
      BlockState blockState = Module.minecraftClient.world.getBlockState(placementTarget.getPos().offset(placementTarget.getFace()));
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

      boolean flag2;
      if (!flag) {
         flag2 = true;
      } else {
         flag2 = false;
      }

      return flag2;
   }

   public static int[] getDecodeScratchArray() {
      return intValueArray;
   }

   public Direction findPlaceFaceTo(BlockPos blockPos) {
      ArrayList<PlacementTarget> placementTargets = new ArrayList<>();
      BlockPos blockPos2 = new BlockPos(
         (int)Math.floor(Module.minecraftClient.player.getX()),
         (int)Math.floor(Module.minecraftClient.player.getY()),
         (int)Math.floor(Module.minecraftClient.player.getZ())
      );
      if (this.canReplaceAt(blockPos.east()) && !blockPos.east().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.east(), Direction.EAST));
      }

      if (this.canReplaceAt(blockPos.north()) && !blockPos.north().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.north(), Direction.NORTH));
      }

      if (this.canReplaceAt(blockPos.south()) && !blockPos.south().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.south(), Direction.SOUTH));
      }

      if (this.canReplaceAt(blockPos.west()) && !blockPos.west().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.west(), Direction.WEST));
      }

      if (placementTargets.isEmpty()) {
         return null;
      } else {
         placementTargets.sort(Comparator.comparingDouble(var1x -> getSquaredDistanceToTarget(blockPos2, var1x)));
         placementTargets.removeIf(Scaffold::isTargetBlocked);
         return placementTargets.getFirst().getFace();
      }
   }

   public Boolean isEagleDisabled() {
      boolean flag;
      if (!this.eagle.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isHeypixelUpTellyDisabled() {
      boolean flag;
      if (!this.heypixelUpTelly.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isBlockCountOffsetHidden() {
      boolean flag;
      if (!this.blockCount.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.jumpMode.getName(), this::isNotTellyMode);
      this.addOptionVisibilitySupplier(24850799458744L, this.placeTick.getName(), this::isTellyOrSnapMode);
      this.addOptionVisibilitySupplier(24850799458744L, this.heypixelUpTelly.getName(), this::isNotTellyModeSetting);
      this.addOptionVisibilitySupplier(24850799458744L, this.safeMode.getName(), this::isHeypixelUpTellyDisabled);
      this.addOptionVisibilitySupplier(24850799458744L, this.godBridge.getName(), this::isNotNormalMode);
      this.addOptionVisibilitySupplier(24850799458744L, this.eagleTick.getName(), this::isEagleDisabled);
      this.addOptionVisibilitySupplier(24850799458744L, this.keepEagleTick.getName(), this::isEagleTickHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.fov.getName(), this::isKeepFovDisabled);
      this.addOptionVisibilitySupplier(24850799458744L, this.markLineColor.getName(), this::isMarkDisabled);
      this.addOptionVisibilitySupplier(24850799458744L, this.markSideColor.getName(), this::isMarkHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.blockCountStyle.getName(), this::isBlockCountStyleHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.blockCountYOffset.getName(), this::isBlockCountOffsetHidden);
   }

   public static double getSquaredDistance(BlockPos blockPos, BlockPos blockPos2) {
      return blockPos2.getSquaredDistance(blockPos);
   }

   public Boolean isNotTellyModeSetting() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Telly";
      ModeSetting modeSetting = mode;
      String str = "Telly";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public BlockPos findNearestPlaceablePos() {
      BlockPos blockPos = new BlockPos(
         (int)Math.floor(Module.minecraftClient.player.getX()),
         (int)Math.floor(Module.minecraftClient.player.getY()),
         (int)Math.floor(Module.minecraftClient.player.getZ())
      );
      ArrayList<BlockPos> blockPoses = new ArrayList<>();
      getDecodeScratchArray();
      Map<BlockPos, Object> valueMap = this.getNearbyBlockMap();

      for (Map.Entry<BlockPos, Object> entry : valueMap.entrySet()) {
         Object key = entry.getKey();
         boolean flag = false;
         BlockPos blockPos2 = (BlockPos)key;
         if (this.canPlaceAgainst(blockPos2)) {
            blockPoses.add((BlockPos)entry.getKey());
         }
      }

      blockPoses.removeIf(var1 -> isNotBelow(blockPos, var1));
      if (blockPoses.isEmpty()) {
         return null;
      } else {
         blockPoses.sort(Comparator.comparingDouble(var1 -> getSquaredDistance(blockPos, var1)));
         return blockPoses.getFirst();
      }
   }

   public Boolean isEagleTickHidden() {
      boolean flag;
      if (!this.eagle.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onHandleInputEvents(HandleInputEventsEvent handleInputEventsEvent) {
      handleInputEventsEvent.setCancelled(true);
   }

   public float distanceToBlock(Entity entity, BlockPos blockPos) {
      float f = (float)(entity.getX() - (double)blockPos.getX());
      float f2 = (float)(entity.getY() - (double)blockPos.getY());
      float f3 = (float)(entity.getZ() - (double)blockPos.getZ());
      return MathHelper.sqrt(f * f + f2 * f2 + f3 * f3);
   }

   public static record ScaffoldBlockSource(int slot, Hand hand) {

      public Hand getHand() {
         return this.hand;
      }

      public boolean isInvalid() {
         if (Scaffold.getClientInstance().player == null) {
            return false;
         } else if (this.hand.equals(Hand.OFF_HAND)) {
            ItemStack offHandStack = Scaffold.getClient().player.getOffHandStack();
            boolean flag;
            if (!offHandStack.isEmpty() && offHandStack.getItem() instanceof BlockItem) {
               flag = false;
            } else {
               flag = true;
            }

            return flag;
         } else {
            boolean flag2;
            if (!Scaffold.getMinecraftClient().player.getInventory().getStack(this.slot).isEmpty()
               && Scaffold.getMinecraft().player.getInventory().getStack(this.slot).getItem() instanceof BlockItem) {
               flag2 = false;
            } else {
               flag2 = true;
            }

            return flag2;
         }
      }

      public int getSlot() {
         return this.slot;
      }
   }
}
