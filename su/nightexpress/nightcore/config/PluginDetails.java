package su.nightexpress.nightcore.config;

import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightDataPlugin;
import su.nightexpress.nightcore.NightPlugin;
import su.nightexpress.nightcore.database.DatabaseConfig;
import su.nightexpress.nightcore.util.text.tag.Tags;

public class PluginDetails implements Writeable {
   private final String name;
   private final String prefix;
   private final String[] commandAliases;
   private final String language;
   /** @deprecated */
   @Deprecated
   private DatabaseConfig databaseConfig;
   private Class<?> configClass;
   private Class<?> langClass;
   private Class<?> permissionsClass;

   public PluginDetails(@NotNull String name, @NotNull String prefix, @NotNull String[] commandAliases, @NotNull String language) {
      this.name = name;
      this.prefix = prefix;
      this.commandAliases = commandAliases;
      this.language = language.toLowerCase();
   }

   @NotNull
   public static PluginDetails create(@NotNull String name, @NotNull String[] commandAliases) {
      String var10000 = Tags.LIGHT_YELLOW.enclose(Tags.BOLD.enclose(name));
      String prefix = var10000 + Tags.DARK_GRAY.enclose(" » ") + Tags.GRAY.getBracketsName();
      String language = Locale.getDefault().getLanguage();
      return new PluginDetails(name, prefix, commandAliases, language);
   }

   @NotNull
   public static PluginDetails read(@NotNull NightPlugin plugin, @NotNull FileConfig config, @NotNull PluginDetails defaults) {
      String pluginName = (String)ConfigValue.create("Plugin.Name", defaults.getName(), "Localized plugin name. It's used in messages and with internal placeholders.").read(config);
      String pluginPrefix = (String)ConfigValue.create("Plugin.Prefix", defaults.getPrefix(), "Plugin prefix. Used in messages.").read(config);
      String[] commandAliases = (String[])ConfigValue.create("Plugin.Command_Aliases", defaults.getCommandAliases(), "Command names that will be registered as main plugin commands.", "Do not leave this empty. Split multiple names with a comma.").read(config);
      String languageCode = (String)ConfigValue.create("Plugin.Language", defaults.getLanguage(), "Sets the plugin language.", "Basically it tells the plugin to use certain messages config from the '/lang/' sub-folder.", "If specified language is not available, default one (English) will be used instead.", "[Default is System Locale]").read(config);
      DatabaseConfig dataConfig = null;
      if (plugin instanceof NightDataPlugin) {
         plugin.info("Read database configuration...");
         dataConfig = DatabaseConfig.read(plugin);
      }

      return (new PluginDetails(pluginName, pluginPrefix, commandAliases, languageCode)).setDatabaseConfig(dataConfig).setConfigClass(defaults.getConfigClass()).setLangClass(defaults.getLangClass()).setPermissionsClass(defaults.getPermissionsClass());
   }

   public void write(@NotNull FileConfig config, @NotNull String path) {
      config.set(path + ".Plugin.Name", this.name);
      config.set(path + ".Plugin.Prefix", this.prefix);
      config.setStringArray(path + ".Plugin.Command_Aliases", this.commandAliases);
      config.set(path + ".Plugin.Language", this.language);
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   @NotNull
   public String getPrefix() {
      return this.prefix;
   }

   @NotNull
   public String[] getCommandAliases() {
      return this.commandAliases;
   }

   @NotNull
   public String getLanguage() {
      return this.language;
   }

   /** @deprecated */
   @Deprecated
   @Nullable
   public DatabaseConfig getDatabaseConfig() {
      return this.databaseConfig;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public PluginDetails setDatabaseConfig(@Nullable DatabaseConfig databaseConfig) {
      this.databaseConfig = databaseConfig;
      return this;
   }

   @Nullable
   public Class<?> getConfigClass() {
      return this.configClass;
   }

   public PluginDetails setConfigClass(@Nullable Class<?> configClass) {
      this.configClass = configClass;
      return this;
   }

   @Nullable
   public Class<?> getLangClass() {
      return this.langClass;
   }

   public PluginDetails setLangClass(@Nullable Class<?> langClass) {
      this.langClass = langClass;
      return this;
   }

   @Nullable
   public Class<?> getPermissionsClass() {
      return this.permissionsClass;
   }

   public PluginDetails setPermissionsClass(@Nullable Class<?> permissionsClass) {
      this.permissionsClass = permissionsClass;
      return this;
   }
}
