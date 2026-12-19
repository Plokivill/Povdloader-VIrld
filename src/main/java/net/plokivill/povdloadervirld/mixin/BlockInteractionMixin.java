package net.plokivill.povdloadervirld.mixin;
import net.fabricmc.api.*;
import net.plokivill.povdloadervirld.PovdloaderVirldClient;
import net.plokivill.povdloadervirld.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Environment(EnvType.CLIENT)
@Mixin(MultiPlayerGameMode.class)
public class BlockInteractionMixin {
   @Unique private BlockState wdAdjacentStateBefore;
   @Inject(method = "destroyBlock", at = @At("TAIL"))
   private void onBreakBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) { resaveChunk(pos); }
   @Inject(method = "useItemOn", at = @At("HEAD"))
   private void captureAdjacentBefore(LocalPlayer player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
      var client = Minecraft.getInstance();
      this.wdAdjacentStateBefore = client.level == null ? null : client.level.getBlockState(hitResult.getBlockPos().relative(hitResult.getDirection()));
   }
   @Inject(method = "useItemOn", at = @At("TAIL"))
   private void onInteractBlock(LocalPlayer player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
      if (this.wdAdjacentStateBefore == null) return;
      var client = Minecraft.getInstance();
      if (client.level != null) {
         BlockPos adj = hitResult.getBlockPos().relative(hitResult.getDirection());
         if (client.level.getBlockState(adj) != this.wdAdjacentStateBefore) resaveChunk(adj);
         this.wdAdjacentStateBefore = null;
      }
   }
   private static void resaveChunk(BlockPos blockPos) {
      if (!PovdloaderVirldClient.isRecording()) return;
      var client = Minecraft.getInstance();
      if (client.level != null) {
         var chunkPos = new ChunkPos(blockPos.getX() >> 4, blockPos.getZ() >> 4);
         var chunk = client.level.getChunk(chunkPos.x(), chunkPos.z());
         if (chunk != null) {
            try { ChunkListener.addChunkNbt(chunkPos, ClientChunkSerializer.serialize(client.level, chunk)); }
            catch (Exception ignored) {}
         }
      }
   }
}
