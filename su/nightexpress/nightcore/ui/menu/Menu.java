package su.nightexpress.nightcore.ui.menu;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.MenuType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.ui.dialog.Dialog;
import su.nightexpress.nightcore.ui.menu.click.ClickResult;
import su.nightexpress.nightcore.ui.menu.item.MenuItem;

public interface Menu {
   void tick();

   void clear();

   void flush();

   void flush(@NotNull MenuViewer var1);

   void flush(@NotNull Player var1);

   void flush(@NotNull Player var1, @NotNull Consumer<MenuViewer> var2);

   boolean isViewer(@NotNull Player var1);

   void close();

   void close(@NotNull Player var1);

   void runNextTick(@NotNull Runnable var1);

   void onClick(@NotNull MenuViewer var1, @NotNull ClickResult var2, @NotNull InventoryClickEvent var3);

   void onDrag(@NotNull MenuViewer var1, @NotNull InventoryDragEvent var2);

   void onClose(@NotNull MenuViewer var1, @NotNull InventoryCloseEvent var2);

   void handleInput(@NotNull Dialog.Builder var1);

   boolean canOpen(@NotNull Player var1);

   boolean isPersistent();

   @NotNull
   Set<MenuViewer> getViewers();

   @Nullable
   MenuViewer getViewer(@NotNull Player var1);

   @NotNull
   List<MenuItem> getItems(@NotNull MenuViewer var1);

   @Nullable
   MenuItem getItem(int var1);

   @Nullable
   MenuItem getItem(@NotNull MenuViewer var1, int var2);

   void addItem(@NotNull MenuViewer var1, @NotNull MenuItem.Builder var2);

   void addItem(@NotNull MenuViewer var1, @NotNull MenuItem var2);

   void addItem(@NotNull MenuItem.Builder var1);

   void addItem(@NotNull MenuItem var1);

   @NotNull
   Set<MenuItem> getItems();

   @NotNull
   MenuType getMenuType();

   void setMenuType(@NotNull MenuType var1);

   @NotNull
   String getTitle();

   void setTitle(@NotNull String var1);

   int getAutoRefreshInterval();

   void setAutoRefreshInterval(int var1);

   boolean isReadyToRefresh();

   long getAutoRefreshIn();

   void setAutoRefreshIn(long var1);

   boolean isApplyPlaceholderAPI();

   void setApplyPlaceholderAPI(boolean var1);
}
