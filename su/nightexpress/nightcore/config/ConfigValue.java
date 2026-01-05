package su.nightexpress.nightcore.config;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import org.bukkit.configuration.MemorySection;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.util.StringUtil;
import su.nightexpress.nightcore.util.TriFunction;
import su.nightexpress.nightcore.util.bukkit.NightItem;
import su.nightexpress.nightcore.util.bukkit.NightSound;
import su.nightexpress.nightcore.util.wrapper.UniFormatter;
import su.nightexpress.nightcore.util.wrapper.UniParticle;
import su.nightexpress.nightcore.util.wrapper.UniSound;

public class ConfigValue<T> {
   private final String path;
   private final T defaultValue;
   private final String[] description;
   private final ConfigValue.Loader<T> reader;
   private final ConfigValue.Writer<T> writer;
   private T value;
   private UnaryOperator<T> onRead;

   public ConfigValue(@NotNull String path, @NotNull ConfigValue.Loader<T> reader, @NotNull ConfigValue.Writer<T> writer, @NotNull T defaultValue, @Nullable String... description) {
      this.path = path;
      this.description = description == null ? new String[0] : description;
      this.reader = reader;
      this.writer = writer;
      this.defaultValue = defaultValue;
   }

   /** @deprecated */
   @Deprecated
   public ConfigValue(@NotNull String path, @NotNull ConfigValue.Reader<T> reader, @NotNull ConfigValue.Writer<T> writer, @NotNull T defaultValue, @Nullable String... description) {
      this(path, reader.update(), writer, defaultValue, description);
   }

   @NotNull
   private static <T> ConfigValue<T> create(@NotNull String path, @NotNull ConfigValue.Loader<T> reader, @NotNull ConfigValue.Writer<T> writer, @NotNull T defaultValue, @Nullable String... description) {
      return new ConfigValue(path, reader, writer, defaultValue, description);
   }

