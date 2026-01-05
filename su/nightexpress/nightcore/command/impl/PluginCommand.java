package su.nightexpress.nightcore.command.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.command.api.NightCommand;
import su.nightexpress.nightcore.command.api.NightPluginCommand;
import su.nightexpress.nightcore.util.Lists;

/** @deprecated */
@Deprecated
public abstract class PluginCommand<P extends NightCorePlugin> extends AbstractCommand<P> implements NightPluginCommand {
   private Command backend;
   private NightCommand defaultCommand;

   public PluginCommand(@NotNull P plugin, @NotNull String[] aliases) {
      this(plugin, aliases, (String)null);
   }

   public PluginCommand(@NotNull P plugin, @NotNull String[] aliases, @Nullable Permission permission) {
      super(plugin, aliases, permission);
   }

   public PluginCommand(@NotNull P plugin, @NotNull String[] aliases, @Nullable String permission) {
      super(plugin, aliases, permission);
   }

   public void addDefaultCommand(@NotNull NightCommand command) {
      this.addChildren(command);
      this.defaultCommand = command;
   }

   @Nullable
   public NightCommand getDefaultCommand() {
      return this.defaultCommand;
   }

   public Command getBackend() {
      return this.backend;
   }

   public void setBackend(@NotNull Command backend) {
      this.backend = backend;
   }

   @NotNull
   private NightCommand findChildren(@NotNull String[] args) {
      NightCommand command = this;

      NightCommand child;
      for(int childCount = 0; args.length > childCount; command = child) {
         child = ((NightCommand)command).getChildren(args[childCount++]);
         if (child == null) {
            break;
         }
      }

      return (NightCommand)command;
   }

   public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, String[] args) {
      NightCommand command = this.findChildren(args);
      if (command instanceof NightPluginCommand) {
         NightPluginCommand pluginCommand = (NightPluginCommand)command;
         if (pluginCommand.getDefaultCommand() != null) {
            command = pluginCommand.getDefaultCommand();
         }
      }

      command.execute(sender, label, args);
      return true;
   }

   public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, String[] args) {
      if (sender instanceof Player) {
         Player player = (Player)sender;
         if (args.length != 0) {
            NightCommand command = this.findChildren(args);
            if (!command.hasPermission(sender)) {
               return Collections.emptyList();
            }

            List<String> list = new ArrayList();
            if (!command.getChildrens().isEmpty()) {
               command.getChildrens().stream().filter((child) -> {
                  return child.hasPermission(sender);
               }).forEach((child) -> {
                  list.addAll(Arrays.asList(child.getAliases()));
               });
            } else {
               list.addAll(command.getTab(player, command.equals(this) ? args.length : args.length - 1, args));
            }

            return Lists.getSequentialMatches(list, args[args.length - 1]);
         }
      }

      return Collections.emptyList();
   }
}
