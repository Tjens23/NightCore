package su.nightexpress.nightcore.util.text.tag;

import java.awt.Color;
import org.jetbrains.annotations.NotNull;

public class TagUtils {
   @NotNull
   public static Color colorFromHexString(@NotNull String string) {
      return colorFromHexString(string, Color.WHITE);
   }

   @NotNull
   public static Color colorFromHexString(@NotNull String string, @NotNull Color fallback) {
      if (string.charAt(0) != '#') {
         string = "#" + string;
      }

      try {
         return Color.decode(string);
      } catch (NumberFormatException var3) {
         var3.printStackTrace();
         return fallback;
      }
   }

   @NotNull
   public static String colorToHexString(@NotNull Color color) {
      String var10000 = Integer.toHexString(color.getRGB());
      return "#" + var10000.substring(2);
   }
}
