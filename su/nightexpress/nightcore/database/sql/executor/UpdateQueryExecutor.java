package su.nightexpress.nightcore.database.sql.executor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.database.AbstractConnector;
import su.nightexpress.nightcore.database.sql.SQLCondition;
import su.nightexpress.nightcore.database.sql.SQLExecutor;
import su.nightexpress.nightcore.database.sql.SQLQueries;
import su.nightexpress.nightcore.database.sql.SQLValue;

/** @deprecated */
@Deprecated
public final class UpdateQueryExecutor extends SQLExecutor<Void> {
   private final List<SQLValue> values = new ArrayList();
   private final List<SQLCondition> wheres = new ArrayList();

   private UpdateQueryExecutor(@NotNull String table) {
      super(table);
   }

   @NotNull
   public static UpdateQueryExecutor builder(@NotNull String table) {
      return new UpdateQueryExecutor(table);
   }

   @NotNull
   public UpdateQueryExecutor values(@NotNull SQLValue... values) {
      return this.values(Arrays.asList(values));
   }

   @NotNull
   public UpdateQueryExecutor values(@NotNull List<SQLValue> values) {
      this.values.clear();
      this.values.addAll(values);
      return this;
   }

   @NotNull
   public UpdateQueryExecutor where(@NotNull SQLCondition... wheres) {
      return this.where(Arrays.asList(wheres));
   }

   @NotNull
   public UpdateQueryExecutor where(@NotNull List<SQLCondition> wheres) {
      this.wheres.clear();
      this.wheres.addAll(wheres);
      return this;
   }

   @NotNull
   public Void execute(@NotNull AbstractConnector connector) {
      if (this.values.isEmpty()) {
         return null;
      } else {
         String values = (String)this.values.stream().map((value) -> {
            return value.getColumn().getNameEscaped() + " = ?";
         }).collect(Collectors.joining(","));
         String wheres = (String)this.wheres.stream().map((where) -> {
            String var10000 = where.getColumn().getNameEscaped();
            return var10000 + " " + where.getType().getOperator() + " ?";
         }).collect(Collectors.joining(" AND "));
         String var10000 = this.getTable();
         String sql = "UPDATE " + var10000 + " SET " + values + (wheres.isEmpty() ? "" : " WHERE " + wheres);
         List<String> values2 = this.values.stream().map(SQLValue::getValue).toList();
         List<String> whers2 = this.wheres.stream().map(SQLCondition::getValue).map(SQLValue::getValue).toList();
         SQLQueries.executeStatement(connector, sql, values2, whers2);
         return null;
      }
   }
}
