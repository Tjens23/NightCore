package su.nightexpress.nightcore.command.api;

import org.bukkit.command.Command;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** @deprecated */
@Deprecated
public interface NightPluginCommand extends NightCommand, TabExecutor {
   @Nullable
   NightCommand getDefaultCommand();

   void addDefaultCommand(@NotNull NightCommand var1);

   Command getBackend();

   void setBackend(@NotNull Command var1);
}
