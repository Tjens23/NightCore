package su.nightexpress.nightcore.util.blocktracker;

import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

public class TrackUtil {
   public static long getChunkKey(@NotNull Chunk chunk) {
      return getChunkKey(chunk.getX(), chunk.getZ());
   }

   public static long getChunkKey(int chunkX, int chunkZ) {
      return (long)chunkX & 4294967295L | ((long)chunkZ & 4294967295L) << 32;
   }

   public static long getChunkKeyOfBlock(@NotNull Block block) {
      return getChunkKey(block.getX() >> 4, block.getZ() >> 4);
   }

   public static int getRelativeChunkPosition(@NotNull Block block) {
      int relX = (block.getX() % 16 + 16) % 16;
      int relZ = (block.getZ() % 16 + 16) % 16;
      int relY = block.getY();
      return relY & '\uffff' | (relX & 255) << 16 | (relZ & 255) << 24;
   }
}
