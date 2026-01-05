package su.nightexpress.nightcore.util.text.tag.impl;

import java.util.Iterator;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.util.text.tag.api.PlaceholderTag;
import su.nightexpress.nightcore.util.text.tag.api.Tag;

public class LineBreakTag extends Tag implements PlaceholderTag {
   public LineBreakTag() {
      super("newline", new String[]{"br"});
   }

   @NotNull
   public String getValue() {
      return "\n";
   }

   public String[] split(@NotNull String string) {
      String alias;
      for(Iterator var2 = this.getAliases().iterator(); var2.hasNext(); string = string.replace(brackets(alias), "\n")) {
         alias = (String)var2.next();
      }

      return string.split("\n");
   }
}
