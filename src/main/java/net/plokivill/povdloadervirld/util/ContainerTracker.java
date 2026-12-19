package net.plokivill.povdloadervirld.util;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.plokivill.povdloadervirld.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
@Environment(EnvType.CLIENT)
public class ContainerTracker {
   private static final Map<Integer, ContainerData> openContainers = new ConcurrentHashMap<>();
   private static final Map<BlockPos, CompoundTag> savedContainerData = new ConcurrentHashMap<>();
   public static void onContainerOpened(int syncId, MenuType<?> type) { openContainers.put(syncId, new ContainerData(syncId)); }
   public static void setBlockPos(int syncId, BlockPos pos) { ContainerData data = openContainers.get(syncId); if (data != null) data.blockPos = pos; }
   public static void onContainerClosed(int syncId, ClientLevel world) {
      if (!ModConfig.getInstance().isSaveContainers()) { openContainers.remove(syncId); return; }
      ContainerData data = openContainers.remove(syncId);
      if (data != null && world != null && data.blockPos != null) {
         try {
            BlockState blockState = world.getBlockState(data.blockPos);
            Block block = blockState.getBlock();
            if (!(block instanceof ChestBlock) && !(block instanceof TrappedChestBlock)) handleRegularContainer(data);
            else handleDoubleChest(world, data, blockState);
         } catch (Exception e) { handleRegularContainer(data); }
      }
   }
   private static void handleDoubleChest(ClientLevel world, ContainerData data, BlockState blockState) {
      try {
         ChestType chestType = blockState.getValue(ChestBlock.TYPE);
         Direction facing = blockState.getValue(ChestBlock.FACING);
         Direction adj = chestType == ChestType.LEFT ? facing.getCounterClockWise() : facing.getClockWise();
         if (chestType == ChestType.SINGLE) { handleRegularContainer(data); return; }
         BlockPos rightPos = chestType == ChestType.RIGHT ? data.blockPos : data.blockPos.relative(adj);
         BlockPos leftPos = chestType == ChestType.RIGHT ? data.blockPos.relative(adj) : data.blockPos;
         savedContainerData.put(rightPos, buildChestNbt(rightPos, data.getItemsRange(0, 27)));
         savedContainerData.put(leftPos, buildChestNbt(leftPos, data.getItemsRange(27, 54)));
         resaveChunkForPos(rightPos);
         resaveChunkForPos(leftPos);
      } catch (Exception e) { handleRegularContainer(data); }
   }
   private static void handleRegularContainer(ContainerData data) {
      if (data.blockPos != null) {
         CompoundTag nbt = data.toNbt();
         if (nbt != null) { savedContainerData.put(data.blockPos, nbt); resaveChunkForPos(data.blockPos); }
      }
   }
   private static void resaveChunkForPos(BlockPos pos) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         ChunkPos chunkPos = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
         LevelChunk chunk = mc.level.getChunk(chunkPos.x(), chunkPos.z());
         ChunkListener.addChunkNbt(chunkPos, ClientChunkSerializer.serialize(mc.level, chunk));
      }
   }
   private static CompoundTag buildChestNbt(BlockPos pos, List<ItemStack> items) {
      CompoundTag nbt = new CompoundTag();
      Minecraft mc = Minecraft.getInstance();
      BlockEntity be = mc.level != null ? mc.level.getBlockEntity(pos) : null;
      nbt.putString("id", be != null ? BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()).toString() : "minecraft:chest");
      nbt.putInt("x", pos.getX()); nbt.putInt("y", pos.getY()); nbt.putInt("z", pos.getZ());
      nbt.putBoolean("keepPacked", false);
      HolderLookup.Provider lookup = mc.level != null ? mc.level.registryAccess() : null;
      ListTag itemsList = new ListTag();
      for (int i = 0; i < items.size(); i++) {
         ItemStack stack = items.get(i);
         if (!stack.isEmpty() && lookup != null) {
            byte slotByte = (byte) i;
            ItemStack.CODEC.encodeStart(lookup.createSerializationContext(NbtOps.INSTANCE), stack).result().ifPresent(el -> {
               CompoundTag itemNbt = (CompoundTag) el; itemNbt.putByte("Slot", slotByte); itemsList.add(itemNbt);
            });
         }
      }
      nbt.put("Items", itemsList);
      return nbt;
   }
   public static void onInventoryUpdate(int syncId, List<ItemStack> stacks) {
      ContainerData data = openContainers.get(syncId);
      if (data != null) {
         data.setInventory(stacks);
         if (data.blockPos != null) { CompoundTag nbt = data.toNbt(); if (nbt != null) savedContainerData.put(data.blockPos, nbt); }
      }
   }
   public static void onSlotUpdate(int syncId, int slot, ItemStack stack) { ContainerData data = openContainers.get(syncId); if (data != null) data.updateSlot(slot, stack); }
   public static boolean hasContainerData(BlockPos pos) { return savedContainerData.containsKey(pos); }
   public static CompoundTag getContainerData(BlockPos pos) { return savedContainerData.get(pos); }
   public static CompoundTag enhanceBlockEntityWithContainerData(BlockPos pos, CompoundTag original) {
      CompoundTag saved = savedContainerData.get(pos);
      if (saved == null) return original;
      CompoundTag enhanced = original.copy();
      if (saved.contains("Items")) enhanced.put("Items", saved.get("Items"));
      return enhanced;
   }
   public static int getTotalSavedContainers() { return savedContainerData.size(); }
   public static void clear() { openContainers.clear(); savedContainerData.clear(); }
   @Environment(EnvType.CLIENT)
   public static class ContainerData {
      private final int syncId;
      public BlockPos blockPos;
      private final Map<Integer, ItemStack> containerSlots = new ConcurrentHashMap<>();
      public ContainerData(int syncId) { this.syncId = syncId; }
      public void setInventory(List<ItemStack> stacks) { for (int i = 0; i < stacks.size(); i++) this.containerSlots.put(i, stacks.get(i).copy()); }
      public void updateSlot(int slot, ItemStack stack) { this.containerSlots.put(slot, stack.copy()); }
      public int getSlotCount() { return this.containerSlots.isEmpty() ? 0 : this.containerSlots.keySet().stream().max(Integer::compare).orElse(0) + 1; }
      public List<ItemStack> getAllItems() { return IntStream.range(0, this.getSlotCount()).mapToObj(i -> this.containerSlots.getOrDefault(i, ItemStack.EMPTY)).toList(); }
      public List<ItemStack> getItemsRange(int from, int to) { return IntStream.range(from, to).mapToObj(i -> this.containerSlots.getOrDefault(i, ItemStack.EMPTY)).toList(); }
      public CompoundTag toNbt() {
         if (this.blockPos == null) return null;
         Minecraft mc = Minecraft.getInstance();
         if (mc.level == null) return null;
         HolderLookup.Provider lookup = mc.level.registryAccess();
         BlockEntity be = mc.level.getBlockEntity(this.blockPos);
         CompoundTag nbt = new CompoundTag();
         nbt.putString("id", be != null ? BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()).toString() : "minecraft:chest");
         nbt.putInt("x", this.blockPos.getX()); nbt.putInt("y", this.blockPos.getY()); nbt.putInt("z", this.blockPos.getZ());
         nbt.putBoolean("keepPacked", false);
         ListTag itemsList = new ListTag();
         this.containerSlots.forEach((slot, stack) -> {
            if (!stack.isEmpty()) {
               ItemStack.CODEC.encodeStart(lookup.createSerializationContext(NbtOps.INSTANCE), stack).result().ifPresent(el -> {
                  CompoundTag itemNbt = (CompoundTag) el; itemNbt.putByte("Slot", (byte) slot.intValue()); itemsList.add(itemNbt);
               });
            }
         });
         nbt.put("Items", itemsList);
         return nbt;
      }
   }
}