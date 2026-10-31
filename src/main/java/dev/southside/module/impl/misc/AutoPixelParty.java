package dev.southside.module.impl.misc;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import dev.southside.util.path.PathFinder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;

public class AutoPixelParty extends Module {
   public NumberSetting searchChunkRadius = new NumberSetting("Search Chunk Radius", 6, 80422696680799L, 5, 10);
   public NumberSetting hotBarIndex = new NumberSetting("HotBar Index", 5, 1, 9, 1);
   public static final int INT_VALUE = 10;
   public static final long LONG_VALUE = 8L;
   public static final long LONG_VALUE2 = 3000L;
   public final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public final ExecutorService executorService = Executors.newSingleThreadExecutor(AutoPixelParty::createSearchThread);
   public Future<?> future = null;
   public final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
   public Block block = null;
   public volatile boolean hasTarget = false;
   public volatile long searchCooldownUntil = -1L;
   public final AtomicInteger atomicInteger = new AtomicInteger(0);
   public static Map cipherCache;

   public void scheduleSearchTimeout() {
      int n = this.atomicInteger.incrementAndGet();
      CompletableFuture.delayedExecutor(3000L, TimeUnit.MILLISECONDS).execute(() -> this.onSearchTimeout(n));
   }

   public void cancelSearch() {
      if (this.searchCooldownUntil >= 0L) {
         this.searchCooldownUntil = -1L;
         this.atomicInteger.incrementAndGet();
      }
   }

   public void stopSearch() {
      this.atomicBoolean.set(true);
      if (this.future != null) {
         this.future.cancel(true);
         this.future = null;
      }

      this.hasTarget = false;
   }

   public void onSearchError(Throwable throwable) {
      if (this.minecraftClient.player != null) {
         this.minecraftClient.player.sendMessage(Text.literal("[AutoPixelParty] 搜索时发生错误: " + throwable.getMessage()), false);
      }
   }

   @Override
   public void onDisable() {
      this.stopSearch();
      this.block = null;
      this.scheduleSearchTimeout();
      super.onDisable();
   }

   public void onBlockFound(BlockPos blockPos) {
      if (this.minecraftClient.player != null) {
         this.minecraftClient.player.sendMessage(Text.literal("[AutoPixelParty] 找到方块, 前往: " + blockPos.toShortString()), false);
      }

      PathFinder.cia$k(blockPos);
      this.hasTarget = true;
   }

   public void searchBlockInChunks(Block block) {
      try {
         ClientWorld world = this.minecraftClient.world;
         BlockPos blockPos = this.minecraftClient.player.getBlockPos();
         int n = blockPos.getX() >> 4;
         int n2 = blockPos.getZ() >> 4;
         BlockPos blockPos2 = null;
         double d = Double.MAX_VALUE;

         label142:
         for (int i = 0; i <= this.searchChunkRadius.getValue().intValue(); i++) {
            boolean flag = this.atomicBoolean.get();
            if (!flag) {
               for (int j = n - i; j <= n + i && !this.atomicBoolean.get(); j++) {
                  int n3 = n2 - i;

                  for (int k = n3; k <= n2 + i && !this.atomicBoolean.get(); k++) {
                     Chunk chunk = world.getChunk(j, k, ChunkStatus.FULL, false);
                     if (chunk != null) {
                        int n4 = j << 4;
                        int n5 = k << 4;
                        int y = blockPos.getY();
                        int n6 = Math.max(world.getBottomY(), y - 10);
                        int n7 = Math.min(world.getBottomY() + world.getHeight() - 1, y);

                        for (int l = 0; l < 16 && !this.atomicBoolean.get(); l++) {
                           for (int m = 0; m < 16 && !this.atomicBoolean.get(); m++) {
                              int n8 = n4 + l;
                              int n9 = n8;
                              int n10 = n5 + m;
                              double x = (double)n8 + 0.5 - this.minecraftClient.player.getX();
                              double z = (double)n10 + 0.5 - this.minecraftClient.player.getZ();
                              double d2 = x * x + z * z;
                              if (blockPos2 != null) {
                                 double d3;
                                 int n11 = (d3 = d2 - d) == 0.0 ? 0 : (d3 < 0.0 ? -1 : 1);
                                 if (n11 > 0) {
                                    continue;
                                 }
                              }

                              for (int index = n6; index <= n7 && !this.atomicBoolean.get(); index++) {
                                 BlockPos blockPos3 = new BlockPos(n9, index, n10);
                                 BlockState blockState = world.getBlockState(blockPos3);
                                 if (blockState.getBlock() == block) {
                                    double d4 = this.minecraftClient.player.getPos().squaredDistanceTo(blockPos3.toCenterPos());
                                    if (blockPos2 == null || d4 < d) {
                                       blockPos2 = blockPos3;
                                       d = d4;
                                    }
                                    break;
                                 }
                              }
                           }
                        }

                        try {
                           Thread.sleep(8L);
                        } catch (InterruptedException interruptedException) {
                        }
                     }
                  }
                  continue label142;
               }
            }
            break;
         }

         if (this.atomicBoolean.get()) {
            return;
         }

         if (blockPos2 != null) {
            BlockPos blockPos4 = blockPos2;
            this.minecraftClient.execute(() -> this.onBlockFound(blockPos4));
         } else {
            this.minecraftClient.execute(this::onBlockNotFound);
         }
      } catch (Throwable throwable) {
         throwable.printStackTrace();
         this.minecraftClient.execute(() -> this.onSearchError(throwable));
      }
   }

