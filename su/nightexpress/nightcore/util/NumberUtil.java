package su.nightexpress.nightcore.util;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.core.CoreConfig;
import su.nightexpress.nightcore.util.number.CompactNumber;
import su.nightexpress.nightcore.util.number.NumberShortcut;
import su.nightexpress.nightcore.util.wrapper.UniFormatter;

public class NumberUtil {
   private static final TreeMap<Integer, String> ROMAN_MAP = new TreeMap();

   @NotNull
   public static UniFormatter getNumberFormat() {
      return (UniFormatter)CoreConfig.NUMBER_FORMAT.get();
   }

   @NotNull
   public static List<NumberShortcut> getNumberShortcuts() {
      return ((Map)CoreConfig.NUMBER_SHORTCUT_LIST.get()).values().stream().sorted(Comparator.comparing(NumberShortcut::getMagnitude)).toList();
   }

   public static double round(double value) {
      return round(value, 2);
   }

   public static double round(double value, int scale) {
      return (new BigDecimal(value)).setScale(scale, getNumberFormat().getRounding()).doubleValue();
   }

   @NotNull
   public static String format(double value) {
      return getNumberFormat().format(value);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static String compact(double value) {
      return formatCompact(value);
   }

   @NotNull
   public static String formatCompact(double value) {
      return asCompact(value).format();
   }

   @NotNull
   public static CompactNumber asCompact(double value) {
      boolean negative = value < 0.0D;
      value = Math.abs(value);
      List<NumberShortcut> shortcuts = getNumberShortcuts();
      int step = (Integer)CoreConfig.NUMBER_SHORTCUT_STEP.get();
      int index = -1;

      for(int maxIndex = shortcuts.size() - 1; value / (double)step >= 1.0D && index < maxIndex; ++index) {
         value /= (double)step;
      }

      double result = negative ? -value : value;
      NumberShortcut shortcut = index < 0 ? null : (NumberShortcut)shortcuts.get(index);
      return new CompactNumber(result, shortcut);
   }

   public static double getDoubleCompact(@NotNull String input) {
      return (Double)parseCompact(input).orElse(0.0D);
   }

   public static double getDoubleCompactAbs(@NotNull String input) {
      return Math.abs(getDoubleCompact(input));
   }

   public static double getIntCompact(@NotNull String input) {
      return (double)(Integer)parseIntCompact(input).orElse(0);
   }

   public static double getIntCompactAbs(@NotNull String input) {
      return Math.abs(getIntCompact(input));
   }

   public static Optional<Integer> parseIntCompact(@NotNull String input) {
      return parseCompact(input).map(Double::intValue);
   }

   @NotNull
   public static Optional<Double> parseCompact(@NotNull String input) {
      input = input.toLowerCase();
      double multiplier = 1.0D;
      List<NumberShortcut> shortcuts = getNumberShortcuts();
      Iterator var4 = shortcuts.iterator();

      while(var4.hasNext()) {
         NumberShortcut shortcut = (NumberShortcut)var4.next();
         int index = input.indexOf(shortcut.getSymbol());
         if (index >= 0) {
            input = input.substring(0, index);
            multiplier = shortcut.getMultiplier();
            break;
         }
      }

      Optional<Double> optional = parseDouble(input);
      if (optional.isEmpty()) {
         return Optional.empty();
      } else {
         double value = (Double)optional.get() * multiplier;
         return !Double.isInfinite(value) && !Double.isNaN(value) ? Optional.of(value) : Optional.empty();
      }
   }

   @NotNull
   public static String toRoman(int number) {
      if (number <= 0) {
         return String.valueOf(number);
      } else {
         int key = (Integer)ROMAN_MAP.floorKey(number);
         if (number == key) {
            return (String)ROMAN_MAP.get(number);
         } else {
            String var10000 = (String)ROMAN_MAP.get(key);
            return var10000 + toRoman(number - key);
         }
      }
   }

   public static float clamp(float value, float min, float max) {
      return Math.max(min, Math.min(max, value));
   }

   public static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   public static double clamp(double value, double min, double max) {
      return Math.max(min, Math.min(max, value));
   }

   public static int[] splitIntoParts(int whole, int parts) {
      int[] arr = new int[parts];
      int remain = whole;
      int partsLeft = parts;

      for(int i = 0; partsLeft > 0; ++i) {
         int size = (remain + partsLeft - 1) / partsLeft;
         arr[i] = size;
         remain -= size;
         --partsLeft;
      }

      return arr;
   }

   /** @deprecated */
   @Deprecated
   public static double getDouble(@NotNull String input) {
      return getDoubleAbs(input);
   }

   /** @deprecated */
   @Deprecated
   public static double getDouble(@NotNull String input, double defaultValue) {
      return getDoubleAbs(input, defaultValue);
   }

   public static double getDoubleAbs(@NotNull String input) {
      return getDoubleAbs(input, 0.0D);
   }

   public static double getDoubleAbs(@NotNull String input, double defaultValue) {
      return Math.abs(getAnyDouble(input, defaultValue));
   }

   public static double getAnyDouble(@NotNull String input, double defaultValue) {
      return (Double)parseDouble(input).orElse(defaultValue);
   }

   /** @deprecated */
   @Deprecated
   public static int getInteger(@NotNull String input) {
      return getIntegerAbs(input);
   }

   /** @deprecated */
   @Deprecated
   public static int getInteger(@NotNull String input, int defaultValue) {
      return getIntegerAbs(input, defaultValue);
   }

   public static int getIntegerAbs(@NotNull String input) {
      return getIntegerAbs(input, 0);
   }

   public static int getIntegerAbs(@NotNull String input, int defaultValue) {
      return Math.abs(getAnyInteger(input, defaultValue));
   }

   public static int getAnyInteger(@NotNull String input, int defaultValue) {
      return (Integer)parseInteger(input).orElse(defaultValue);
   }

   @NotNull
   public static Optional<Integer> parseInteger(@NotNull String input) {
      try {
         return Optional.of(Integer.parseInt(input));
      } catch (NumberFormatException var2) {
         return Optional.empty();
      }
   }

   @NotNull
   public static Optional<Double> parseDouble(@NotNull String input) {
      try {
         double amount = Double.parseDouble(input);
         return !Double.isNaN(amount) && !Double.isInfinite(amount) ? Optional.of(amount) : Optional.empty();
      } catch (NumberFormatException var3) {
         return Optional.empty();
      }
   }

   public static int[] getIntArray(@NotNull String str) {
      String[] split = str.split(",");
      int[] array = new int[split.length];

      for(int index = 0; index < split.length; ++index) {
         try {
            array[index] = Integer.parseInt(split[index].trim());
         } catch (NumberFormatException var5) {
            array[index] = 0;
         }
      }

      return array;
   }

   static {
      ROMAN_MAP.put(1000, "M");
      ROMAN_MAP.put(900, "CM");
      ROMAN_MAP.put(500, "D");
      ROMAN_MAP.put(400, "CD");
      ROMAN_MAP.put(100, "C");
      ROMAN_MAP.put(90, "XC");
      ROMAN_MAP.put(50, "L");
      ROMAN_MAP.put(40, "XL");
      ROMAN_MAP.put(10, "X");
      ROMAN_MAP.put(9, "IX");
      ROMAN_MAP.put(5, "V");
      ROMAN_MAP.put(4, "IV");
      ROMAN_MAP.put(1, "I");
   }
}
