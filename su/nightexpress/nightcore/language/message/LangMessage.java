package su.nightexpress.nightcore.language.message;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.language.tag.MessageTag;
import su.nightexpress.nightcore.language.tag.MessageTags;
import su.nightexpress.nightcore.util.NumberUtil;
import su.nightexpress.nightcore.util.Placeholders;
import su.nightexpress.nightcore.util.Players;
import su.nightexpress.nightcore.util.StringUtil;
import su.nightexpress.nightcore.util.bukkit.NightSound;
import su.nightexpress.nightcore.util.placeholder.Replacer;
import su.nightexpress.nightcore.util.text.NightMessage;
import su.nightexpress.nightcore.util.text.TextRoot;
import su.nightexpress.nightcore.util.text.tag.Tags;

public class LangMessage {
   private final NightCorePlugin plugin;
   private final String defaultText;
   private final MessageOptions options;
   private TextRoot message;

   public LangMessage(@NotNull NightCorePlugin plugin, @NotNull String defaultText, @NotNull MessageOptions options) {
      this(plugin, defaultText, options, (String)null);
   }

   public LangMessage(@NotNull NightCorePlugin plugin, @NotNull String defaultText, @NotNull MessageOptions options, @Nullable String prefix) {
      this.plugin = plugin;
      this.defaultText = defaultText;
      this.options = options;
      this.setPrefix(prefix);
   }

   @NotNull
   public LangMessage setPrefix(@Nullable String prefix) {
      boolean init = this.message == null;
      this.message = NightMessage.from(prefix != null && this.options.hasPrefix() ? prefix + this.defaultText : this.defaultText);
      if (init && this.options.getOutputType() != OutputType.TITLES) {
         this.message.compile();
      }

      return this;
   }

   /** @deprecated */
   @Deprecated
   private LangMessage(@NotNull LangMessage from) {
      this.plugin = from.plugin;
      this.defaultText = from.defaultText;
      this.options = from.options.copy();
      this.message = from.message.copy();
   }

   @NotNull
   public static LangMessage parse(@NotNull NightCorePlugin plugin, @NotNull String string) {
      MessageOptions options = new MessageOptions();
      StringBuilder builder = new StringBuilder();
      int legTagOpen = string.indexOf("<!");
      int legTagClose = string.indexOf("!>");
      int indexEnd;
      String type;
      int typeIndex;
      String tagContent;
      if (legTagOpen >= 0 && legTagClose > legTagOpen) {
         String legContent = string.substring(legTagOpen, legTagClose + 2);
         string = string.substring(legTagClose + 2);
         String[] types = new String[]{"type", "sound", "prefix", "papi"};
         String[] var8 = types;
         indexEnd = types.length;

         for(int var10 = 0; var10 < indexEnd; ++var10) {
            type = var8[var10];
            typeIndex = legContent.indexOf(type + ":");
            if (typeIndex != -1) {
               tagContent = legContent.substring(typeIndex + type.length() + 1);
               String typeContent = StringUtil.parseQuotedContent(tagContent);
               if (typeContent != null) {
                  if (type.equalsIgnoreCase("type")) {
                     if (typeContent.equalsIgnoreCase("action_bar")) {
                        options.setOutputType(OutputType.ACTION_BAR);
                     } else if (typeContent.equalsIgnoreCase("chat")) {
                        options.setOutputType(OutputType.CHAT);
                     } else if (typeContent.equalsIgnoreCase("none")) {
                        options.setOutputType(OutputType.NONE);
                     } else if (typeContent.startsWith("titles")) {
                        String[] split = typeContent.split(":");
                        int fadeIn = NumberUtil.getAnyInteger(split[1], 20);
                        int stay = NumberUtil.getAnyInteger(split[2], 60);
                        int fadeOut = NumberUtil.getAnyInteger(split[3], 20);
                        options.setOutputType(OutputType.TITLES);
                        options.setTitleTimes(new int[]{fadeIn, stay, fadeOut});
                     }
                  } else if (type.equalsIgnoreCase("sound")) {
                     options.setSound(NightSound.deserialize(typeContent));
                  } else {
                     boolean b;
                     if (type.equalsIgnoreCase("prefix")) {
                        b = Boolean.parseBoolean(typeContent);
                        options.setHasPrefix(b);
                     } else if (type.equalsIgnoreCase("papi")) {
                        b = Boolean.parseBoolean(typeContent);
                        options.setUsePlaceholderAPI(b);
                     }
                  }
               }
            }
         }
      }

      int length = string.length();

      for(int index = 0; index < length; ++index) {
         char letter = string.charAt(index);
         if (letter == '<' && index != length - 1) {
            indexEnd = TextRoot.indexOfIgnoreEscaped(string, '>', index);
            if (indexEnd != -1) {
               char next = string.charAt(index + 1);
               if (next != '>') {
                  type = string.substring(index + 1, indexEnd);
                  String tagName = type;
                  tagContent = null;
                  int semicolonIndex = type.indexOf(58);
                  if (semicolonIndex >= 0) {
                     tagName = type.substring(0, semicolonIndex);
                     tagContent = TextRoot.stripQuotesSlash(type.substring(semicolonIndex + 1));
                  }

                  MessageTag tag = MessageTags.getTag(tagName);
                  if (tag != null) {
                     tag.apply(options, tagContent);
                     index = indexEnd;
                     continue;
                  }
               }
            }
         }

         builder.append(letter);
      }

      String text = builder.toString();
      String prefix = options.getOutputType() == OutputType.CHAT && options.hasPrefix() ? plugin.getPrefix() : null;
      StringBuilder stripper = new StringBuilder();
      String[] var26 = Tags.LINE_BREAK.split(text);
      int var28 = var26.length;

      for(typeIndex = 0; typeIndex < var28; ++typeIndex) {
         tagContent = var26[typeIndex];
         if (!tagContent.isEmpty()) {
            if (!stripper.isEmpty()) {
               stripper.append(Placeholders.TAG_LINE_BREAK);
            }

            stripper.append(tagContent);
         }
      }

      String strippedText = stripper.toString();
      return new LangMessage(plugin, strippedText, options, prefix);
   }

