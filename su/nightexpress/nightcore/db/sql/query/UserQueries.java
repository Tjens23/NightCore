package su.nightexpress.nightcore.db.sql.query;

import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.db.AbstractUser;
import su.nightexpress.nightcore.db.AbstractUserDataManager;
import su.nightexpress.nightcore.db.sql.query.impl.DeleteQuery;
import su.nightexpress.nightcore.db.sql.query.impl.InsertQuery;
import su.nightexpress.nightcore.db.sql.query.impl.UpdateQuery;
import su.nightexpress.nightcore.db.sql.util.WhereOperator;

public class UserQueries {
   @NotNull
   public static DeleteQuery<Long> deleteByLastOnline() {
      return (DeleteQuery)(new DeleteQuery()).where(AbstractUserDataManager.COLUMN_USER_LAST_ONLINE, WhereOperator.SMALLER, String::valueOf);
   }

   @NotNull
   public static DeleteQuery<UUID> deleteByUUID() {
      return (DeleteQuery)(new DeleteQuery()).where(AbstractUserDataManager.COLUMN_USER_ID, WhereOperator.EQUAL, String::valueOf);
   }

   @NotNull
   public static <U extends AbstractUser> UpdateQuery<U> update() {
      return (UpdateQuery)(new UpdateQuery()).setValue(AbstractUserDataManager.COLUMN_USER_NAME, AbstractUser::getName).setValue(AbstractUserDataManager.COLUMN_USER_DATE_CREATED, (user) -> {
         return String.valueOf(user.getDateCreated());
      }).setValue(AbstractUserDataManager.COLUMN_USER_LAST_ONLINE, (user) -> {
         return String.valueOf(user.getLastOnline());
      }).where(AbstractUserDataManager.COLUMN_USER_ID, WhereOperator.EQUAL, (user) -> {
         return user.getId().toString();
      });
   }

   @NotNull
   public static <U extends AbstractUser> InsertQuery<U> insert() {
      return (new InsertQuery()).setValue(AbstractUserDataManager.COLUMN_USER_ID, (user) -> {
         return user.getId().toString();
      }).setValue(AbstractUserDataManager.COLUMN_USER_NAME, AbstractUser::getName).setValue(AbstractUserDataManager.COLUMN_USER_DATE_CREATED, (user) -> {
         return String.valueOf(user.getDateCreated());
      }).setValue(AbstractUserDataManager.COLUMN_USER_LAST_ONLINE, (user) -> {
         return String.valueOf(user.getLastOnline());
      });
   }
}
