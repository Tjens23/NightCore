package su.nightexpress.nightcore.util;

import java.util.function.UnaryOperator;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.language.tag.MessageTags;
import su.nightexpress.nightcore.util.placeholder.PlaceholderList;
import su.nightexpress.nightcore.util.text.tag.Tags;

public class Placeholders {
   public static final String GITHUB_URL = "https://github.com/nulli0n/nightcore-spigot";
   public static final String URL_WIKI = "https://nightexpressdev.com/nightcore/";
   public static final String URL_WIKI_ITEMS = "https://nightexpressdev.com/nightcore/configuration/item-formation/";
   public static final String URL_WIKI_TEXT = "https://nightexpressdev.com/nightcore/configuration/text-formation/";
   public static final String URL_WIKI_LANG = "https://nightexpressdev.com/nightcore/configuration/language/";
   public static final String URL_WIKI_NUMBER = "https://nightexpressdev.com/nightcore/configuration/number-formation/";
   /** @deprecated */
   @Deprecated
   public static final String WIKI_MAIN_URL = "https://nightexpressdev.com/nightcore/";
   /** @deprecated */
   @Deprecated
   public static final String WIKI_ITEMS_URL = "https://nightexpressdev.com/nightcore/configuration/item-formation/";
   /** @deprecated */
   @Deprecated
   public static final String WIKI_TEXT_URL = "https://nightexpressdev.com/nightcore/configuration/text-formation/";
   /** @deprecated */
   @Deprecated
   public static final String WIKI_LANG_URL = "https://nightexpressdev.com/nightcore/configuration/language/";
   public static final String DEFAULT = "default";
   public static final String NONE = "none";
   public static final String WILDCARD = "*";
   public static final String GENERIC_NAME = "%name%";
   public static final String GENERIC_ITEM = "%item%";
   public static final String GENERIC_VALUE = "%value%";
   public static final String GENERIC_AMOUNT = "%amount%";
   public static final String GENERIC_ENTRY = "%entry%";
   public static final String GENERIC_TIME = "%time%";
   public static final String TAG_NO_PREFIX;
   public static final String TAG_LINE_BREAK;
   public static final String PLAYER_NAME = "%player_name%";
   public static final String PLAYER_DISPLAY_NAME = "%player_display_name%";
   public static final String LOCATION_X = "%location_x%";
   public static final String LOCATION_Y = "%location_y%";
   public static final String LOCATION_Z = "%location_z%";
   public static final String LOCATION_WORLD = "%location_world%";
   public static final String SKIN_WRONG_MARK = "27548362a24c0fa8453e4d93e68c5969ddbde57bf6666c0319c1ed1e84d89065";
   public static final String SKIN_QUESTION_MARK = "2705fd94a0c431927fb4e639b0fcfb49717e412285a02b439e0112da22b2e2ec";
   public static final String SKIN_CHECK_MARK = "a79a5c95ee17abfef45c8dc224189964944d560f19a44f19f8a46aef3fee4756";
   public static final String SKIN_EXCLAMATION_MARK = "7b41996fd20ca21d79adfc0e12057b2f2ceadf7b3cf5bb5f8a92fe3460161acd";
   public static final String SKIN_ARROW_LEFT = "86971dd881dbaf4fd6bcaa93614493c612f869641ed59d1c9363a3666a5fa6";
   public static final String SKIN_ARROW_RIGHT = "f32ca66056b72863e98f7f32bd7d94c7a0d796af691c9ac3a9136331352288f9";
   public static final String SKIN_ARROW_DOWN = "be9ae7a4be65fcbaee65181389a2f7d47e2e326db59ea3eb789a92c85ea46";
   public static final String EMPTY_IF_ABOVE = "%empty-if-above%";
   public static final String EMPTY_IF_BELOW = "%empty-if-below%";
   public static final String EMPTY_IF_BOTH = "%empty-if-both%";
   public static final String COMMAND_USAGE = "%command_usage%";
   public static final String COMMAND_DESCRIPTION = "%command_description%";
   public static final String COMMAND_LABEL = "%command_label%";
   public static final PlaceholderList<Player> PLAYER;
   public static final PlaceholderList<Location> LOCATION;
   public static final PlaceholderList<CommandSender> SENDER;

   @NotNull
   public static UnaryOperator<String> forLocation(@NotNull Location location) {
      return LOCATION.replacer(location);
   }

   @NotNull
   public static UnaryOperator<String> forPlayer(@NotNull Player player) {
      return PLAYER.replacer(player);
   }

   @NotNull
   public static UnaryOperator<String> forPlayerWithPAPI(@NotNull Player player) {
      return (str) -> {
         return setPlaceholderAPI((String)forPlayer(player).apply(str), player);
      };
   }

   @NotNull
   public static UnaryOperator<String> forSender(@NotNull CommandSender sender) {
      if (sender instanceof Player) {
         Player player = (Player)sender;
         return forPlayer(player);
      } else {
         return SENDER.replacer(sender);
      }
   }

   @NotNull
   public static UnaryOperator<String> forPlaceholderAPI(@NotNull Player player) {
      return (str) -> {
         return Plugins.hasPlaceholderAPI() ? PlaceholderAPI.setPlaceholders(player, str) : str;
      };
   }

   @NotNull
   public static String setPlaceholderAPI(@NotNull String str, @NotNull Player player) {
      return (String)forPlaceholderAPI(player).apply(str);
   }

   static {
      TAG_NO_PREFIX = MessageTags.NO_PREFIX.getBracketsName();
      TAG_LINE_BREAK = Tags.LINE_BREAK.getBracketsName();
      PLAYER = (new PlaceholderList()).add("%player_name%", Player::getName).add("%player_display_name%", Player::getDisplayName);
      LOCATION = (new PlaceholderList()).add("%location_x%", (location) -> {
         return String.valueOf(location.getBlockX());
      }).add("%location_y%", (location) -> {
         return String.valueOf(location.getBlockY());
      }).add("%location_z%", (location) -> {
         return String.valueOf(location.getBlockZ());
      }).add("%location_world%", LocationUtil::getWorldName);
      SENDER = (new PlaceholderList()).add("%player_name%", CommandSender::getName).add("%player_display_name%", CommandSender::getName);
   }
}
