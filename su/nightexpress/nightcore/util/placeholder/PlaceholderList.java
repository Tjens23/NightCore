package su.nightexpress.nightcore.util.placeholder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.util.StringUtil;

public class PlaceholderList<T> {
   private final List<PlaceholderEntry<T>> entries;

   public PlaceholderList() {
      this((List)(new ArrayList()));
   }

   public PlaceholderList(@NotNull PlaceholderList<T> other) {
      this(other.getEntries());
   }

   public PlaceholderList(@NotNull List<PlaceholderEntry<T>> entries) {
      this.entries = new ArrayList(entries);
   }

   @NotNull
   public static <T> PlaceholderList<T> create(@NotNull Consumer<PlaceholderList<T>> consumer) {
      PlaceholderList<T> placeholderList = new PlaceholderList();
      consumer.accept(placeholderList);
      return placeholderList;
   }

   @NotNull
   public List<PlaceholderEntry<T>> getEntries() {
      return this.entries;
   }

   @NotNull
   public PlaceholderList<T> add(@NotNull PlaceholderList<? super T> other) {
      other.getEntries().forEach((entry) -> {
         String var10001 = entry.getKey();
         Objects.requireNonNull(entry);
         this.add(var10001, entry::get);
      });
      return this;
   }

   @NotNull
   public PlaceholderList<T> add(@NotNull String key, @NotNull String replacer) {
      this.add(key, (source) -> {
         return replacer;
      });
      return this;
   }

   @NotNull
   public PlaceholderList<T> add(@NotNull String key, @NotNull Supplier<String> replacer) {
      this.add(key, (source) -> {
         return (String)replacer.get();
      });
      return this;
   }

   @NotNull
   public PlaceholderList<T> add(@NotNull String key, @NotNull Function<T, String> replacer) {
      this.entries.add(new PlaceholderEntry(key, replacer));
      return this;
   }

   public void clear() {
      this.entries.clear();
   }

   @NotNull
   public UnaryOperator<String> replacer(@NotNull T source) {
      return (str) -> {
         return StringUtil.replaceEach(str, this.entries, source);
      };
   }

   @NotNull
   public String apply(@NotNull String str, @NotNull T source) {
      return (String)this.replacer(source).apply(str);
   }
}
