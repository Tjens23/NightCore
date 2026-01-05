package su.nightexpress.nightcore.menu.impl;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.api.event.PlayerOpenMenuEvent;
import su.nightexpress.nightcore.dialog.Dialog;
import su.nightexpress.nightcore.menu.MenuOptions;
import su.nightexpress.nightcore.menu.MenuSize;
import su.nightexpress.nightcore.menu.MenuViewer;
import su.nightexpress.nightcore.menu.api.Menu;
import su.nightexpress.nightcore.menu.click.ClickResult;
import su.nightexpress.nightcore.menu.item.ItemOptions;
import su.nightexpress.nightcore.menu.item.MenuItem;
import su.nightexpress.nightcore.menu.link.Linked;
import su.nightexpress.nightcore.util.Lists;

/** @deprecated */
@Deprecated
public abstract class AbstractMenu<P extends NightCorePlugin> implements Menu {
   public static final Map<UUID, Menu> PLAYER_MENUS = new HashMap();
   protected final P plugin;
   protected final UUID id;
   protected final MenuOptions options;
   protected final Map<UUID, MenuViewer> viewers;
   protected final Set<MenuItem> items;

   public static void closeAll() {
      getActiveMenus().forEach(Menu::close);
   }

   public static void closeAll(@NotNull NightCorePlugin plugin) {
      getActiveMenus().forEach((menu) -> {
         menu.close(plugin);
      });
   }

   public static void clearAll(@NotNull NightCorePlugin plugin) {
      getActiveMenus().stream().distinct().forEach(Menu::clear);
   }

   public static Collection<Menu> getActiveMenus() {
      return new HashSet(PLAYER_MENUS.values());
   }

   public static void purge(@NotNull Player player) {
      Menu menu = getMenu(player);
      if (menu != null) {
         menu.close(player);
      }
   }

   public AbstractMenu(@NotNull P plugin) {
      this(plugin, "NC Inventory", InventoryType.CHEST);
   }

   public AbstractMenu(@NotNull P plugin, @NotNull String title, @NotNull InventoryType type) {
      this(plugin, new MenuOptions(title, type));
   }

   /** @deprecated */
   @Deprecated
   public AbstractMenu(@NotNull P plugin, @NotNull String title, int size) {
      this(plugin, new MenuOptions(title, size, InventoryType.CHEST));
   }

   public AbstractMenu(@NotNull P plugin, @NotNull String title, @NotNull MenuSize size) {
      this(plugin, new MenuOptions(title, size));
   }

   public AbstractMenu(@NotNull P plugin, @NotNull MenuOptions options) {
      this.plugin = plugin;
      this.id = UUID.randomUUID();
      this.options = new MenuOptions(options);
      this.viewers = new HashMap();
      this.items = new HashSet();
   }

   @Nullable
   public static Menu getMenu(@NotNull Player player) {
      return (Menu)PLAYER_MENUS.get(player.getUniqueId());
   }

   public void clear() {
      this.close();
      this.getItems().clear();
      this.getViewers().clear();
   }

   public void close() {
      (new HashSet(this.getViewers())).forEach((viewer) -> {
         this.close(viewer.getPlayer());
      });
      this.viewers.clear();
   }

   public void close(@NotNull Player player) {
      Menu current = getMenu(player);
      if (current == this && player.getOpenInventory().getType() != InventoryType.CRAFTING && player.getOpenInventory().getType() != InventoryType.CREATIVE) {
         player.closeInventory();
      } else {
         this.onClose(player);
      }

   }

   public boolean close(@NotNull NightCorePlugin plugin) {
      if (this.plugin == plugin) {
         this.close();
         return true;
      } else {
         return false;
      }
   }

   public void runNextTick(@NotNull Runnable runnable) {
      this.plugin.runTask((task) -> {
         runnable.run();
      });
   }

   public void flush(@NotNull Player player) {
      this.open(player);
   }

   public boolean canOpen(@NotNull Player player) {
      return !player.isSleeping();
   }

   public boolean open(@NotNull MenuViewer viewer) {
      return this.open(viewer.getPlayer());
   }

