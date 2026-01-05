package su.nightexpress.nightcore.util;

import java.util.Objects;
import org.jetbrains.annotations.NotNull;

/** @deprecated */
@Deprecated
public class Pair<F, S> {
   private final F first;
   private final S second;

   public Pair(@NotNull F first, @NotNull S second) {
      this.first = first;
      this.second = second;
   }

   @NotNull
   public F getFirst() {
      return this.first;
   }

   @NotNull
   public S getSecond() {
      return this.second;
   }

   @NotNull
   public Pair<S, F> swap() {
      return of(this.second, this.first);
   }

   public String toString() {
      String var10000 = String.valueOf(this.first);
      return "Pair{first=" + var10000 + ", second=" + String.valueOf(this.second) + "}";
   }

   public boolean equals(Object obj) {
      if (!(obj instanceof Pair)) {
         return false;
      } else {
         Pair<?, ?> other = (Pair)obj;
         return Objects.equals(this.first, other.first) && Objects.equals(this.second, other.second);
      }
   }

   @NotNull
   public static <F, S> Pair<F, S> of(@NotNull F first, @NotNull S second) {
      return new Pair(first, second);
   }
}
