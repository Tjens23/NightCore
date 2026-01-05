package su.nightexpress.nightcore.database.sql;

import org.jetbrains.annotations.NotNull;

/** @deprecated */
@Deprecated
public class SQLCondition {
   private final SQLValue value;
   private final SQLCondition.Type type;

   public SQLCondition(@NotNull SQLValue value, @NotNull SQLCondition.Type type) {
      this.value = value;
      this.type = type;
   }

   @NotNull
   public static SQLCondition of(@NotNull SQLValue value, @NotNull SQLCondition.Type type) {
      return new SQLCondition(value, type);
   }

   @NotNull
   public static SQLCondition equal(@NotNull SQLValue value) {
      return of(value, SQLCondition.Type.EQUAL);
   }

   @NotNull
   public static SQLCondition not(@NotNull SQLValue value) {
      return of(value, SQLCondition.Type.NOT_EQUAL);
   }

   @NotNull
   public static SQLCondition smaller(@NotNull SQLValue value) {
      return of(value, SQLCondition.Type.SMALLER);
   }

   @NotNull
   public static SQLCondition greater(@NotNull SQLValue value) {
      return of(value, SQLCondition.Type.GREATER);
   }

   @NotNull
   public SQLCondition.Type getType() {
      return this.type;
   }

   @NotNull
   public SQLValue getValue() {
      return this.value;
   }

   @NotNull
   public SQLColumn getColumn() {
      return this.getValue().getColumn();
   }

   public static enum Type {
      GREATER(">"),
      SMALLER("<"),
      EQUAL("="),
      NOT_EQUAL("!=");

      private final String operator;

      private Type(@NotNull String param3) {
         this.operator = operator;
      }

      @NotNull
      public String getOperator() {
         return this.operator;
      }

      // $FF: synthetic method
      private static SQLCondition.Type[] $values() {
         return new SQLCondition.Type[]{GREATER, SMALLER, EQUAL, NOT_EQUAL};
      }
   }
}
