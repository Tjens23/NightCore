package su.nightexpress.nightcore.menu.item;

import java.util.function.Predicate;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.menu.MenuViewer;
import su.nightexpress.nightcore.menu.click.ClickAction;
import su.nightexpress.nightcore.util.bukkit.NightItem;

/** @deprecated */
@Deprecated
public class MenuItem {
   protected NightItem item;
   protected ItemStack itemStack;
   protected int priority;
   protected int[] slots;
   protected ItemOptions options;
   protected ItemHandler handler;

   /** @deprecated */
   @Deprecated
   public MenuItem(@NotNull ItemStack itemStack) {
      this(itemStack);
   }

   /** @deprecated */
   @Deprecated
   public MenuItem(@NotNull ItemStack itemStack, int... slots) {
      this((ItemStack)itemStack, 0, slots);
   }

   /** @deprecated */
   @Deprecated
   public MenuItem(@NotNull ItemStack itemStack, int priority, int[] slots) {
      this(itemStack, priority, slots, new ItemOptions(), new ItemHandler());
   }

   /** @deprecated */
   @Deprecated
   public MenuItem(@NotNull ItemStack itemStack, int priority, int[] slots, @NotNull ItemOptions options, @NotNull ItemHandler handler) {
      this.setItemStack(itemStack);
      this.setPriority(priority);
      this.setSlots(slots);
      this.setOptions(options);
      this.setHandler(handler);
   }

   public MenuItem(@NotNull NightItem item) {
      this(item);
   }

   public MenuItem(@NotNull NightItem item, int... slots) {
      this((NightItem)item, 0, slots);
   }

   public MenuItem(@NotNull NightItem item, int priority, int[] slots) {
      this(item, priority, slots, new ItemOptions(), new ItemHandler());
   }

   public MenuItem(@NotNull NightItem item, int priority, int[] slots, @NotNull ItemOptions options, @NotNull ItemHandler handler) {
      this.setItem(item);
      this.setPriority(priority);
      this.setSlots(slots);
      this.setOptions(options);
      this.setHandler(handler);
   }

   @NotNull
   public MenuItem copy() {
      return new MenuItem(this.getItem(), this.getPriority(), this.getSlots(), this.getOptions(), this.getHandler());
   }

   @NotNull
   public MenuItem resetOptions() {
      this.setOptions(new ItemOptions());
      return this;
   }

   public boolean canSee(@NotNull MenuViewer viewer) {
      if (!this.getOptions().canSee(viewer)) {
         return false;
      } else {
         Predicate<MenuViewer> policy = this.getHandler().getVisibilityPolicy();
         return policy == null || policy.test(viewer);
      }
   }

   @NotNull
   public NightItem getItem() {
      return this.item;
   }

   public MenuItem setItem(@NotNull NightItem item) {
      this.item = item;
      return this;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemStack getItemStack() {
      return this.itemStack == null ? this.item.getItemStack() : new ItemStack(this.itemStack);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public MenuItem setItemStack(@NotNull ItemStack itemStack) {
      this.itemStack = new ItemStack(itemStack);
      return this;
   }

   public int getPriority() {
      return this.priority;
   }

   @NotNull
   public MenuItem setPriority(int priority) {
      this.priority = priority;
      return this;
   }

   public int[] getSlots() {
      return this.slots;
   }

   @NotNull
   public MenuItem setSlots(int... slots) {
      this.slots = slots;
      return this;
   }

   @NotNull
   public ItemOptions getOptions() {
      return this.options;
   }

   @NotNull
   public MenuItem setOptions(@NotNull ItemOptions options) {
      this.options = options;
      return this;
   }

   @NotNull
   public ItemHandler getHandler() {
      return this.handler;
   }

   @NotNull
   public MenuItem setHandler(@NotNull ItemHandler handler) {
      this.handler = handler;
      return this;
   }

   @NotNull
   public MenuItem setHandler(@NotNull ClickAction click) {
      return this.setHandler(ItemHandler.forClick(click));
   }

   @NotNull
   public MenuItem addClick(@NotNull ClickAction click) {
      this.getHandler().getClickActions().add(click);
      return this;
   }
}
