package su.nightexpress.nightcore.util;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.command.api.NightPluginCommand;
import su.nightexpress.nightcore.command.experimental.CommandContext;
import su.nightexpress.nightcore.command.experimental.argument.ParsedArguments;
import su.nightexpress.nightcore.command.impl.WrappedCommand;
import su.nightexpress.nightcore.util.text.NightMessage;

public class CommandUtil {
   @NotNull
   private static SimpleCommandMap getCommandMap() {
      return Version.software().getCommandMap();
   }

   /** @deprecated */
   @Deprecated
   public static void register(@NotNull Plugin plugin, @NotNull NightPluginCommand command) {
      WrappedCommand wrappedCommand = new WrappedCommand(plugin, command);
      if (getCommandMap().register(plugin.getName(), wrappedCommand)) {
         command.setBackend(wrappedCommand);
      }

   }

   public static boolean register(@NotNull Plugin plugin, @NotNull WrappedCommand wrappedCommand) {
      return getCommandMap().register(plugin.getName(), wrappedCommand);
   }

   public static boolean unregister(@NotNull String name) {
      Command command = (Command)getCommand(name).orElse((Object)null);
      if (command == null) {
         return false;
      } else {
         SimpleCommandMap commandMap = getCommandMap();
         Map<String, Command> knownCommands = Version.software().getKnownCommands(commandMap);
         return !command.unregister(commandMap) ? false : knownCommands.keySet().removeIf((key) -> {
            return key.equalsIgnoreCase(command.getName()) || command.getAliases().contains(key);
         });
      }
   }

   @NotNull
   public static Set<String> getAliases(@NotNull String name) {
      return getAliases(name, false);
   }

   @NotNull
   public static Set<String> getAliases(@NotNull String name, boolean inclusive) {
      Command command = (Command)getCommand(name).orElse((Object)null);
      if (command == null) {
         return Collections.emptySet();
      } else {
         Set<String> aliases = new HashSet(command.getAliases());
         if (inclusive) {
            aliases.add(command.getName());
         }

         return aliases;
      }
   }

   @NotNull
   public static Optional<Command> getCommand(@NotNull String name) {
      return getCommandMap().getCommands().stream().filter((command) -> {
         return command.getName().equalsIgnoreCase(name) || command.getLabel().equalsIgnoreCase(name) || command.getAliases().contains(name);
      }).findFirst();
   }

   @NotNull
   public static String getCommandName(@NotNull String str) {
      String name = NightMessage.stripAll(str).split(" ")[0].substring(1);
      String[] pluginPrefix = name.split(":");
      if (pluginPrefix.length == 2) {
         name = pluginPrefix[1];
      }

      return name;
   }

   @Nullable
   public static Player getPlayerOrSender(@NotNull CommandContext context, @NotNull ParsedArguments arguments, @NotNull String name) {
      Player player;
      if (arguments.hasArgument(name)) {
         player = arguments.getPlayerArgument(name);
      } else {
         if (context.getExecutor() == null) {
            context.errorPlayerOnly();
            return null;
         }

         player = context.getExecutor();
      }

      return player;
   }
}
