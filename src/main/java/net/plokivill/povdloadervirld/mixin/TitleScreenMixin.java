package net.plokivill.povdloadervirld.mixin;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.util.WorldFolderManager;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Environment(EnvType.CLIENT)
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
   protected TitleScreenMixin() { super(Component.empty()); }
   @Inject(method = "init", at = @At("HEAD"))
   private void onTitleScreenInit(CallbackInfo ci) {
      if (WorldFolderManager.isDownloadedWorldsActive()) WorldFolderManager.toggle(this.minecraft);
   }
}
