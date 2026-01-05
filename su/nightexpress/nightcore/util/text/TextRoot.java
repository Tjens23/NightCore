package su.nightexpress.nightcore.util.text;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.core.CoreConfig;
import su.nightexpress.nightcore.util.Colorizer;
import su.nightexpress.nightcore.util.text.tag.TagPool;
import su.nightexpress.nightcore.util.text.tag.Tags;
import su.nightexpress.nightcore.util.text.tag.api.ContentTag;
import su.nightexpress.nightcore.util.text.tag.api.PlaceholderTag;
import su.nightexpress.nightcore.util.text.tag.api.Tag;
import su.nightexpress.nightcore.util.text.tag.decorator.Decorator;
import su.nightexpress.nightcore.util.text.tag.impl.ResetTag;
import su.nightexpress.nightcore.util.text.tag.impl.TranslationTag;

public class TextRoot {
   public static final String ROOT_NAME = "root";
   private final TagPool tagPool;
   private String string;
   private TextGroup rootGroup;
   private TextGroup currentGroup;
   private TextNode currentNode;
   private BaseComponent component;

   public TextRoot(@NotNull String string, @NotNull TagPool tagPool) {
      this.tagPool = tagPool;
      this.setString(string);
   }

   public void setString(@NotNull String string) {
      if ((Boolean)CoreConfig.LEGACY_COLOR_SUPPORT.get()) {
         string = Colorizer.tagPlainHex(Colorizer.plain(string));
      }

      this.string = string;
      this.component = null;
   }

   @NotNull
   public TextRoot copy() {
      TextRoot copy = new TextRoot(this.string, this.tagPool);
      if (this.component != null) {
         copy.component = this.component.duplicate();
      }

      return copy;
   }

   @NotNull
   public TextRoot compile() {
      this.parseIfAbsent();
      return this;
   }

   @NotNull
   public TextRoot recompile() {
      this.parse();
      return this;
   }

   @NotNull
   public String toLegacy() {
      this.parseIfAbsent();
      return !this.string.isBlank() && !isEmpty(this.component) ? TextComponent.toLegacyText(new BaseComponent[]{this.parseIfAbsent()}) : "";
   }

