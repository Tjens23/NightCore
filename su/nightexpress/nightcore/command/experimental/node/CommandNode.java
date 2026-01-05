package su.nightexpress.nightcore.command.experimental.node;

import java.util.List;
import java.util.stream.Stream;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.command.experimental.CommandContext;
import su.nightexpress.nightcore.command.experimental.TabContext;

public abstract class CommandNode implements NodeExecutor {
   protected final NightCorePlugin plugin;
   protected final String name;
   protected final String[] aliases;
   protected final String description;
   protected final String permission;
   protected final boolean playerOnly;
   protected CommandNode parent;

   public CommandNode(@NotNull NightCorePlugin plugin, @NotNull String name, @NotNull String[] aliases, @NotNull String description, @Nullable String permission, boolean playerOnly) {
      this.plugin = plugin;
      this.name = name.toLowerCase();
      this.aliases = (String[])Stream.of(aliases).map(String::toLowerCase).toArray((x$0) -> {
         return new String[x$0];
      });
      this.description = description;
      this.permission = permission;
      this.playerOnly = playerOnly;
   }

   @NotNull
   public abstract List<String> getTab(@NotNull TabContext var1);

   public boolean run(@NotNull CommandContext context) {
      if (this.isPlayerOnly() && !(context.getSender() instanceof Player)) {
         context.errorPlayerOnly();
         return false;
      } else if (!this.hasPermission(context.getSender())) {
         context.errorPermission();
         return false;
      } else {
         return this.onRun(context);
      }
   }

   protected abstract boolean onRun(@NotNull CommandContext var1);

   public boolean hasPermission(@NotNull CommandSender sender) {
      return this.permission == null || sender.hasPermission(this.permission);
   }

   @NotNull
   public String getNameWithParents() {
      StringBuilder builder = new StringBuilder();

      for(CommandNode parent = this.getParent(); parent != null; parent = parent.getParent()) {
         if (!builder.isEmpty()) {
            builder.insert(0, " ");
         }

         builder.insert(0, parent.getName());
      }

      builder.append(" ").append(this.getName());
      return builder.toString().strip();
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   @NotNull
   public String[] getAliases() {
      return this.aliases;
   }

   @NotNull
   public String getUsage() {
      return "";
   }

   @NotNull
   public String getDescription() {
      return this.description;
   }

   @Nullable
   public CommandNode getParent() {
      return this.parent;
   }

   protected void setParent(@Nullable CommandNode parent) {
      this.parent = parent;
   }

   @Nullable
   public String getPermission() {
      return this.permission;
   }

   public boolean isPlayerOnly() {
      return this.playerOnly;
   }
}
