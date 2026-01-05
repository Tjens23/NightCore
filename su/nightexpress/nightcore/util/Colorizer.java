package su.nightexpress.nightcore.util;

import java.awt.Color;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.md_5.bungee.api.ChatColor;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.util.regex.TimedMatcher;

/** @deprecated */
@Deprecated
public class Colorizer {
   /** @deprecated */
   @Deprecated
   public static final Pattern PATTERN_HEX = Pattern.compile("#([A-Fa-f0-9]{6})");
   /** @deprecated */
   @Deprecated
   public static final Pattern PATTERN_GRADIENT;

   @NotNull
   public static String apply(@NotNull String str) {
      return hex(gradient(legacy(str)));
   }

   @NotNull
   public static List<String> apply(@NotNull List<String> list) {
      list.replaceAll(Colorizer::apply);
      return list;
   }

   @NotNull
   public static Set<String> apply(@NotNull Set<String> set) {
      return (Set)set.stream().map(Colorizer::apply).collect(Collectors.toSet());
   }

   @NotNull
   public static String legacyHex(@NotNull String str) {
      return hex(legacy(str));
   }

   @NotNull
   public static String legacy(@NotNull String str) {
      return ChatColor.translateAlternateColorCodes('&', str);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static String hex(@NotNull String str) {
      TimedMatcher timedMatcher = TimedMatcher.create(PATTERN_HEX, str);
      StringBuilder buffer = new StringBuilder(str.length() + 32);

      while(timedMatcher.find()) {
         Matcher matcher = timedMatcher.getMatcher();
         String group = matcher.group(1);
         char var10002 = group.charAt(0);
         matcher.appendReplacement(buffer, "§x§" + var10002 + "§" + group.charAt(1) + "§" + group.charAt(2) + "§" + group.charAt(3) + "§" + group.charAt(4) + "§" + group.charAt(5));
      }

      return timedMatcher.getMatcher().appendTail(buffer).toString();
   }

   /** @deprecated */
   @Deprecated
   private static ChatColor[] createGradient(@NotNull Color start, @NotNull Color end, int length) {
      ChatColor[] colors = new ChatColor[length];

      for(int index = 0; index < length; ++index) {
         double percent = (double)index / (double)length;
         int red = (int)((double)start.getRed() + percent * (double)(end.getRed() - start.getRed()));
         int green = (int)((double)start.getGreen() + percent * (double)(end.getGreen() - start.getGreen()));
         int blue = (int)((double)start.getBlue() + percent * (double)(end.getBlue() - start.getBlue()));
         Color color = new Color(red, green, blue);
         colors[index] = ChatColor.of(color);
      }

      return colors;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static String gradient(@NotNull String string) {
      Matcher matcher;
      StringBuilder gradiented;
      for(TimedMatcher timedMatcher = TimedMatcher.create(PATTERN_GRADIENT, string); timedMatcher.find(); string = string.replace(matcher.group(0), gradiented.toString())) {
         matcher = timedMatcher.getMatcher();
         String start = matcher.group(1);
         String end = matcher.group(3);
         String content = matcher.group(2);
         Color colorStart = new Color(Integer.parseInt(start, 16));
         Color colorEnd = new Color(Integer.parseInt(end, 16));
         ChatColor[] colors = createGradient(colorStart, colorEnd, strip(content).length());
         gradiented = new StringBuilder();
         StringBuilder specialColors = new StringBuilder();
         char[] characters = content.toCharArray();
         int outIndex = 0;

         for(int index = 0; index < characters.length; ++index) {
            if (characters[index] == 167) {
               if (index + 1 < characters.length) {
                  if (characters[index + 1] == 'r') {
                     specialColors.setLength(0);
                  } else {
                     specialColors.append(characters[index]);
                     specialColors.append(characters[index + 1]);
                  }

                  ++index;
               } else {
                  gradiented.append(colors[outIndex++]).append(specialColors).append(characters[index]);
               }
            } else {
               gradiented.append(colors[outIndex++]).append(specialColors).append(characters[index]);
            }
         }
      }

      return string;
   }

   @NotNull
   public static String plain(@NotNull String str) {
      return plainLegacy(plainHex(str));
   }

   @NotNull
   public static String plainLegacy(@NotNull String str) {
      return str.replace('§', '&');
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static String plainHex(@NotNull String str) {
      StringBuilder builder = new StringBuilder(str);

      int index;
      while((index = builder.toString().indexOf("§x")) >= 0) {
         int count = 0;
         builder.replace(index, index + 2, "#");

         for(int point = index + 1; count < 6; ++point) {
            builder.deleteCharAt(point);
            ++count;
         }
      }

      return builder.toString();
   }

   @NotNull
   public static String tagPlainHex(@NotNull String str) {
      StringBuilder builder = new StringBuilder(str);
      int lastIndex = 0;

      int index;
      while((index = builder.toString().indexOf("#", lastIndex)) >= 0) {
         lastIndex = index + 1;
         int lookup = index + 7;
         if (builder.length() < lookup) {
            break;
         }

         Character prefix = index > 0 ? builder.charAt(index - 1) : null;
         Character postfix = builder.length() > lookup ? builder.charAt(lookup) : null;
         if ((prefix == null || prefix != '<') && (postfix == null || postfix != '>') && (prefix == null || postfix == null || prefix != ':' || postfix != ':')) {
            String sub = builder.substring(index, lookup);

            try {
               Integer.decode(sub);
            } catch (NumberFormatException var9) {
               continue;
            }

            builder.insert(index, '<');
            builder.insert(index + 8, '>');
         }
      }

      return builder.toString();
   }

   @NotNull
   public static String strip(@NotNull String str) {
      String stripped = ChatColor.stripColor(str);
      return stripped == null ? "" : stripped;
   }

   @NotNull
   public static String restrip(@NotNull String str) {
      return strip(apply(str));
   }

   static {
      String var10000 = PATTERN_HEX.pattern();
      PATTERN_GRADIENT = Pattern.compile("<gradient:" + var10000 + ">(.*?)</gradient:" + PATTERN_HEX.pattern() + ">");
   }
}
