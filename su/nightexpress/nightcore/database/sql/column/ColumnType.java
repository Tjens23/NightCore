package su.nightexpress.nightcore.database.sql.column;

import org.jetbrains.annotations.NotNull;

/** @deprecated */
@Deprecated
public class ColumnType {
   public static final ColumnType INTEGER;
   public static final ColumnType DOUBLE;
   public static final ColumnType LONG;
   public static final ColumnType BOOLEAN;
   public static final ColumnType STRING;
   private final ColumnFormer former;

   public ColumnType(@NotNull ColumnFormer former) {
      this.former = former;
   }

   @NotNull
   public ColumnFormer getFormer() {
      return this.former;
   }

   static {
      INTEGER = new ColumnType(ColumnFormer.INTEGER);
      DOUBLE = new ColumnType(ColumnFormer.DOUBLE);
      LONG = new ColumnType(ColumnFormer.LONG);
      BOOLEAN = new ColumnType(ColumnFormer.BOOLEAN);
      STRING = new ColumnType(ColumnFormer.STRING);
   }
}
