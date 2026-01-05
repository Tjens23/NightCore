package su.nightexpress.nightcore.util.bridge;

import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCore;
import su.nightexpress.nightcore.util.text.NightMessage;

public class PaperBridge implements Software {
   @NotNull
   public String getName() {
      return "paper-bridge";
   }

   public boolean isSpigot() {
      return false;
   }

   public boolean isPaper() {
      return true;
   }

   public boolean initialize(@NotNull NightCore core) {
      return true;
   }

   @NotNull
   public InventoryView createView(@NotNull InventoryViewBuilder<?> builder, @NotNull String title, @NotNull Player player) {
      Component component = JSONComponentSerializer.json().deserialize(NightMessage.asJson(title));
      return builder.title(component).build(player);
   }

   @NotNull
   public SimpleCommandMap getCommandMap() {
      return (SimpleCommandMap)Bukkit.getCommandMap();
   }

   @NotNull
   public Map<String, Command> getKnownCommands(@NotNull SimpleCommandMap commandMap) {
      return commandMap.getKnownCommands();
   }

   public int nextEntityId() {
      return Bukkit.getUnsafe().nextEntityId();
   }
}
