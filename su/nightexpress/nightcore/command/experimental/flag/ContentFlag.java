package su.nightexpress.nightcore.command.experimental.flag;

import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.command.experimental.CommandContext;
import su.nightexpress.nightcore.command.experimental.argument.ArgumentParser;
import su.nightexpress.nightcore.command.experimental.argument.ParsedArgument;
import su.nightexpress.nightcore.command.experimental.builder.ContentFlagBuilder;

public class ContentFlag<T> extends CommandFlag {
   private final ArgumentParser<T> parser;
   private final String sample;

   public ContentFlag(@NotNull String name, @NotNull ArgumentParser<T> parser, @Nullable String sample, @Nullable String permission) {
      super(name, permission);
      this.parser = parser;
      this.sample = sample == null ? "" : sample;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static <T> ContentFlagBuilder<T> builder(@NotNull String name, @NotNull Function<String, T> parser) {
      return builder(name, (string, context) -> {
         return parser.apply(string);
      });
   }

   @NotNull
   public static <T> ContentFlagBuilder<T> builder(@NotNull String name, @NotNull ArgumentParser<T> parser) {
      return new ContentFlagBuilder(name, parser);
   }

   @Nullable
   public ParsedArgument<T> parse(@NotNull String str, @NotNull CommandContext context) {
      T result = this.parser.parse(str, context);
      return result == null ? null : new ParsedArgument(result);
   }

   @NotNull
   public String getSampled() {
      String var10000 = this.getPrefixed();
      return var10000 + "=" + this.getSample();
   }

   @NotNull
   public ArgumentParser<T> getParser() {
      return this.parser;
   }

   @NotNull
   public String getSample() {
      return this.sample;
   }
}
