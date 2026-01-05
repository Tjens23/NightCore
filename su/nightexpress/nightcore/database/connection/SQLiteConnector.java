package su.nightexpress.nightcore.database.connection;

import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.database.AbstractConnector;
import su.nightexpress.nightcore.database.DatabaseConfig;

/** @deprecated */
@Deprecated
public class SQLiteConnector extends AbstractConnector {
   public SQLiteConnector(@NotNull NightCorePlugin plugin, @NotNull DatabaseConfig config) {
      super(plugin, config);
   }

   protected String getURL(@NotNull DatabaseConfig config) {
      String var10000 = this.plugin.getDataFolder().getAbsolutePath();
      String filePath = var10000 + "/" + config.getFilename();
      return "jdbc:sqlite:" + filePath;
   }

   protected void setupConfig(@NotNull DatabaseConfig config) {
      this.config.setMaximumPoolSize(1);
   }
}
