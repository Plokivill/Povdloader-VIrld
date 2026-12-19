package net.plokivill.povdloadervirld.mixin;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.util.ContainerTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public class HandledScreenMixin<T extends AbstractContainerMenu> {
   @Shadow protected T menu;
   @Inject(method = "removed", at = @At("HEAD"))
   private void onScreenRemoved(CallbackInfo ci) {
      if (this.menu != null) {
         ContainerTracker.onContainerClosed(this.menu.containerId, Minecraft.getInstance().level);
      }
   }
}
