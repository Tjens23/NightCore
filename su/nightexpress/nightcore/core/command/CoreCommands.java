package su.nightexpress.nightcore.core.command;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCore;
import su.nightexpress.nightcore.command.experimental.CommandContext;
import su.nightexpress.nightcore.command.experimental.argument.ArgumentTypes;
import su.nightexpress.nightcore.command.experimental.argument.ParsedArguments;
import su.nightexpress.nightcore.command.experimental.builder.DirectNodeBuilder;
import su.nightexpress.nightcore.command.experimental.builder.NodeBuilder;
import su.nightexpress.nightcore.command.experimental.impl.ReloadCommand;
import su.nightexpress.nightcore.command.experimental.node.ChainedNode;
import su.nightexpress.nightcore.command.experimental.node.DirectNode;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.core.CorePerms;
import su.nightexpress.nightcore.integration.VaultHook;
import su.nightexpress.nightcore.util.Colorizer;
import su.nightexpress.nightcore.util.ItemNbt;
import su.nightexpress.nightcore.util.Placeholders;
import su.nightexpress.nightcore.util.Plugins;
import su.nightexpress.nightcore.util.text.NightMessage;
import su.nightexpress.nightcore.util.text.tag.Tags;
import su.nightexpress.nightcore.util.text.tag.impl.ColorTag;
import su.nightexpress.nightcore.util.text.tag.impl.FontStyleTag;

public class CoreCommands {
   private static final String CMD_CHECKPERM = "checkperm";
   private static final String ARG_PLAYER = "player";

   public static void load(@NotNull NightCore core) {
      ChainedNode root = core.getRootNode();
      if (Plugins.hasVault()) {
         root.addChildren((NodeBuilder)((DirectNodeBuilder)((DirectNodeBuilder)DirectNode.builder(core, "checkperm").permission(CorePerms.COMMAND_CHECK_PERM)).description(CoreLang.COMMAND_CHECKPERM_DESC)).withArgument(ArgumentTypes.player("player").required()).executes(CoreCommands::checkPermissions));
      }

      root.addChildren((NodeBuilder)((DirectNodeBuilder)((DirectNodeBuilder)((DirectNodeBuilder)DirectNode.builder(core, "dumpitem").playerOnly()).permission(CorePerms.COMMAND_DUMP_ITEM)).description(CoreLang.COMMAND_DUMPITEM_DESC)).executes(CoreCommands::dumpItem));
      root.addChildren((NodeBuilder)ReloadCommand.builder(core, CorePerms.COMMAND_RELOAD));
   }

   private static boolean checkPermissions(@NotNull CommandContext context, @NotNull ParsedArguments arguments) {
      Player player = arguments.getPlayerArgument("player");
      FontStyleTag var10000 = Tags.BOLD;
      String var10001 = Tags.LIGHT_YELLOW.enclose("Permissions report for ");
      String var5 = var10000.enclose(var10001 + Tags.LIGHT_ORANGE.enclose(player.getName() + ":"));
      var10001 = Placeholders.TAG_LINE_BREAK;
      ColorTag var10002 = Tags.LIGHT_ORANGE;
      String var10003 = Tags.LIGHT_YELLOW.enclose("Primary Group: ");
      String var6 = var10002.enclose("▪ " + var10003 + Colorizer.plain(VaultHook.getPermissionGroup(player)));
      var10003 = Placeholders.TAG_LINE_BREAK;
      ColorTag var10004 = Tags.LIGHT_ORANGE;
      String var10005 = Tags.LIGHT_YELLOW.enclose("All Groups: ");
      String var7 = var10004.enclose("▪ " + var10005 + Colorizer.plain(String.join(", ", VaultHook.getPermissionGroups(player))));
      var10005 = Placeholders.TAG_LINE_BREAK;
      ColorTag var10006 = Tags.LIGHT_ORANGE;
      String var10007 = Tags.LIGHT_YELLOW.enclose("Prefix: ");
      String var4 = var10006.enclose("▪ " + var10007 + VaultHook.getPrefix(player));
      var10007 = Placeholders.TAG_LINE_BREAK;
      ColorTag var10008 = Tags.LIGHT_ORANGE;
      String var10009 = Tags.LIGHT_YELLOW.enclose("Suffix: ");
      String builder = var5 + var10001 + var6 + var10003 + var7 + var10005 + var4 + var10007 + var10008.enclose("▪ " + var10009 + VaultHook.getSuffix(player));
      NightMessage.create(builder).send(context.getSender());
      return true;
   }

   private static boolean dumpItem(@NotNull CommandContext context, @NotNull ParsedArguments arguments) {
      Player player = context.getPlayerOrThrow();
      ItemStack itemStack = player.getInventory().getItemInMainHand();
      String var10001 = "=".repeat(10);
      player.sendMessage(var10001 + " DUMP ITEM " + "=".repeat(10));
      player.sendMessage(String.valueOf(ItemNbt.getTagString(itemStack)));
      return true;
   }
}
