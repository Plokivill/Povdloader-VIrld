package net.plokivill.povdloadervirld;
import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.*;
import net.fabricmc.api.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.plokivill.povdloadervirld.config.ModConfig;
import net.plokivill.povdloadervirld.util.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
@Environment(EnvType.CLIENT)
public class PovdloaderVirldClient implements ClientModInitializer {
   private static KeyMapping exportKey;
   private static KeyMapping clearKey;
   private static KeyMapping recordKey;
   public static Path resourcePackLocation;
   private static boolean isRecording = false;
   public static boolean isRecording() { return isRecording; }
   @Override
   public void onInitializeClient() {
      var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("povdloadervirld", "category"));
      recordKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.povdloadervirld.record", InputConstants.Type.KEYBOARD, 73, category));
      exportKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.povdloadervirld.export", InputConstants.Type.KEYBOARD, 74, category));
      clearKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.povdloadervirld.clear", InputConstants.Type.KEYBOARD, 75, category));
      ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
         ModConfig config = ModConfig.getInstance();
         boolean isSingle = client.getCurrentServer() == null;
         if (isSingle && config.isAutoStartSingleplayer()) autoStartRecording(client, "Singleplayer");
         else if (!isSingle && config.isAutoStartServer()) autoStartRecording(client, client.getCurrentServer().name);
      });
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
         if (!isRecording) return;
         if (client.getCurrentServer() == null) handleSingleplayerDisconnect(client);
         else handleServerDisconnect(client);
      });
      ClientTickEvents.END_CLIENT_TICK.register(client -> {
         while (recordKey.consumeClick()) toggleRecording(client);
         while (exportKey.consumeClick()) performManualExport(client);
         while (clearKey.consumeClick()) {
            ChunkListener.clear(); EntityTracker.captureAllEntities(client); ContainerTracker.clear();
            System.out.println("[Povdloader VIrld] Cleared cached data.");
         }
      });
   }
   private void toggleRecording(Minecraft client) {
      if (isRecording) {
         isRecording = false;
         System.out.println("[Povdloader VIrld] Recording stopped.");
      } else {
         isRecording = true;
         System.out.println("[Povdloader VIrld] Recording started.");
         if (client.level != null) captureAlreadyLoadedChunks(client);
      }
   }
   private void autoStartRecording(Minecraft client, String serverName) {
      isRecording = true;
      System.out.println("[Povdloader VIrld] Auto-start recording: " + serverName);
      if (client.level != null) captureAlreadyLoadedChunks(client);
   }
   private void captureAlreadyLoadedChunks(Minecraft client) {
      if (client.level == null || client.player == null) return;
      var chunkManager = client.level.getChunkSource();
      var playerPos = client.player.blockPosition();
      int px = playerPos.getX() >> 4, pz = playerPos.getZ() >> 4;
      int maxRadius = Math.min(48, client.options.renderDistance().get() + 16);
      for (int x = px - maxRadius; x <= px + maxRadius; x++) {
         for (int z = pz - maxRadius; z <= pz + maxRadius; z++) {
            var chunk = chunkManager.getChunk(x, z, ChunkStatus.FULL, false);
            if (chunk != null) {
               try {
                  ChunkListener.addChunkNbt(new ChunkPos(x, z), ClientChunkSerializer.serialize(client.level, chunk));
               } catch (Exception ignored) {}
            }
         }
      }
   }
   private void handleSingleplayerDisconnect(Minecraft client) {
      isRecording = false;
      if (!ModConfig.getInstance().isAutoExportSingleplayer()) {
         ChunkListener.clear(); EntityTracker.clear(); ContainerTracker.clear();
      } else performExport(client);
   }
   private void handleServerDisconnect(Minecraft client) {
      isRecording = false;
      if (ModConfig.getInstance().isAutoExportServer()) performExport(client);
   }
   private void performManualExport(Minecraft client) { performExport(client); }
   private static void performExport(Minecraft client) {
      if (ChunkListener.getChunkCount() == 0) return;
      Path wf = ChunkListener.getWorldFolder();
      if (wf == null) return;
      EntityTracker.captureAllEntities(client);
      WorldExporter.createLoadableWorld(wf.toFile());
      if (ModConfig.getInstance().isExportWithTexturePack() && resourcePackLocation != null && resourcePackLocation.toFile().exists()) {
         try {
            Path rpDir = wf.resolve("resourcepack"); Files.createDirectories(rpDir);
            Files.copy(resourcePackLocation, rpDir.resolve("server.zip"), StandardCopyOption.REPLACE_EXISTING);
            Path mcmeta = rpDir.resolve("pack.mcmeta");
            if (!mcmeta.toFile().exists()) Files.writeString(mcmeta, "{\"pack\":{\"pack_format\":46,\"description\":\"Server Resource Pack\"}}");
         } catch (Exception ignored) {}
      }
      Thread t = new Thread(() -> {
         try { Exporter.exportChunks(wf.toFile()); Exporter.exportEntities(wf.toFile()); }
         catch (Exception e) { e.printStackTrace(); }
         finally { ChunkListener.clear(); EntityTracker.clear(); ContainerTracker.clear(); }
      }, "WD-ExportThread");
      t.setDaemon(true); t.start();
   }
}
