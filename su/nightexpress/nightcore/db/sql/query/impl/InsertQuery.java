package su.nightexpress.nightcore.db.sql.query.impl;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.db.sql.column.Column;
import su.nightexpress.nightcore.db.sql.query.QueryValue;
import su.nightexpress.nightcore.db.sql.query.type.AbstractQuery;
import su.nightexpress.nightcore.db.sql.query.type.ValuedQuery;

public class InsertQuery<T> extends AbstractQuery<T> implements ValuedQuery<InsertQuery<T>, T> {
   private final List<QueryValue<T>> columns = new ArrayList();

   public boolean isEmpty() {
      return this.columns.isEmpty();
   }

   public void onExecute(@NotNull PreparedStatement statement, @NotNull T entity) throws SQLException {
      int paramCount = 1;

      for(int index = 0; index < this.countValues(); ++index) {
         statement.setString(paramCount++, this.getValue(entity, index));
      }

   }

   @NotNull
   protected String buildSQL(@NotNull String table) {
      String columns = (String)this.columns.stream().map(QueryValue::getSQLPart).collect(Collectors.joining(","));
      String values = (String)this.columns.stream().map((value) -> {
         return "?";
      }).collect(Collectors.joining(","));
      return "INSERT INTO " + table + " (" + columns + ") VALUES(" + values + ")";
   }

   @NotNull
   public InsertQuery<T> setValue(@NotNull Column column, @NotNull Function<T, String> function) {
      this.columns.add(new QueryValue(column.getNameEscaped(), function));
      return this;
   }

   public int countValues() {
      return this.columns.size();
   }

   @NotNull
   public String getValue(@NotNull T entity, int index) {
      return ((QueryValue)this.columns.get(index)).getStatementPart(entity);
   }
}
