package su.nightexpress.nightcore.command;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightPlugin;
import su.nightexpress.nightcore.command.api.NightPluginCommand;
import su.nightexpress.nightcore.command.base.HelpSubCommand;
import su.nightexpress.nightcore.command.experimental.ImprovedCommands;
import su.nightexpress.nightcore.command.experimental.RootCommand;
import su.nightexpress.nightcore.command.experimental.ServerCommand;
import su.nightexpress.nightcore.command.experimental.node.ChainedNode;
import su.nightexpress.nightcore.command.impl.BaseCommand;
import su.nightexpress.nightcore.manager.SimpleManager;
import su.nightexpress.nightcore.util.CommandUtil;
import su.nightexpress.nightcore.util.Lists;

public class CommandManager extends SimpleManager<NightPlugin> {
   private final Set<NightPluginCommand> commands = new HashSet();
   private final Set<ServerCommand> serverCommands = new HashSet();
   private BaseCommand mainCommand;
   private RootCommand<NightPlugin, ChainedNode> rootCommand;

   public CommandManager(@NotNull NightPlugin plugin) {
      super(plugin);
   }

   public void onLoad() {
      String[] aliases = ((NightPlugin)this.plugin).getCommandAliases();
      if (aliases != null && aliases.length != 0) {
         if (this.plugin instanceof ImprovedCommands) {
            this.rootCommand = RootCommand.chained((NightPlugin)this.plugin, (String[])aliases, (builder) -> {
               builder.localized(((NightPlugin)this.plugin).getNameLocalized());
            });
            this.registerCommand((ServerCommand)this.rootCommand);
         } else {
            this.mainCommand = new BaseCommand(this.plugin);
            this.mainCommand.addDefaultCommand(new HelpSubCommand(this.plugin));
            this.registerCommand((NightPluginCommand)this.mainCommand);
         }

      } else {
         ((NightPlugin)this.plugin).error("Could not register plugin commands!");
      }
   }

   public void onShutdown() {
      this.serverCommands.forEach(ServerCommand::unregister);
      this.serverCommands.clear();
      Iterator var1 = (new HashSet(this.getCommands())).iterator();

      while(var1.hasNext()) {
         NightPluginCommand command = (NightPluginCommand)var1.next();
         this.unregisterCommand(command);
         command.getChildrens().clear();
      }

      this.getCommands().clear();
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public Set<NightPluginCommand> getCommands() {
      return this.commands;
   }

   @NotNull
   public Set<ServerCommand> getServerCommands() {
      return this.serverCommands;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public BaseCommand getMainCommand() {
      return this.mainCommand;
   }

   @NotNull
   public RootCommand<NightPlugin, ChainedNode> getRootCommand() {
      return this.rootCommand;
   }

   @Nullable
   public NightPluginCommand getCommand(@NotNull String alias) {
      return (NightPluginCommand)this.getCommands().stream().filter((command) -> {
         return Lists.contains(command.getAliases(), alias);
      }).findFirst().orElse((Object)null);
   }

   @Nullable
   public ServerCommand getServerCommand(@NotNull String alias) {
      return (ServerCommand)this.serverCommands.stream().filter((command) -> {
         return command.getNode().getName().equalsIgnoreCase(alias) || Lists.contains(command.getNode().getAliases(), alias);
      }).findFirst().orElse((Object)null);
   }

   /** @deprecated */
   @Deprecated
   public void registerCommand(@NotNull NightPluginCommand command) {
      if (this.commands.add(command)) {
         CommandUtil.register(this.plugin, (NightPluginCommand)command);
      }

   }

   public boolean unregisterCommand(@NotNull String alias) {
      NightPluginCommand command = this.getCommand(alias);
      return command != null ? this.unregisterCommand(command) : false;
   }

   /** @deprecated */
   @Deprecated
   public boolean unregisterCommand(@NotNull NightPluginCommand command) {
      return this.commands.remove(command) ? CommandUtil.unregister(command.getAliases()[0]) : false;
   }

   public void registerCommand(@NotNull ServerCommand command) {
      if (!this.serverCommands.contains(command) && command.register()) {
         this.serverCommands.add(command);
      }

   }

   public boolean unregisterServerCommand(@NotNull String alias) {
      ServerCommand command = this.getServerCommand(alias);
      return command != null ? this.unregisterCommand(command) : false;
   }

   public boolean unregisterCommand(@NotNull ServerCommand command) {
      return this.serverCommands.remove(command) && command.unregister();
   }
}
