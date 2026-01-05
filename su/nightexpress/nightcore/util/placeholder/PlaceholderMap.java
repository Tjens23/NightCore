package su.nightexpress.nightcore.util.placeholder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.util.Pair;
import su.nightexpress.nightcore.util.StringUtil;

/** @deprecated */
@Deprecated
public class PlaceholderMap {
   private final List<Pair<String, Supplier<String>>> keys;

   public PlaceholderMap() {
      this((List)(new ArrayList()));
   }

   public PlaceholderMap(@NotNull PlaceholderMap other) {
      this(other.getKeys());
   }

   public PlaceholderMap(@NotNull List<Pair<String, Supplier<String>>> keys) {
      this.keys = new ArrayList(keys);
   }

   @NotNull
   public static PlaceholderMap fusion(@NotNull PlaceholderMap... others) {
      PlaceholderMap map = new PlaceholderMap();
      PlaceholderMap[] var2 = others;
      int var3 = others.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         PlaceholderMap other = var2[var4];
         map.add(other);
      }

      return map;
   }

   @NotNull
   public static PlaceholderMap fusion(@NotNull Placeholder... others) {
      PlaceholderMap map = new PlaceholderMap();
      Placeholder[] var2 = others;
      int var3 = others.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         Placeholder other = var2[var4];
         map.add(other.getPlaceholders());
      }

      return map;
   }

   @NotNull
   public List<Pair<String, Supplier<String>>> getKeys() {
      return this.keys;
   }

   @NotNull
   public PlaceholderMap add(@NotNull PlaceholderMap other) {
      this.keys.addAll(other.getKeys());
      return this;
   }

   @NotNull
   public PlaceholderMap add(@NotNull String key, @NotNull String replacer) {
      this.add(key, () -> {
         return replacer;
      });
      return this;
   }

   @NotNull
   public PlaceholderMap add(@NotNull String key, @NotNull Supplier<String> replacer) {
      this.keys.add(Pair.of(key, replacer));
      return this;
   }

   public void clear() {
      this.keys.clear();
   }

   @NotNull
   public UnaryOperator<String> replacer() {
      return (str) -> {
         return StringUtil.replaceEach(str, this.keys);
      };
   }
}
