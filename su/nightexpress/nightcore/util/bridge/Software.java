package su.nightexpress.nightcore.util.bridge;

import java.util.Map;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCore;

public interface Software {
   boolean initialize(@NotNull NightCore var1);

   @NotNull
   String getName();

   boolean isSpigot();

   boolean isPaper();

   @NotNull
   InventoryView createView(@NotNull InventoryViewBuilder<?> var1, @NotNull String var2, @NotNull Player var3);

   @NotNull
   SimpleCommandMap getCommandMap();

   @NotNull
   Map<String, Command> getKnownCommands(@NotNull SimpleCommandMap var1);

   int nextEntityId();
}
