package su.nightexpress.nightcore.menu.api;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.menu.MenuOptions;
import su.nightexpress.nightcore.menu.MenuViewer;
import su.nightexpress.nightcore.menu.click.ClickResult;
import su.nightexpress.nightcore.menu.item.MenuItem;

/** @deprecated */
@Deprecated
public interface Menu {
   void clear();

   default void flush() {
      this.getViewers().forEach(this::flush);
   }

   default void flush(@NotNull MenuViewer viewer) {
      this.flush(viewer.getPlayer());
   }

   void flush(@NotNull Player var1);

   default boolean isViewer(@NotNull Player player) {
      return this.getViewer(player) != null;
   }

   void close();

   void close(@NotNull Player var1);

   boolean close(@NotNull NightCorePlugin var1);

   void runNextTick(@NotNull Runnable var1);

   void onClick(@NotNull MenuViewer var1, @NotNull ClickResult var2, @NotNull InventoryClickEvent var3);

   void onDrag(@NotNull MenuViewer var1, @NotNull InventoryDragEvent var2);

   void onClose(@NotNull MenuViewer var1, @NotNull InventoryCloseEvent var2);

   boolean open(@NotNull MenuViewer var1);

   boolean open(@NotNull Player var1);

   boolean canOpen(@NotNull Player var1);

   boolean isPersistent();

   @NotNull
   Collection<MenuViewer> getViewers();

   @Nullable
   MenuViewer getViewer(@NotNull Player var1);

   @NotNull
   MenuViewer getViewerOrCreate(@NotNull Player var1);

   @NotNull
   List<MenuItem> getItems(@NotNull MenuViewer var1);

   @Nullable
   MenuItem getItem(int var1);

   @Nullable
   MenuItem getItem(@NotNull MenuViewer var1, int var2);

   @NotNull
   MenuItem addItem(@NotNull ItemStack var1, int... var2);

   @NotNull
   MenuItem addWeakItem(@NotNull Player var1, @NotNull ItemStack var2, int... var3);

   @NotNull
   MenuItem addItem(@NotNull MenuItem var1);

   @NotNull
   UUID getId();

   @NotNull
   Set<MenuItem> getItems();

   @NotNull
   MenuOptions getOptions();
}
