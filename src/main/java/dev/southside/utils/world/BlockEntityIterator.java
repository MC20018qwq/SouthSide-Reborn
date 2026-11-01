package dev.southside.utils.world;

import dev.southside.mixin.ChunkAccessor;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.world.chunk.Chunk;

public class BlockEntityIterator implements Iterator<BlockEntity> {
   public final Iterator<Chunk> chunkIterator = new ChunkIterator(false);
   public Iterator<BlockEntity> blockEntityIterator;

   public void findNextChunk() {
      while (this.chunkIterator.hasNext()) {
         Map blockEntities = ((ChunkAccessor)this.chunkIterator.next()).getBlockEntities();
         if (!blockEntities.isEmpty()) {
            this.blockEntityIterator = blockEntities.values().iterator();
            break;
         }
      }
   }

   public BlockEntityIterator() {
      this.findNextChunk();
   }

   @Override
   public boolean hasNext() {
      if (this.blockEntityIterator == null) {
         return false;
      } else if (this.blockEntityIterator.hasNext()) {
         return true;
      } else {
         this.findNextChunk();
         return this.blockEntityIterator.hasNext();
      }
   }

   public BlockEntity next() {
      return this.blockEntityIterator.next();
   }
}
