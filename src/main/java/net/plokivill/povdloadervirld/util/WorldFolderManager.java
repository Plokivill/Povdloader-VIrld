package net.plokivill.povdloadervirld.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.storage.LevelStorageSource;

@Environment(EnvType.CLIENT)
public class WorldFolderManager {
   private static boolean downloadedWorldsActive = false;

   public static boolean isDownloadedWorldsActive() {
      return downloadedWorldsActive;
   }

   public static boolean hasDownloadedWorlds(Minecraft client) {
      Path dlPath = client.gameDirectory.toPath().resolve("downloaded_worlds");
      if (!Files.isDirectory(dlPath)) {
         return false;
      }
      try (Stream<Path> stream = Files.list(dlPath)) {
         return stream.anyMatch(Files::isDirectory);
      } catch (IOException e) {
         return false;
      }
   }

   public static Path getSavesDirectory(Minecraft client) {
      return downloadedWorldsActive
         ? client.gameDirectory.toPath().resolve("downloaded_worlds")
         : client.gameDirectory.toPath().resolve("saves");
   }

   public static void toggle(Minecraft client) {
      LevelStorageSource levelStorage = client.getLevelSource();
      if (!downloadedWorldsActive) {
         Path dlPath = client.gameDirectory.toPath().resolve("downloaded_worlds");
         try {
            Files.createDirectories(dlPath);
         } catch (IOException ignored) {
         }
         ((LevelStorageDirAccessor) levelStorage).povdloadervirld$setSavesDirectory(dlPath);
         downloadedWorldsActive = true;
      } else {
         Path savesPath = client.gameDirectory.toPath().resolve("saves");
         ((LevelStorageDirAccessor) levelStorage).povdloadervirld$setSavesDirectory(savesPath);
         downloadedWorldsActive = false;
      }
   }
}