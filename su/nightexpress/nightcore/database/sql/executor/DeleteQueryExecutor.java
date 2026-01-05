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
public final class DeleteQueryExecutor extends SQLExecutor<Void> {
   private final List<SQLCondition> wheres = new ArrayList();

   private DeleteQueryExecutor(@NotNull String table) {
      super(table);
   }

   @NotNull
   public static DeleteQueryExecutor builder(@NotNull String table) {
      return new DeleteQueryExecutor(table);
   }

   @NotNull
   public DeleteQueryExecutor where(@NotNull SQLCondition... wheres) {
      return this.where(Arrays.asList(wheres));
   }

   @NotNull
   public DeleteQueryExecutor where(@NotNull List<SQLCondition> wheres) {
      this.wheres.clear();
      this.wheres.addAll(wheres);
      return this;
   }

   @NotNull
   public Void execute(@NotNull AbstractConnector connector) {
      String whereCols = (String)this.wheres.stream().map((where) -> {
         String var10000 = where.getValue().getColumn().getNameEscaped();
         return var10000 + " " + where.getType().getOperator() + " ?";
      }).collect(Collectors.joining(" AND "));
      String var10000 = this.getTable();
      String sql = "DELETE FROM " + var10000 + (whereCols.isEmpty() ? "" : " WHERE " + whereCols);
      List<String> whereVals = this.wheres.stream().map(SQLCondition::getValue).map(SQLValue::getValue).toList();
      SQLQueries.executeStatement(connector, sql, whereVals);
      return null;
   }
}
