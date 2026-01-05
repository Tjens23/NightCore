package su.nightexpress.nightcore.util.text.tag.impl;

import net.md_5.bungee.api.chat.HoverEvent.Action;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.util.text.TextRoot;
import su.nightexpress.nightcore.util.text.tag.api.ComplexTag;
import su.nightexpress.nightcore.util.text.tag.api.ContentTag;
import su.nightexpress.nightcore.util.text.tag.decorator.Decorator;
import su.nightexpress.nightcore.util.text.tag.decorator.ShowItemDecorator;
import su.nightexpress.nightcore.util.text.tag.decorator.ShowTextDecorator;

public class HoverTag extends ComplexTag implements ContentTag {
   public static final String NAME = "hover";

   public HoverTag() {
      super("hover");
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public String enclose(@NotNull String text, @NotNull String hint) {
      return this.encloseHint(text, hint);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public String enclose(@NotNull Action action, @NotNull String text, @NotNull String content) {
      return this.enclose(text, action, content);
   }

   @NotNull
   public String encloseHint(@NotNull String text, @NotNull String hint) {
      return this.enclose(text, Action.SHOW_TEXT, hint);
   }

   @NotNull
   public String enclose(@NotNull String text, @NotNull Action action, @NotNull String content) {
      String var10000 = action.name().toLowerCase();
      String data = var10000 + ":'" + this.escapeQuotes(content) + "'";
      return this.encloseContent(text, data);
   }

   @Nullable
   public Decorator parse(@NotNull String tagContent) {
      Action action = null;
      Action[] var3 = Action.values();
      int var4 = var3.length;

      for(int var5 = 0; var5 < var4; ++var5) {
         Action global = var3[var5];
         if (tagContent.startsWith(global.name().toLowerCase())) {
            action = global;
            break;
         }
      }

      if (action == null) {
         return null;
      } else {
         int prefixSize = action.name().toLowerCase().length() + 1;
         tagContent = tagContent.substring(prefixSize);
         String value = TextRoot.stripQuotesSlash(tagContent);
         if (action == Action.SHOW_TEXT) {
            return new ShowTextDecorator(new String[]{value});
         } else {
            return action == Action.SHOW_ITEM ? new ShowItemDecorator(value) : null;
         }
      }
   }
}
