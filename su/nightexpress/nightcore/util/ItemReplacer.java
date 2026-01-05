package su.nightexpress.nightcore.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.language.entry.LangItem;
import su.nightexpress.nightcore.util.placeholder.PlaceholderList;
import su.nightexpress.nightcore.util.placeholder.PlaceholderMap;
import su.nightexpress.nightcore.util.placeholder.Replacer;
import su.nightexpress.nightcore.util.text.NightMessage;

/** @deprecated */
@Deprecated
public class ItemReplacer {
   private final ItemStack item;
   private final ItemMeta meta;
   private final Replacer replacer;
   private String displayName;
   private List<String> lore;
   /** @deprecated */
   @Deprecated
   private boolean trimLore;
   private boolean hideFlags;

   public ItemReplacer(@NotNull ItemStack item) {
      this(item, item.getItemMeta());
   }

   public ItemReplacer(@NotNull ItemMeta meta) {
      this((ItemStack)null, meta);
   }

   public ItemReplacer(@Nullable ItemStack item, @Nullable ItemMeta meta) {
      this.item = item;
      this.meta = meta;
      this.replacer = new Replacer();
   }

   @NotNull
   public static ItemReplacer create(@NotNull ItemStack item) {
      return new ItemReplacer(item);
   }

   @NotNull
   public static ItemReplacer create(@NotNull ItemMeta meta) {
      return new ItemReplacer(meta);
   }

   @NotNull
   public ItemReplacer readMeta() {
      if (this.hasMeta()) {
         this.setDisplayName(this.meta.getDisplayName());
         this.setLore(this.meta.getLore());
      }

      return this;
   }

   @NotNull
   public ItemReplacer readLocale(@NotNull LangItem locale) {
      if (this.hasMeta()) {
         this.setDisplayName(locale.getLocalizedName());
         this.setLore(locale.getLocalizedLore());
      }

      return this;
   }

   public void writeMeta() {
      if (this.hasMeta()) {
         if (this.displayName != null) {
            this.meta.setDisplayName(NightMessage.asLegacy(this.replacer.apply(this.displayName)));
         }

         if (this.lore != null) {
            this.replacer.getReplacers().forEach(this::replaceLore);
            this.meta.setLore(this.packTrimmedLore());
         }

         if (this.isHideFlags()) {
            ItemUtil.hideAttributes(this.meta, this.item.getType());
         }

         if (this.hasItem()) {
            this.item.setItemMeta(this.meta);
         }

         this.replacer.clear();
      }
   }

   /** @deprecated */
   @Deprecated
   public static void replace(@NotNull ItemMeta meta, @NotNull UnaryOperator<String> replacer) {
      create(meta).trimmed().readMeta().replace(replacer).writeMeta();
   }

   /** @deprecated */
   @Deprecated
   public static void replace(@NotNull ItemStack item, @NotNull PlaceholderMap replacer) {
      create(item).trimmed().readMeta().replace(replacer).writeMeta();
   }

   /** @deprecated */
   @Deprecated
   public static void replace(@NotNull ItemMeta meta, @NotNull PlaceholderMap replacer) {
      create(meta).trimmed().readMeta().replace(replacer).writeMeta();
   }

   /** @deprecated */
   @Deprecated
   public static void replacePlaceholderAPI(@NotNull ItemMeta meta, @NotNull Player player) {
      create(meta).trimmed().readMeta().replacePlaceholderAPI(player).writeMeta();
   }

   public static void replace(@NotNull ItemStack itemStack, @NotNull UnaryOperator<String> operator) {
      create(itemStack).readMeta().replacement((replacer) -> {
         replacer.replace(operator);
      }).writeMeta();
   }

   public static <T> void replace(@NotNull ItemStack itemStack, @NotNull PlaceholderList<T> placeholderList, @NotNull T source) {
      create(itemStack).readMeta().replacement((replacer) -> {
         replacer.replace(source, placeholderList);
      }).writeMeta();
   }

   public static void replacePlaceholderAPI(@NotNull ItemStack item, @NotNull Player player) {
      create(item).readMeta().replacement((replacer) -> {
         replacer.replacePlaceholderAPI(player);
      }).writeMeta();
   }

   public boolean hasMeta() {
      return this.meta != null;
   }

   public boolean hasItem() {
      return this.item != null;
   }

   /** @deprecated */
   @Deprecated
   public boolean isTrimLore() {
      return this.trimLore;
   }

