package net.plokivill.povdloadervirld.util;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
@Environment(EnvType.CLIENT)
public class EntityTracker {
   private static final Map<ChunkPos, List<CompoundTag>> entities = new ConcurrentHashMap<>();
   public static void captureAllEntities(Minecraft client) {
      if (client.level == null) return;
      entities.clear();
      int totalEntities = 0;
      for (Entity entity : client.level.entitiesForRendering()) {
         try {
            CompoundTag entityNbt = serializeEntity(entity, client);
            if (entityNbt != null) {
               ChunkPos chunkPos = new ChunkPos(Mth.floor(entity.getX()) >> 4, Mth.floor(entity.getZ()) >> 4);
               entities.computeIfAbsent(chunkPos, k -> new ArrayList<>()).add(entityNbt);
               totalEntities++;
            }
         } catch (Exception e) {
            System.out.println(" Failed to serialize entity " + entity + ": " + e.getMessage());
         }
      }
      System.out.println(" Captured " + totalEntities + " entities across " + entities.size() + " chunks");
   }
   private static CompoundTag serializeEntity(Entity entity, Minecraft client) {
      Identifier entityTypeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      if (entityTypeId == null) return null;
      CompoundTag nbt = new CompoundTag();
      nbt.putString("id", entityTypeId.toString());
      ListTag posNbt = new ListTag();
      posNbt.add(DoubleTag.valueOf(entity.getX()));
      posNbt.add(DoubleTag.valueOf(entity.getY()));
      posNbt.add(DoubleTag.valueOf(entity.getZ()));
      nbt.put("Pos", posNbt);
      ListTag motionNbt = new ListTag();
      motionNbt.add(DoubleTag.valueOf(entity.getDeltaMovement().x));
      motionNbt.add(DoubleTag.valueOf(entity.getDeltaMovement().y));
      motionNbt.add(DoubleTag.valueOf(entity.getDeltaMovement().z));
      nbt.put("Motion", motionNbt);
      ListTag rotationNbt = new ListTag();
      rotationNbt.add(FloatTag.valueOf(entity.getYRot()));
      rotationNbt.add(FloatTag.valueOf(entity.getXRot()));
      nbt.put("Rotation", rotationNbt);
      nbt.putIntArray("UUID", new int[]{
         (int) (entity.getUUID().getMostSignificantBits() >> 32),
         (int) entity.getUUID().getMostSignificantBits(),
         (int) (entity.getUUID().getLeastSignificantBits() >> 32),
         (int) entity.getUUID().getLeastSignificantBits()
      });
      nbt.putBoolean("OnGround", entity.onGround());
      nbt.putBoolean("Invulnerable", entity.isInvulnerable());
      nbt.putInt("PortalCooldown", entity.getDimensionChangingDelay());
      nbt.putBoolean("NoGravity", entity.isNoGravity());
      nbt.putBoolean("Glowing", entity.isCurrentlyGlowing());
      nbt.putBoolean("Silent", entity.isSilent());
      if (entity.hasCustomName() && entity.getCustomName() != null) {
         String customNameJson = ComponentSerialization.CODEC
            .encodeStart(client.level.registryAccess().createSerializationContext(JsonOps.INSTANCE), entity.getCustomName())
            .result().map(Object::toString).orElse("\"\"");
         nbt.putString("CustomName", customNameJson);
         nbt.putBoolean("CustomNameVisible", entity.isCustomNameVisible());
      }
      if (entity instanceof LivingEntity living) addLivingEntityData(nbt, living);
      if (entity instanceof ItemEntity itemEntity) addItemEntityData(nbt, itemEntity);
      return nbt;
   }
   private static void addLivingEntityData(CompoundTag nbt, LivingEntity living) {
      nbt.putFloat("Health", living.getHealth());
      nbt.putFloat("AbsorptionAmount", living.getAbsorptionAmount());
      nbt.putShort("HurtTime", (short) living.hurtTime);
      nbt.putShort("DeathTime", (short) living.deathTime);
      nbt.putFloat("HurtByTimestamp", 0.0F);
      ListTag handItems = new ListTag();
      for (ItemStack stack : List.of(living.getMainHandItem(), living.getOffhandItem())) {
         CompoundTag itemNbt = new CompoundTag();
         itemNbt.putString("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
         itemNbt.putByte("Count", (byte) stack.getCount());
         handItems.add(itemNbt);
      }
      nbt.put("HandItems", handItems);
      ListTag armorItems = new ListTag();
      for (EquipmentSlot slot : List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD)) {
         ItemStack stack = living.getItemBySlot(slot);
         CompoundTag itemNbt = new CompoundTag();
         itemNbt.putString("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
         itemNbt.putByte("Count", (byte) stack.getCount());
         armorItems.add(itemNbt);
      }
      nbt.put("ArmorItems", armorItems);
      if (living instanceof Mob mob) {
         nbt.putBoolean("PersistenceRequired", mob.isPersistenceRequired());
         nbt.putBoolean("LeftHanded", mob.isLeftHanded());
         nbt.putBoolean("CanPickUpLoot", mob.canPickUpLoot());
      }
      if (living instanceof Animal animal) {
         nbt.putInt("InLove", animal.getInLoveTime());
         nbt.putInt("Age", animal.getAge());
      }
   }
   private static void addItemEntityData(CompoundTag nbt, ItemEntity itemEntity) {
      ItemStack stack = itemEntity.getItem();
      CompoundTag itemNbt = new CompoundTag();
      itemNbt.putString("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
      itemNbt.putByte("Count", (byte) stack.getCount());
      nbt.put("Item", itemNbt);
      nbt.putShort("PickupDelay", (short) 10);
   }
   public static Map<ChunkPos, List<CompoundTag>> getAll() { return entities; }
   public static int getTotalTrackedEntities() { return entities.values().stream().mapToInt(List::size).sum(); }
   public static void clear() { entities.clear(); }
}