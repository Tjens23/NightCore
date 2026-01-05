package su.nightexpress.nightcore.util.rankmap;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.util.Players;
import su.nightexpress.nightcore.util.StringUtil;

public abstract class RankMap<T extends Number> {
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
   protected static <T extends Number, R extends RankMap<T>> R ranked(@NotNull RankMap.Creator<T, R> creator, @NotNull T defaultValue) {
      return creator.create(RankMap.Mode.RANK, "", defaultValue, new HashMap());
   }

   @NotNull
   protected static <T extends Number, R extends RankMap<T>> R permissioned(@NotNull RankMap.Creator<T, R> creator, @NotNull String prefix, @NotNull T defaultValue) {
      return creator.create(RankMap.Mode.PERMISSION, prefix, defaultValue, new HashMap());
   }

   @NotNull
   protected static <T extends Number, R extends RankMap<T>> ConfigValue<R> asConfigValue(@NotNull String path, @NotNull R defaultValue, @NotNull RankMap.Creator<T, R> creator, @NotNull Function<Double, T> converter, @NotNull String... description) {
      ConfigValue.Loader<R> reader = (config, path2) -> {
         return read(config, path2, creator, converter);
      };
      ConfigValue.Writer<R> writer = (config, path2, obj) -> {
         obj.write(config, path2);
      };
      return ConfigValue.create(path, reader, writer, () -> {
         return defaultValue;
      }, description);
   }

   @NotNull
   protected static <T extends Number, R extends RankMap<T>> R read(@NotNull FileConfig config, @NotNull String path, @NotNull RankMap.Creator<T, R> creator, @NotNull Function<Double, T> converter) {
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
      String permissionPrefix = (String)ConfigValue.create(path + ".Permission_Prefix", "example.prefix.", "Sets permission prefix for the '" + RankMap.Mode.PERMISSION.name() + "' mode.").read(config);
      T defaultValue = (Number)converter.apply(config.getDouble(path + ".Default_Value"));
      Map<String, T> values = new HashMap();
      Iterator var8 = config.getSection(path + ".Values").iterator();

      while(var8.hasNext()) {
         String rank = (String)var8.next();
         double number = config.getDouble(path + ".Values." + rank);
         values.put(rank.toLowerCase(), (Number)converter.apply(number));
      }

      return creator.create(mode, permissionPrefix, defaultValue, values);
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
   public RankMap<T> addValue(@NotNull String key, @NotNull T value) {
      this.values.put(key.toLowerCase(), value);
      return this;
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

   public interface Creator<T extends Number, R extends RankMap<T>> {
      @NotNull
      R create(@NotNull RankMap.Mode var1, @NotNull String var2, @NotNull T var3, @NotNull Map<String, T> var4);
   }
}
