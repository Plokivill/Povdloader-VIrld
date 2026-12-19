package net.plokivill.povdloadervirld.util;

import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface LevelStorageDirAccessor {
   void povdloadervirld$setSavesDirectory(Path path);
}