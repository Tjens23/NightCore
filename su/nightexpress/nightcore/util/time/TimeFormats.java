package su.nightexpress.nightcore.util.time;

import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.language.entry.LangString;
import su.nightexpress.nightcore.util.NumberUtil;
import su.nightexpress.nightcore.util.TimeUtil;

public class TimeFormats {
   private static final DateTimeFormatter DIGITAL_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

   @NotNull
   public static String formatDuration(long until, @NotNull TimeFormatType formatType) {
      return formatAmount(until - System.currentTimeMillis(), formatType);
   }

   @NotNull
   public static String formatSince(long since, @NotNull TimeFormatType formatType) {
      return formatAmount(System.currentTimeMillis() - since, formatType);
   }

   @NotNull
   public static String formatAmount(long millis, @NotNull TimeFormatType formatType) {
      String var10000;
      switch(formatType) {
      case LITERAL:
         var10000 = toLiteral(millis);
         break;
      case DIGITAL:
         var10000 = toDigital(millis);
         break;
      case SECONDS:
         var10000 = toSeconds(millis);
         break;
      default:
         throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   @NotNull
   public static String toDigital(long millis) {
      return TimeUtil.getLocalTimeOf(millis).format(DIGITAL_FORMATTER);
   }

   @NotNull
   public static String toSeconds(long millis) {
      long whole = TimeUnit.MILLISECONDS.toSeconds(millis);
      return whole > 0L ? String.valueOf(whole) : NumberUtil.format((double)millis / 1000.0D);
   }

   @NotNull
   public static String toLiteral(long millis) {
      TimeUnit[] units = new TimeUnit[]{TimeUnit.DAYS, TimeUnit.HOURS, TimeUnit.MINUTES, TimeUnit.SECONDS};
      long[] scales = new long[]{0L, 24L, 60L, 60L};
      LangString[] literals = new LangString[]{CoreLang.TIME_DAY, CoreLang.TIME_HOUR, CoreLang.TIME_MINUTE, CoreLang.TIME_SECOND};
      String delimiter = CoreLang.TIME_DELIMITER.getString();
      StringBuilder str = new StringBuilder();

      for(int index = 0; index < units.length; ++index) {
         TimeUnit unit = units[index];
         long scale = scales[index];
         LangString literal = literals[index];
         long converted = unit.convert(millis, TimeUnit.MILLISECONDS);
         long result = scale != 0L ? converted % scale : converted;
         if (result > 0L) {
            if (!str.isEmpty()) {
               str.append(delimiter);
            }

            str.append(literal.getString().replace("%amount%", String.valueOf(result)));
         }
      }

      return str.toString();
   }
}
