package su.nightexpress.nightcore.db.sql.query.type;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.db.sql.util.SQLUtils;

public abstract class AbstractQuery<T> {
   @NotNull
   public String createSQL(@NotNull String table) {
      return this.buildSQL(SQLUtils.escape(table));
   }

   public abstract boolean isEmpty();

   public abstract void onExecute(@NotNull PreparedStatement var1, @NotNull T var2) throws SQLException;

   @NotNull
   protected abstract String buildSQL(@NotNull String var1);
}
