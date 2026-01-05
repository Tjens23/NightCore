package su.nightexpress.nightcore.ui.menu.data;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.ui.menu.MenuViewer;

public interface LinkHandler<T> {
   void handle(@NotNull MenuViewer var1, @NotNull InventoryClickEvent var2, @NotNull T var3);
}
