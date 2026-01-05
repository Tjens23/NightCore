package su.nightexpress.nightcore.db.sql.util;

import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.db.sql.column.Column;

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
   public static String forWhere(@NotNull Column column, @NotNull WhereOperator operator) {
      String var10000 = column.getNameEscaped();
      return var10000 + " " + operator.getLiteral() + " ?";
   }

   @NotNull
   public static String forWhereLowercase(@NotNull Column column, @NotNull WhereOperator operator) {
      String var10000 = column.getNameLowercase();
      return var10000 + " " + operator.getLiteral() + " ?";
   }
}
