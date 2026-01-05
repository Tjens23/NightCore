package su.nightexpress.nightcore.command.experimental.impl;

import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.command.experimental.CommandContext;
import su.nightexpress.nightcore.command.experimental.argument.ParsedArguments;
import su.nightexpress.nightcore.command.experimental.builder.DirectNodeBuilder;
import su.nightexpress.nightcore.command.experimental.builder.NodeBuilder;
import su.nightexpress.nightcore.command.experimental.node.ChainedNode;
import su.nightexpress.nightcore.command.experimental.node.DirectNode;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.util.wrapper.UniPermission;

public class ReloadCommand {
   /** @deprecated */
   @Deprecated
   public static void inject(@NotNull NightCorePlugin plugin, @NotNull ChainedNode node, @NotNull UniPermission permission) {
      node.addChildren((NodeBuilder)builder(plugin, permission));
   }

   @NotNull
   public static DirectNodeBuilder builder(@NotNull NightCorePlugin plugin, @NotNull UniPermission permission) {
      return ((DirectNodeBuilder)((DirectNodeBuilder)DirectNode.builder(plugin, "reload").permission(permission)).description(CoreLang.COMMAND_RELOAD_DESC)).executes((context, arguments) -> {
         return execute(plugin, context, arguments);
      });
   }

   public static boolean execute(@NotNull NightCorePlugin plugin, @NotNull CommandContext context, @NotNull ParsedArguments arguments) {
      plugin.reload();
      return context.sendSuccess(CoreLang.COMMAND_RELOAD_DONE.getMessage(plugin));
   }
}
