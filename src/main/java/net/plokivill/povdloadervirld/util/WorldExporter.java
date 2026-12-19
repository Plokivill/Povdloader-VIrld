package net.plokivill.povdloadervirld.util;
import java.io.*;
import java.nio.file.*;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.PovdloaderVirldClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
@Environment(EnvType.CLIENT)
public class WorldExporter {
   public static void createLoadableWorld(File worldFolder) {
      try {
         var client = Minecraft.getInstance();
         new File(worldFolder, "region").mkdirs();
         new File(worldFolder, "entities").mkdirs();
         new File(worldFolder, "playerdata").mkdirs();
         new File(worldFolder, "stats").mkdirs();
         new File(worldFolder, "advancements").mkdirs();
         new File(worldFolder, "data").mkdirs();
         new File(worldFolder, "poi").mkdirs();
         try (var dos = new DataOutputStream(new FileOutputStream(new File(worldFolder, "session.lock")))) { dos.writeLong(System.currentTimeMillis()); }
         writeLevelDat(worldFolder, client);
         writePlayerData(worldFolder, client);
         if (client.player != null) {
            String u = client.player.getUUID().toString();
            Files.writeString(new File(new File(worldFolder, "advancements"), u + ".json").toPath(), "{}");
            Files.writeString(new File(new File(worldFolder, "stats"), u + ".json").toPath(), "{\"stats\":{},\"DataVersion\":" + ChunkListener.getDataVersion() + "}");
         }
         Path src = PovdloaderVirldClient.resourcePackLocation;
         if (src != null && Files.exists(src)) Files.copy(src, worldFolder.toPath().resolve("resources.zip"), StandardCopyOption.REPLACE_EXISTING);
      } catch (Exception e) { e.printStackTrace(); }
   }
   private static void writeLevelDat(File worldFolder, Minecraft client) throws IOException {
      int dv = ChunkListener.getDataVersion();
      var ld = new CompoundTag();
      ld.putInt("DataVersion", dv); ld.putString("LevelName", "Downloaded World");
      ld.putLong("LastPlayed", System.currentTimeMillis());
      ld.putLong("Time", client.level != null ? client.level.getGameTime() : 0L);
      ld.putLong("DayTime", client.level != null ? client.level.getGameTime() : 6000L);
      ld.putInt("GameType", 1); ld.putBoolean("allowCommands", true);
      ld.putByte("Difficulty", (byte) 2); ld.putBoolean("initialized", true); ld.putInt("version", 19133);
      int sx = 0, sy = 64, sz = 0;
      if (client.player != null && client.level != null) {
         sx = Mth.floor(client.player.getX()); sz = Mth.floor(client.player.getZ());
         sy = findSafeSpawnY(client.level, sx, sz);
      }
      var spawn = new CompoundTag(); spawn.putIntArray("pos", new int[]{sx, sy, sz});
      spawn.putFloat("pitch", 0.0F); spawn.putFloat("yaw", client.player != null ? client.player.getYRot() : 0.0F);
      spawn.putString("dimension", "minecraft:overworld"); ld.put("spawn", spawn);
      var ver = new CompoundTag(); ver.putInt("Id", dv); ver.putString("Name", "26.3"); ver.putString("Series", "main");
      ld.put("Version", ver); ld.putBoolean("WasModded", true);
      var wgs = new CompoundTag(); wgs.putLong("seed", 0L); wgs.putBoolean("generate_features", true);
      var dims = new CompoundTag(); var ow = new CompoundTag(); var owg = new CompoundTag();
      owg.putString("type", "minecraft:flat"); var flat = new CompoundTag();
      flat.put("layers", new ListTag()); flat.putString("biome", "minecraft:the_void"); flat.put("structure_overrides", new ListTag());
      owg.put("settings", flat); ow.put("generator", owg); ow.putString("type", "minecraft:overworld");
      dims.put("minecraft:overworld", ow); wgs.put("dimensions", dims); ld.put("WorldGenSettings", wgs);
      var dp = new CompoundTag(); var en = new ListTag(); en.add(StringTag.valueOf("vanilla"));
      dp.put("Enabled", en); dp.put("Disabled", new ListTag()); ld.put("DataPacks", dp);
      var wrap = new CompoundTag(); wrap.put("Data", ld);
      NbtIo.writeCompressed(wrap, worldFolder.toPath().resolve("level.dat"));
   }
   private static void writePlayerData(File worldFolder, Minecraft client) throws IOException {
      if (client.player == null || client.level == null) return;
      String uuid = client.player.getUUID().toString();
      var p = new CompoundTag();
      p.putInt("DataVersion", ChunkListener.getDataVersion()); p.putInt("playerGameType", 1);
      p.putFloat("Health", client.player.getHealth()); p.putInt("foodLevel", client.player.getFoodData().getFoodLevel());
      p.putFloat("foodSaturationLevel", client.player.getFoodData().getSaturationLevel());
      p.putFloat("XpP", client.player.experienceProgress); p.putInt("XpLevel", client.player.experienceLevel);
      p.putInt("XpTotal", client.player.totalExperience); p.putShort("Air", (short) client.player.getAirSupply());
      p.putBoolean("OnGround", true); p.putInt("HurtResistantTime", 60);
      p.putIntArray("UUID", UUIDUtil.uuidToIntArray(client.player.getUUID()));
      int sy = findSafeSpawnY(client.level, Mth.floor(client.player.getX()), Mth.floor(client.player.getZ()));
      var pos = new ListTag(); pos.add(DoubleTag.valueOf(client.player.getX())); pos.add(DoubleTag.valueOf(sy)); pos.add(DoubleTag.valueOf(client.player.getZ()));
      p.put("Pos", pos);
      var rot = new ListTag(); rot.add(FloatTag.valueOf(client.player.getYRot())); rot.add(FloatTag.valueOf(client.player.getXRot()));
      p.put("Rotation", rot);
      var inv = new ListTag();
      for (int i = 0; i < client.player.getInventory().getContainerSize(); i++) {
         var stack = client.player.getInventory().getItem(i);
         if (!stack.isEmpty()) {
            var itemNbt = new CompoundTag(); itemNbt.putByte("Slot", (byte) i);
            itemNbt.putString("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            itemNbt.putInt("count", stack.getCount()); inv.add(itemNbt);
         }
      }
      p.put("Inventory", inv); p.put("EnderItems", new ListTag()); p.putString("Dimension", "minecraft:overworld");
      NbtIo.writeCompressed(p, new File(new File(worldFolder, "playerdata"), uuid + ".dat").toPath());
   }
   private static int findSafeSpawnY(ClientLevel world, int x, int z) {
      var nbt = ChunkListener.getCachedChunkNbt(new ChunkPos(x >> 4, z >> 4));
      if (nbt != null && nbt.getCompound("Heightmaps").isPresent()) {
         var dataOpt = nbt.getCompound("Heightmaps").get().getLongArray("WORLD_SURFACE");
         if (dataOpt.isPresent() && dataOpt.get().length > 0) {
            int idx = Math.floorMod(z, 16) * 16 + Math.floorMod(x, 16);
            int lIdx = idx / 7;
            if (lIdx < dataOpt.get().length) {
               int packed = (int) ((dataOpt.get()[lIdx] >> ((idx % 7) * 9)) & 511L);
               if (packed != 0) return packed - 64;
            }
         }
      }
      for (int y = 318; y > world.getMinY() + 1; y--) {
         var f = new BlockPos(x, y, z); var h = new BlockPos(x, y + 1, z); var g = new BlockPos(x, y - 1, z);
         if (world.getBlockState(f).getCollisionShape(world, f).isEmpty() && world.getBlockState(h).getCollisionShape(world, h).isEmpty() && !world.getBlockState(g).getCollisionShape(world, g).isEmpty()) return y;
      }
      return 64;
   }
}