   @NotNull
   public static <T> ConfigValue<T> create(@NotNull String path, @NotNull ConfigValue.Loader<T> reader, @NotNull ConfigValue.Writer<T> writer, @NotNull Supplier<T> defaultValue, @Nullable String... description) {
      return create(path, reader, writer, defaultValue.get(), description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   private static <T> ConfigValue<T> create(@NotNull String path, @NotNull ConfigValue.Reader<T> reader, @NotNull ConfigValue.Writer<T> writer, @NotNull T defaultValue, @Nullable String... description) {
      return new ConfigValue(path, reader.update(), writer, defaultValue, description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <T> ConfigValue<T> create(@NotNull String path, @NotNull ConfigValue.Reader<T> reader, @NotNull ConfigValue.Writer<T> writer, @NotNull Supplier<T> defaultValue, @Nullable String... description) {
      return create(path, reader, writer, defaultValue.get(), description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <T> ConfigValue<T> create(@NotNull String path, @NotNull ConfigValue.Reader<T> reader, @NotNull T defaultValue, @Nullable String... description) {
      return create(path, reader.update(), FileConfig::set, defaultValue, description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <T> ConfigValue<T> create(@NotNull String path, @NotNull ConfigValue.Reader<T> reader, @NotNull Supplier<T> defaultValue, @Nullable String... description) {
      return create(path, reader.update(), FileConfig::set, defaultValue, description);
   }

   @NotNull
   public static <T> ConfigValue<T> create(@NotNull String path, @NotNull ConfigValue.Loader<T> reader, @NotNull T defaultValue, @Nullable String... description) {
      return create(path, reader, FileConfig::set, defaultValue, description);
   }

   @NotNull
   public static <T> ConfigValue<T> create(@NotNull String path, @NotNull ConfigValue.Loader<T> reader, @NotNull Supplier<T> defaultValue, @Nullable String... description) {
      return create(path, reader, FileConfig::set, defaultValue, description);
   }

   @NotNull
   public static ConfigValue<Boolean> create(@NotNull String path, boolean defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(MemorySection::getBoolean), (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<Integer> create(@NotNull String path, int defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(MemorySection::getInt), (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<int[]> create(@NotNull String path, int[] defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(FileConfig::getIntArray), FileConfig::setIntArray, (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<Double> create(@NotNull String path, double defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(MemorySection::getDouble), (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<Long> create(@NotNull String path, long defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(MemorySection::getLong), (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<String> create(@NotNull String path, @NotNull String defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(FileConfig::getString), (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<String[]> create(@NotNull String path, @NotNull String[] defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(FileConfig::getStringArray), FileConfig::setStringArray, (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<List<String>> create(@NotNull String path, @NotNull List<String> defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(MemorySection::getStringList), (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<Set<String>> create(@NotNull String path, @NotNull Set<String> defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(FileConfig::getStringSet), (Object)defaultValue, description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static ConfigValue<ItemStack> create(@NotNull String path, @NotNull ItemStack defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(FileConfig::getItem), FileConfig::setItem, (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<NightItem> create(@NotNull String path, @NotNull NightItem defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(FileConfig::getCosmeticItem), FileConfig::set, (Object)defaultValue, description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static ConfigValue<UniSound> create(@NotNull String path, @NotNull UniSound defaultValue, @Nullable String... description) {
      ConfigValue.Writer<UniSound> writer = (cfg, path1, obj) -> {
         obj.write(cfg, path1);
      };
      return create(path, (ConfigValue.Loader)(UniSound::read), writer, (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<NightSound> create(@NotNull String path, @NotNull NightSound defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(FileConfig::getSound), FileConfig::setSound, (Object)defaultValue, description);
   }

   @NotNull
   public static ConfigValue<UniParticle> create(@NotNull String path, @NotNull UniParticle defaultValue, @Nullable String... description) {
      ConfigValue.Loader<UniParticle> reader = UniParticle::read;
      ConfigValue.Writer<UniParticle> writer = (cfg, path1, obj) -> {
         obj.write(cfg, path1);
      };
      return create(path, (ConfigValue.Loader)reader, writer, (Object)defaultValue, description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static ConfigValue<UniFormatter> create(@NotNull String path, @NotNull UniFormatter defaultValue, @Nullable String... description) {
      return create(path, (ConfigValue.Loader)(UniFormatter::read), (Object)defaultValue, description);
   }

   @NotNull
   public static <E extends Enum<E>> ConfigValue<E> create(@NotNull String path, @NotNull Class<E> clazz, @NotNull E defaultValue, @Nullable String... description) {
      ConfigValue.Loader<E> reader = (cfg, path1) -> {
         return cfg.getEnum(path1, clazz);
      };
      ConfigValue.Writer<E> writer = (cfg, path1, obj) -> {
         cfg.set(path1, obj.name());
      };
      return create(path, (ConfigValue.Loader)reader, writer, (Object)defaultValue, description);
   }

   @NotNull
   public static <V> ConfigValue<Set<V>> forSet(@NotNull String path, @NotNull Function<String, V> reader, @NotNull ConfigValue.Writer<Set<V>> writer, @NotNull Supplier<Set<V>> defaultValue, @Nullable String... description) {
      return forSet(path, reader, writer, (Set)defaultValue.get(), description);
   }

   @NotNull
   public static <V> ConfigValue<Set<V>> forSet(@NotNull String path, @NotNull Function<String, V> valFun, @NotNull ConfigValue.Writer<Set<V>> writer, @NotNull Set<V> defaultValue, @Nullable String... description) {
      ConfigValue.Loader<Set<V>> reader = (cfg, path1) -> {
         return (Set)cfg.getStringSet(path1).stream().map(valFun).filter(Objects::nonNull).collect(Collectors.toCollection(HashSet::new));
      };
      return create(path, (ConfigValue.Loader)reader, writer, (Object)defaultValue, description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <K, V> ConfigValue<Map<K, V>> forMap(@NotNull String path, @NotNull Function<String, K> keyFun, @NotNull TriFunction<FileConfig, String, String, V> valFun, @NotNull ConfigValue.Writer<Map<K, V>> writer, @NotNull Supplier<Map<K, V>> defaultValue, @Nullable String... description) {
      return forMap(path, keyFun, valFun, writer, (Map)defaultValue.get(), description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <K, V> ConfigValue<Map<K, V>> forMap(@NotNull String path, @NotNull Function<String, K> keyFun, @NotNull TriFunction<FileConfig, String, String, V> valFun, @NotNull ConfigValue.Writer<Map<K, V>> writer, @NotNull Map<K, V> defaultValue, @Nullable String... description) {
      return forMap(path, keyFun, valFun, HashMap::new, writer, defaultValue, description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <K, V> ConfigValue<TreeMap<K, V>> forTreeMap(@NotNull String path, @NotNull Function<String, K> keyFun, @NotNull TriFunction<FileConfig, String, String, V> valFun, @NotNull ConfigValue.Writer<TreeMap<K, V>> writer, @NotNull Supplier<TreeMap<K, V>> defaultValue, @Nullable String... description) {
      return forTreeMap(path, keyFun, valFun, writer, (TreeMap)defaultValue.get(), description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <K, V> ConfigValue<TreeMap<K, V>> forTreeMap(@NotNull String path, @NotNull Function<String, K> keyFun, @NotNull TriFunction<FileConfig, String, String, V> valFun, @NotNull ConfigValue.Writer<TreeMap<K, V>> writer, @NotNull TreeMap<K, V> defaultValue, @Nullable String... description) {
      return forMap(path, keyFun, valFun, TreeMap::new, writer, defaultValue, description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <K, V, M extends Map<K, V>> ConfigValue<M> forMap(@NotNull String path, @NotNull Function<String, K> keyFun, @NotNull TriFunction<FileConfig, String, String, V> valFun, @NotNull Supplier<M> mapSupplier, @NotNull ConfigValue.Writer<M> writer, @NotNull M defaultValue, @Nullable String... description) {
      ConfigValue.Loader<M> reader = (cfg, path1) -> {
         M map = (Map)mapSupplier.get();
         Iterator var6 = cfg.getSection(path1).iterator();

         while(var6.hasNext()) {
            String id = (String)var6.next();
            K key = keyFun.apply(id);
            V val = valFun.apply(cfg, path1, id);
            if (key != null && val != null) {
               map.put(key, val);
            }
         }

         return map;
      };
      forMap("a", (s) -> {
         return s;
      }, (s) -> {
         return s;
      }, (cfg, path2) -> {
         return null;
      }, (map) -> {
      });
      forMap("a", (s) -> {
         return s;
      }, (s) -> {
         return s;
      }, (cfg, path2, id) -> {
         return null;
      }, (map) -> {
      });
      return create(path, (ConfigValue.Loader)reader, writer, (Object)defaultValue, description);
   }

   @NotNull
   public static <K, V> ConfigValue<Map<K, V>> forMap(@NotNull String path, @NotNull Function<String, K> keyReadFun, @NotNull Function<K, String> keyWriteFun, @NotNull ReadFunction<V> valReadFun, @NotNull Consumer<Map<K, V>> defaultValue, @Nullable String... description) {
      ConfigValue.Loader<Map<K, V>> reader = (config, readPath) -> {
         HashMap<K, V> map = new HashMap();
         Iterator var5 = config.getSection(readPath).iterator();

         while(var5.hasNext()) {
            String keyRaw = (String)var5.next();
            K key = keyReadFun.apply(keyRaw);
            V val = valReadFun.read(config, readPath + "." + keyRaw, keyRaw);
            if (key != null && val != null) {
               map.put(key, val);
            }
         }

         return map;
      };
      ConfigValue.Writer<Map<K, V>> writer = (config, writePath, map) -> {
         map.forEach((key, value) -> {
            String keyRaw = (String)keyWriteFun.apply(key);
            config.set(writePath + "." + keyRaw, value);
         });
      };
      Map<K, V> defaultMap = new LinkedHashMap();
      defaultValue.accept(defaultMap);
      return create(path, (ConfigValue.Loader)reader, writer, (Object)defaultMap, description);
   }

   @NotNull
   public static <K, V extends Writeable> ConfigValue<Map<K, V>> forMap(@NotNull String path, @NotNull Function<String, K> keyReadFun, @NotNull Function<K, String> keyWriteFun, @NotNull BiFunction<FileConfig, String, V> valReadFun, @NotNull Consumer<Map<K, V>> defaultValue, @Nullable String... description) {
      return forMap(path, keyReadFun, keyWriteFun, (cfg, path2, id) -> {
         return (Writeable)valReadFun.apply(cfg, path2);
      }, defaultValue, description);
   }

   @NotNull
   public static <V> ConfigValue<Map<String, V>> forMapById(@NotNull String path, @NotNull BiFunction<FileConfig, String, V> valReadFun, @NotNull Consumer<Map<String, V>> defaultValue, @Nullable String... description) {
      return forMapById(path, (cfg, path2, id) -> {
         return valReadFun.apply(cfg, path2);
      }, defaultValue, description);
   }

   @NotNull
   public static <V> ConfigValue<Map<String, V>> forMapById(@NotNull String path, @NotNull ReadFunction<V> valReadFun, @NotNull Consumer<Map<String, V>> defaultValue, @Nullable String... description) {
      return forMap(path, String::toLowerCase, (key) -> {
         return key;
      }, valReadFun, defaultValue, description);
   }

   @NotNull
   public static <E extends Enum<E>, V extends Writeable> ConfigValue<Map<E, V>> forMapByEnum(@NotNull String path, @NotNull Class<E> clazz, @NotNull BiFunction<FileConfig, String, V> valReadFun, @NotNull Consumer<Map<E, V>> defaultValue, @Nullable String... description) {
      return forMapByEnum(path, clazz, (cfg, path2, id) -> {
         return (Writeable)valReadFun.apply(cfg, path2);
      }, defaultValue, description);
   }

   @NotNull
   public static <E extends Enum<E>, V extends Writeable> ConfigValue<Map<E, V>> forMapByEnum(@NotNull String path, @NotNull Class<E> clazz, @NotNull ReadFunction<V> valReadFun, @NotNull Consumer<Map<E, V>> defaultValue, @Nullable String... description) {
      return forMap(path, (str) -> {
         return (Enum)StringUtil.getEnum(str, clazz).orElse((Object)null);
      }, Enum::name, valReadFun, defaultValue, description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <V> ConfigValue<Map<String, V>> forMap(@NotNull String path, @NotNull TriFunction<FileConfig, String, String, V> function, @NotNull ConfigValue.Writer<Map<String, V>> writer, @NotNull Supplier<Map<String, V>> defaultValue, @Nullable String... description) {
      return forMap(path, String::toLowerCase, function, writer, (Map)defaultValue.get(), description);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <V> ConfigValue<Map<String, V>> forMap(@NotNull String path, @NotNull TriFunction<FileConfig, String, String, V> function, @NotNull ConfigValue.Writer<Map<String, V>> writer, @NotNull Map<String, V> defaultValue, @Nullable String... description) {
      return forMap(path, String::toLowerCase, function, writer, defaultValue, description);
   }

   @NotNull
   public ConfigValue<T> onRead(@NotNull UnaryOperator<T> onRead) {
      this.onRead = onRead;
      return this;
   }

   @NotNull
   public ConfigValue<T> whenRead(@NotNull Consumer<T> onRead) {
      this.onRead((object) -> {
         onRead.accept(object);
         return object;
      });
      return this;
   }

   @NotNull
   public T read(@NotNull FileConfig config) {
      if (!config.contains(this.path)) {
         this.write(config);
      }

      if (this.description.length > 0 && !this.description[0].isEmpty()) {
         config.setComments(this.path, this.description);
      }

      UnaryOperator<T> postRead = this.onRead == null ? (value) -> {
         return value;
      } : this.onRead;
      T read = this.reader.read(config, this.path);
      if (read == null) {
         read = this.defaultValue;
      }

      return this.value = postRead.apply(read);
   }

   public void write(@NotNull FileConfig config) {
      this.getWriter().write(config, this.getPath(), this.get());
   }

   public boolean remove(@NotNull FileConfig config) {
      return config.remove(this.getPath());
   }

   @NotNull
   public T get() {
      return this.value == null ? this.defaultValue : this.value;
   }

   public void set(@NotNull T value) {
      this.value = value;
   }

   @NotNull
   public String getPath() {
      return this.path;
   }

   @NotNull
   public String[] getDescription() {
      return this.description;
   }

   @NotNull
   public T getDefaultValue() {
      return this.defaultValue;
   }

   @NotNull
   public ConfigValue.Loader<T> getReader() {
      return this.reader;
   }

   @NotNull
   public ConfigValue.Writer<T> getWriter() {
      return this.writer;
   }

   public interface Loader<T> {
      @Nullable
      T read(@NotNull FileConfig var1, @NotNull String var2);
   }

   public interface Writer<T> {
      void write(@NotNull FileConfig var1, @NotNull String var2, @NotNull T var3);
   }

   /** @deprecated */
   @Deprecated
   public interface Reader<T> {
      @NotNull
      T read(@NotNull FileConfig var1, @NotNull String var2, T var3);

      default ConfigValue.Loader<T> update() {
         return (cfg, path) -> {
            return this.read(cfg, path, (Object)null);
         };
      }
   }
}
