package net.plokivill.povdloadervirld.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.ChunkPos;

@Environment(EnvType.CLIENT)
public class Exporter {
   public static void exportChunks(File worldFolder) throws IOException {
      int chunkCount = ChunkListener.getChunkCount();
      if (chunkCount == 0) {
         System.out.println(" No chunks to export!");
      } else {
         ChunkListener.flush();
         int totalContainers = ContainerTracker.getTotalSavedContainers();
         System.out.println(" Exported " + chunkCount + " chunks with " + totalContainers + " containers to region files.");
      }
   }

   public static void exportEntities(File worldFolder) throws IOException {
      Map<ChunkPos, List<CompoundTag>> allEntities = EntityTracker.getAll();
      if (!allEntities.isEmpty()) {
         Path entitiesDir = worldFolder.toPath().resolve("entities");
         Files.createDirectories(entitiesDir);
         int dataVersion = ChunkListener.getDataVersion();
         Map<Long, Map<ChunkPos, CompoundTag>> regionChunks = new HashMap<>();

         for (Entry<ChunkPos, List<CompoundTag>> entry : allEntities.entrySet()) {
            ChunkPos pos = entry.getKey();
            int rx = Math.floorDiv(pos.x(), 32);
            int rz = Math.floorDiv(pos.z(), 32);
            long regionKey = (((long) rx) * 4294967296L) | (rz & 4294967295L);
            CompoundTag chunk = new CompoundTag();
            chunk.putInt("DataVersion", dataVersion);
            chunk.putIntArray("Position", new int[]{pos.x(), pos.z()});
            ListTag entityList = new ListTag();
            entityList.addAll(entry.getValue());
            chunk.put("Entities", entityList);
            regionChunks.computeIfAbsent(regionKey, k -> new HashMap<>()).put(pos, chunk);
         }

         for (Entry<Long, Map<ChunkPos, CompoundTag>> regionEntry : regionChunks.entrySet()) {
            long regionKey = regionEntry.getKey();
            int rx = (int) (regionKey >> 32);
            int rz = (int) regionKey;
            Path regionPath = entitiesDir.resolve(String.format("r.%d.%d.mca", rx, rz));
            ChunkListener.writeMcaFile(regionPath, regionEntry.getValue());
            System.out.println(" Successfully wrote entity region: " + regionPath.getFileName());
         }

         System.out.println(" Entities exported to entities/ folder.");
      }
   }
}