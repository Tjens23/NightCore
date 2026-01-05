package su.nightexpress.nightcore.util.text;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.md_5.bungee.api.chat.BaseComponent;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.util.Colorizer;
import su.nightexpress.nightcore.util.text.tag.TagPool;
import su.nightexpress.nightcore.util.text.tag.Tags;

public class NightMessage {
   @NotNull
   public static TextRoot from(@NotNull String string) {
      return from(string, TagPool.ALL);
   }

   @NotNull
   public static TextRoot from(@NotNull String string, @NotNull TagPool tagPool) {
      return new TextRoot(string, tagPool);
   }

   @NotNull
   public static TextRoot create(@NotNull String string) {
      return create(string, TagPool.ALL);
   }

   @NotNull
   public static TextRoot create(@NotNull String string, @NotNull TagPool tagPool) {
      return from(string, tagPool).compile();
   }

   @NotNull
   public static BaseComponent parse(@NotNull String string) {
      return parse(string, TagPool.ALL);
   }

   @NotNull
   public static BaseComponent parse(@NotNull String string, @NotNull TagPool tagPool) {
      return from(string, tagPool).parseIfAbsent();
   }

   @NotNull
   public static String clean(@NotNull String string) {
      return create(string, TagPool.NONE).toLegacy();
   }

   @NotNull
   public static String stripAll(@NotNull String string) {
      return Colorizer.strip(clean(string));
   }

   @NotNull
   public static String stripTags(@NotNull String string) {
      return stripTags(string, TagPool.NONE);
   }

   @NotNull
   public static String stripTags(@NotNull String string, @NotNull TagPool tagPool) {
      return from(string, tagPool).strip();
   }

   @NotNull
   public static String asJson(@NotNull String string) {
      return create(string).toJson();
   }

   @NotNull
   public static String asLegacy(@NotNull String string) {
      return create(string).toLegacy();
   }

   /** @deprecated */
   @Deprecated
   public static BaseComponent asComponent(@NotNull String string) {
      return create(string).toComponent();
   }

   @NotNull
   public static List<String> asLegacy(@NotNull List<String> string) {
      List<String> list = new ArrayList();
      Iterator var2 = string.iterator();

      while(var2.hasNext()) {
         String str = (String)var2.next();
         String[] var4 = Tags.LINE_BREAK.split(str);
         int var5 = var4.length;

         for(int var6 = 0; var6 < var5; ++var6) {
            String br = var4[var6];
            list.add(asLegacy(br));
         }
      }

      return list;
   }
}
