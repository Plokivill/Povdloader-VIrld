package net.plokivill.povdloadervirld.mixin;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.PovdloaderVirldClient;
import net.plokivill.povdloadervirld.util.*;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public class ChunkDataMixin {
   @Inject(method = "handleLevelChunkWithLight", at = @At("TAIL"))
   private void onChunkData(ClientboundLevelChunkWithLightPacket packet, CallbackInfo ci) {
      if (!PovdloaderVirldClient.isRecording()) return;
      var world = ((ClientPacketListener) (Object) this).getLevel();
      if (world != null) {
         int cx = packet.x(), cz = packet.z();
         var chunk = world.getChunk(cx, cz);
         if (chunk != null) {
            try { ChunkListener.addChunkNbt(new ChunkPos(cx, cz), ClientChunkSerializer.serialize(world, chunk)); }
            catch (Exception ignored) {}
         }
      }
   }
}
