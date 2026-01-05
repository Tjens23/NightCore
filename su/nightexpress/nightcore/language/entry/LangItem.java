package su.nightexpress.nightcore.language.entry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.util.ItemUtil;
import su.nightexpress.nightcore.util.bukkit.NightItem;
import su.nightexpress.nightcore.util.text.NightMessage;
import su.nightexpress.nightcore.util.text.TextRoot;
import su.nightexpress.nightcore.util.text.tag.Tags;
import su.nightexpress.nightcore.util.text.tag.impl.ColorTag;

/** @deprecated */
@Deprecated
public class LangItem extends LangEntry {
   private final List<String> defaultLore;
   private String localizedName;
   private List<String> localizedLore;
   private TextRoot wrappedName;
   private List<TextRoot> wrappedLore;
   public static final String CLICK = "Click";
   public static final String LMB = "Left-Click";
   public static final String RMB = "Right-Click";
   public static final String DROP_KEY = "[Q / Drop] Key";
   public static final String SWAP_KEY = "[F / Swap] Key";
   public static final String SHIFT_LMB = "Shift-Left";
   public static final String SHIFT_RMB = "Shift-Right";
   public static final String DRAG_DROP = "Drag & Drop";

   public LangItem(@NotNull String key, @NotNull String defaultName, @NotNull List<String> defaultLore) {
      super(key, defaultName);
      this.defaultLore = defaultLore;
   }

   @NotNull
   public static LangItem of(@NotNull String key, @NotNull String name, @NotNull String... lore) {
      return new LangItem(key, name, Arrays.asList(lore));
   }

   public void write(@NotNull FileConfig config) {
      config.set(this.path + ".Name", this.defaultText);
      config.set(this.path + ".Lore", this.defaultLore);
   }

   public void load(@NotNull NightCorePlugin plugin) {
      FileConfig config = plugin.getLang();
      if (!config.contains(this.path)) {
         this.write(config);
      }

      this.setLocalizedName(config.getString(this.path + ".Name", this.defaultText));
      this.setLocalizedLore(config.getStringList(this.path + ".Lore"));
   }

   public void apply(@NotNull ItemStack item) {
      ItemUtil.editMeta(item, (meta) -> {
         meta.setDisplayName(this.wrappedName.toLegacy());
         meta.setLore(this.wrappedLore.stream().map(TextRoot::toLegacy).toList());
      });
   }

   /** @deprecated */
   @Deprecated
   public void apply(@NotNull NightItem item) {
      item.setDisplayName(this.localizedName);
      item.setLore(this.localizedLore);
   }

   @NotNull
   public String getDefaultName() {
      return this.defaultText;
   }

   @NotNull
   public List<String> getDefaultLore() {
      return this.defaultLore;
   }

   @NotNull
   public String getLocalizedName() {
      return this.localizedName;
   }

   public void setLocalizedName(@NotNull String localizedName) {
      this.localizedName = localizedName;
      this.wrappedName = NightMessage.create(localizedName);
   }

   @NotNull
   public List<String> getLocalizedLore() {
      return this.localizedLore;
   }

   public void setLocalizedLore(@NotNull List<String> localizedLore) {
      this.localizedLore = localizedLore;
      this.wrappedLore = new ArrayList();
      localizedLore.forEach((line) -> {
         this.wrappedLore.add(NightMessage.create(line));
      });
   }

   @NotNull
   public TextRoot getWrappedName() {
      return this.wrappedName;
   }

   @NotNull
   public List<TextRoot> getWrappedLore() {
      return this.wrappedLore;
   }

   @NotNull
   public static LangItem.Builder builder(@NotNull String key) {
      return new LangItem.Builder(key);
   }

   public static final class Builder {
      private final String key;
      private String name;
      private final List<String> lore;

      public Builder(@NotNull String key) {
         this.key = key;
         this.name = "";
         this.lore = new ArrayList();
      }

      @NotNull
      public LangItem build() {
         return new LangItem(this.key, this.name, this.lore);
      }

      @NotNull
      public LangItem.Builder name(@NotNull String name) {
         this.name = Tags.LIGHT_YELLOW.enclose(Tags.BOLD.enclose(name));
         return this;
      }

      @NotNull
      public LangItem.Builder text(@NotNull String... text) {
         String[] var2 = text;
         int var3 = text.length;

         for(int var4 = 0; var4 < var3; ++var4) {
            String str = var2[var4];
            this.addLore(Tags.LIGHT_GRAY.enclose(str));
         }

         return this;
      }

      @NotNull
      public LangItem.Builder textRaw(@NotNull String... text) {
         return this.addLore(text);
      }

      @NotNull
      public LangItem.Builder currentHeader() {
         return this.addLore(Tags.LIGHT_YELLOW.enclose(Tags.BOLD.enclose("Current:")));
      }

      @NotNull
      public LangItem.Builder current(@NotNull String type, @NotNull String value) {
         String[] var10001 = new String[1];
         ColorTag var10004 = Tags.LIGHT_YELLOW;
         String var10005 = Tags.LIGHT_GRAY.enclose(type + ": ");
         var10001[0] = var10004.enclose("● " + var10005 + value);
         return this.addLore(var10001);
      }

      @NotNull
      public LangItem.Builder current(@NotNull String value) {
         return this.addLore(Tags.LIGHT_YELLOW.enclose("● " + Tags.LIGHT_GRAY.enclose(value)));
      }

      @NotNull
      public LangItem.Builder click(@NotNull String action) {
         return this.click("Click", action);
      }

      @NotNull
      public LangItem.Builder leftClick(@NotNull String action) {
         return this.click("Left-Click", action);
      }

      @NotNull
      public LangItem.Builder rightClick(@NotNull String action) {
         return this.click("Right-Click", action);
      }

      @NotNull
      public LangItem.Builder shiftLeft(@NotNull String action) {
         return this.click("Shift-Left", action);
      }

      @NotNull
      public LangItem.Builder shiftRight(@NotNull String action) {
         return this.click("Shift-Right", action);
      }

      @NotNull
      public LangItem.Builder dropKey(@NotNull String action) {
         return this.click("[Q / Drop] Key", action);
      }

      @NotNull
      public LangItem.Builder swapKey(@NotNull String action) {
         return this.click("[F / Swap] Key", action);
      }

      @NotNull
      public LangItem.Builder dragAndDrop(@NotNull String action) {
         return this.click("Drag & Drop", action);
      }

      @NotNull
      public LangItem.Builder click(@NotNull String click, @NotNull String action) {
         String[] var10001 = new String[1];
         String var10004 = Tags.LIGHT_YELLOW.enclose("[▶]");
         var10001[0] = var10004 + " " + Tags.LIGHT_GRAY.enclose(click + " to " + Tags.LIGHT_YELLOW.enclose(action) + ".");
         return this.addLore(var10001);
      }

      @NotNull
      public LangItem.Builder emptyLine() {
         return this.addLore("");
      }

      @NotNull
      private LangItem.Builder addLore(@NotNull String... text) {
         Collections.addAll(this.lore, text);
         return this;
      }
   }
}
