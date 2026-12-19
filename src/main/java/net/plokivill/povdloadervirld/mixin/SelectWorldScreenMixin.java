package net.plokivill.povdloadervirld.mixin;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.util.WorldFolderManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Environment(EnvType.CLIENT)
@Mixin(SelectWorldScreen.class)
public abstract class SelectWorldScreenMixin extends Screen {
   protected SelectWorldScreenMixin() { super(Component.empty()); }
   @Inject(method = "init", at = @At("HEAD"))
   private void onInitHead(CallbackInfo ci) {
      this.title = WorldFolderManager.isDownloadedWorldsActive()
         ? Component.literal("Downloaded Worlds")
         : Component.literal("Normal Worlds");
   }
   @Inject(method = "init", at = @At("TAIL"))
   private void addDownloadedWorldsButton(CallbackInfo ci) {
      boolean active = WorldFolderManager.isDownloadedWorldsActive();
      boolean hasDownloaded = WorldFolderManager.hasDownloadedWorlds(this.minecraft);
      Component label = active
         ? Component.translatable("povdloadervirld.gui.normal_worlds")
         : Component.translatable("povdloadervirld.gui.downloaded_worlds");
      Button button = Button.builder(label, btn -> {
         WorldFolderManager.toggle(this.minecraft);
         this.minecraft.setScreenAndShow(new SelectWorldScreen(null));
      }).bounds(this.width / 2 + 156, this.height - 52, 150, 20).build();
      if (!active && !hasDownloaded) button.active = false;
      this.addRenderableWidget(button);
   }
}
