package su.nightexpress.nightcore.database.sql.executor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.database.AbstractConnector;
import su.nightexpress.nightcore.database.DatabaseType;
import su.nightexpress.nightcore.database.sql.SQLColumn;
import su.nightexpress.nightcore.database.sql.SQLExecutor;
import su.nightexpress.nightcore.database.sql.SQLQueries;
import su.nightexpress.nightcore.database.sql.column.ColumnFormer;

/** @deprecated */
@Deprecated
public final class CreateTableExecutor extends SQLExecutor<Void> {
   private final DatabaseType databaseType;
   private final List<SQLColumn> columns;

   private CreateTableExecutor(@NotNull String table, @NotNull DatabaseType databaseType) {
      super(table);
      this.databaseType = databaseType;
      this.columns = new ArrayList();
   }

   @NotNull
   public static CreateTableExecutor builder(@NotNull String table, @NotNull DatabaseType databaseType) {
      return new CreateTableExecutor(table, databaseType);
   }

   @NotNull
   public CreateTableExecutor columns(@NotNull SQLColumn... columns) {
      return this.columns(Arrays.asList(columns));
   }

   @NotNull
   public CreateTableExecutor columns(@NotNull List<SQLColumn> columns) {
      this.columns.clear();
      this.columns.addAll(columns);
      return this;
   }

   @NotNull
   public Void execute(@NotNull AbstractConnector connector) {
      if (this.columns.isEmpty()) {
         return null;
      } else {
         String id = "`id` " + ColumnFormer.INTEGER.build(this.databaseType, 11);
         if (this.databaseType == DatabaseType.SQLITE) {
            id = id + " PRIMARY KEY AUTOINCREMENT";
         } else {
            id = id + " PRIMARY KEY AUTO_INCREMENT";
         }

         String columns = id + "," + (String)this.columns.stream().map((column) -> {
            String var10000 = column.getNameEscaped();
            return var10000 + " " + column.formatType(this.databaseType);
         }).collect(Collectors.joining(", "));
         String var10000 = this.getTable();
         String sql = "CREATE TABLE IF NOT EXISTS " + var10000 + "(" + columns + ");";
         SQLQueries.executeStatement(connector, sql);
         return null;
      }
   }
}
