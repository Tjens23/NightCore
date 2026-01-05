package su.nightexpress.nightcore.command.base;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.command.CommandResult;
import su.nightexpress.nightcore.command.api.NightCommand;
import su.nightexpress.nightcore.command.impl.AbstractCommand;
import su.nightexpress.nightcore.core.CoreLang;

/** @deprecated */
@Deprecated
public class HelpSubCommand extends AbstractCommand<NightCorePlugin> {
   public HelpSubCommand(@NotNull NightCorePlugin plugin) {
      super(plugin, new String[]{"help"});
      this.setDescription(CoreLang.COMMAND_HELP_DESC);
   }

   protected void onExecute(@NotNull CommandSender sender, @NotNull CommandResult result) {
      NightCommand parent = this.getParent();
      if (parent != null) {
         if (!parent.hasPermission(sender)) {
            this.errorPermission(sender);
         } else {
            CoreLang.COMMAND_HELP_LIST.getMessage().replace("%name%", (Object)this.plugin.getNameLocalized()).replace("%entry%", (list) -> {
               Set<NightCommand> commands = new HashSet(parent.getChildrens());
               commands.stream().sorted(Comparator.comparing((command) -> {
                  return command.getAliases()[0];
               })).forEach((children) -> {
                  if (children.hasPermission(sender)) {
                     list.add((String)children.replacePlaceholders().apply(CoreLang.COMMAND_HELP_ENTRY.getString()));
                  }
               });
            }).send(sender);
         }
      }
   }
}
