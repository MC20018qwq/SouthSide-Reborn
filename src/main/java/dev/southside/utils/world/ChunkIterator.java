package dev.southside.utils.world;

import dev.southside.mixin.ClientChunkManagerAccessor;
import dev.southside.mixin.ClientChunkManagerClientChunkMapAccessor;
import dev.southside.utils.MinecraftInstance;
import java.util.Iterator;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.world.chunk.Chunk;

public class ChunkIterator implements Iterator<Chunk> {
   public final ClientChunkManagerClientChunkMapAccessor chunkMap = asClientChunkMap(
      ((ClientChunkManagerAccessor)MinecraftInstance.client.world.getChunkManager()).getChunks()
   );

   static ClientChunkManagerClientChunkMapAccessor asClientChunkMap(ClientChunkManager.ClientChunkMap clientChunkMap) {
      return (ClientChunkManagerClientChunkMapAccessor)(Object)clientChunkMap;
   }

   public final boolean requireLoadedNeighbors;
   public int index = 0;
   public Chunk currentChunk;

   @Override
   public Chunk next() {
      return this.advance();
   }

   public boolean hasLoadedNeighbors(Chunk chunk) {
      int chunkX = chunk.getPos().x;
      int chunkZ = chunk.getPos().z;
      return MinecraftInstance.client.world.getChunkManager().isChunkLoaded(chunkX + 1, chunkZ)
         && MinecraftInstance.client.world.getChunkManager().isChunkLoaded(chunkX - 1, chunkZ)
         && MinecraftInstance.client.world.getChunkManager().isChunkLoaded(chunkX, chunkZ + 1)
         && MinecraftInstance.client.world.getChunkManager().isChunkLoaded(chunkX, chunkZ - 1);
   }

   public Chunk advance() {
      Chunk currentChunk = this.currentChunk;
      this.currentChunk = null;

      while (this.index < this.chunkMap.getChunks().length()) {
         this.currentChunk = this.chunkMap.getChunks().get(this.index++);
         if (this.currentChunk != null && (!this.requireLoadedNeighbors || this.hasLoadedNeighbors(this.currentChunk))) {
            break;
         }
      }

      return currentChunk;
   }

   public ChunkIterator(boolean requireLoadedNeighbors) {
      this.requireLoadedNeighbors = requireLoadedNeighbors;
      this.advance();
   }

   @Override
   public boolean hasNext() {
      return this.currentChunk != null;
   }
}
