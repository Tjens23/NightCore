package su.nightexpress.nightcore.db.config;

public enum DatabaseType {
   MYSQL,
   SQLITE;

   // $FF: synthetic method
   private static DatabaseType[] $values() {
      return new DatabaseType[]{MYSQL, SQLITE};
   }
}
