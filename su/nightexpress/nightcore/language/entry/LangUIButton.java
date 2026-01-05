package su.nightexpress.nightcore.language.entry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.ui.menu.click.ClickKey;
import su.nightexpress.nightcore.util.StringUtil;

public class LangUIButton implements LangElement {
   private final String path;
   private final LangUIButton.Details defaults;
   private LangUIButton.Details details;

   protected LangUIButton(@NotNull String path, @NotNull LangUIButton.Details defaults) {
      this.path = path;
      this.defaults = defaults;
   }

   @NotNull
   public static LangUIButton.Builder builder(@NotNull String path, @NotNull String name) {
      return new LangUIButton.Builder(path, name);
   }

   public void write(@NotNull FileConfig config) {
      config.set(this.path + ".Name", this.defaults.name);
      config.set(this.path + ".Description", this.defaults.description);
      config.remove(this.path + ".CurrentInfo");
      this.defaults.currentInfo.forEach((name, value) -> {
         config.set(this.path + ".CurrentInfo." + name, value);
      });
      config.remove(this.path + ".ClickActions");
      this.defaults.clickActions.forEach((key, action) -> {
         config.set(this.path + ".ClickActions." + key.name(), action);
      });
   }

   public void load(@NotNull NightCorePlugin plugin) {
      FileConfig config = plugin.getLang();
      if (!config.contains(this.path) || !config.contains(this.path + ".ClickActions")) {
         this.write(config);
      }

      String name = (String)ConfigValue.create(this.path + ".Name", this.defaults.name).read(config);
      List<String> description = (List)ConfigValue.create(this.path + ".Description", this.defaults.description).read(config);
      Map<String, String> currentInfo = new LinkedHashMap();
      config.getSection(this.path + ".CurrentInfo").forEach((sId) -> {
         String value = config.getString(this.path + ".CurrentInfo." + sId);
         if (value != null) {
            currentInfo.put(sId, value);
         }
      });
      Map<ClickKey, String> clickActions = new LinkedHashMap();
      config.getSection(this.path + ".ClickActions").forEach((sId) -> {
         ClickKey key = (ClickKey)StringUtil.getEnum(sId, ClickKey.class).orElse((Object)null);
         if (key != null) {
            String action = config.getString(this.path + ".ClickActions." + sId);
            if (action != null) {
               clickActions.put(key, action);
            }
         }
      });
      this.details = new LangUIButton.Details(name, description, currentInfo, clickActions);
   }

   @NotNull
   public String getName() {
      return this.details.name;
   }

   @NotNull
   public List<String> getDescription() {
      return this.details.description;
   }

   @NotNull
   public Map<String, String> getCurrentInfo() {
      return this.details.currentInfo;
   }

   @NotNull
   public Map<ClickKey, String> getClickActions() {
      return this.details.clickActions;
   }

   protected static record Details(String name, List<String> description, Map<String, String> currentInfo, Map<ClickKey, String> clickActions) {
      protected Details(String name, List<String> description, Map<String, String> currentInfo, Map<ClickKey, String> clickActions) {
         this.name = name;
         this.description = description;
         this.currentInfo = currentInfo;
         this.clickActions = clickActions;
      }

      public String name() {
         return this.name;
      }

      public List<String> description() {
         return this.description;
      }

      public Map<String, String> currentInfo() {
         return this.currentInfo;
      }

      public Map<ClickKey, String> clickActions() {
         return this.clickActions;
      }
   }

   public static final class Builder {
      private final String path;
      private final List<String> description;
      private final Map<String, String> currentInfo;
      private final Map<ClickKey, String> clickActions;
      private String name;

      public Builder(@NotNull String path, @NotNull String name) {
         this.path = path;
         this.name = name;
         this.description = new ArrayList();
         this.currentInfo = new LinkedHashMap();
         this.clickActions = new LinkedHashMap();
      }

      @NotNull
      public LangUIButton build() {
         return new LangUIButton(this.path, new LangUIButton.Details(this.name, new ArrayList(this.description), this.currentInfo, new HashMap(this.clickActions)));
      }

      @NotNull
      public LangUIButton.Builder name(@NotNull String name) {
         this.name = name;
         return this;
      }

      @NotNull
      public LangUIButton.Builder description(@NotNull String... text) {
         this.description.addAll(Arrays.asList(text));
         return this;
      }

      @NotNull
      public LangUIButton.Builder current(@NotNull String value) {
         return this.current(CoreLang.EDITOR_BUTTON_CURRENT_DEFAULT_NAME.getString(), value);
      }

      @NotNull
      public LangUIButton.Builder current(@NotNull String name, @NotNull String value) {
         this.currentInfo.put(name, value);
         return this;
      }

      @NotNull
      public LangUIButton.Builder click(@NotNull String action) {
         return this.leftClick(action);
      }

      @NotNull
      public LangUIButton.Builder leftClick(@NotNull String action) {
         return this.click(ClickKey.LEFT, action);
      }

      @NotNull
      public LangUIButton.Builder rightClick(@NotNull String action) {
         return this.click(ClickKey.RIGHT, action);
      }

      @NotNull
      public LangUIButton.Builder shiftLeft(@NotNull String action) {
         return this.click(ClickKey.SHIFT_LEFT, action);
      }

      @NotNull
      public LangUIButton.Builder shiftRight(@NotNull String action) {
         return this.click(ClickKey.SHIFT_RIGHT, action);
      }

      @NotNull
      public LangUIButton.Builder dropKey(@NotNull String action) {
         return this.click(ClickKey.DROP_KEY, action);
      }

      @NotNull
      public LangUIButton.Builder swapKey(@NotNull String action) {
         return this.click(ClickKey.SWAP_KEY, action);
      }

      @NotNull
      public LangUIButton.Builder dragAndDrop(@NotNull String action) {
         return this.click(ClickKey.DRAG_N_DROP, action);
      }

      @NotNull
      public LangUIButton.Builder click(@NotNull ClickKey click, @NotNull String action) {
         this.clickActions.put(click, action);
         return this;
      }
   }
}
