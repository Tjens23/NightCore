package su.nightexpress.nightcore.command.experimental.node;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.command.experimental.CommandContext;
import su.nightexpress.nightcore.command.experimental.TabContext;
import su.nightexpress.nightcore.command.experimental.argument.CommandArgument;
import su.nightexpress.nightcore.command.experimental.argument.ParsedArgument;
import su.nightexpress.nightcore.command.experimental.argument.ParsedArguments;
import su.nightexpress.nightcore.command.experimental.builder.DirectNodeBuilder;
import su.nightexpress.nightcore.command.experimental.flag.CommandFlag;
import su.nightexpress.nightcore.command.experimental.flag.ContentFlag;
import su.nightexpress.nightcore.core.CoreLang;

public class DirectNode extends CommandNode implements DirectExecutor {
   private final List<CommandArgument<?>> arguments;
   private final Map<String, CommandFlag> flags;
   private final DirectExecutor executor;
   private final int requiredArguments;

   public DirectNode(@NotNull NightCorePlugin plugin, @NotNull String name, @NotNull String[] aliases, @NotNull String description, @Nullable String permission, boolean playerOnly, @NotNull List<CommandArgument<?>> arguments, @NotNull Map<String, CommandFlag> flags, @NotNull DirectExecutor executor) {
      super(plugin, name, aliases, description, permission, playerOnly);
      this.arguments = Collections.unmodifiableList(arguments);
      this.flags = Collections.unmodifiableMap(flags);
      this.executor = executor;
      this.requiredArguments = (int)this.arguments.stream().filter(CommandArgument::isRequired).count();
   }

   @NotNull
   public static DirectNodeBuilder builder(@NotNull NightCorePlugin plugin, @NotNull String... aliases) {
      return new DirectNodeBuilder(plugin, aliases);
   }

   public boolean execute(@NotNull CommandContext context, @NotNull ParsedArguments arguments) {
      return this.executor.execute(context, arguments);
   }

   protected boolean onRun(@NotNull CommandContext context) {
      CommandSender sender = context.getSender();
      String[] args = context.getArgs();
      int index = context.getArgumentIndex();
      ParsedArguments parsedArguments = new ParsedArguments();
      Iterator var6 = this.arguments.iterator();

      while(var6.hasNext()) {
         CommandArgument<?> argument = (CommandArgument)var6.next();
         if (index >= args.length) {
            break;
         }

         if (!argument.hasPermission(sender)) {
            context.errorPermission();
            return false;
         }

         String arg;
         if (argument.isComplex()) {
            arg = (String)Stream.of(args).skip((long)index).collect(Collectors.joining(" "));
         } else {
            arg = args[index++];
         }

         ParsedArgument<?> parsedArgument = argument.parse(arg, context);
         if (parsedArgument == null) {
            return context.sendFailure(argument.getFailureMessage().replace("%value%", (Object)arg).replace("%name%", (Object)argument.getLocalized()));
         }

         parsedArguments.add(argument, parsedArgument);
      }

      if (parsedArguments.getArgumentMap().size() < this.requiredArguments) {
         return context.sendFailure(CoreLang.ERROR_COMMAND_USAGE.getMessage(this.plugin).replace("%command_label%", (Object)this.getNameWithParents()).replace("%command_usage%", (Object)this.getUsage()).replace("%command_description%", (Object)this.getDescription()));
      } else {
         if (!this.flags.isEmpty() && index < args.length) {
            for(int flagIndex = index; flagIndex < args.length; ++flagIndex) {
               String arg = args[flagIndex];
               if (arg.charAt(0) == '-') {
                  int delimiterIndex = arg.indexOf(61);
                  boolean hasDelimiter = delimiterIndex != -1;
                  String flagName = (hasDelimiter ? arg.substring(0, delimiterIndex) : arg).substring(1);
                  CommandFlag flag = this.getFlag(flagName);
                  if (flag != null && !parsedArguments.hasFlag(flag) && flag.hasPermission(sender)) {
                     if (flag instanceof ContentFlag) {
                        ContentFlag<?> contentFlag = (ContentFlag)flag;
                        if (hasDelimiter) {
                           String content = arg.substring(delimiterIndex + 1);
                           if (!content.isEmpty()) {
                              ParsedArgument<?> parsed = contentFlag.parse(content, context);
                              if (parsed == null) {
                                 context.send(CoreLang.ERROR_COMMAND_PARSE_FLAG.getMessage().replace("%value%", (Object)content).replace("%name%", (Object)flag.getName()));
                              } else {
                                 parsedArguments.addFlag(flag, parsed);
                              }
                           }
                        }
                     } else {
                        parsedArguments.addFlag(flag, new ParsedArgument(true));
                     }
                  }
               }
            }
         }

         return this.execute(context, parsedArguments);
      }
   }

   @NotNull
   public List<String> getTab(@NotNull TabContext context) {
      if (this.isPlayerOnly() && context.getPlayer() == null) {
         return Collections.emptyList();
      } else {
         int index = context.getArgs().length - (context.getIndex() + 1);
         CommandArgument latestArgument;
         if (index >= this.arguments.size()) {
            if (!this.arguments.isEmpty()) {
               latestArgument = (CommandArgument)this.arguments.get(this.arguments.size() - 1);
               if (latestArgument.isComplex()) {
                  return this.getArgumentSamples(latestArgument, context);
               }
            }

            List<String> samples = new ArrayList();
            this.getFlags().forEach((commandFlag) -> {
               if (commandFlag.hasPermission(context.getSender())) {
                  if (commandFlag instanceof ContentFlag) {
                     ContentFlag<?> contentFlag = (ContentFlag)commandFlag;
                     samples.add(contentFlag.getSampled());
                  } else {
                     samples.add(commandFlag.getPrefixed());
                  }

               }
            });
            return samples;
         } else {
            latestArgument = (CommandArgument)this.arguments.get(index);
            return this.getArgumentSamples(latestArgument, context);
         }
      }
   }

   private List<String> getArgumentSamples(@NotNull CommandArgument<?> argument, @NotNull TabContext context) {
      return !argument.hasPermission(context.getSender()) ? Collections.emptyList() : argument.getSamples(context);
   }

   @NotNull
   public String getUsage() {
      StringBuilder labelBuilder = new StringBuilder();
      this.arguments.forEach((argument) -> {
         if (!labelBuilder.isEmpty()) {
            labelBuilder.append(" ");
         }

         labelBuilder.append(argument.getLocalized());
      });
      StringBuilder flagBuilder = new StringBuilder();
      this.flags.values().forEach((commandFlag) -> {
         if (!flagBuilder.isEmpty()) {
            flagBuilder.append(" ");
         }

         flagBuilder.append(commandFlag.getPrefixedFormatted());
      });
      if (!flagBuilder.isEmpty()) {
         labelBuilder.append(" ").append(flagBuilder);
      }

      return labelBuilder.toString();
   }

   @NotNull
   public List<CommandArgument<?>> getArguments() {
      return this.arguments;
   }

   @Nullable
   public CommandFlag getFlag(@NotNull String name) {
      return (CommandFlag)this.flags.get(name.toLowerCase());
   }

   @NotNull
   public Collection<CommandFlag> getFlags() {
      return this.flags.values();
   }
}
