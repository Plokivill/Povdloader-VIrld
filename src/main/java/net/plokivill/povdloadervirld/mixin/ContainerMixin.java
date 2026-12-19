package net.plokivill.povdloadervirld.mixin;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.PovdloaderVirldClient;
import net.plokivill.povdloadervirld.util.ContainerTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public class ContainerMixin {
   @Inject(method = "handleOpenScreen", at = @At("TAIL"))
   private void onOpenScreen(ClientboundOpenScreenPacket packet, CallbackInfo ci) {
      if (!PovdloaderVirldClient.isRecording()) return;
      ContainerTracker.onContainerOpened(packet.getContainerId(), packet.getType());
      if (Minecraft.getInstance().hitResult instanceof BlockHitResult blockHit) {
         ContainerTracker.setBlockPos(packet.getContainerId(), blockHit.getBlockPos());
      }
   }
   @Inject(method = "handleContainerContent", at = @At("TAIL"))
   private void onInventory(ClientboundContainerSetContentPacket packet, CallbackInfo ci) {
      if (PovdloaderVirldClient.isRecording()) {
         ContainerTracker.onInventoryUpdate(packet.containerId(), packet.items());
      }
   }
   @Inject(method = "handleContainerSetSlot", at = @At("TAIL"))
   private void onScreenHandlerSlotUpdate(ClientboundContainerSetSlotPacket packet, CallbackInfo ci) {
      if (PovdloaderVirldClient.isRecording()) {
         ContainerTracker.onSlotUpdate(packet.getContainerId(), packet.getSlot(), packet.getItem());
      }
   }
}
