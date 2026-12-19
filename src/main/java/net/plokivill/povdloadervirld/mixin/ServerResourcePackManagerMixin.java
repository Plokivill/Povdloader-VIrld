package net.plokivill.povdloadervirld.mixin;
import java.nio.file.Path;
import java.util.*;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.PovdloaderVirldClient;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.server.packs.DownloadQueue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Environment(EnvType.CLIENT)
@Mixin(ServerPackManager.class)
public abstract class ServerResourcePackManagerMixin {
   @Inject(method = "onDownload", at = @At("TAIL"))
   private void onDownload(Collection<?> packs, DownloadQueue.BatchResult result, CallbackInfo ci) {
      if (result.downloaded() != null && !result.downloaded().isEmpty()) {
         for (var entry : result.downloaded().entrySet()) {
            if (entry.getValue() instanceof Path packPath) {
               PovdloaderVirldClient.resourcePackLocation = packPath;
               System.out.println("[Povdloader VIrld] Resource pack location saved: " + packPath);
               break;
            }
         }
      }
   }
}
