package su.nightexpress.nightcore.ui.menu.item;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.ui.menu.Menu;
import su.nightexpress.nightcore.ui.menu.MenuViewer;
import su.nightexpress.nightcore.util.bukkit.NightItem;

public class MenuItem {
   public static final int HIGH_PRIORITY = 100;
   protected final NightItem item;
   protected final int priority;
   protected final int[] slots;
   protected final ItemHandler handler;

   public MenuItem(@NotNull NightItem item, int priority, int[] slots, @Nullable ItemHandler handler) {
      this.item = item;
      this.priority = priority;
      this.slots = slots;
      this.handler = handler;
   }

   @NotNull
   public static MenuItem.Builder builder(@NotNull NightItem item) {
      return (new MenuItem.Builder()).setItem(item);
   }

   @NotNull
   public static MenuItem.Builder buildNextPage(@NotNull Menu menu, int slot) {
      return builder(NightItem.asCustomHead("f32ca66056b72863e98f7f32bd7d94c7a0d796af691c9ac3a9136331352288f9").localized(CoreLang.EDITOR_ITEM_NEXT)).setHandler(ItemHandler.forNextPage(menu)).setSlots(slot);
   }

   @NotNull
   public static MenuItem.Builder buildPreviousPage(@NotNull Menu menu, int slot) {
      return builder(NightItem.asCustomHead("86971dd881dbaf4fd6bcaa93614493c612f869641ed59d1c9363a3666a5fa6").localized(CoreLang.EDITOR_ITEM_PREVIOUS)).setHandler(ItemHandler.forPreviousPage(menu)).setSlots(slot);
   }

   @NotNull
   public static MenuItem.Builder buildExit(@NotNull Menu menu, int slot) {
      return builder(NightItem.asCustomHead("27548362a24c0fa8453e4d93e68c5969ddbde57bf6666c0319c1ed1e84d89065").localized(CoreLang.EDITOR_ITEM_EXIT)).setHandler(ItemHandler.forClose(menu)).setSlots(slot);
   }

   @NotNull
   public static MenuItem.Builder buildReturn(@NotNull Menu menu, int slot, @NotNull ItemClick click) {
      return buildReturn(menu, slot, click, (ItemOptions)null);
   }

   @NotNull
   public static MenuItem.Builder buildReturn(@NotNull Menu menu, int slot, @NotNull ItemClick click, @Nullable ItemOptions options) {
      return builder(NightItem.asCustomHead("be9ae7a4be65fcbaee65181389a2f7d47e2e326db59ea3eb789a92c85ea46").localized(CoreLang.EDITOR_ITEM_BACK)).setHandler(ItemHandler.forReturn(menu, click, options)).setSlots(slot);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public MenuItem copy() {
      return new MenuItem(this.getItem().copy(), this.getPriority(), this.getSlots(), this.getHandler());
   }

   public boolean canSee(@NotNull MenuViewer viewer) {
      return this.handler == null || this.handler.getOptions() == null || this.handler.getOptions().canSee(viewer);
   }

   public void click(@NotNull MenuViewer viewer, @NotNull InventoryClickEvent event) {
      if (this.handler != null) {
         this.handler.getClick().onClick(viewer, event);
      }
   }

   @NotNull
   public NightItem getItem() {
      return this.item;
   }

   public int getPriority() {
      return this.priority;
   }

   public int[] getSlots() {
      return this.slots;
   }

   @Nullable
   public ItemHandler getHandler() {
      return this.handler;
   }

   public static class Builder {
      private NightItem item;
      private int priority;
      private int[] slots;
      private ItemHandler handler;

      @NotNull
      public MenuItem build() {
         return new MenuItem(this.item, this.priority, this.slots, this.handler);
      }

      public MenuItem.Builder setItem(@NotNull NightItem item) {
         this.item = item;
         return this;
      }

      @NotNull
      public MenuItem.Builder setPriority(int priority) {
         this.priority = priority;
         return this;
      }

      @NotNull
      public MenuItem.Builder setSlots(int... slots) {
         this.slots = slots;
         return this;
      }

      @NotNull
      public MenuItem.Builder setHandler(@Nullable ItemHandler handler) {
         this.handler = handler;
         return this;
      }

      @NotNull
      public MenuItem.Builder setHandler(@NotNull ItemClick click) {
         return this.setHandler(ItemHandler.forClick(click));
      }
   }
}
