package net.plokivill.povdloadervirld.mixin;
import java.nio.file.Path;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.util.LevelStorageDirAccessor;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.*;
@Environment(EnvType.CLIENT)
@Mixin(LevelStorageSource.class)
public class LevelStorageMixin implements LevelStorageDirAccessor {
   @Mutable @Shadow private Path baseDir;
   @Override
   public void povdloadervirld$setSavesDirectory(Path path) { this.baseDir = path; }
}