   public boolean open(@NotNull Player player) {
      if (!this.canOpen(player)) {
         this.purgeViewer(player);
         return false;
      } else {
         PlayerOpenMenuEvent event = new PlayerOpenMenuEvent(player, this);
         this.plugin.getPluginManager().callEvent(event);
         if (event.isCancelled()) {
            this.purgeViewer(player);
            return false;
         } else {
            MenuOptions options = new MenuOptions(this.getOptions());
            MenuViewer viewer = this.getViewerOrCreate(player);
            this.getItems().removeIf((menuItem) -> {
               return menuItem.getOptions().canBeDestroyed(viewer);
            });
            this.onPrepare(viewer, options);
            if (!viewer.hasInventory()) {
               viewer.openInventory(options.createInventory());
            } else {
               viewer.flushInventory(options);
            }

            Inventory inventory = viewer.getInventory();
            NightCorePlugin var10000;
            String var10001;
            if (inventory == null) {
               var10000 = this.plugin;
               var10001 = this.getClass().getSimpleName();
               var10000.debug("Could not create " + var10001 + " menu for '" + player.getName() + "'.");
               this.purgeViewer(player);
               return false;
            } else if (inventory.getType() == InventoryType.CRAFTING) {
               var10000 = this.plugin;
               var10001 = this.getClass().getSimpleName();
               var10000.warn("Got CRAFTING inventory when trying to open " + var10001 + " menu for '" + player.getName() + "'.");
               this.purgeViewer(player);
               return false;
            } else {
               this.getItems(viewer).forEach((menuItem) -> {
                  ItemStack item = menuItem.getItemStack();
                  menuItem.getOptions().modifyDisplay(viewer, item);
                  int[] var4 = menuItem.getSlots();
                  int var5 = var4.length;

                  for(int var6 = 0; var6 < var5; ++var6) {
                     int slot = var4[var6];
                     if (slot >= 0 && slot < inventory.getSize()) {
                        inventory.setItem(slot, item);
                     }
                  }

               });
               this.onReady(viewer, inventory);
               PLAYER_MENUS.put(player.getUniqueId(), this);
               return true;
            }
         }
      }
   }

   protected abstract void onPrepare(@NotNull MenuViewer var1, @NotNull MenuOptions var2);

   protected abstract void onReady(@NotNull MenuViewer var1, @NotNull Inventory var2);

   public void onClick(@NotNull MenuViewer viewer, @NotNull ClickResult result, @NotNull InventoryClickEvent event) {
      event.setCancelled(true);
      if (!result.isInventory()) {
         MenuItem menuItem = this.getItem(viewer, result.getSlot());
         if (menuItem != null) {
            menuItem.getHandler().getClickActions().forEach((action) -> {
               action.onClick(viewer, event);
            });
            viewer.setLastClickTime(System.currentTimeMillis());
         }
      }
   }

   public void onDrag(@NotNull MenuViewer viewer, @NotNull InventoryDragEvent event) {
      event.setCancelled(true);
   }

   public void onClose(@NotNull MenuViewer viewer, @NotNull InventoryCloseEvent event) {
      this.onClose(viewer.getPlayer());
   }

   public void onClose(@NotNull Player player) {
      MenuViewer viewer = this.purgeViewer(player);
      if (viewer != null && this instanceof Linked) {
         Linked<?> linked = (Linked)this;
         if (!linked.isLinkPersistent() && !Dialog.contains(player)) {
            linked.getLink().clear(viewer);
         }
      }

      PLAYER_MENUS.remove(player.getUniqueId());
      if (this.getViewers().isEmpty() && !this.isPersistent()) {
         this.clear();
      }

   }

   @Nullable
   private MenuViewer purgeViewer(@NotNull Player player) {
      MenuViewer viewer = (MenuViewer)this.viewers.remove(player.getUniqueId());
      if (viewer != null) {
         this.getItems().removeIf((menuItem) -> {
            return menuItem.getOptions().canBeDestroyed(viewer);
         });
      }

      return viewer;
   }

   public boolean isPersistent() {
      return true;
   }

   @NotNull
   public Collection<MenuViewer> getViewers() {
      return this.getViewersMap().values();
   }

   @Nullable
   public MenuViewer getViewer(@NotNull Player player) {
      return (MenuViewer)this.getViewersMap().get(player.getUniqueId());
   }

   @NotNull
   public MenuViewer getViewerOrCreate(@NotNull Player player) {
      return (MenuViewer)this.getViewersMap().computeIfAbsent(player.getUniqueId(), (k) -> {
         return new MenuViewer(player);
      });
   }

   @NotNull
   public List<MenuItem> getItems(@NotNull MenuViewer viewer) {
      return this.getItems().stream().filter((menuItem) -> {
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

   @NotNull
   public MenuItem addItem(@NotNull ItemStack item, int... slots) {
      return this.addItem(new MenuItem(item, slots));
   }

   @NotNull
   public MenuItem addWeakItem(@NotNull Player player, @NotNull ItemStack item, int... slots) {
      MenuItem menuItem = new MenuItem(item, slots);
      menuItem.setOptions(ItemOptions.personalWeak(player));
      return this.addItem(menuItem);
   }

   @NotNull
   public MenuItem addItem(@NotNull MenuItem menuItem) {
      this.getItems().add(menuItem);
      return menuItem;
   }

   @NotNull
   public UUID getId() {
      return this.id;
   }

   @NotNull
   private Map<UUID, MenuViewer> getViewersMap() {
      return this.viewers;
   }

   @NotNull
   public Set<MenuItem> getItems() {
      return this.items;
   }

   @NotNull
   public MenuOptions getOptions() {
      return this.options;
   }
}
