package net.plokivill.povdloadervirld.mixin;
import java.io.*;
import java.nio.file.*;
import java.util.stream.Stream;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.util.WorldFolderManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Environment(EnvType.CLIENT)
@Mixin(WorldSelectionList.WorldListEntry.class)
public class WorldEntryMixin {
   @Shadow private LevelSummary summary;
   @Inject(method = "recreateWorld()V", at = @At("HEAD"), cancellable = true)
   private void interceptRecreateForDownloadedWorld(CallbackInfo ci) {
      if (!WorldFolderManager.isDownloadedWorldsActive()) return;
      ci.cancel();
      var client = Minecraft.getInstance();
      Path savesDir = WorldFolderManager.getSavesDirectory(client);
      Path source = savesDir.resolve(this.summary.getLevelId());
      String base = this.summary.getLevelId();
      String destName = base;
      int i = 2;
      while (Files.exists(savesDir.resolve(destName))) { destName = base + "_" + i++; }
      Path dest = savesDir.resolve(destName);
      try (Stream<Path> stream = Files.walk(source)) {
         for (Path path : (Iterable<Path>) stream::iterator) {
            Path target = dest.resolve(source.relativize(path));
            if (Files.isDirectory(path)) Files.createDirectories(target);
            else Files.copy(path, target, StandardCopyOption.REPLACE_EXISTING);
         }
      } catch (Exception e) { return; }
      client.setScreenAndShow(new SelectWorldScreen(null));
   }
}
