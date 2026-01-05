package su.nightexpress.nightcore.util.text.tag.impl;

import java.awt.Color;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.util.text.tag.TagUtils;
import su.nightexpress.nightcore.util.text.tag.api.ContentTag;
import su.nightexpress.nightcore.util.text.tag.api.Tag;
import su.nightexpress.nightcore.util.text.tag.decorator.BaseColorDecorator;

public class HexColorTag extends Tag implements ContentTag {
   public static final String NAME = "color";

   public HexColorTag() {
      super("color", new String[]{"colour", "c"});
   }

   @NotNull
   public String enclose(@NotNull String text, @NotNull String hex) {
      String var10000 = brackets(this.name + ":" + hex);
      return var10000 + text + closedBrackets(this.name);
   }

   @Nullable
   public BaseColorDecorator parse(@NotNull String tagContent) {
      if (tagContent.length() < 7) {
         return null;
      } else {
         Color color = TagUtils.colorFromHexString(tagContent);
         return new BaseColorDecorator(color);
      }
   }
}
