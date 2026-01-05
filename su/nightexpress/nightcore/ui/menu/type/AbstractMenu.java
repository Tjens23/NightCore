package su.nightexpress.nightcore.ui.menu.type;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightPlugin;
import su.nightexpress.nightcore.api.event.MenuOpenEvent;
import su.nightexpress.nightcore.ui.dialog.Dialog;
import su.nightexpress.nightcore.ui.dialog.DialogManager;
import su.nightexpress.nightcore.ui.menu.Menu;
import su.nightexpress.nightcore.ui.menu.MenuRegistry;
import su.nightexpress.nightcore.ui.menu.MenuViewer;
import su.nightexpress.nightcore.ui.menu.click.ClickResult;
import su.nightexpress.nightcore.ui.menu.data.Linked;
import su.nightexpress.nightcore.ui.menu.item.ItemHandler;
import su.nightexpress.nightcore.ui.menu.item.MenuItem;
import su.nightexpress.nightcore.util.Lists;
import su.nightexpress.nightcore.util.Version;
import su.nightexpress.nightcore.util.bukkit.NightItem;
import su.nightexpress.nightcore.util.text.NightMessage;

public abstract class AbstractMenu<P extends NightPlugin> implements Menu {
   protected final P plugin;
   protected final Set<MenuItem> items;
   protected MenuType menuType;
   protected String title;
   protected boolean persistent;
   protected int autoRefreshInterval;
   protected long autoRefreshIn;
   protected boolean applyPlaceholderAPI;

   public AbstractMenu(@NotNull P plugin, @NotNull MenuType menuType, @NotNull String title) {
      this.plugin = plugin;
      this.items = new HashSet();
      this.setMenuType(menuType);
      this.setTitle(title);
      this.setPersistent(true);
      this.setApplyPlaceholderAPI(false);
      this.setAutoRefreshInterval(-1);
      this.setAutoRefreshIn(-1L);
   }

   public void clear() {
      this.close();
      this.items.clear();
   }

   public void close() {
      MenuRegistry.getViewers(this).forEach(this::closeFully);
   }

   public void close(@NotNull Player player) {
      MenuViewer viewer = this.getViewer(player);
      if (viewer != null) {
         this.closeFully(viewer);
      }
   }

   protected void closeFully(@NotNull MenuViewer viewer) {
      viewer.getPlayer().closeInventory();
      this.onClose(viewer);
   }

   public void tick() {
      if (this.autoRefreshInterval > 0) {
         if (this.isReadyToRefresh()) {
            this.flush();
            this.setAutoRefreshIn((long)this.autoRefreshInterval);
         }

         if (this.autoRefreshIn > 0L) {
            --this.autoRefreshIn;
         }
      }

   }

   public void runNextTick(@NotNull Runnable runnable) {
      this.plugin.runTask((task) -> {
         runnable.run();
      });
   }

   public void flush() {
      this.getViewers().forEach(this::flush);
   }

   public void flush(@NotNull MenuViewer viewer) {
      this.flush(viewer.getPlayer());
   }

   public void flush(@NotNull Player player) {
      this.flush(player, (viewer) -> {
      });
   }

   public void flush(@NotNull Player player, @NotNull Consumer<MenuViewer> consumer) {
      this.open(player, consumer);
   }

   public boolean canOpen(@NotNull Player player) {
      return !player.isSleeping();
   }

   protected boolean open(@NotNull Player player, @NotNull Consumer<MenuViewer> onViewSet) {
      if (!this.canOpen(player)) {
         this.close(player);
         return false;
      } else {
         MenuOpenEvent event = new MenuOpenEvent(player, this);
         this.plugin.getPluginManager().callEvent(event);
         if (event.isCancelled()) {
            this.close(player);
            return false;
         } else {
            MenuViewer viewer = this.getViewerOrCreate(player);
            viewer.removeItems();
            onViewSet.accept(viewer);
            InventoryView view = viewer.getView();
            if (view != null && !viewer.isRebuildMenu()) {
               view.getTopInventory().clear();
            } else {
               if (view != null && this instanceof Linked) {
                  Linked<?> linked = (Linked)this;
                  linked.getCache().addAnchor(player);
               }

               if (Version.isAtLeast(Version.MC_1_21_4)) {
                  InventoryViewBuilder<InventoryView> builder = this.menuType.typed().builder();
                  if (builder instanceof LocationInventoryViewBuilder) {
                     LocationInventoryViewBuilder<?> locationBuilder = (LocationInventoryViewBuilder)builder;
                     locationBuilder.location(player.getEyeLocation());
                  }

                  view = Version.software().createView(builder, this.getTitle(viewer), player);
               } else {
                  view = this.menuType.typed().create(player, NightMessage.asLegacy(this.getTitle(viewer)));
               }

               viewer.assignInventory(view);
               player.openInventory(view);
            }

            this.onPrepare(viewer, view);
            Inventory inventory = view.getTopInventory();
            this.getItems(viewer).forEach((menuItem) -> {
               NightItem item = menuItem.getItem().copy();
               ItemHandler handler = menuItem.getHandler();
               if (this.isApplyPlaceholderAPI()) {
                  item.replacement((replacer) -> {
                     replacer.replacePlaceholderAPI(player);
                  });
               }

               if (handler != null && handler.getOptions() != null) {
                  handler.getOptions().modifyDisplay(viewer, item);
               }

               this.onItemPrepare(viewer, menuItem, item);
               ItemStack itemStack = item.getItemStack();
               int[] var8 = menuItem.getSlots();
               int var9 = var8.length;

               for(int var10 = 0; var10 < var9; ++var10) {
                  int slot = var8[var10];
                  if (slot >= 0 && slot < inventory.getSize()) {
                     inventory.setItem(slot, itemStack);
                  }
               }

            });
            this.onReady(viewer, inventory);
            MenuRegistry.assign(viewer);
            return true;
         }
      }
   }

