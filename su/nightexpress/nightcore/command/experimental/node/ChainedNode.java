package su.nightexpress.nightcore.command.experimental.node;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.command.experimental.CommandContext;
import su.nightexpress.nightcore.command.experimental.TabContext;
import su.nightexpress.nightcore.command.experimental.builder.ChainedNodeBuilder;
import su.nightexpress.nightcore.command.experimental.builder.DirectNodeBuilder;
import su.nightexpress.nightcore.command.experimental.builder.NodeBuilder;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.util.StringUtil;

public class ChainedNode extends CommandNode {
   private final String localized;
   private final Map<String, CommandNode> commandMap;
   private NodeExecutor fallback;

   public ChainedNode(@NotNull NightCorePlugin plugin, @NotNull String name, @NotNull String[] aliases, @NotNull String description, @Nullable String localized, @Nullable String permission, boolean playerOnly, @Nullable NodeExecutor fallback, @NotNull Map<String, CommandNode> commandMap) {
      super(plugin, name, aliases, description, permission, playerOnly);
      this.localized = localized == null ? StringUtil.capitalizeUnderscored(name) : localized;
      this.commandMap = new HashMap();
      this.setFallback(fallback);
      this.addChildren((NodeBuilder)((DirectNodeBuilder)((DirectNodeBuilder)DirectNode.builder(plugin, "help").description(CoreLang.COMMAND_HELP_DESC)).permission(permission)).executes((context, arguments) -> {
         return this.sendCommandList(context);
      }));
      commandMap.values().forEach(this::addChildren);
   }

   @NotNull
   public static ChainedNodeBuilder builder(@NotNull NightCorePlugin plugin, @NotNull String... aliases) {
      return new ChainedNodeBuilder(plugin, aliases);
   }

   protected boolean onRun(@NotNull CommandContext context) {
      if (context.getArgs().length != 0 && context.getArgumentIndex() < context.getArgs().length) {
         String node = context.getArgs()[context.getArgumentIndex()];
         CommandNode children = (CommandNode)this.getCommandMap().get(node);
         if (children == null) {
            return this.onFallback(context);
         } else {
            context.setArgumentIndex(context.getArgumentIndex() + 1);
            return children.run(context);
         }
      } else {
         return this.onFallback(context);
      }
   }

   public void setFallback(@Nullable NodeExecutor fallback) {
      this.fallback = fallback;
   }

   private boolean onFallback(@NotNull CommandContext context) {
      return this.fallback != null ? this.fallback.run(context) : this.sendCommandList(context);
   }

   private boolean sendCommandList(@NotNull CommandContext context) {
      CommandSender sender = context.getSender();
      return context.sendSuccess(CoreLang.COMMAND_HELP_LIST.getMessage().replace("%name%", (Object)this.getLocalized()).replace("%entry%", (list) -> {
         this.getChildrens().stream().sorted(Comparator.comparing(CommandNode::getName)).forEach((children) -> {
            if (children.hasPermission(sender)) {
               list.add(CoreLang.COMMAND_HELP_ENTRY.getString().replace("%command_label%", children.getNameWithParents()).replace("%command_usage%", children.getUsage()).replace("%command_description%", children.getDescription()));
            }
         });
      }));
   }

   @NotNull
   public List<String> getTab(@NotNull TabContext context) {
      if (context.getIndex() == context.getArgs().length - 1) {
         return this.getChildrens().stream().filter((nodex) -> {
            return nodex.hasPermission(context.getSender());
         }).map(CommandNode::getName).toList();
      } else if (context.getIndex() >= context.getArgs().length) {
         return Collections.emptyList();
      } else {
         String node = context.getAtIndex();
         CommandNode children = (CommandNode)this.getCommandMap().get(node);
         if (children == null) {
            return Collections.emptyList();
         } else {
            context.setIndex(context.getIndex() + 1);
            return children.getTab(context);
         }
      }
   }

   public void addChildren(@NotNull NodeBuilder<?, ?> builder) {
      this.addChildren(builder.build());
   }

   public void addChildren(@NotNull CommandNode children) {
      if (children.getParent() == null) {
         this.commandMap.put(children.getName(), children);
         String[] var2 = children.getAliases();
         int var3 = var2.length;

         for(int var4 = 0; var4 < var3; ++var4) {
            String alias = var2[var4];
            this.commandMap.put(alias, children);
         }

         children.setParent(this);
      }
   }

   public void removeChildren(@NotNull String alias) {
      this.commandMap.keySet().removeIf((key) -> {
         return key.equalsIgnoreCase(alias);
      });
   }

   @Nullable
   public CommandNode getChildren(@NotNull String alias) {
      return (CommandNode)this.commandMap.get(alias);
   }

   @NotNull
   public Set<CommandNode> getChildrens() {
      return new HashSet(this.commandMap.values());
   }

   @NotNull
   public String getLocalized() {
      return this.localized;
   }

   @NotNull
   public Map<String, CommandNode> getCommandMap() {
      return this.commandMap;
   }
}
