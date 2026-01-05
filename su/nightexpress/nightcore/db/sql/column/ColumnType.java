package su.nightexpress.nightcore.db.sql.column;

import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.db.config.DatabaseType;

public interface ColumnType {
   ColumnType STRING = (type, length) -> {
      if (length >= 1 && type != DatabaseType.SQLITE) {
         return "varchar(" + length + ") CHARACTER SET utf8 NOT NULL";
      } else {
         return type == DatabaseType.SQLITE ? "TEXT NOT NULL" : "MEDIUMTEXT NOT NULL";
      }
   };
   ColumnType INTEGER = (type, length) -> {
      return length >= 1 && type != DatabaseType.SQLITE ? "int(" + length + ") NOT NULL" : "INTEGER NOT NULL";
   };
   ColumnType DOUBLE = (type, length) -> {
      return type == DatabaseType.SQLITE ? "REAL NOT NULL" : "double NOT NULL";
   };
   ColumnType LONG = (type, length) -> {
      return length >= 1 && type != DatabaseType.SQLITE ? "bigint(" + length + ") NOT NULL" : "BIGINT NOT NULL";
   };
   ColumnType BOOLEAN = (type, length) -> {
      return type == DatabaseType.SQLITE ? "INTEGER NOT NULL" : "tinyint(1) NOT NULL";
   };

   @NotNull
   String build(@NotNull DatabaseType var1, int var2);
}