   public boolean isHideFlags() {
      return this.hideFlags;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer trimmed() {
      this.setTrimLore(true);
      return this;
   }

   @NotNull
   public ItemReplacer hideFlags() {
      this.hideFlags = true;
      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer setHideFlags(boolean hideFlags) {
      this.hideFlags = hideFlags;
      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer setTrimLore(boolean trimLore) {
      this.trimLore = trimLore;
      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   private ItemReplacer cachePlaceholder(@NotNull String placeholder, @NotNull Supplier<String> value) {
      this.replacer.replace(placeholder, value);
      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   private ItemReplacer cachePlaceholder(@NotNull String placeholder, @NotNull String value) {
      this.replacer.replace((String)placeholder, (Object)value);
      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   private ItemReplacer cacheOperator(@NotNull UnaryOperator<String> operator) {
      this.replacer.replace(operator);
      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer replace(@NotNull String placeholder, @NotNull String value) {
      return this.cachePlaceholder(placeholder, value);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer replace(@NotNull String placeholder, @NotNull Supplier<String> value) {
      return this.cachePlaceholder(placeholder, value);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer replace(@NotNull String placeholder, @NotNull List<String> replacer) {
      return this.cacheOperator((str) -> {
         return str.replace(placeholder, String.join("\n", replacer));
      });
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public <T> ItemReplacer replace(@NotNull String placeholder, @NotNull PlaceholderList<T> placeholderList, @NotNull T source) {
      return this.cacheOperator(placeholderList.replacer(source));
   }

   public ItemReplacer replacement(@NotNull Consumer<Replacer> consumer) {
      consumer.accept(this.replacer);
      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer replace(@NotNull PlaceholderMap... placeholderMaps) {
      PlaceholderMap[] var2 = placeholderMaps;
      int var3 = placeholderMaps.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         PlaceholderMap placeholder = var2[var4];
         this.replacer.replace(placeholder.replacer());
      }

      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer replace(@NotNull UnaryOperator<String> replacer) {
      return this.cacheOperator(replacer);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer replacePlaceholderAPI(@NotNull Player player) {
      if (Plugins.hasPlaceholderAPI()) {
         this.cacheOperator((str) -> {
            return PlaceholderAPI.setPlaceholders(player, str);
         });
      }

      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer replaceLoreExact(@NotNull String placeholder, @NotNull List<String> replacer) {
      return this.replace(placeholder, replacer);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer replaceLore(@NotNull String placeholder, @NotNull Supplier<List<String>> replacer) {
      return this.replace(placeholder, (List)replacer.get());
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer injectLore(@NotNull String placeholder, @NotNull List<String> replacer) {
      return this.replace(placeholder, replacer);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer injectPlaceholderAPI(@NotNull Player player) {
      return this.replacePlaceholderAPI(player);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemReplacer replaceLoreTrail(@NotNull String placeholder, @NotNull List<String> replacer) {
      if (this.getLore() == null) {
         return this;
      } else {
         List<String> loreReplaced = new ArrayList();
         Iterator var4 = this.packLore().iterator();

         while(var4.hasNext()) {
            String lineHas = (String)var4.next();
            if (lineHas.contains(placeholder)) {
               replacer.forEach((lineRep) -> {
                  loreReplaced.add(lineHas.replace(placeholder, lineRep));
               });
            } else {
               loreReplaced.add(lineHas);
            }
         }

         this.setLore((List)loreReplaced);
         return this;
      }
   }

   @NotNull
   public List<String> packLore() {
      return (List)(this.lore == null ? new ArrayList() : this.lore);
   }

   private void replaceLore(@NotNull UnaryOperator<String> operator) {
      List<String> replaced = new ArrayList();
      Iterator var3 = this.lore.iterator();

      while(var3.hasNext()) {
         String line = (String)var3.next();
         if (!line.isBlank()) {
            line = (String)operator.apply(line);
            if (!line.isBlank()) {
               replaced.addAll(Arrays.asList(line.split("\n")));
            }
         } else {
            replaced.add(line);
         }
      }

      this.setLore((List)replaced);
   }

   @NotNull
   public List<String> packTrimmedLore() {
      List<String> lore = this.packLore();
      if (this.isTrimLore()) {
         lore = Lists.stripEmpty(lore);
      }

      List<String> fixed = this.addEmptyLines(lore);
      return NightMessage.asLegacy(fixed);
   }

   @NotNull
   private List<String> addEmptyLines(@NotNull List<String> lore) {
      for(int index = 0; index < lore.size(); ++index) {
         String line = (String)lore.get(index);
         if (line.equalsIgnoreCase("%empty-if-above%")) {
            if (index != 0 && !this.isEmpty((String)lore.get(index - 1))) {
               lore.set(index, "");
            } else {
               lore.remove(index);
            }

            return this.addEmptyLines(lore);
         }

         if (line.equalsIgnoreCase("%empty-if-below%")) {
            if (index != lore.size() - 1 && !this.isEmpty((String)lore.get(index + 1))) {
               lore.set(index, "");
            } else {
               lore.remove(index);
            }

            return this.addEmptyLines(lore);
         }
      }

      return lore;
   }

   private boolean isEmpty(@NotNull String line) {
      return line.isBlank() || line.equalsIgnoreCase("%empty-if-above%") || line.equalsIgnoreCase("%empty-if-below%");
   }

   @Nullable
   public String getDisplayName() {
      return this.displayName;
   }

   @NotNull
   public ItemReplacer setDisplayName(@Nullable String displayName) {
      this.displayName = displayName;
      return this;
   }

   @Nullable
   public List<String> getLore() {
      return this.lore;
   }

   @NotNull
   public ItemReplacer setLore(@Nullable List<String> lore) {
      this.lore = lore;
      return this;
   }

   @NotNull
   public ItemReplacer setLore(@Nullable String lore) {
      this.lore = lore == null ? null : Lists.newList(lore.split("\n"));
      return this;
   }
}