   static {
      clinit$body();
   }

   public ItemStack getHotbarStack(int n) {
      try {
         return this.minecraftClient.player.getInventory().getStack(n);
      } catch (Exception exception) {
         try {
            return this.minecraftClient.player.getInventory().main.get(n);
         } catch (Exception exception2) {
            return ItemStack.EMPTY;
         }
      }
   }

   public void tickPathTimeout() {
      long searchCooldownUntil = this.searchCooldownUntil;
      if (searchCooldownUntil >= 0L) {
         if (System.currentTimeMillis() >= searchCooldownUntil) {
            this.searchCooldownUntil = -1L;
            PathFinder.stop();
         }
      }
   }

   public static Thread createSearchThread(Runnable runnable) {
      Thread thread = new Thread(runnable, "AutoPixelParty-Search");
      thread.setDaemon(true);
      return thread;
   }

   @Override
   public void onEnable() {
      this.atomicInteger.incrementAndGet();
      this.searchCooldownUntil = -1L;
      super.onEnable();
   }

   public void startSearchCooldown() {
      if (this.searchCooldownUntil < 0L) {
         this.searchCooldownUntil = System.currentTimeMillis() + 3000L;
      }
   }

   public void onSearchTimeout(int n) {
      if (this.atomicInteger.get() == n) {
         this.minecraftClient.execute(PathFinder::stop);
      }
   }

   public void startBlockSearch(Block block) {
      this.stopSearch();
      this.atomicBoolean.set(false);
      this.future = this.executorService.submit(() -> this.searchBlockInChunks(block));
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
         this.tickPathTimeout();
         if (this.minecraftClient.player != null && this.minecraftClient.world != null) {
            ItemStack itemStack = this.getHotbarStack(this.hotBarIndex.getValue().intValue() - 1);
            if (itemStack != null && !itemStack.isEmpty()) {
               this.cancelSearch();
               if (!(itemStack.getItem() instanceof BlockItem)) {
                  this.stopSearch();
                  this.block = null;
               } else {
                  BlockItem item = (BlockItem)itemStack.getItem();
                  Block block = item.getBlock();
                  if (!this.hasTarget || this.block != block) {
                     this.block = block;
                     this.startBlockSearch(block);
                  }
               }
            } else {
               this.startSearchCooldown();
               this.stopSearch();
               this.block = null;
            }
         }
      }
   }

   public void onBlockNotFound() {
      if (this.minecraftClient.player != null) {
         this.minecraftClient.player.sendMessage(Text.literal("[AutoPixelParty] 未在附近找到该方块"), false);
      }

      this.hasTarget = false;
   }

   public AutoPixelParty() {
      super(Category.Misc, "AutoPixelParty", "Automatically goes to pixel party block (hotbar slot 5)");
   }

   private static void clinit$body() {
      cipherCache = new HashMap(13);
   }
}
