package su.nightexpress.nightcore.util;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;

/** @deprecated */
@Deprecated
public class RankMap<T extends Number> {
   private final RankMap.Mode mode;
   private final String permissionPrefix;
   private final T defaultValue;
   private final Map<String, T> values;

   public RankMap(@NotNull RankMap.Mode mode, @NotNull String permissionPrefix, @NotNull T defaultValue, @NotNull Map<String, T> values) {
      this.mode = mode;
      this.permissionPrefix = permissionPrefix;
      this.defaultValue = defaultValue;
      this.values = new HashMap(values);
   }

   @NotNull
   public static RankMap<Integer> readInt(@NotNull FileConfig cfg, @NotNull String path, int defaultValue) {
      return read(cfg, path, Integer.class, defaultValue);
   }

   @NotNull
   public static RankMap<Double> readDouble(@NotNull FileConfig cfg, @NotNull String path, double defaultValue) {
      return read(cfg, path, Double.class, defaultValue);
   }

   @NotNull
   public static RankMap<Long> readLong(@NotNull FileConfig cfg, @NotNull String path, long defaultValue) {
      return read(cfg, path, Long.class, defaultValue);
   }

   @NotNull
   public static <T extends Number> RankMap<T> read(@NotNull FileConfig config, @NotNull String path, @NotNull Class<T> clazz, @NotNull T defaultValue) {
      Map<String, T> oldMap = new HashMap();
      String permissionPrefix;
      Number fallback;
      if (!config.contains(path + ".Mode")) {
         for(Iterator var5 = config.getSection(path).iterator(); var5.hasNext(); oldMap.put(permissionPrefix.toLowerCase(), fallback)) {
            permissionPrefix = (String)var5.next();
            if (clazz == Double.class) {
               fallback = (Number)clazz.cast(config.getDouble(path + "." + permissionPrefix));
            } else {
               fallback = (Number)clazz.cast(config.getInt(path + "." + permissionPrefix));
            }
         }

         config.remove(path);
      }

      oldMap.forEach((rankx, numberx) -> {
         if (rankx.equalsIgnoreCase("default")) {
            config.set(path + ".Default_Value", numberx);
         } else {
            config.set(path + ".Values." + rankx, numberx);
         }

      });
      String var10000 = path + ".Mode";
      RankMap.Mode var10002 = RankMap.Mode.RANK;
      String[] var10003 = new String[]{"Available values: " + StringUtil.inlineEnum(RankMap.Mode.class, ", "), null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null};
      String var10006 = "=".repeat(20);
      var10003[1] = var10006 + " " + RankMap.Mode.RANK.name() + " MODE " + "=".repeat(20);
      var10003[2] = "Get value by player's permission group. All keys in 'Values' list will represent permission group names.";
      var10003[3] = "If player has none of specified groups, the 'Default_Value' setting will be used then";
      var10003[4] = "  Values:";
      var10003[5] = "    vip: 1 # -> Player must be in 'vip' permission group.";
      var10003[6] = "    gold: 2 # -> Player must be in 'gold' permission group.";
      var10003[7] = "    emerald: 3 # -> Player must be in 'emerald' permission group.";
      var10003[8] = "";
      var10006 = "=".repeat(20);
      var10003[9] = var10006 + " " + RankMap.Mode.PERMISSION.name() + " MODE " + "=".repeat(20);
      var10003[10] = "Get value by player's permissions. All keys in 'Values' list will represent postfixes for the 'Permission_Prefix' setting (see below).";
      var10003[11] = "If player has none of specified permissions, the 'Default_Value' setting will be used then";
      var10003[12] = "  Permission_Prefix: 'example.prefix.'";
      var10003[13] = "  Values:";
      var10003[14] = "    vip: 1 # -> Player must have 'example.prefix.vip' permission.";
      var10003[15] = "    gold: 2 # -> Player must have 'example.prefix.gold' permission.";
      var10003[16] = "    emerald: 3 # -> Player must have 'example.prefix.emerald' permission.";
      RankMap.Mode mode = (RankMap.Mode)ConfigValue.create(var10000, (Class)RankMap.Mode.class, (Enum)var10002, var10003).read(config);
      permissionPrefix = (String)ConfigValue.create(path + ".Permission_Prefix", "example.prefix.", "Sets permission prefix for the '" + RankMap.Mode.PERMISSION.name() + "' mode.").read(config);
      if (clazz == Double.class) {
         fallback = (Number)clazz.cast(ConfigValue.create(path + ".Default_Value", defaultValue.doubleValue()).read(config));
      } else {
         fallback = (Number)clazz.cast(ConfigValue.create(path + ".Default_Value", defaultValue.intValue()).read(config));
      }

      Map<String, T> values = new HashMap();

      String rank;
      Number number;
      for(Iterator var9 = config.getSection(path + ".Values").iterator(); var9.hasNext(); values.put(rank.toLowerCase(), number)) {
         rank = (String)var9.next();
         if (clazz == Double.class) {
            number = (Number)clazz.cast(config.getDouble(path + ".Values." + rank));
         } else {
            number = (Number)clazz.cast(config.getInt(path + ".Values." + rank));
         }
      }

      return new RankMap(mode, permissionPrefix, fallback, values);
   }

   public void write(@NotNull FileConfig config, @NotNull String path) {
      config.set(path + ".Mode", this.mode.name());
      config.set(path + ".Permission_Prefix", this.permissionPrefix);
      config.set(path + ".Default_Value", this.defaultValue);
      this.values.forEach((rank, number) -> {
         config.set(path + ".Values." + rank, number);
      });
   }

   @NotNull
   public T getRankValue(@NotNull Player player) {
      String group = Players.getPermissionGroup(player);
      return (Number)this.values.getOrDefault(group, this.defaultValue);
   }

   @NotNull
   public T getGreatestOrNegative(@NotNull Player player) {
      T best = this.getGreatest(player);
      T lowest = this.getSmallest(player);
      return lowest.doubleValue() < 0.0D ? lowest : best;
   }

   @NotNull
   public T getGreatest(@NotNull Player player) {
      return this.mode == RankMap.Mode.RANK ? this.getRankValue(player) : (Number)this.values.entrySet().stream().filter((entry) -> {
         String var10001 = this.permissionPrefix;
         return player.hasPermission(var10001 + (String)entry.getKey());
      }).map(Entry::getValue).max(Comparator.comparingDouble(Number::doubleValue)).orElse(this.defaultValue);
   }

   @NotNull
   public T getSmallest(@NotNull Player player) {
      return this.mode == RankMap.Mode.RANK ? this.getRankValue(player) : (Number)this.values.entrySet().stream().filter((entry) -> {
         String var10001 = this.permissionPrefix;
         return player.hasPermission(var10001 + (String)entry.getKey());
      }).map(Entry::getValue).min(Comparator.comparingDouble(Number::doubleValue)).orElse(this.defaultValue);
   }

   @NotNull
   public RankMap.Mode getMode() {
      return this.mode;
   }

   @Nullable
   public String getPermissionPrefix() {
      return this.permissionPrefix;
   }

   @NotNull
   public T getDefaultValue() {
      return this.defaultValue;
   }

   public static enum Mode {
      RANK,
      PERMISSION;

      // $FF: synthetic method
      private static RankMap.Mode[] $values() {
         return new RankMap.Mode[]{RANK, PERMISSION};
      }
   }
}
