package su.nightexpress.nightcore.ui.menu.type;

import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightPlugin;
import su.nightexpress.nightcore.language.entry.LangItem;
import su.nightexpress.nightcore.language.entry.LangUIButton;
import su.nightexpress.nightcore.ui.dialog.Dialog;
import su.nightexpress.nightcore.ui.menu.MenuViewer;
import su.nightexpress.nightcore.ui.menu.data.LinkCache;
import su.nightexpress.nightcore.ui.menu.data.LinkHandler;
import su.nightexpress.nightcore.ui.menu.data.Linked;
import su.nightexpress.nightcore.ui.menu.item.ItemClick;
import su.nightexpress.nightcore.ui.menu.item.ItemHandler;
import su.nightexpress.nightcore.ui.menu.item.ItemOptions;
import su.nightexpress.nightcore.ui.menu.item.MenuItem;
import su.nightexpress.nightcore.util.bukkit.NightItem;

public abstract class LinkedMenu<P extends NightPlugin, T> extends AbstractMenu<P> implements Linked<T> {
   protected final LinkCache<T> cache = new LinkCache();

   public LinkedMenu(@NotNull P plugin, @NotNull MenuType menuType, @NotNull String title) {
      super(plugin, menuType, title);
   }

   public void clear() {
      super.clear();
      this.cache.clear();
   }

   @NotNull
   public LinkCache<T> getCache() {
      return this.cache;
   }

   public T getLink(@NotNull MenuViewer viewer) {
      return this.getLink(viewer.getPlayer());
   }

   public T getLink(@NotNull Player player) {
      return this.cache.get(player);
   }

   public ItemClick manageLink(@NotNull LinkHandler<T> handler) {
      return (viewer, event) -> {
         handler.handle(viewer, event, this.getLink(viewer));
      };
   }

   public boolean open(@NotNull Player player, @NotNull T obj) {
      return this.open(player, obj, (viewer) -> {
      });
   }

   public boolean open(@NotNull Player player, @NotNull T obj, @NotNull Consumer<MenuViewer> onViewSet) {
      return this.open(player, (viewer) -> {
         this.cache.set(player, obj);
         onViewSet.accept(viewer);
      });
   }

   public void handleInput(@NotNull Dialog.Builder builder) {
      this.cache.addAnchor(builder.getPlayer());
      super.handleInput(builder);
   }

   protected void onClose(@NotNull MenuViewer viewer) {
      if (!this.cache.hasAnchor(viewer.getPlayer())) {
         this.cache.clear(viewer);
      } else {
         this.cache.removeAnchor(viewer.getPlayer());
      }

      super.onClose(viewer);
   }

   /** @deprecated */
   @Deprecated
   public void addItem(@NotNull Material material, @NotNull LangItem locale, int slot, @NotNull LinkHandler<T> handler) {
      this.addItem((Material)material, (LangItem)locale, slot, handler, (ItemOptions)null);
   }

   /** @deprecated */
   @Deprecated
   public void addItem(@NotNull Material material, @NotNull LangItem locale, int slot, @NotNull LinkHandler<T> handler, @Nullable ItemOptions options) {
      this.addItem((new NightItem(material)).localized(locale), slot, handler, options);
   }

   /** @deprecated */
   @Deprecated
   public void addItem(@NotNull ItemStack itemStack, @NotNull LangItem locale, int slot, @NotNull LinkHandler<T> handler) {
      this.addItem((ItemStack)itemStack, (LangItem)locale, slot, handler, (ItemOptions)null);
   }

   /** @deprecated */
   @Deprecated
   public void addItem(@NotNull ItemStack itemStack, @NotNull LangItem locale, int slot, @NotNull LinkHandler<T> handler, @Nullable ItemOptions options) {
      this.addItem((new NightItem(itemStack)).localized(locale), slot, handler, options);
   }

   /** @deprecated */
   @Deprecated
   public void addItem(@NotNull NightItem item, @NotNull LangItem locale, int slot, @NotNull LinkHandler<T> handler) {
      this.addItem((NightItem)item, (LangItem)locale, slot, handler, (ItemOptions)null);
   }

   /** @deprecated */
   @Deprecated
   public void addItem(@NotNull NightItem item, @NotNull LangItem locale, int slot, @NotNull LinkHandler<T> handler, @Nullable ItemOptions options) {
      this.addItem(item.localized(locale), slot, handler, options);
   }

   public void addItem(@NotNull Material material, @NotNull LangUIButton locale, int slot, @NotNull LinkHandler<T> handler) {
      this.addItem((Material)material, (LangUIButton)locale, slot, handler, (ItemOptions)null);
   }

   public void addItem(@NotNull Material material, @NotNull LangUIButton locale, int slot, @NotNull LinkHandler<T> handler, @Nullable ItemOptions options) {
      this.addItem((new NightItem(material)).localized(locale), slot, handler, options);
   }

   public void addItem(@NotNull ItemStack itemStack, @NotNull LangUIButton locale, int slot, @NotNull LinkHandler<T> handler) {
      this.addItem((ItemStack)itemStack, (LangUIButton)locale, slot, handler, (ItemOptions)null);
   }

   public void addItem(@NotNull ItemStack itemStack, @NotNull LangUIButton locale, int slot, @NotNull LinkHandler<T> handler, @Nullable ItemOptions options) {
      this.addItem((new NightItem(itemStack)).localized(locale), slot, handler, options);
   }

   public void addItem(@NotNull NightItem item, @NotNull LangUIButton locale, int slot, @NotNull LinkHandler<T> handler) {
      this.addItem((NightItem)item, (LangUIButton)locale, slot, handler, (ItemOptions)null);
   }

   public void addItem(@NotNull NightItem item, @NotNull LangUIButton locale, int slot, @NotNull LinkHandler<T> handler, @Nullable ItemOptions options) {
      this.addItem(item.localized(locale), slot, handler, options);
   }

   public void addItem(@NotNull NightItem item, int slot, @NotNull LinkHandler<T> handler) {
      this.addItem(item, slot, handler, (ItemOptions)null);
   }

   public void addItem(@NotNull NightItem item, int slot, @NotNull LinkHandler<T> handler, @Nullable ItemOptions options) {
      MenuItem menuItem = item.setHideComponents(true).toMenuItem().setPriority(100).setSlots(slot).setHandler(ItemHandler.forLink((Linked)this, (LinkHandler)handler, (ItemOptions)options)).build();
      this.addItem(menuItem);
   }
}
