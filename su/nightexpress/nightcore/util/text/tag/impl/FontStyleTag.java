package su.nightexpress.nightcore.util.text.tag.impl;

import net.md_5.bungee.api.chat.BaseComponent;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.util.text.tag.api.SimpleTag;
import su.nightexpress.nightcore.util.text.tag.decorator.Decorator;

public class FontStyleTag extends SimpleTag implements Decorator {
   private static final String INVERT_SIGN = "!";
   private final FontStyleTag.Style style;
   private final boolean inverted;

   public FontStyleTag(@NotNull String name, @NotNull FontStyleTag.Style style, boolean inverted) {
      this(name, new String[0], style, inverted);
   }

   public FontStyleTag(@NotNull String name, String[] aliases, @NotNull FontStyleTag.Style style, boolean inverted) {
      super(name, aliases);
      this.style = style;
      this.inverted = inverted;
   }

   @NotNull
   public FontStyleTag inverted() {
      String[] aliases = (String[])this.aliases.stream().map((alias) -> {
         return "!" + alias;
      }).toArray((x$0) -> {
         return new String[x$0];
      });
      return new FontStyleTag(aliases[0], aliases, this.style, true);
   }

   @NotNull
   public FontStyleTag.Style getStyle() {
      return this.style;
   }

   public void decorate(@NotNull BaseComponent component) {
      switch(this.style.ordinal()) {
      case 0:
         component.setBold(!this.inverted);
         break;
      case 1:
         component.setItalic(!this.inverted);
         break;
      case 2:
         component.setUnderlined(!this.inverted);
         break;
      case 3:
         component.setStrikethrough(!this.inverted);
         break;
      case 4:
         component.setObfuscated(!this.inverted);
      }

   }

   public static enum Style {
      BOLD,
      ITALIC,
      UNDERLINED,
      STRIKETHROUGH,
      OBFUSCATED;

      // $FF: synthetic method
      private static FontStyleTag.Style[] $values() {
         return new FontStyleTag.Style[]{BOLD, ITALIC, UNDERLINED, STRIKETHROUGH, OBFUSCATED};
      }
   }
}
