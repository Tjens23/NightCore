package su.nightexpress.nightcore.database.sql;

import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.db.sql.util.WhereOperator;

/** @deprecated */
@Deprecated
public class SQLUtils {
   @NotNull
   public static String escape(@NotNull String string) {
      if (string.isBlank()) {
         return string;
      } else {
         return string.charAt(0) == '`' ? string : "`" + string + "`";
      }
   }

   @NotNull
   public static String forWhere(@NotNull SQLColumn column, @NotNull WhereOperator operator) {
      String var10000 = column.getNameEscaped();
      return var10000 + " " + operator.getLiteral() + " ?";
   }

   @NotNull
   public static String forWhereLowercase(@NotNull SQLColumn column, @NotNull WhereOperator operator) {
      String var10000 = column.getNameLowercase();
      return var10000 + " " + operator.getLiteral() + " ?";
   }
}
