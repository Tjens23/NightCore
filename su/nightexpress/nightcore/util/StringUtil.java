package su.nightexpress.nightcore.util;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import org.bukkit.Color;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.util.placeholder.PlaceholderEntry;
import su.nightexpress.nightcore.util.random.Rnd;
import su.nightexpress.nightcore.util.regex.TimedMatcher;

public class StringUtil {
   private static final Pattern ID_PATTERN = Pattern.compile("[<>\\%\\$\\!\\@\\#\\^\\&\\*\\(\\)\\,\\.\\'\\:\\;\\\"\\}\\]\\{\\[\\=\\+\\`\\~\\\\]");
   private static final Pattern ID_STRICT_PATTERN = Pattern.compile("[^a-zA-Zа-яА-Я_0-9]");

   /** @deprecated */
   @Deprecated
   @NotNull
   public static String oneSpace(@NotNull String str) {
      return str.trim().replaceAll("\\s+", " ");
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static String noSpace(@NotNull String str) {
      return str.trim().replaceAll("\\s+", "");
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static String replaceEach(@NotNull String text, @NotNull List<Pair<String, Supplier<String>>> replacements) {
      if (!text.isEmpty() && !replacements.isEmpty()) {
         int searchLength = replacements.size();
         boolean[] noMoreMatchesForReplIndex = new boolean[searchLength];
         int textIndex = -1;
         int replaceIndex = -1;

         int tempIndex;
         int start;
         for(start = 0; start < searchLength; ++start) {
            if (!noMoreMatchesForReplIndex[start]) {
               tempIndex = text.indexOf((String)((Pair)replacements.get(start)).getFirst());
               if (tempIndex == -1) {
                  noMoreMatchesForReplIndex[start] = true;
               } else if (textIndex == -1 || tempIndex < textIndex) {
                  textIndex = tempIndex;
                  replaceIndex = start;
               }
            }
         }

         if (textIndex == -1) {
            return text;
         } else {
            start = 0;
            StringBuilder buf = new StringBuilder();

            int i;
            while(textIndex != -1) {
               for(i = start; i < textIndex; ++i) {
                  buf.append(text.charAt(i));
               }

               buf.append((String)((Supplier)((Pair)replacements.get(replaceIndex)).getSecond()).get());
               start = textIndex + ((String)((Pair)replacements.get(replaceIndex)).getFirst()).length();
               textIndex = -1;
               replaceIndex = -1;

               for(i = 0; i < searchLength; ++i) {
                  if (!noMoreMatchesForReplIndex[i]) {
                     tempIndex = text.indexOf((String)((Pair)replacements.get(i)).getFirst(), start);
                     if (tempIndex == -1) {
                        noMoreMatchesForReplIndex[i] = true;
                     } else if (textIndex == -1 || tempIndex < textIndex) {
                        textIndex = tempIndex;
                        replaceIndex = i;
                     }
                  }
               }
            }

            i = text.length();

            for(int i = start; i < i; ++i) {
               buf.append(text.charAt(i));
            }

            return buf.toString();
         }
      } else {
         return text;
      }
   }

   @NotNull
   public static <T> String replaceEach(@NotNull String text, @NotNull List<PlaceholderEntry<T>> replacements, @NotNull T source) {
      if (!text.isEmpty() && !replacements.isEmpty()) {
         int searchLength = replacements.size();
         boolean[] noMoreMatchesForReplIndex = new boolean[searchLength];
         int textIndex = -1;
         int replaceIndex = -1;

         int tempIndex;
         int start;
         for(start = 0; start < searchLength; ++start) {
            if (!noMoreMatchesForReplIndex[start]) {
               tempIndex = text.indexOf(((PlaceholderEntry)replacements.get(start)).getKey());
               if (tempIndex == -1) {
                  noMoreMatchesForReplIndex[start] = true;
               } else if (textIndex == -1 || tempIndex < textIndex) {
                  textIndex = tempIndex;
                  replaceIndex = start;
               }
            }
         }

         if (textIndex == -1) {
            return text;
         } else {
            start = 0;
            StringBuilder buf = new StringBuilder();

            int i;
            while(textIndex != -1) {
               for(i = start; i < textIndex; ++i) {
                  buf.append(text.charAt(i));
               }

               buf.append(((PlaceholderEntry)replacements.get(replaceIndex)).get(source));
               start = textIndex + ((PlaceholderEntry)replacements.get(replaceIndex)).getKey().length();
               textIndex = -1;
               replaceIndex = -1;

               for(i = 0; i < searchLength; ++i) {
                  if (!noMoreMatchesForReplIndex[i]) {
                     tempIndex = text.indexOf(((PlaceholderEntry)replacements.get(i)).getKey(), start);
                     if (tempIndex == -1) {
                        noMoreMatchesForReplIndex[i] = true;
                     } else if (textIndex == -1 || tempIndex < textIndex) {
                        textIndex = tempIndex;
                        replaceIndex = i;
                     }
                  }
               }
            }

            i = text.length();

            for(int i = start; i < i; ++i) {
               buf.append(text.charAt(i));
            }

            return buf.toString();
         }
      } else {
         return text;
      }
   }

   public static String replacePlaceholders(@NotNull String string, @NotNull Map<String, Supplier<String>> placeholders) {
      if (string.isBlank()) {
         return string;
      } else {
         StringBuilder builder = new StringBuilder();
         int length = string.length();

         for(int index = 0; index < length; ++index) {
            if (index != length - 1) {
               char letter = string.charAt(index);
               if (letter == '%') {
                  int indexNext = string.indexOf(letter, index + 1);
                  if (indexNext != -1) {
                     String key = string.substring(index + 1, indexNext);
                     Supplier<String> supplier = (Supplier)placeholders.get(key);
                     if (supplier != null) {
                        builder.append((String)supplier.get());
                        index = indexNext;
                        continue;
                     }
                  }
               }

               builder.append(letter);
            }
         }

         return builder.toString();
      }
   }

   @Nullable
   public static String parseQuotedContent(@NotNull String string) {
      char quote = string.charAt(0);
      if (quote != '\'' && quote != '"') {
         return null;
      } else if (string.length() < 3) {
         return null;
      } else {
         StringBuilder builder = new StringBuilder();

         for(int index = 1; index < string.length(); ++index) {
            char letter = string.charAt(index);
            if (letter != '\\') {
               if (letter == quote) {
                  break;
               }

               builder.append(letter);
            }
         }

         return builder.toString();
      }
   }

   @NotNull
   public static <T extends Enum<T>> Optional<T> getEnum(String str, @NotNull Class<T> clazz) {
      try {
         return str == null ? Optional.empty() : Optional.of(Enum.valueOf(clazz, str.toUpperCase()));
      } catch (Exception var3) {
         return Optional.empty();
      }
   }

   @NotNull
   public static String inlineEnum(@NotNull Class<? extends Enum<?>> clazz, @NotNull String delimiter) {
      return String.join(delimiter, Lists.getEnums(clazz));
   }

   @NotNull
   public static Color getColor(@NotNull String str) {
      String[] rgb = str.split(",");
      int red = NumberUtil.getIntegerAbs(rgb[0]);
      if (red < 0) {
         red = Rnd.get(255);
      }

      int green = rgb.length >= 2 ? NumberUtil.getIntegerAbs(rgb[1]) : 0;
      if (green < 0) {
         green = Rnd.get(255);
      }

      int blue = rgb.length >= 3 ? NumberUtil.getIntegerAbs(rgb[2]) : 0;
      if (blue < 0) {
         blue = Rnd.get(255);
      }

      return Color.fromRGB(red, green, blue);
   }

   @NotNull
   public static String transformForID(@NotNull String str) {
      return transformForID(str, -1);
   }

   @NotNull
   public static String transformForID(@NotNull String str, int length) {
      char[] chars = str.toLowerCase().toCharArray();
      StringBuilder builder = new StringBuilder();

      for(int index = 0; index < chars.length && (length <= 0 || index < length); ++index) {
         char letter = chars[index];
         if (Character.isWhitespace(letter)) {
            builder.append("_");
         } else if (isValidIDChar(letter)) {
            builder.append(Character.toLowerCase(letter));
         }
      }

      return builder.toString();
   }

   private static boolean isValidIDChar(char c) {
      return c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '-';
   }

   @NotNull
   public static String lowerCaseUnderscore(@NotNull String str) {
      return lowerCaseUnderscore(str, -1);
   }

   @NotNull
   public static String lowerCaseUnderscore(@NotNull String str, int length) {
      return lowerCaseAndClean(str, ID_PATTERN, length);
   }

   @NotNull
   public static String lowerCaseUnderscoreStrict(@NotNull String str) {
      return lowerCaseUnderscoreStrict(str, -1);
   }

   @NotNull
   public static String lowerCaseUnderscoreStrict(@NotNull String str, int length) {
      return lowerCaseAndClean(str, ID_STRICT_PATTERN, length);
   }

   @NotNull
   private static String lowerCaseAndClean(@NotNull String str, @NotNull Pattern pattern, int length) {
      String clean = Colorizer.restrip(str).toLowerCase().replace(" ", "_");
      if (length > 0 && clean.length() > length) {
         clean = clean.substring(0, length);
      }

      TimedMatcher matcher = TimedMatcher.create(pattern, clean, 200L);
      return matcher.replaceAll("");
   }

   @NotNull
   public static String capitalizeUnderscored(@NotNull String str) {
      return capitalizeFully(str.replace("_", " "));
   }

   @NotNull
   public static String capitalizeFully(@NotNull String str) {
      return capitalize(str.toLowerCase());
   }

   @NotNull
   public static String capitalize(@NotNull String str) {
      if (str.isEmpty()) {
         return str;
      } else {
         int length = str.length();
         StringBuilder builder = new StringBuilder(length);
         boolean capitalizeNext = true;

         for(int index = 0; index < length; ++index) {
            char letter = str.charAt(index);
            if (Character.isWhitespace(letter)) {
               builder.append(letter);
               capitalizeNext = true;
            } else if (capitalizeNext) {
               builder.append(Character.toTitleCase(letter));
               capitalizeNext = false;
            } else {
               builder.append(letter);
            }
         }

         return builder.toString();
      }
   }

   @NotNull
   public static String capitalizeFirstLetter(@NotNull String original) {
      if (original.isEmpty()) {
         return original;
      } else {
         String var10000 = original.substring(0, 1).toUpperCase();
         return var10000 + original.substring(1);
      }
   }
}