   @NotNull
   public String getDefaultText() {
      return this.defaultText;
   }

   @NotNull
   public TextRoot getMessage() {
      return this.message;
   }

   @NotNull
   public MessageOptions getOptions() {
      return this.options;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public TextRoot getMessage(@NotNull CommandSender sender) {
      if (this.options.usePlaceholderAPI() && sender instanceof Player) {
         Player player = (Player)sender;
         return this.message.copy().replace((line) -> {
            return PlaceholderAPI.setPlaceholders(player, line);
         });
      } else {
         return this.getMessage();
      }
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public LangMessage replace(@NotNull String var, @NotNull Object replacer) {
      return this.replace((str) -> {
         return str.replace(var, String.valueOf(replacer));
      });
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public LangMessage replace(@NotNull String var, @NotNull Consumer<List<String>> replacer) {
      List<String> list = new ArrayList();
      replacer.accept(list);
      return this.replace(var, (List)list);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public LangMessage replace(@NotNull String var, @NotNull List<String> replacer) {
      return this.replace((str) -> {
         return str.replace(var, String.join(Placeholders.TAG_LINE_BREAK, replacer));
      });
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public LangMessage replace(@NotNull UnaryOperator<String> replacer) {
      if (this.isDisabled()) {
         return this;
      } else {
         LangMessage copy = new LangMessage(this);
         copy.getMessage().replace(replacer);
         return copy;
      }
   }

   public boolean isDisabled() {
      return this.options.getOutputType() == OutputType.NONE;
   }

   public void broadcast() {
      this.broadcast((replacer) -> {
      });
   }

   public void broadcast(@NotNull Consumer<Replacer> consumer) {
      if (!this.isDisabled()) {
         Players.getOnline().forEach((player) -> {
            this.send(player, consumer);
         });
         this.send(this.plugin.getServer().getConsoleSender(), consumer);
      }
   }

   public void send(@NotNull CommandSender sender) {
      this.send(sender, (replacer) -> {
      });
   }

   public void send(@NotNull CommandSender sender, @NotNull Consumer<Replacer> consumer) {
      if (!this.isDisabled()) {
         if (this.options.getSound() != null && sender instanceof Player) {
            Player player = (Player)sender;
            this.options.getSound().play(player);
         }

         Replacer replacer = new Replacer();
         consumer.accept(replacer);
         if (this.options.usePlaceholderAPI() && sender instanceof Player) {
            Player player = (Player)sender;
            replacer.replacePlaceholderAPI(player);
         }

         TextRoot message = replacer.apply(this.message);
         if (this.options.getOutputType() == OutputType.CHAT) {
            message.send(sender);
         } else {
            if (sender instanceof Player) {
               Player player = (Player)sender;
               if (this.options.getOutputType() == OutputType.ACTION_BAR) {
                  Players.sendActionBar(player, message);
               } else if (this.options.getOutputType() == OutputType.TITLES) {
                  String[] split = Tags.LINE_BREAK.split(message.getString());
                  String title = NightMessage.asLegacy(split[0]);
                  String subtitle = split.length >= 2 ? NightMessage.asLegacy(split[1]) : "";
                  player.sendTitle(title, subtitle, this.options.getTitleTimes()[0], this.options.getTitleTimes()[1], this.options.getTitleTimes()[2]);
               }
            }

         }
      }
   }
}
