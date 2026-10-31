package dev.southside.util;

import dev.southside.mixin.CreativeInventoryScreenAccessor;
import dev.southside.mixin.HorseScreenHandlerAccessor;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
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
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;

public class ContainerSlotMapper implements MinecraftInstance {
   public static final int INT_VALUE = 0;
   public static final int INT_VALUE2 = 8;
   public static final int INT_VALUE3 = 45;
   public static final int INT_VALUE4 = 9;
   public static final int INT_VALUE5 = 35;
   public static final int INT_VALUE6 = 36;
   public static final int INT_VALUE7 = 39;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   public static boolean isCraftingInputRange(int n, long l) {
      long l2 = 21541805479670L ^ l;
      boolean flag;
      if (n >= decryptIntConstant(10791, 7453416189158587409L ^ l2) && n <= decryptIntConstant(21096, 8372749655364568136L ^ l2)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int mapStonecutterSlot(long l, int n) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 62519030780165L;
      long l4 = l2 ^ 116084438827103L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(28642, 2838132183244178747L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 2 + (n - decryptIntConstant(24912, 1168861010931288982L ^ l2)) : -1;
      }
   }

   public static int mapPlayerInventorySlot(long l, int n) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 87525834463256L;
      long l4 = l2 ^ 16453870809681L;
      if (isInLowerSlotRange(l3, n)) {
         return decryptIntConstant(1986, 6566107184176362817L ^ l2) + n;
      } else {
         return isCraftingInputRange(n, l4) ? 5 + (n - decryptIntConstant(1986, 6566107184176362817L ^ l2)) : n;
      }
   }

   public static int mapAnvilSlot(long l, int n) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 98020549449738L;
      long l4 = l2 ^ 9270337030480L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(3471, 936490472420027971L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 1 + (n - decryptIntConstant(32068, 3895120724370742936L ^ l2)) : -1;
      }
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

