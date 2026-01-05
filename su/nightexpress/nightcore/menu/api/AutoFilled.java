package su.nightexpress.nightcore.menu.api;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.menu.MenuViewer;
import su.nightexpress.nightcore.menu.click.ClickAction;
import su.nightexpress.nightcore.menu.item.ItemOptions;
import su.nightexpress.nightcore.menu.item.MenuItem;

/** @deprecated */
@Deprecated
public interface AutoFilled<I> extends Menu {
   default boolean open(@NotNull Player player, int page) {
      return this.open(this.getViewerOrCreate(player), page);
   }

   default boolean open(@NotNull MenuViewer viewer, int page) {
      viewer.setPage(page);
      return this.open(viewer);
   }

   void onAutoFill(@NotNull MenuViewer var1, @NotNull AutoFill<I> var2);

   default void autoFill(@NotNull MenuViewer viewer) {
      AutoFill<I> autoFill = new AutoFill();
      this.onAutoFill(viewer, autoFill);
      this.getAutoFillItems(viewer, autoFill).forEach(this::addItem);
   }

   @NotNull
   default List<MenuItem> getAutoFillItems(@NotNull MenuViewer viewer, @NotNull AutoFill<I> autoFill) {
      Player player = viewer.getPlayer();
      List<MenuItem> items = new ArrayList();
      List<I> origin = autoFill.getItems();
      int[] slots = autoFill.getSlots();
      int limit = slots.length;
      int pages = (int)Math.ceil((double)origin.size() / (double)limit);
      viewer.setPages(pages);
      viewer.setPage(Math.min(viewer.getPage(), viewer.getPages()));
      int skip = (viewer.getPage() - 1) * limit;
      List<I> list = origin.stream().skip((long)skip).limit((long)limit).toList();
      int count = 0;
      Iterator var12 = list.iterator();

      while(var12.hasNext()) {
         I object = var12.next();
         ItemStack item = (ItemStack)autoFill.getItemCreator().apply(object);
         ItemOptions options = ItemOptions.personalWeak(player);
         MenuItem menuItem = (new MenuItem(item)).setPriority(100).setOptions(options).setSlots(slots[count++]).addClick((ClickAction)autoFill.getClickAction().apply(object));
         items.add(menuItem);
      }

      return items;
   }
}
