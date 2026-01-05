package su.nightexpress.nightcore.command.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.command.CommandFlag;
import su.nightexpress.nightcore.command.CommandResult;
import su.nightexpress.nightcore.command.api.NightCommand;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.core.CorePerms;
import su.nightexpress.nightcore.util.placeholder.PlaceholderMap;

/** @deprecated */
@Deprecated
public abstract class AbstractCommand<P extends NightCorePlugin> implements NightCommand {
   protected final P plugin;
   private final String[] aliases;
   private final Map<String, NightCommand> childrens;
   private final Map<String, CommandFlag<?>> commandFlags;
   private final PlaceholderMap placeholderMap;
   private NightCommand parent;
   private String permission;
   private String usage;
   private String description;
   private boolean playerOnly;

   public AbstractCommand(@NotNull P plugin, @NotNull String[] aliases) {
      this(plugin, aliases, (String)null);
   }

   public AbstractCommand(@NotNull P plugin, @NotNull String[] aliases, @Nullable Permission permission) {
      this(plugin, aliases, permission == null ? null : permission.getName());
   }

   public AbstractCommand(@NotNull P plugin, @NotNull String[] aliases, @Nullable String permission) {
      this.plugin = plugin;
      this.aliases = (String[])Stream.of(aliases).map(String::toLowerCase).toArray((x$0) -> {
         return new String[x$0];
      });
      this.permission = permission;
      this.childrens = new TreeMap();
      this.commandFlags = new HashMap();
      this.placeholderMap = (new PlaceholderMap()).add("%command_description%", this::getDescription).add("%command_usage%", this::getUsage).add("%command_label%", this::getLabelWithParents);
   }

   @NotNull
   public PlaceholderMap getPlaceholders() {
      return this.placeholderMap;
   }

   protected abstract void onExecute(@NotNull CommandSender var1, @NotNull CommandResult var2);

   @NotNull
   public List<String> getTab(@NotNull Player player, int arg, @NotNull String[] args) {
      return player.hasPermission(CorePerms.COMMAND_FLAGS) ? this.getFlags().stream().map(CommandFlag::getNamePrefixed).toList() : Collections.emptyList();
   }

   public final void execute(@NotNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
      if (this.isPlayerOnly() && !(sender instanceof Player)) {
         this.errorSender(sender);
      } else if (!this.hasPermission(sender)) {
         this.errorPermission(sender);
      } else {
         List<String> cleanArgs = new ArrayList();
         Map<CommandFlag<?>, StringBuilder> flagContent = new HashMap();
         CommandFlag<?> lastFlag = null;
         String[] var7 = args;
         int var8 = args.length;

         for(int var9 = 0; var9 < var8; ++var9) {
            String arg = var7[var9];
            CommandFlag<?> found = arg.charAt(0) == '-' ? this.getFlag(arg.substring(1)) : null;
            if (found != null) {
               flagContent.put(found, new StringBuilder());
               lastFlag = found;
            } else if (lastFlag != null) {
               StringBuilder builder = (StringBuilder)flagContent.get(lastFlag);
               if (!builder.isEmpty()) {
                  builder.append(" ");
               }

               builder.append(arg);
            } else {
               cleanArgs.add(arg);
            }
         }

         if (!sender.hasPermission(CorePerms.COMMAND_FLAGS)) {
            flagContent.clear();
         }

         CommandResult result = new CommandResult(label, (String[])cleanArgs.toArray(new String[0]), flagContent);
         this.onExecute(sender, result);
      }
   }

   public final void addChildren(@NotNull NightCommand children) {
      if (children.getParent() == null) {
         Stream.of(children.getAliases()).forEach((alias) -> {
            this.childrens.put(alias, children);
         });
         children.setParent(this);
      }
   }

   public final void removeChildren(@NotNull String alias) {
      this.childrens.keySet().removeIf((key) -> {
         return key.equalsIgnoreCase(alias);
      });
   }

   @Nullable
   public NightCommand getParent() {
      return this.parent;
   }

   public void setParent(@Nullable NightCommand parent) {
      this.parent = parent;
   }

   @Nullable
   public final NightCommand getChildren(@NotNull String alias) {
      return (NightCommand)this.childrens.get(alias);
   }

   @NotNull
   public Collection<NightCommand> getChildrens() {
      return this.childrens.values();
   }

   @NotNull
   public final String[] getAliases() {
      return this.aliases;
   }

   @Nullable
   public final String getPermission() {
      return this.permission;
   }

   public void setPermission(@Nullable String permission) {
      this.permission = permission;
   }

   @Nullable
   public CommandFlag<?> getFlag(@NotNull String name) {
      return (CommandFlag)this.commandFlags.get(name.toLowerCase());
   }

   public void addFlag(@NotNull CommandFlag<?> flag) {
      this.commandFlags.put(flag.getName(), flag);
   }

   @NotNull
   public Collection<CommandFlag<?>> getFlags() {
      return this.commandFlags.values();
   }

   @NotNull
   public String getUsage() {
      return this.usage == null ? "" : this.usage;
   }

   public void setUsage(@NotNull String usage) {
      this.usage = usage;
   }

   @NotNull
   public String getDescription() {
      return this.description == null ? "" : this.description;
   }

   public void setDescription(@NotNull String description) {
      this.description = description;
   }

   public boolean isPlayerOnly() {
      return this.playerOnly;
   }

   public void setPlayerOnly(boolean playerOnly) {
      this.playerOnly = playerOnly;
   }

   protected final void errorUsage(@NotNull CommandSender sender) {
      CoreLang.ERROR_COMMAND_USAGE.getMessage(this.plugin).replace(this.replacePlaceholders()).send(sender);
   }

   protected final void errorPermission(@NotNull CommandSender sender) {
      CoreLang.ERROR_NO_PERMISSION.getMessage(this.plugin).send(sender);
   }

   protected final void errorPlayer(@NotNull CommandSender sender) {
      CoreLang.ERROR_INVALID_PLAYER.getMessage(this.plugin).send(sender);
   }

   protected final void errorSender(@NotNull CommandSender sender) {
      CoreLang.ERROR_COMMAND_PLAYER_ONLY.getMessage(this.plugin).send(sender);
   }

   protected final void errorNumber(@NotNull CommandSender sender, @NotNull String from) {
      CoreLang.ERROR_INVALID_NUMBER.getMessage(this.plugin).replace("%value%", (Object)from).send(sender);
   }
}
