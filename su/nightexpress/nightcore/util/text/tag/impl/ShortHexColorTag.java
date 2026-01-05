package su.nightexpress.nightcore.util.text.tag.impl;

import java.awt.Color;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.util.text.tag.TagUtils;
import su.nightexpress.nightcore.util.text.tag.api.ContentTag;
import su.nightexpress.nightcore.util.text.tag.api.Tag;
import su.nightexpress.nightcore.util.text.tag.decorator.BaseColorDecorator;

public class ShortHexColorTag extends Tag implements ContentTag {
   public static final String NAME = "#";

   public ShortHexColorTag() {
      super("#");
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
