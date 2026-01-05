package su.nightexpress.nightcore.database.sql.query;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.database.sql.SQLCondition;
import su.nightexpress.nightcore.database.sql.SQLUtils;
import su.nightexpress.nightcore.database.sql.SQLValue;

/** @deprecated */
@Deprecated
public class UpdateQuery {
   private final List<UpdateEntity> entities;
   private final String table;
   private String sql;

   public UpdateQuery(@NotNull String table) {
      this.table = SQLUtils.escape(table);
      this.entities = new ArrayList();
   }

   public UpdateQuery append(@NotNull UpdateEntity entity) {
      String entitySQL = entity.createSQL(this.table);
      if (this.sql == null) {
         this.sql = entitySQL;
      } else if (!entitySQL.equalsIgnoreCase(this.sql)) {
         throw new IllegalStateException("Can not add SQLEntity with a different signature!");
      }

      this.entities.add(entity);
      return this;
   }

   @NotNull
   public static UpdateQuery create(@NotNull String table, @NotNull List<SQLValue> values) {
      return create(table, values, Collections.emptyList());
   }

   @NotNull
   public static UpdateQuery create(@NotNull String table, @NotNull List<SQLValue> values, @NotNull List<SQLCondition> conditions) {
      return create(table, UpdateEntity.create(values, conditions));
   }

   @NotNull
   public static UpdateQuery create(@NotNull String table, @NotNull UpdateEntity entity) {
      return (new UpdateQuery(table)).append(entity);
   }

   @NotNull
   public static UpdateQuery create(@NotNull String table, @NotNull Collection<UpdateEntity> entities) {
      UpdateQuery query = new UpdateQuery(table);
      Objects.requireNonNull(query);
      entities.forEach(query::append);
      return query;
   }

   public boolean isEmpty() {
      return this.sql == null || this.table.isBlank() || this.sql.isBlank() || this.entities.isEmpty();
   }

   @NotNull
   public String getSQL() {
      return this.sql;
   }

   @NotNull
   public List<UpdateEntity> getEntities() {
      return this.entities;
   }
}
