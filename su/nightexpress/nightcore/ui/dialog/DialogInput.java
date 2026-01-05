package su.nightexpress.nightcore.ui.dialog;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.util.NumberUtil;
import su.nightexpress.nightcore.util.StringUtil;
import su.nightexpress.nightcore.util.text.NightMessage;

public class DialogInput {
   private final String text;
   private final String textRaw;
   private final String textLegacy;

   public DialogInput(@NotNull String text) {
      this.text = text;
      this.textRaw = NightMessage.stripAll(text);
      this.textLegacy = NightMessage.asLegacy(text);
   }

   public int asIntAbs() {
      return this.asIntAbs(0);
   }

   public int asIntAbs(int def) {
      return NumberUtil.getIntegerAbs(this.textRaw, def);
   }

   public int asInt(int def) {
      return NumberUtil.getAnyInteger(this.textRaw, def);
   }

   public double asDoubleAbs() {
      return this.asDoubleAbs(0.0D);
   }

   public double asDoubleAbs(double def) {
      return NumberUtil.getDoubleAbs(this.textRaw, def);
   }

   public double asDouble(double def) {
      return NumberUtil.getAnyDouble(this.textRaw, def);
   }

   @Nullable
   public <E extends Enum<E>> E asEnum(@NotNull Class<E> clazz) {
      return (Enum)StringUtil.getEnum(this.textRaw, clazz).orElse((Object)null);
   }

   @NotNull
   public <E extends Enum<E>> E asEnum(@NotNull Class<E> clazz, @NotNull E def) {
      return (Enum)StringUtil.getEnum(this.textRaw, clazz).orElse(def);
   }

   @NotNull
   public String getText() {
      return this.text;
   }

   @NotNull
   public String getTextRaw() {
      return this.textRaw;
   }

   @NotNull
   public String getTextLegacy() {
      return this.textLegacy;
   }
}
