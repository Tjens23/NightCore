package su.nightexpress.nightcore.db.sql.util;

import org.jetbrains.annotations.NotNull;

public enum WhereOperator {
   GREATER(">"),
   GREATER_OR_EQUAL(">="),
   SMALLER("<"),
   SMALLER_OR_EQUAL("<="),
   EQUAL("="),
   NOT_EQUAL("!=");

   private final String literal;

   private WhereOperator(@NotNull String param3) {
      this.literal = literal;
   }

   @NotNull
   public String getLiteral() {
      return this.literal;
   }

   // $FF: synthetic method
   private static WhereOperator[] $values() {
      return new WhereOperator[]{GREATER, GREATER_OR_EQUAL, SMALLER, SMALLER_OR_EQUAL, EQUAL, NOT_EQUAL};
   }
}
