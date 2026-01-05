package su.nightexpress.nightcore.util.text.tag.impl;

import java.awt.Color;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.util.text.tag.TagUtils;
import su.nightexpress.nightcore.util.text.tag.api.ContentTag;
import su.nightexpress.nightcore.util.text.tag.api.Tag;
import su.nightexpress.nightcore.util.text.tag.decorator.GradientColorDecorator;

public class GradientTag extends Tag implements ContentTag {
   public static final String NAME = "gradient";

   public GradientTag() {
      super("gradient");
   }

   @NotNull
   public String enclose(@NotNull String hexStart, @NotNull String hexEnd, @NotNull String text) {
      String tagOpen = brackets(this.getName() + ":" + hexStart + ":" + hexEnd);
      String tagClose = this.getClosingName();
      return tagOpen + text + tagClose;
   }

   @Nullable
   public GradientColorDecorator parse(@NotNull String content) {
      String[] split = content.split(":");
      if (split.length < 2) {
         return null;
      } else {
         String code1 = split[0];
         String code2 = split[1];
         Color from = TagUtils.colorFromHexString(code1);
         Color to = TagUtils.colorFromHexString(code2);
         return new GradientColorDecorator(from, to);
      }
   }
}
