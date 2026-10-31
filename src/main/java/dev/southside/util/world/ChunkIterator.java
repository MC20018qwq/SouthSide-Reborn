package dev.southside.util.world;

import dev.southside.mixin.ClientChunkManagerAccessor;
import dev.southside.mixin.ClientChunkManagerClientChunkMapAccessor;
import dev.southside.util.MinecraftInstance;
import java.util.Iterator;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.world.chunk.Chunk;

public class ChunkIterator implements Iterator<Chunk> {
   public final ClientChunkManagerClientChunkMapAccessor clientChunkManagerClientChunkMapAccessor = asClientChunkMap(
      ((ClientChunkManagerAccessor)MinecraftInstance.client.world.getChunkManager()).getChunks()
   );

   static ClientChunkManagerClientChunkMapAccessor asClientChunkMap(ClientChunkManager.ClientChunkMap clientChunkMap) {
      return (ClientChunkManagerClientChunkMapAccessor)(Object)clientChunkMap;
   }

   public final boolean requireLoadedNeighbors;
   public int index = 0;
   public Chunk currentChunk;

   public Chunk next() {
      return this.advance();
   }

   public boolean hasLoadedNeighbors(Chunk chunk) {
      int n = chunk.getPos().x;
      int n2 = chunk.getPos().z;
      boolean flag;
      if (MinecraftInstance.client.world.getChunkManager().isChunkLoaded(n + 1, n2)
         && MinecraftInstance.client.world.getChunkManager().isChunkLoaded(n - 1, n2)
         && MinecraftInstance.client.world.getChunkManager().isChunkLoaded(n, n2 + 1)
         && MinecraftInstance.client.world.getChunkManager().isChunkLoaded(n, n2 - 1)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Chunk advance() {
      Chunk currentChunk = this.currentChunk;
      this.currentChunk = null;

      while (this.index < this.clientChunkManagerClientChunkMapAccessor.getChunks().length()) {
         this.currentChunk = this.clientChunkManagerClientChunkMapAccessor.getChunks().get(this.index++);
         if (this.currentChunk != null && (!this.requireLoadedNeighbors || this.hasLoadedNeighbors(this.currentChunk))) {
            break;
         }
      }

      return currentChunk;
   }

   public ChunkIterator(boolean flag) {
      this.requireLoadedNeighbors = flag;
      this.advance();
   }

   @Override
   public boolean hasNext() {
      boolean flag;
      if (this.currentChunk != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
