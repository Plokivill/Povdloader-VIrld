package net.plokivill.povdloadervirld.util;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.DeflaterOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.ChunkPos;

@Environment(EnvType.CLIENT)
public class ChunkListener {
   private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm");
   private static final ConcurrentHashMap<ChunkPos, CompoundTag> chunkNbtCache = new ConcurrentHashMap<>();
   private static final AtomicInteger chunkCount = new AtomicInteger(0);
   private static volatile int dataVersion = 4770;
   private static volatile Path worldFolder;
   private static volatile Path regionDir;
   private static final Object initLock = new Object();

   public static void addChunkNbt(ChunkPos chunkPos, CompoundTag chunkNbt) {
      Optional<Integer> v = chunkNbt.getInt("DataVersion");
      if (v.isPresent() && v.get() != 0) {
         dataVersion = v.get();
      }

      boolean isNew = chunkNbtCache.put(chunkPos, chunkNbt) == null;
      if (isNew) {
         chunkCount.incrementAndGet();
      }

      System.out.println("[Povdloader VIrld] Cached chunk: " + chunkPos.x() + "," + chunkPos.z() + " (total: " + chunkCount.get() + ")");
      if (worldFolder == null) {
         synchronized (initLock) {
            if (worldFolder == null) {
               String exportName = "Export_" + LocalDateTime.now().format(TIMESTAMP);
               worldFolder = Minecraft.getInstance().gameDirectory.toPath().resolve("downloaded_worlds").resolve(exportName);
               regionDir = worldFolder.resolve("region");

               try {
                  Files.createDirectories(regionDir);
               } catch (IOException e) {
                  System.out.println("[WD] Failed to create region directory: " + e.getMessage());
               }

               System.out.println("[Povdloader VIrld] Export folder: " + worldFolder);
            }
         }
      }
   }

   public static void flush() throws IOException {
      Path currentRegionDir = regionDir;
      if (!chunkNbtCache.isEmpty() && currentRegionDir != null) {
         Map<Long, Map<ChunkPos, CompoundTag>> regions = new HashMap<>();

         for (Entry<ChunkPos, CompoundTag> entry : chunkNbtCache.entrySet()) {
            ChunkPos pos = entry.getKey();
            int rx = Math.floorDiv(pos.x(), 32);
            int rz = Math.floorDiv(pos.z(), 32);
            long key = (((long) rx) * 4294967296L) | (rz & 4294967295L);
            regions.computeIfAbsent(key, k -> new HashMap<>()).put(pos, entry.getValue());
         }

         for (Entry<Long, Map<ChunkPos, CompoundTag>> regionEntry : regions.entrySet()) {
            long key = regionEntry.getKey();
            int rx = (int) (key >> 32);
            int rz = (int) key;
            Path path = currentRegionDir.resolve(String.format("r.%d.%d.mca", rx, rz));
            writeMcaFile(path, regionEntry.getValue());
         }

         System.out.println("[Povdloader VIrld] Flushed " + chunkCount.get() + " chunks to " + regions.size() + " region file(s).");
      }
   }

   public static void writeMcaFile(Path path, Map<ChunkPos, CompoundTag> chunks) throws IOException {
      record CompressedChunk(int localX, int localZ, byte[] data) {}

      List<CompressedChunk> compressed = new ArrayList<>();

      for (Entry<ChunkPos, CompoundTag> entry : chunks.entrySet()) {
         ChunkPos pos = entry.getKey();
         int localX = Math.floorMod(pos.x(), 32);
         int localZ = Math.floorMod(pos.z(), 32);
         ByteArrayOutputStream baos = new ByteArrayOutputStream();

         try (DeflaterOutputStream deflate = new DeflaterOutputStream(baos)) {
            NbtIo.write(entry.getValue(), new DataOutputStream(deflate));
         }

         compressed.add(new CompressedChunk(localX, localZ, baos.toByteArray()));
      }

      int[] locationTable = new int[1024];
      record SectorInfo(int offset, byte[] data) {}

      Map<Integer, SectorInfo> sectorMap = new HashMap<>();
      int currentSector = 2;

      for (CompressedChunk cc : compressed) {
         int totalBytes = 5 + cc.data().length;
         int sectors = (totalBytes + 4095) / 4096;
         int index = cc.localZ() * 32 + cc.localX();
         locationTable[index] = (currentSector * 256) | Math.min(sectors, 255);
         sectorMap.put(index, new SectorInfo(currentSector, cc.data()));
         currentSector += sectors;
      }

      try (RandomAccessFile raf = new RandomAccessFile(path.toFile(), "rw")) {
         raf.setLength(0L);

         for (int i = 0; i < 1024; i++) {
            raf.writeInt(locationTable[i]);
         }

         for (int i = 0; i < 1024; i++) {
            raf.writeInt(0);
         }

         for (Entry<Integer, SectorInfo> entry : sectorMap.entrySet()) {
            SectorInfo si = entry.getValue();
            raf.seek(si.offset() * 4096L);
            raf.writeInt(si.data().length + 1);
            raf.writeByte(2);
            raf.write(si.data());
            int written = 5 + si.data().length;
            int pad = (4096 - written % 4096) % 4096;
            if (pad > 0) {
               raf.write(new byte[pad]);
            }
         }
      }
   }

   public static int getChunkCount() { return chunkCount.get(); }
   public static int getDataVersion() { return dataVersion; }
   public static Path getWorldFolder() { return worldFolder; }
   public static CompoundTag getCachedChunkNbt(ChunkPos pos) { return chunkNbtCache.get(pos); }

   public static void clear() {
      chunkNbtCache.clear();
      chunkCount.set(0);
      dataVersion = 4770;
      worldFolder = null;
      regionDir = null;
   }
}