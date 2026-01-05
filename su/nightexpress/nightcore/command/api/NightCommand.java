package su.nightexpress.nightcore.command.api;

import java.util.Collection;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.command.CommandFlag;
import su.nightexpress.nightcore.language.entry.LangString;
import su.nightexpress.nightcore.util.placeholder.Placeholder;

/** @deprecated */
@Deprecated
public interface NightCommand extends Placeholder {
   @NotNull
   List<String> getTab(@NotNull Player var1, int var2, @NotNull String[] var3);

   void execute(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3);

   void addChildren(@NotNull NightCommand var1);

   void removeChildren(@NotNull String var1);

   default boolean hasPermission(@NotNull CommandSender sender) {
      return this.getPermission() == null || sender.hasPermission(this.getPermission());
   }

   @NotNull
   default String getLabelWithParents() {
      StringBuilder builder = new StringBuilder();

      for(NightCommand parent = this.getParent(); parent != null; parent = parent.getParent()) {
         String[] var10002 = parent.getAliases();
         builder.insert(0, var10002[0] + " ");
      }

      builder.append(this.getAliases()[0]);
      return builder.toString();
   }

   @Nullable
   NightCommand getParent();

   void setParent(@Nullable NightCommand var1);

   @Nullable
   NightCommand getChildren(@NotNull String var1);

   @NotNull
   Collection<NightCommand> getChildrens();

   @NotNull
   String[] getAliases();

   @Nullable
   String getPermission();

   default void setPermission(@Nullable Permission permission) {
      this.setPermission(permission == null ? null : permission.getName());
   }

   void setPermission(@Nullable String var1);

   @Nullable
   CommandFlag<?> getFlag(@NotNull String var1);

   @NotNull
   Collection<CommandFlag<?>> getFlags();

   default void addFlag(@NotNull CommandFlag<?>... flags) {
      CommandFlag[] var2 = flags;
      int var3 = flags.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         CommandFlag<?> flag = var2[var4];
         this.addFlag(flag);
      }

   }

   void addFlag(@NotNull CommandFlag<?> var1);

   @NotNull
   String getUsage();

   default void setUsage(@NotNull LangString string) {
      this.setUsage(string.getString());
   }

   void setUsage(@NotNull String var1);

   @NotNull
   String getDescription();

   default void setDescription(@NotNull LangString string) {
      this.setDescription(string.getString());
   }

   void setDescription(@NotNull String var1);

   boolean isPlayerOnly();

   void setPlayerOnly(boolean var1);
}
