package dev.southside.player;

import dev.southside.config.ConfigurableHolder;
import dev.southside.data.PlacementTarget;
import dev.southside.util.MinecraftInstance;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class PlacementHelper implements MinecraftInstance {
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
   public static Map<Object, Object[]> cipherCache;

   public static int decodeIntConstant(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 27064;
      if (decodedIntConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedIntConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/az", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   public boolean isBlocked(Vec3d vec3d, BlockPos blockPos, BlockPos blockPos2) {
      return ((double)this.isBlocked(vec3d, blockPos2) > client.player.getBlockInteractionRange() || blockPos2.getY() >= blockPos.getY());
   }

   public boolean isPlaceable(BlockPos blockPos, long l) {
      long l2 = 19053790316570L ^ l;
      Block block = client.world.getBlockState(blockPos).getBlock();
      Block[] blocks = new Block[decodeIntConstant(26033, 3826773783546758452L ^ l2)];
      blocks[0] = Blocks.ANVIL;
      blocks[1] = Blocks.AIR;
      blocks[2] = Blocks.WATER;
      blocks[3] = Blocks.FIRE;
      blocks[4] = Blocks.LAVA;
      blocks[5] = Blocks.SKELETON_SKULL;
      blocks[decodeIntConstant(3626, 2663677429482253997L ^ l2)] = Blocks.OAK_SIGN;
      blocks[decodeIntConstant(5739, 881321748874819309L ^ l2)] = Blocks.TRAPPED_CHEST;
      blocks[decodeIntConstant(29385, 6582197888148673099L ^ l2)] = Blocks.CHEST;
      blocks[decodeIntConstant(9342, 8734301568580207866L ^ l2)] = Blocks.ENCHANTING_TABLE;
      blocks[decodeIntConstant(1317, 6540785997424453028L ^ l2)] = Blocks.ENDER_CHEST;
      blocks[decodeIntConstant(2658, 3430151855024007906L ^ l2)] = Blocks.CRAFTING_TABLE;
      blocks[decodeIntConstant(32109, 6787979209554533870L ^ l2)] = Blocks.COBWEB;
      return !Arrays.asList(blocks).contains(block);
   }

   public PlacementTarget findPlacementTarget(BlockPos blockPos, Vec3d vec3d, long l) {
      long l2 = 19053790316570L ^ l;
      long l3 = l2 ^ 51819669766371L;
      long l4 = l2 ^ 32858259589313L;
      PlacementTarget placementTarget;
      if (this.findAdjacentPlacement(blockPos, l4) == null) {
         BlockPos blockPos2 = this.findPlacementPos(l3, vec3d);
         if (blockPos2 == null) {
            return null;
         }

         Direction direction = this.isBlocked(blockPos2, vec3d);
         if (direction == null) {
            return null;
         }

         placementTarget = new PlacementTarget(blockPos2, direction);
      } else {
         placementTarget = this.findAdjacentPlacement(blockPos, l4);
      }

      return this.isReplaceable(placementTarget.getPos().offset(placementTarget.getFace())) ? placementTarget : null;
   }

   public static double isBlocked(BlockPos blockPos, BlockPos blockPos2) {
      return blockPos2.getSquaredDistance(blockPos);
   }

   public PlacementTarget isBlocked(Vec3d vec3d, long l, float f) {
      long l2 = 19053790316570L ^ l;
      long l3 = l2 ^ 120822985187966L;
      return this.isReplaceable(new BlockPos((int)Math.floor(vec3d.getX()), (int)Math.floor(vec3d.getY()), (int)Math.floor(vec3d.getZ()))) ? this.findPlacementTarget(new BlockPos((int)Math.floor(vec3d.getX()), (int)f, (int)Math.floor(vec3d.getZ())), vec3d, l3) : null;
   }

   public static boolean isBlocked(PlacementTarget placementTarget) {
      return !client.world.getBlockState(placementTarget.getPos().offset(placementTarget.getFace())).isAir();
   }

   public float isBlocked(Vec3d vec3d, BlockPos blockPos) {
      float f = (float)(vec3d.getX() - (double)blockPos.getX());
      float f2 = (float)(vec3d.getY() - (double)blockPos.getY());
      float f3 = (float)(vec3d.getZ() - (double)blockPos.getZ());
      return MathHelper.sqrt(f * f + f2 * f2 + f3 * f3);
   }

   public Map<BlockPos, Object> isBlocked(Vec3d vec3d) {
      ConfigurableHolder.getConfigurableArray();
      HashMap valueMap = new HashMap();
      if (vec3d == null) {
         return valueMap;
      } else {
         for (int i = 5; i >= -4; i--) {
            for (int j = 5; j >= -4; j--) {
               for (int k = 5; k >= -4; k--) {
                  BlockPos blockPos = new BlockPos((int)vec3d.getX() + i, (int)vec3d.getY() + j, (int)vec3d.getZ() + k);
                  Block block = this.isBlocked(blockPos);
                  if (block != null) {
                     valueMap.put(blockPos, block);
                  }
               }
            }
         }

         return valueMap;
      }
   }

   public static double isBlocked(BlockPos blockPos, PlacementTarget placementTarget) {
      return placementTarget.getPos().getSquaredDistance(blockPos);
   }

   public PlacementTarget findAdjacentPlacement(BlockPos blockPos, long l) {
      long l2 = 19053790316570L ^ l;
      long l3 = l2 ^ 87713771799449L;
      ConfigurableHolder.getConfigurableArray();
      if (this.isPlaceable(blockPos.add(-1, 0, 0), l3)) {
         return new PlacementTarget(blockPos.add(-1, 0, 0), Direction.EAST);
      } else if (this.isPlaceable(blockPos.add(1, 0, 0), l3)) {
         return new PlacementTarget(blockPos.add(1, 0, 0), Direction.WEST);
      } else if (this.isPlaceable(blockPos.add(0, 0, 1), l3)) {
         return new PlacementTarget(blockPos.add(0, 0, 1), Direction.NORTH);
      } else if (this.isPlaceable(blockPos.add(0, 0, -1), l3)) {
         return new PlacementTarget(blockPos.add(0, 0, -1), Direction.SOUTH);
      } else {
         return this.isPlaceable(blockPos.add(0, -1, 0), l3) ? new PlacementTarget(blockPos.add(0, -1, 0), Direction.UP) : null;
      }
   }

   public BlockPos findPlacementPos(long l, Vec3d vec3d) {
      long l2 = 19053790316570L ^ l;
      long l3 = l2 ^ 137461130038203L;
      BlockPos blockPos = new BlockPos((int)Math.floor(vec3d.getX()), (int)Math.floor(vec3d.getY()), (int)Math.floor(vec3d.getZ()));
      ArrayList<BlockPos> blockPoses = new ArrayList<>();
      Map<BlockPos, Object> valueMap = this.isBlocked(vec3d);

      for (Entry entry : valueMap.entrySet()) {
         BlockPos key = (BlockPos)entry.getKey();
         if (this.isPlaceable(key, l3)) {
            blockPoses.add((BlockPos)entry.getKey());
         }
      }

      blockPoses.removeIf(var3x -> this.isBlocked(vec3d, blockPos, var3x));
      if (blockPoses.isEmpty()) {
         return null;
      } else {
         blockPoses.sort(Comparator.comparingDouble(var1x -> isBlocked(blockPos, var1x)));
         return blockPoses.get(0);
      }
   }

   public boolean isReplaceable(BlockPos blockPos) {
      return client.world != null && client.world.getBlockState(blockPos).isAir();
   }

   public Block isBlocked(BlockPos blockPos) {
      return client.world.getBlockState(blockPos).getBlock();
   }

   public Direction isBlocked(BlockPos blockPos, Vec3d vec3d) {
      ConfigurableHolder.getConfigurableArray();
      ArrayList<PlacementTarget> placementTargets = new ArrayList<>();
      BlockPos blockPos2 = new BlockPos((int)Math.floor(vec3d.getX()), (int)Math.floor(vec3d.getY()), (int)Math.floor(vec3d.getZ()));
      if (this.isReplaceable(blockPos.east()) && !blockPos.east().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.east(), Direction.EAST));
      }

      if (this.isReplaceable(blockPos.north()) && !blockPos.north().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.north(), Direction.NORTH));
      }

      if (this.isReplaceable(blockPos.south()) && !blockPos.south().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.south(), Direction.SOUTH));
      }

      if (this.isReplaceable(blockPos.west()) && !blockPos.west().equals(blockPos2)) {
         placementTargets.add(new PlacementTarget(blockPos.west(), Direction.WEST));
      }

      if (placementTargets.isEmpty()) {
         return null;
      } else {
         placementTargets.sort(Comparator.comparingDouble(var1x -> isBlocked(blockPos2, var1x)));
         placementTargets.removeIf(PlacementHelper::isBlocked);
         return placementTargets.get(0).getFace();
      }
   }

   static {
      clinit$body();
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      encryptedIntConstants = new long[]{
         6071604095852651005L,
         1876738862400966024L,
         29597196853027994L,
         233922985134627547L,
         -6870000917177450204L,
         -235229899315330001L,
         -3670689811047548970L,
         -5272603307326894456L
      };
      decodedIntConstants = new Integer[8];
   }
}
