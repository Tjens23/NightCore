package su.nightexpress.nightcore.util.placeholder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.util.ItemUtil;
import su.nightexpress.nightcore.util.Placeholders;
import su.nightexpress.nightcore.util.Plugins;
import su.nightexpress.nightcore.util.Version;
import su.nightexpress.nightcore.util.text.NightMessage;
import su.nightexpress.nightcore.util.text.TextRoot;
import su.nightexpress.nightcore.util.text.tag.Tags;

public class Replacer {
   private final PlaceholderList<Object> placeholders;
   private final List<UnaryOperator<String>> replacers;

   public Replacer() {
      this.placeholders = new PlaceholderList();
      this.replacers = new ArrayList();
   }

   public Replacer(@NotNull Replacer other) {
      this.placeholders = new PlaceholderList(other.placeholders);
      this.replacers = new ArrayList(other.replacers);
   }

   @NotNull
   public static Replacer create() {
      return new Replacer();
   }

   public void clear() {
      this.placeholders.clear();
      this.replacers.clear();
   }

   @NotNull
   public List<UnaryOperator<String>> getReplacers() {
      List<UnaryOperator<String>> replacers = new ArrayList();
      replacers.add(this.placeholders.replacer(this));
      replacers.addAll(this.replacers);
      return replacers;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public TextRoot getReplaced(@NotNull String source) {
      return this.getReplaced(NightMessage.from(source));
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public TextRoot getReplaced(@NotNull TextRoot source) {
      return this.apply(source);
   }

   @NotNull
   public TextRoot apply(@NotNull TextRoot source) {
      TextRoot root = source.copy();
      List var10000 = this.getReplacers();
      Objects.requireNonNull(root);
      var10000.forEach(root::replace);
      return root;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public String getReplacedRaw(@NotNull String source) {
      return this.apply(source);
   }

   @NotNull
   public String apply(@NotNull String source) {
      String result = source;

      UnaryOperator operator;
      for(Iterator var3 = this.getReplacers().iterator(); var3.hasNext(); result = (String)operator.apply(result)) {
         operator = (UnaryOperator)var3.next();
      }

      return result;
   }

   @NotNull
   public List<String> apply(@NotNull List<String> list) {
      List<String> result = new ArrayList(list);

      UnaryOperator operator;
      for(Iterator var3 = this.getReplacers().iterator(); var3.hasNext(); result = replaceList((List)result, operator)) {
         operator = (UnaryOperator)var3.next();
      }

      return (List)result;
   }

   @NotNull
   public ItemStack apply(@NotNull ItemStack itemStack) {
      ItemUtil.editMeta(itemStack, this::apply);
      return itemStack;
   }

   @NotNull
   public ItemMeta apply(@NotNull ItemMeta meta) {
      List<String> lore = meta.getLore();
      if (Version.isAtLeast(Version.MC_1_21) && meta.hasItemName()) {
         meta.setItemName(this.apply(meta.getItemName()));
      }

      if (meta.hasDisplayName()) {
         meta.setDisplayName(this.apply(meta.getDisplayName()));
      }

      if (lore != null) {
         meta.setLore(this.apply(lore));
      }

      return meta;
   }

   @NotNull
   private static List<String> replaceList(@NotNull List<String> lore, @NotNull UnaryOperator<String> operator) {
      List<String> replaced = new ArrayList();
      Iterator var3 = lore.iterator();

      while(var3.hasNext()) {
         String line = (String)var3.next();
         if (!line.isBlank()) {
            line = (String)operator.apply(line);
            if (!line.isBlank()) {
               replaced.addAll(Arrays.asList(Tags.LINE_BREAK.split(line)));
            }
         } else {
            replaced.add(line);
         }
      }

      return replaced;
   }

   @NotNull
   public Replacer replacePlaceholderAPI(@NotNull Player player) {
      return !Plugins.hasPlaceholderAPI() ? this : this.replaceOperator((line) -> {
         return PlaceholderAPI.setPlaceholders(player, line);
      });
   }

   @NotNull
   public Replacer replace(@NotNull String key, @NotNull Consumer<List<String>> replacer) {
      List<String> list = new ArrayList();
      replacer.accept(list);
      return this.replace((String)key, (List)list);
   }

   @NotNull
   public Replacer replace(@NotNull String key, @NotNull List<String> replacer) {
      return this.replacePlaceholder(key, () -> {
         return String.join(Placeholders.TAG_LINE_BREAK, replacer);
      });
   }

   @NotNull
   public <T> Replacer replace(@NotNull T source, @NotNull PlaceholderList<T> placeholders) {
      return this.replaceOperator(placeholders.replacer(source));
   }

   @NotNull
   public Replacer replace(@NotNull String key, @NotNull Supplier<String> value) {
      return this.replacePlaceholder(key, value);
   }

   @NotNull
   public Replacer replace(@NotNull String key, @NotNull Object value) {
      return this.replacePlaceholder(key, value);
   }

   @NotNull
   public Replacer replace(@NotNull UnaryOperator<String> replacer) {
      return this.replaceOperator(replacer);
   }

   @NotNull
   private Replacer replacePlaceholder(@NotNull String key, @NotNull Supplier<String> value) {
      this.placeholders.add(key, value);
      return this;
   }

   @NotNull
   private Replacer replacePlaceholder(@NotNull String key, @NotNull Object value) {
      this.placeholders.add(key, String.valueOf(value));
      return this;
   }

   @NotNull
   private Replacer replaceOperator(@NotNull UnaryOperator<String> replacer) {
      this.replacers.add(replacer);
      return this;
   }
}