   @NotNull
   public String toJson() {
      return ComponentSerializer.toString(this.parseIfAbsent());
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public BaseComponent toComponent() {
      return this.parseIfAbsent();
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public TextRoot replace(@NotNull String what, @NotNull Object object) {
      return this.replace((str) -> {
         return str.replace(what, String.valueOf(object));
      });
   }

   @NotNull
   public TextRoot replace(@NotNull UnaryOperator<String> operator) {
      this.setString((String)operator.apply(this.string));
      return this;
   }

   public void send(@NotNull CommandSender... senders) {
      this.parseIfAbsent();
      CommandSender[] var2 = senders;
      int var3 = senders.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         CommandSender sender = var2[var4];
         sender.spigot().sendMessage(this.component);
      }

   }

   @NotNull
   public TextGroup toParentGroup() {
      this.currentGroup = this.currentGroup.getParent();
      if (this.currentGroup == null) {
         this.currentGroup = this.rootGroup;
      }

      return this.currentGroup;
   }

   @NotNull
   public TextGroup toParentGroup(@NotNull String name) {
      TextGroup lastGroup;
      for(lastGroup = this.currentGroup; this.currentGroup != null && !this.currentGroup.getName().equalsIgnoreCase(name); this.currentGroup = this.currentGroup.getParent()) {
      }

      if (this.currentGroup == null && lastGroup != null) {
         this.currentGroup = lastGroup;
         return this.currentGroup;
      } else {
         if (this.currentGroup != null) {
            this.currentGroup = this.currentGroup.getParent();
         }

         if (this.currentGroup == null) {
            this.currentGroup = this.rootGroup;
         }

         return this.currentGroup;
      }
   }

   @NotNull
   public TextNode currentNode() {
      if (this.currentNode == null) {
         this.currentNode = this.currentGroup.createNode();
      }

      return this.currentNode;
   }

   public BaseComponent parseIfAbsent() {
      return this.component == null ? this.parse() : this.component;
   }

   @NotNull
   public BaseComponent parse() {
      this.rootGroup = new TextGroup("root");
      this.currentGroup = this.rootGroup;
      this.doJob(TextRoot.Mode.PARSE, (letter) -> {
         this.currentNode().append(letter);
      });
      this.component = this.rootGroup.toComponent();
      this.rootGroup = null;
      this.currentGroup = null;
      this.currentNode = null;
      return this.component;
   }

   @NotNull
   public String strip() {
      StringBuilder builder = new StringBuilder();
      TextRoot.Mode var10001 = TextRoot.Mode.STRIP;
      Objects.requireNonNull(builder);
      this.doJob(var10001, builder::append);
      return builder.toString();
   }

   private void doJob(@NotNull TextRoot.Mode mode, @NotNull Consumer<Character> consumer) {
      int length = this.string.length();

      for(int index = 0; index < length; ++index) {
         char letter = this.string.charAt(index);
         if (letter == '<' && index != length - 1) {
            int indexEnd = indexOfIgnoreEscaped(this.string, '>', index);
            if (indexEnd != -1) {
               char next = this.string.charAt(index + 1);
               if (next != '>') {
                  boolean closeTag = false;
                  if (next == '/') {
                     closeTag = true;
                     ++index;
                  }

                  String bracketsContent = this.string.substring(index + 1, indexEnd);
                  String tagName = bracketsContent;
                  String tagContent = null;
                  int semicolonIndex = bracketsContent.indexOf(58);
                  if (semicolonIndex >= 0) {
                     tagName = bracketsContent.substring(0, semicolonIndex);
                     tagContent = bracketsContent.substring(semicolonIndex + 1);
                  } else if (bracketsContent.startsWith("#")) {
                     tagName = "#";
                     tagContent = bracketsContent;
                  }

                  Tag tag = Tags.getTag(tagName);
                  if (tag != null) {
                     if (mode == TextRoot.Mode.PARSE) {
                        if (this.tagPool.isGoodTag(tag)) {
                           this.proceedTag(tag, closeTag, tagContent);
                        }

                        index = indexEnd;
                        continue;
                     }

                     if (!this.tagPool.isGoodTag(tag)) {
                        index = indexEnd;
                        continue;
                     }
                  }

                  if (closeTag) {
                     --index;
                  }
               }
            }
         }

         consumer.accept(letter);
      }

   }

   private void proceedTag(@NotNull Tag tag, boolean closeTag, @Nullable String tagContent) {
      if (tag instanceof PlaceholderTag) {
         PlaceholderTag placeholderTag = (PlaceholderTag)tag;
         if (!closeTag) {
            this.currentNode().append(placeholderTag.getValue());
         }

      } else if (tag instanceof TranslationTag) {
         TranslationTag translationTag = (TranslationTag)tag;
         if (tagContent != null) {
            this.currentGroup.createNode().setTranslation(stripQuotesSlash(tagContent));
            this.currentNode = null;
         }

      } else {
         this.currentNode = null;
         if (closeTag) {
            this.toParentGroup(tag.getName());
         } else if (tag instanceof ResetTag) {
            this.currentGroup = this.rootGroup;
         } else {
            Decorator decorator;
            label36: {
               this.currentGroup = this.currentGroup.createChildren(tag.getName());
               decorator = null;
               if (tag instanceof ContentTag) {
                  ContentTag contentTag = (ContentTag)tag;
                  if (tagContent != null) {
                     decorator = contentTag.parse(tagContent);
                     break label36;
                  }
               }

               if (tag instanceof Decorator) {
                  Decorator tagDecorator = (Decorator)tag;
                  decorator = tagDecorator;
               }
            }

            if (decorator != null) {
               this.currentGroup.addDecorator(decorator);
            }

         }
      }
   }

   public String getString() {
      return this.string;
   }

   public TextGroup getRootGroup() {
      return this.rootGroup;
   }

   public BaseComponent getComponent() {
      return this.component;
   }

   public static boolean isEmpty(@NotNull BaseComponent component) {
      boolean var10000;
      if (component instanceof TextComponent) {
         TextComponent textComponent = (TextComponent)component;
         if (textComponent.getText().isBlank() && textComponent.getExtra() == null) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static int indexOfIgnoreEscaped(@NotNull String string, char what, int from) {
      int length = string.length();
      if (from >= length) {
         return -1;
      } else {
         Character foundQuote = null;
         int quoteCount = 0;

         for(int index = from; index < length; ++index) {
            char letter = string.charAt(index);
            if (letter == '\\') {
               ++index;
            } else {
               if (letter == '\'' || letter == '"') {
                  ++quoteCount;
                  if (foundQuote != null) {
                     if (foundQuote == letter) {
                        foundQuote = null;
                     }
                  } else {
                     foundQuote = letter;
                  }
               }

               if (letter == what && (foundQuote == null || quoteCount >= 2)) {
                  return index;
               }
            }
         }

         return -1;
      }
   }

   @NotNull
   public static String stripQuotesSlash(@NotNull String str) {
      if (str.startsWith("\"") || str.startsWith("'")) {
         str = str.substring(1);
      }

      if (str.endsWith("\"") || str.endsWith("'")) {
         str = str.substring(0, str.length() - 1);
      }

      return str.replace("\\", "");
   }

   public static enum Mode {
      PARSE,
      STRIP;

      // $FF: synthetic method
      private static TextRoot.Mode[] $values() {
         return new TextRoot.Mode[]{PARSE, STRIP};
      }
   }
}
