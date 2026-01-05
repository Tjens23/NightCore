package su.nightexpress.nightcore;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.command.CommandManager;
import su.nightexpress.nightcore.command.api.NightPluginCommand;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.config.PluginDetails;
import su.nightexpress.nightcore.language.LangManager;
import su.nightexpress.nightcore.menu.impl.AbstractMenu;
import su.nightexpress.nightcore.ui.menu.MenuRegistry;
import su.nightexpress.nightcore.util.FileUtil;
import su.nightexpress.nightcore.util.Plugins;
import su.nightexpress.nightcore.util.Reflex;
import su.nightexpress.nightcore.util.Version;
import su.nightexpress.nightcore.util.wrapper.UniPermission;

public abstract class NightPlugin extends JavaPlugin implements NightCorePlugin {
   public static final String CONFIG_FILE = "config.yml";
   public static final String ENGINE_FILE = "engine.yml";
   protected List<Runnable> postLoaders;
   protected LangManager langManager;
   protected CommandManager commandManager;
   protected FileConfig engineConf;
   protected FileConfig config;
   protected PluginDetails details;

   private boolean isCore() {
      return this instanceof NightCore;
   }

   public void onEnable() {
      Version.printCaution(this);
      if (Version.getCurrent().isDropped()) {
         this.getPluginManager().disablePlugin(this);
      } else {
         if (!this.isCore()) {
            Plugins.getCore().addChildren(this);
         }

         long loadTook = System.currentTimeMillis();
         this.loadManagers();
         this.info("Plugin loaded in " + (System.currentTimeMillis() - loadTook) + " ms!");
      }
   }

   public void onDisable() {
      this.unloadManagers();
   }

   public final void reload() {
      if (this.isCore()) {
         this.setupConfig();
         this.setupLanguage();
      } else {
         this.unloadManagers();
         this.loadManagers();
      }
   }

   @NotNull
   public final FileConfig getConfig() {
      return this.config;
   }

   @NotNull
   public FileConfig getEngineConfig() {
      return this.engineConf;
   }

   @NotNull
   public final FileConfig getLang() {
      return this.langManager.getConfig();
   }

   @NotNull
   public PluginDetails getDetails() {
      return this.details;
   }

   @NotNull
   protected abstract PluginDetails getDefaultDetails();

   public void registerPermissions(@NotNull Class<?> clazz) {
      Reflex.getFields(clazz, UniPermission.class).forEach((permission) -> {
         if (this.getPluginManager().getPermission(permission.getName()) == null) {
            this.getPluginManager().addPermission(permission);
         }

      });
   }

   protected void setupConfig() {
      this.engineConf = FileConfig.loadOrExtract(this, "engine.yml");
      this.config = FileConfig.loadOrExtract(this, "config.yml");
      if (this.config.contains("Plugin")) {
         PluginDetails details = PluginDetails.read(this, this.config, this.getDefaultDetails());
         details.write(this.engineConf, "");
         this.config.remove("Plugin");
      }

      this.details = PluginDetails.read(this, this.engineConf, this.getDefaultDetails());
      if (this.details.getConfigClass() != null) {
         this.config.initializeOptions(this.details.getConfigClass());
      }

   }

   protected void setupLanguage() {
      this.langManager = new LangManager(this);
      this.langManager.setup();
      if (this.details.getLangClass() != null) {
         this.langManager.loadEntries(this.details.getLangClass());
      }

   }

   protected void setupPermissions() {
      Class<?> clazz = this.details.getPermissionsClass();
      if (clazz != null) {
         this.registerPermissions(clazz);
      }
   }

   protected void setupCommands() {
      this.commandManager = new CommandManager(this);
      this.commandManager.setup();
   }

   protected void loadManagers() {
      this.postLoaders = new ArrayList();
      this.setupConfig();
      this.setupLanguage();
      this.setupPermissions();
      this.setupCommands();
      this.enable();
      this.postLoad();
      this.config.saveChanges();
      this.getLang().saveChanges();
      this.engineConf.saveChanges();
   }

   protected void unloadManagers() {
      this.getScheduler().cancelTasks(this);
      this.disable();
      AbstractMenu.clearAll(this);
      MenuRegistry.closeAll();
      HandlerList.unregisterAll(this);
      this.commandManager.shutdown();
      this.langManager.shutdown();
      this.details = null;
   }

   protected void postLoad() {
      this.postLoaders.forEach(Runnable::run);
      this.postLoaders.clear();
      this.postLoaders = null;
   }

   public void onPostLoad(@NotNull Runnable runnable) {
      if (this.postLoaders == null) {
         throw new IllegalStateException("Can't inject post loading code during runtime.");
      } else {
         this.postLoaders.add(runnable);
      }
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public final NightPluginCommand getBaseCommand() {
      return this.getCommandManager().getMainCommand();
   }

   @NotNull
   public final LangManager getLangManager() {
      return this.langManager;
   }

   @NotNull
   public final CommandManager getCommandManager() {
      return this.commandManager;
   }

   public void extractResources(@NotNull String jarPath) {
      String var10002 = String.valueOf(this.getDataFolder());
      this.extractResources(jarPath, var10002 + jarPath);
   }

   public void extractResources(@NotNull String jarPath, @NotNull String targetPath) {
      File destination = new File(targetPath);
      if (!destination.exists()) {
         if (jarPath.startsWith("/")) {
            jarPath = jarPath.substring(1);
         }

         if (jarPath.endsWith("/")) {
            jarPath = jarPath.substring(0, jarPath.length() - 1);
         }

         FileUtil.extractResources(this.getFile(), jarPath, destination);
      }
   }
}
