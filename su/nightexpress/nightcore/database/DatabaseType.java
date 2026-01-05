package su.nightexpress.nightcore.database;

/** @deprecated */
@Deprecated
public enum DatabaseType {
   MYSQL,
   SQLITE;

   // $FF: synthetic method
   private static DatabaseType[] $values() {
      return new DatabaseType[]{MYSQL, SQLITE};
   }
}
