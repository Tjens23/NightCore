package su.nightexpress.nightcore.db.sql.query.type;

import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.db.sql.column.Column;

public interface ValuedQuery<Q extends ValuedQuery<Q, T>, T> {
   @NotNull
   Q setValue(@NotNull Column var1, @NotNull Function<T, String> var2);
}
