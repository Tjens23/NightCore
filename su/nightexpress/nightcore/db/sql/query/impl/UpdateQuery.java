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
import su.nightexpress.nightcore.db.sql.query.type.ConditionalQuery;
import su.nightexpress.nightcore.db.sql.query.type.ValuedQuery;

public class UpdateQuery<T> extends ConditionalQuery<UpdateQuery<T>, T> implements ValuedQuery<UpdateQuery<T>, T> {
   private final List<QueryValue<T>> dataColumns = new ArrayList();

   protected UpdateQuery<T> getThis() {
      return this;
   }

   public boolean isEmpty() {
      return this.dataColumns.isEmpty();
   }

   public void onExecute(@NotNull PreparedStatement statement, @NotNull T entity) throws SQLException {
      int paramCount = 1;

      int index;
      for(index = 0; index < this.countDataColumns(); ++index) {
         statement.setString(paramCount++, this.getColumnValue(entity, index));
      }

      for(index = 0; index < this.countWhereColumns(); ++index) {
         statement.setString(paramCount++, this.getWhereValue(entity, index));
      }

   }

   @NotNull
   protected String buildSQL(@NotNull String table) {
      String columns = (String)this.dataColumns.stream().map(QueryValue::getSQLPart).collect(Collectors.joining(","));
      String wheres = this.buildWhereSQLPart();
      StringBuilder builder = new StringBuilder();
      builder.append("UPDATE ").append(table);
      builder.append(" SET ").append(columns);
      if (!wheres.isBlank()) {
         builder.append(" WHERE ").append(wheres);
      }

      return builder.toString();
   }

   @NotNull
   public UpdateQuery<T> setValue(@NotNull Column column, @NotNull Function<T, String> function) {
      this.dataColumns.add(new QueryValue(column.getNameEscaped() + " = ?", function));
      return this;
   }

   public int countDataColumns() {
      return this.dataColumns.size();
   }

   @NotNull
   public String getColumnValue(@NotNull T entity, int index) {
      return ((QueryValue)this.dataColumns.get(index)).getStatementPart(entity);
   }
}
