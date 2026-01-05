package su.nightexpress.nightcore.util.placeholder;

import java.util.function.UnaryOperator;
import org.jetbrains.annotations.NotNull;

/** @deprecated */
@Deprecated
public interface Placeholder {
   @NotNull
   PlaceholderMap getPlaceholders();

   @NotNull
   default UnaryOperator<String> replacePlaceholders() {
      return this.getPlaceholders().replacer();
   }
}
