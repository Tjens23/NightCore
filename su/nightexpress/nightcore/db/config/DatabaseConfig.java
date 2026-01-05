package su.nightexpress.nightcore.db.config;

import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightPlugin;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.config.Writeable;
import su.nightexpress.nightcore.util.StringUtil;

public class DatabaseConfig implements Writeable {
   public static final String DEF_FILE_NAME = "data.db";
   public static final String DEF_PATH = "Database.";
   private final int syncInterval;
   private final DatabaseType databaseType;
   private final String tablePrefix;
   private final boolean purgeEnabled;
   private final int purgePeriod;
   private final String username;
   private final String password;
   private final String host;
   private final String database;
   private final String urlOptions;
   private final String filename;

   public DatabaseConfig(int syncInterval, @NotNull DatabaseType databaseType, @NotNull String tablePrefix, boolean purgeEnabled, int purgePeriod, @NotNull String username, @NotNull String password, @NotNull String host, @NotNull String database, @NotNull String urlOptions, @NotNull String filename) {
      this.syncInterval = syncInterval;
      this.databaseType = databaseType;
      this.tablePrefix = tablePrefix;
      this.purgeEnabled = purgeEnabled;
      this.purgePeriod = purgePeriod;
      this.username = username;
      this.password = password;
      this.host = host;
      this.database = database;
      this.urlOptions = urlOptions;
      this.filename = filename;
   }

   @NotNull
   public static DatabaseConfig read(@NotNull NightPlugin plugin) {
      String defPrefix = StringUtil.lowerCaseUnderscore(plugin.getName());
      FileConfig config = plugin.getConfig();
      FileConfig engineConf = plugin.getEngineConfig();
      if (config.contains("Database.")) {
         DatabaseConfig old = read(config, defPrefix);
         old.write(engineConf, "Database.");
         if (!config.contains("Database.UserData")) {
            config.remove("Database.");
         }
      }

      return read(engineConf, defPrefix);
   }

   @NotNull
   public static DatabaseConfig read(@NotNull FileConfig config, @NotNull String defaultPrefix) {
      return read(config, "Database.", defaultPrefix, "data.db");
   }

   @NotNull
   public static DatabaseConfig read(@NotNull FileConfig config, @NotNull String path, @NotNull String defaultPrefix, @NotNull String defFileName) {
      String var10000 = path + ".Type";
      DatabaseType var10002 = DatabaseType.SQLITE;
      String[] var10003 = new String[]{"Sets database type.", null};
      Stream var10007 = Stream.of(DatabaseType.values());
      var10003[1] = "Available values: " + String.join(",", var10007.map(Enum::name).toList());
      DatabaseType databaseType = (DatabaseType)ConfigValue.create(var10000, (Class)DatabaseType.class, (Enum)var10002, var10003).read(config);
      int syncInterval = (Integer)ConfigValue.create(path + ".Sync_Interval", -1, "Sets how often (in seconds) plugin data will be fetched and loaded from the remote database.", "Useless for " + DatabaseType.SQLITE.name() + ".", "Set to '-1' to disable.").read(config);
      String tablePrefix = (String)ConfigValue.create(path + ".Table_Prefix", defaultPrefix, "Custom prefix for plugin tables in database.").read(config);
      String mysqlUser = (String)ConfigValue.create(path + ".MySQL.Username", "root", "Database user name.").read(config);
      String mysqlPassword = (String)ConfigValue.create(path + ".MySQL.Password", "root", "Database password.").read(config);
      String mysqlHost = (String)ConfigValue.create(path + ".MySQL.Host", "localhost:3306", "Database host. Example: localhost:3306, 127.0.0.1:3306").read(config);
      String mysqlBase = (String)ConfigValue.create(path + ".MySQL.Database", "minecraft", "Name of the MySQL database where plugin will create tables.").read(config);
      String urlOptions = (String)ConfigValue.create(path + ".MySQL.Options", "?allowPublicKeyRetrieval=true&useSSL=false", "Connection options. Do not touch unless you know what you're doing.").read(config);
      String sqliteFilename = (String)ConfigValue.create(path + ".SQLite.FileName", defFileName, "File name for the SQLite database file.", "Actually it's a path to the file, so you can use directories here.").read(config);
      boolean purgeEnabled = (Boolean)ConfigValue.create(path + ".Purge.Enabled", false, "Enables the purge feature.", "Purge will remove all records from the plugin tables that are 'old' enough.").read(config);
      int purgePeriod = (Integer)ConfigValue.create(path + ".Purge.For_Period", 60, "Sets maximal 'age' for the database records before they will be purged.", "This option may have different behavior depends on the plugin.", "By default it's days of inactivity for the plugin users.").read(config);
      return new DatabaseConfig(syncInterval, databaseType, tablePrefix, purgeEnabled, purgePeriod, mysqlUser, mysqlPassword, mysqlHost, mysqlBase, urlOptions, sqliteFilename);
   }

   public void write(@NotNull FileConfig config, @NotNull String path) {
      config.set(path + ".Type", this.databaseType.name());
      config.set(path + ".Sync_Interval", this.syncInterval);
      config.set(path + ".Table_Prefix", this.tablePrefix);
      config.set(path + ".MySQL.Username", this.username);
      config.set(path + ".MySQL.Password", this.password);
      config.set(path + ".MySQL.Host", this.host);
      config.set(path + ".MySQL.Database", this.database);
      config.set(path + ".MySQL.Options", this.urlOptions);
      config.set(path + ".SQLite.FileName", this.filename);
      config.set(path + ".Purge.Enabled", this.purgeEnabled);
      config.set(path + ".Purge.For_Period", this.purgePeriod);
   }

   @NotNull
   public DatabaseType getStorageType() {
      return this.databaseType;
   }

   @NotNull
   public String getTablePrefix() {
      return this.tablePrefix;
   }

   public int getSyncInterval() {
      return this.syncInterval;
   }

   public boolean isPurgeEnabled() {
      return this.purgeEnabled;
   }

   public int getPurgePeriod() {
      return this.purgePeriod;
   }

   @NotNull
   public String getUsername() {
      return this.username;
   }

   @NotNull
   public String getPassword() {
      return this.password;
   }

   @NotNull
   public String getHost() {
      return this.host;
   }

   @NotNull
   public String getDatabase() {
      return this.database;
   }

   @NotNull
   public String getUrlOptions() {
      return this.urlOptions;
   }

   @NotNull
   public String getFilename() {
      return this.filename;
   }
}
