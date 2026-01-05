package su.nightexpress.nightcore.util;

import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PDCUtil {
   public static final PersistentDataType<byte[], UUID> UUID = new PDCUtil.UUIDDataType();

   @NotNull
   public static <Z> Optional<Z> get(@NotNull ItemStack holder, @NotNull PersistentDataType<?, Z> type, @NotNull NamespacedKey key) {
      ItemMeta meta = holder.getItemMeta();
      return meta == null ? Optional.empty() : get((PersistentDataHolder)meta, type, key);
   }

   @NotNull
   public static <Z> Optional<Z> get(@NotNull PersistentDataHolder holder, @NotNull PersistentDataType<?, Z> type, @NotNull NamespacedKey key) {
      PersistentDataContainer container = holder.getPersistentDataContainer();
      return container.has(key, type) ? Optional.ofNullable(container.get(key, type)) : Optional.empty();
   }

   public static void set(@NotNull ItemStack holder, @NotNull NamespacedKey key, boolean value) {
      set((ItemStack)holder, PersistentDataType.INTEGER, key, value ? 1 : 0);
   }

   public static void set(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key, boolean value) {
      set((PersistentDataHolder)holder, PersistentDataType.INTEGER, key, value ? 1 : 0);
   }

   public static void set(@NotNull ItemStack holder, @NotNull NamespacedKey key, double value) {
      set((ItemStack)holder, PersistentDataType.DOUBLE, key, value);
   }

   public static void set(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key, double value) {
      set((PersistentDataHolder)holder, PersistentDataType.DOUBLE, key, value);
   }

   public static void set(@NotNull ItemStack holder, @NotNull NamespacedKey key, int value) {
      set((ItemStack)holder, PersistentDataType.INTEGER, key, value);
   }

   public static void set(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key, int value) {
      set((PersistentDataHolder)holder, PersistentDataType.INTEGER, key, value);
   }

   public static void set(@NotNull ItemStack holder, @NotNull NamespacedKey key, long value) {
      set((ItemStack)holder, PersistentDataType.LONG, key, value);
   }

   public static void set(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key, long value) {
      set((PersistentDataHolder)holder, PersistentDataType.LONG, key, value);
   }

   public static void set(@NotNull ItemStack holder, @NotNull NamespacedKey key, @Nullable String value) {
      set((ItemStack)holder, PersistentDataType.STRING, key, value);
   }

   public static void set(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key, @Nullable String value) {
      set((PersistentDataHolder)holder, PersistentDataType.STRING, key, value);
   }

   public static void set(@NotNull ItemStack holder, @NotNull NamespacedKey key, @Nullable UUID value) {
      set((ItemStack)holder, UUID, key, value);
   }

   public static void set(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key, @Nullable UUID value) {
      set((PersistentDataHolder)holder, UUID, key, value);
   }

   public static <T, Z> void set(@NotNull ItemStack item, @NotNull PersistentDataType<T, Z> dataType, @NotNull NamespacedKey key, @Nullable Z value) {
      ItemUtil.editMeta(item, (meta) -> {
         set((PersistentDataHolder)meta, dataType, key, value);
      });
   }

   public static <T, Z> void set(@NotNull PersistentDataHolder holder, @NotNull PersistentDataType<T, Z> dataType, @NotNull NamespacedKey key, @Nullable Z value) {
      if (value == null) {
         remove(holder, key);
      } else {
         PersistentDataContainer container = holder.getPersistentDataContainer();
         container.set(key, dataType, value);
      }
   }

   public static void remove(@NotNull ItemStack holder, @NotNull NamespacedKey key) {
      ItemUtil.editMeta(holder, (meta) -> {
         remove((PersistentDataHolder)meta, key);
      });
   }

   public static void remove(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key) {
      PersistentDataContainer container = holder.getPersistentDataContainer();
      container.remove(key);
   }

   @NotNull
   public static Optional<String> getString(@NotNull ItemStack holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.STRING, key);
   }

   @NotNull
   public static Optional<String> getString(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.STRING, key);
   }

   @NotNull
   public static Optional<Integer> getInt(@NotNull ItemStack holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.INTEGER, key);
   }

   @NotNull
   public static Optional<Integer> getInt(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.INTEGER, key);
   }

   @NotNull
   public static Optional<Long> getLong(@NotNull ItemStack holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.LONG, key);
   }

   @NotNull
   public static Optional<Long> getLong(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.LONG, key);
   }

   @NotNull
   public static Optional<Double> getDouble(@NotNull ItemStack holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.DOUBLE, key);
   }

   @NotNull
   public static Optional<Double> getDouble(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.DOUBLE, key);
   }

   @NotNull
   public static Optional<Boolean> getBoolean(@NotNull ItemStack holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.INTEGER, key).map((i) -> {
         return i != 0;
      });
   }

   @NotNull
   public static Optional<Boolean> getBoolean(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key) {
      return get(holder, PersistentDataType.INTEGER, key).map((i) -> {
         return i != 0;
      });
   }

   @NotNull
   public static Optional<UUID> getUUID(@NotNull ItemStack holder, @NotNull NamespacedKey key) {
      return get(holder, UUID, key);
   }

   @NotNull
   public static Optional<UUID> getUUID(@NotNull PersistentDataHolder holder, @NotNull NamespacedKey key) {
      return get(holder, UUID, key);
   }

   public static class UUIDDataType implements PersistentDataType<byte[], UUID> {
      @NotNull
      public Class<byte[]> getPrimitiveType() {
         return byte[].class;
      }

      @NotNull
      public Class<UUID> getComplexType() {
         return UUID.class;
      }

      @NotNull
      public byte[] toPrimitive(UUID complex, @NotNull PersistentDataAdapterContext context) {
         ByteBuffer bb = ByteBuffer.wrap(new byte[16]);
         bb.putLong(complex.getMostSignificantBits());
         bb.putLong(complex.getLeastSignificantBits());
         return bb.array();
      }

      @NotNull
      public UUID fromPrimitive(@NotNull byte[] primitive, @NotNull PersistentDataAdapterContext context) {
         ByteBuffer bb = ByteBuffer.wrap(primitive);
         long firstLong = bb.getLong();
         long secondLong = bb.getLong();
         return new UUID(firstLong, secondLong);
      }
   }
}