   public static int mapCraftingSlot(long l, int n) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 8077327912186L;
      long l4 = l2 ^ 94630970416544L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(21286, 6372483587249333266L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? n + 1 : -1;
      }
   }

   public static boolean isFullCubeBlockItem(Item item) {
      if (item instanceof BlockItem blockItem) {
         Block block = blockItem.getBlock();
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
      } else {
         return false;
      }
   }

   public static int mapContainerSlotByRows(int n, int n2, long l) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 56335428593252L;
      long l4 = l2 ^ 108253679138622L;
      if (isInLowerSlotRange(l4, n)) {
         return (n2 + 3) * decryptIntConstant(24912, 1168872142372584695L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3)
            ? n2 * decryptIntConstant(24912, 1168872142372584695L ^ l2) + (n - decryptIntConstant(24912, 1168872142372584695L ^ l2))
            : -1;
      }
   }

   static {
      clinit$body();
   }

   public static int decryptIntConstant(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 16041;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         long l2 = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l2 >>> 56)),
            (byte)((int)(l2 >>> 48)),
            (byte)((int)(l2 >>> 40)),
            (byte)((int)(l2 >>> 32)),
            (byte)((int)(l2 >>> 24)),
            (byte)((int)(l2 >>> 16)),
            (byte)((int)(l2 >>> 8)),
            (byte)((int)l2)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = cipherCache.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/Ac", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public static boolean isInLowerSlotRange(long l, int n) {
      long l2 = 21541805479670L ^ l;
      boolean flag;
      if (n >= 0 && n <= decryptIntConstant(7332, 4442523643230855381L ^ l2)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int mapLecternSlot(long l, int n) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 79299916398023L;
      long l4 = l2 ^ 27862131960989L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(9603, 9100633117241418628L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 3 + (n - decryptIntConstant(24912, 1168912967876142932L ^ l2)) : -1;
      }
   }

   public static int mapHopperSlot(long l, int n) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 10243781175691L;
      long l4 = l2 ^ 96865669527761L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(9603, 9100561897618175944L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 3 + (n - decryptIntConstant(24912, 1168843982591111960L ^ l2)) : -1;
      }
   }

   public static int mapGeneric3x3Slot(int n, long l) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 115612723620376L;
      long l4 = l2 ^ 62047051070274L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(1986, 6565975875178550811L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? n : -1;
      }
   }

   public static int mapLoomSlot(long l, int n) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 12604072731330L;
      long l4 = l2 ^ 99225663026072L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(10266, 1258184048412684553L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 4 + (n - decryptIntConstant(24912, 1168846071913592913L ^ l2)) : -1;
      }
   }

   public static int mapShulkerBoxSlot(int n, long l) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 73760914496094L;
      long l4 = l2 ^ 20193161628420L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(29383, 215275963699123038L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 5 + (n - decryptIntConstant(24912, 1168925085627138253L ^ l2)) : -1;
      }
   }

   public static int mapEnchantmentSlot(int n, long l) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 40729089714912L;
      long l4 = l2 ^ 127829531311034L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(27707, 3008035884548340992L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 2 + (n - decryptIntConstant(24912, 1168892130684219507L ^ l2)) : -1;
      }
   }

   public static int mapCreativeSlot(long l, int n) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 27192606777717L;
      return client.currentScreen instanceof CreativeInventoryScreen
            && CreativeInventoryScreenAccessor.getSelectedTab() == Registries.ITEM_GROUP.get(ItemGroups.INVENTORY)
         ? mapPlayerInventorySlot(l3, n)
         : -1;
   }

   public static int mapFurnaceLikeSlot(long l, int n) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 113010730448248L;
      long l4 = l2 ^ 61023018230818L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(9603, 9100612995842435899L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 3 + (n - decryptIntConstant(24912, 1168964416502476779L ^ l2)) : -1;
      }
   }

   public static int mapBeaconSlot(int n, long l) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 92047178883348L;
      long l4 = l2 ^ 3295251066958L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(9603, 9100624973783514967L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 3 + (n - decryptIntConstant(24912, 1168907917196557191L ^ l2)) : -1;
      }
   }

   public static int mapMerchantSlot(int n, long l) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 37289433251910L;
      long l4 = l2 ^ 123842233028892L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(29364, 3615149105994942758L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 5 + (n - decryptIntConstant(24912, 1168888422474865365L ^ l2)) : -1;
      }
   }

   public static boolean isInUpperSlotRange(int n, long l) {
      long l2 = 21541805479670L ^ l;
      boolean flag;
      if (n >= decryptIntConstant(24912, 1168837684008569957L ^ l2) && n <= decryptIntConstant(23332, 2328587710976882176L ^ l2)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static int mapCartographySlot(int n, long l) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 4288875117576L;
      long l4 = l2 ^ 90910763396434L;
      if (isInLowerSlotRange(l4, n)) {
         return decryptIntConstant(27425, 8268066792811965680L ^ l2) + n;
      } else {
         return isInUpperSlotRange(n, l3) ? 3 + (n - decryptIntConstant(24912, 1168855486592886427L ^ l2)) : -1;
      }
   }

   public static int mapHorseSlot(ScreenHandler screenHandler, int n, long l) {
      long l2 = 21541805479670L ^ l;
      long l3 = l2 ^ 108194180717275L;
      long l4 = l2 ^ 56275624250241L;
      AbstractHorseEntity entity = ((HorseScreenHandlerAccessor)screenHandler).getEntity();
      if (entity instanceof LlamaEntity llamaEntity) {
         int strength = llamaEntity.getStrength();
         if (isInLowerSlotRange(l4, n)) {
            return 2 + 3 * strength + decryptIntConstant(8140, 7331570450509741781L ^ l2) + n;
         }

         if (isInUpperSlotRange(n, l3)) {
            return 2 + 3 * strength + 1 + (n - decryptIntConstant(24912, 1168959390162042952L ^ l2));
         }
      } else if (!(entity instanceof HorseEntity) && !(entity instanceof SkeletonHorseEntity) && !(entity instanceof ZombieHorseEntity)) {
         if (entity instanceof AbstractDonkeyEntity abstractDonkeyEntity) {
            boolean chest = abstractDonkeyEntity.hasChest();
            if (isInLowerSlotRange(l4, n)) {
               int n2;
               if (chest) {
                  n2 = decryptIntConstant(689, 4759194553115059130L ^ l2);
               } else {
                  n2 = decryptIntConstant(27707, 3008114139143359803L ^ l2);
               }

               return n2 + n;
            }

            if (isInUpperSlotRange(n, l3)) {
               int n3;
               if (chest) {
                  n3 = decryptIntConstant(7698, 5537066783342968589L ^ l2);
               } else {
                  n3 = 2;
               }

               return n3 + (n - decryptIntConstant(24912, 1168959390162042952L ^ l2));
            }
         }
      } else {
         if (isInLowerSlotRange(l4, n)) {
            return decryptIntConstant(27707, 3008114139143359803L ^ l2) + n;
         }

         if (isInUpperSlotRange(n, l3)) {
            return 2 + (n - decryptIntConstant(24912, 1168959390162042952L ^ l2));
         }
      }

      return -1;
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         -5848823164167404399L,
         648330529203412366L,
         1182194893887288250L,
         7546089128307693368L,
         6139010592576858507L,
         -8377211332437895525L,
         5436848003080965690L,
         -2754822945544394372L,
         -2961742698717399322L,
         8356467137292556764L,
         5987183792557857648L,
         -6486413339870692059L,
         -9166490262873982569L,
         -2766425128467262072L,
         1549271370038951022L,
         -4230773226111210795L,
         30688205972895324L,
         363370515709906159L,
         116753225586570183L,
         6019418485509917343L,
         8650908679009712803L,
         -6052807258839512417L,
         -4579722242822220897L,
         7364427468124390218L,
         4256540966335319764L
      };
      INTEGER_ARRAY = new Integer[25];
   }
}
