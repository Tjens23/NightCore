package su.nightexpress.nightcore.db.sql.query.impl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.db.sql.column.Column;
import su.nightexpress.nightcore.db.sql.query.QueryValue;
import su.nightexpress.nightcore.db.sql.query.type.ConditionalQuery;
import su.nightexpress.nightcore.db.sql.util.WhereOperator;

public class SelectQuery<T> extends ConditionalQuery<SelectQuery<T>, ArrayList<T>> {
   private final List<String> columns = new ArrayList();
   private final Function<ResultSet, T> dataFunction;
   private int amount;

   public SelectQuery(@NotNull Function<ResultSet, T> dataFunction) {
      this.dataFunction = dataFunction;
      this.amount = -1;
   }

   protected SelectQuery<T> getThis() {
      return this;
   }

   public boolean isEmpty() {
      return this.columns.isEmpty();
   }

   @NotNull
   protected String buildSQL(@NotNull String table) {
      String columns = String.join(",", this.columns);
      String wheres = this.buildWhereSQLPart();
      return "SELECT " + columns + " FROM " + table + (wheres.isEmpty() ? "" : " WHERE " + wheres);
   }

   public void onExecute(@NotNull PreparedStatement statement, @NotNull ArrayList<T> list) throws SQLException {
      int paramCount = 1;

      for(int index = 0; index < this.countWhereColumns(); ++index) {
         statement.setString(paramCount++, this.getWhereValue(index));
      }

      ResultSet resultSet = statement.executeQuery();

      while(resultSet.next() && (this.amount < 0 || list.size() < this.amount)) {
         T object = this.dataFunction.apply(resultSet);
         if (object != null) {
            list.add(object);
         }
      }

      resultSet.close();
   }

   @NotNull
   public SelectQuery<T> limit(int amount) {
      this.amount = Math.abs(amount);
      return this;
   }

   @NotNull
   public SelectQuery<T> all() {
      this.columns.clear();
      this.columns.add("*");
      return this;
   }

   @NotNull
   public SelectQuery<T> column(@NotNull Column column) {
      this.columns.add(column.getNameEscaped());
      return this;
   }

   @NotNull
   public SelectQuery<T> where(@NotNull Column column, @NotNull WhereOperator operator, @NotNull String value) {
      return (SelectQuery)super.where(column, operator, (obj) -> {
         return value;
      });
   }

   @NotNull
   public SelectQuery<T> whereIgnoreCase(@NotNull Column column, @NotNull WhereOperator operator, @NotNull String value) {
      return (SelectQuery)super.whereIgnoreCase(column, operator, (obj) -> {
         return value;
      });
   }

   @NotNull
   public String getWhereValue(int index) {
      return ((QueryValue)this.whereColumns.get(index)).getStatementPart((Object)null);
   }
}