   protected abstract void onPrepare(@NotNull MenuViewer var1, @NotNull InventoryView var2);

   protected abstract void onReady(@NotNull MenuViewer var1, @NotNull Inventory var2);

   protected void onItemPrepare(@NotNull MenuViewer viewer, @NotNull MenuItem menuItem, @NotNull NightItem item) {
   }

   public void onClick(@NotNull MenuViewer viewer, @NotNull ClickResult result, @NotNull InventoryClickEvent event) {
      event.setCancelled(true);
      if (!result.isInventory()) {
         MenuItem menuItem = this.getItem(viewer, result.getSlot());
         if (menuItem != null) {
            menuItem.click(viewer, event);
            viewer.setLastClickTime(System.currentTimeMillis());
         }
      }
   }

   public void onDrag(@NotNull MenuViewer viewer, @NotNull InventoryDragEvent event) {
      event.setCancelled(true);
   }

   public void onClose(@NotNull MenuViewer viewer, @NotNull InventoryCloseEvent event) {
      this.onClose(viewer);
   }

   protected void onClose(@NotNull MenuViewer viewer) {
      viewer.removeItems();
      MenuRegistry.terminate(viewer.getPlayer());
      if (this.getViewers().isEmpty() && !this.isPersistent()) {
         this.clear();
      }

   }

   @NotNull
   public Set<MenuViewer> getViewers() {
      return MenuRegistry.getViewers(this);
   }

   public boolean isViewer(@NotNull Player player) {
      return this.getViewer(player) != null;
   }

   @Nullable
   public MenuViewer getViewer(@NotNull Player player) {
      MenuViewer viewer = MenuRegistry.getViewer(player);
      return viewer != null && viewer.isMenu(this) ? viewer : null;
   }

   @NotNull
   private MenuViewer getViewerOrCreate(@NotNull Player player) {
      MenuViewer viewer = this.getViewer(player);
      return viewer == null ? new MenuViewer(this, player) : viewer;
   }

   @NotNull
   public List<MenuItem> getItems(@NotNull MenuViewer viewer) {
      Set<MenuItem> items = new HashSet(viewer.getItems());
      items.addAll(this.getItems());
      return items.stream().filter((menuItem) -> {
         return menuItem.canSee(viewer);
      }).sorted(Comparator.comparingInt(MenuItem::getPriority)).toList();
   }

   @Nullable
   public MenuItem getItem(int slot) {
      return (MenuItem)this.getItems().stream().filter((item) -> {
         return Lists.contains(item.getSlots(), slot);
      }).max(Comparator.comparingInt(MenuItem::getPriority)).orElse((Object)null);
   }

   @Nullable
   public MenuItem getItem(@NotNull MenuViewer viewer, int slot) {
      return (MenuItem)this.getItems(viewer).stream().filter((menuItem) -> {
         return Lists.contains(menuItem.getSlots(), slot);
      }).max(Comparator.comparingInt(MenuItem::getPriority)).orElse((Object)null);
   }

   public void addItem(@NotNull MenuViewer viewer, @NotNull MenuItem.Builder builder) {
      this.addItem(viewer, builder.build());
   }

   public void addItem(@NotNull MenuViewer viewer, @NotNull MenuItem menuItem) {
      viewer.addItem(menuItem);
   }

   public void addItem(@NotNull MenuItem.Builder builder) {
      this.addItem(builder.build());
   }

   public void addItem(@NotNull MenuItem menuItem) {
      this.items.add(menuItem);
   }

   public void handleInput(@NotNull Dialog.Builder builder) {
      Dialog dialog = builder.build();
      DialogManager.startDialog(dialog);
      Player player = dialog.getPlayer();
      Objects.requireNonNull(player);
      this.runNextTick(player::closeInventory);
   }

   @NotNull
   public Set<MenuItem> getItems() {
      return this.items;
   }

   @NotNull
   protected String getTitle(@NotNull MenuViewer viewer) {
      return this.title;
   }

   @NotNull
   public MenuType getMenuType() {
      return this.menuType;
   }

   public void setMenuType(@NotNull MenuType menuType) {
      this.menuType = menuType;
   }

   @NotNull
   public String getTitle() {
      return this.title;
   }

   public void setTitle(@NotNull String title) {
      this.title = title;
   }

   public boolean isPersistent() {
      return this.persistent;
   }

   public void setPersistent(boolean persistent) {
      this.persistent = persistent;
   }

   public int getAutoRefreshInterval() {
      return this.autoRefreshInterval;
   }

   public void setAutoRefreshInterval(int autoRefreshInterval) {
      this.autoRefreshInterval = autoRefreshInterval;
      this.setAutoRefreshIn((long)autoRefreshInterval);
   }

   public long getAutoRefreshIn() {
      return this.autoRefreshIn;
   }

   public void setAutoRefreshIn(long autoRefreshIn) {
      this.autoRefreshIn = autoRefreshIn;
   }

   public boolean isReadyToRefresh() {
      return this.autoRefreshIn == 0L;
   }

   public boolean isApplyPlaceholderAPI() {
      return this.applyPlaceholderAPI;
   }

   public void setApplyPlaceholderAPI(boolean applyPlaceholderAPI) {
      this.applyPlaceholderAPI = applyPlaceholderAPI;
   }
}
