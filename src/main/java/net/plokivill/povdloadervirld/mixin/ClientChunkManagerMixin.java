package net.plokivill.povdloadervirld.mixin;
import java.util.Map;
import java.util.function.Consumer;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.PovdloaderVirldClient;
import net.plokivill.povdloadervirld.util.*;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Environment(EnvType.CLIENT)
@Mixin(ClientChunkCache.class)
public class ClientChunkManagerMixin {
   @Inject(method = "replaceWithPacketData", at = @At("RETURN"))
   private void onLoadChunkFromPacket(int x, int z, FriendlyByteBuf buf, Map<Heightmap.Types, long[]> heightmaps, Consumer<?> consumer, CallbackInfoReturnable<LevelChunk> cir) {
      if (!PovdloaderVirldClient.isRecording()) return;
      LevelChunk chunk = cir.getReturnValue();
      if (chunk != null && chunk.getLevel() instanceof ClientLevel world) {
         try { ChunkListener.addChunkNbt(new ChunkPos(x, z), ClientChunkSerializer.serialize(world, chunk)); }
         catch (Exception e) { System.out.println("[WD] Failed to capture chunk " + x + "," + z + ": " + e.getMessage()); }
      }
   }
}
