package net.plokivill.povdloadervirld.mixin;
import net.fabricmc.api.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Environment(EnvType.CLIENT)
@Mixin(WorldSelectionList.class)
public abstract class WorldListWidgetMixin {
   @Redirect(method = "fillLevels", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/worldselection/CreateWorldScreen;openFresh(Lnet/minecraft/client/Minecraft;Ljava/lang/Runnable;)V"))
   private void preventAutoCreateWorldOnEmptyList(Minecraft client, Runnable onCancel) {}
}
