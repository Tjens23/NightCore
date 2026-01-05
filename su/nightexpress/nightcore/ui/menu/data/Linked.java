package su.nightexpress.nightcore.ui.menu.data;

import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.language.entry.LangItem;
import su.nightexpress.nightcore.language.entry.LangUIButton;
import su.nightexpress.nightcore.ui.menu.Menu;
import su.nightexpress.nightcore.ui.menu.MenuViewer;
import su.nightexpress.nightcore.ui.menu.item.ItemClick;
import su.nightexpress.nightcore.ui.menu.item.ItemOptions;
import su.nightexpress.nightcore.util.bukkit.NightItem;

public interface Linked<T> extends Menu {
   boolean open(@NotNull Player var1, @NotNull T var2);

   boolean open(@NotNull Player var1, @NotNull T var2, @NotNull Consumer<MenuViewer> var3);

   @NotNull
   LinkCache<T> getCache();

   T getLink(@NotNull MenuViewer var1);

   T getLink(@NotNull Player var1);

   ItemClick manageLink(@NotNull LinkHandler<T> var1);

   /** @deprecated */
   @Deprecated
   void addItem(@NotNull Material var1, @NotNull LangItem var2, int var3, @NotNull LinkHandler<T> var4);

   /** @deprecated */
   @Deprecated
   void addItem(@NotNull Material var1, @NotNull LangItem var2, int var3, @NotNull LinkHandler<T> var4, @Nullable ItemOptions var5);

   /** @deprecated */
   @Deprecated
   void addItem(@NotNull ItemStack var1, @NotNull LangItem var2, int var3, @NotNull LinkHandler<T> var4);

   /** @deprecated */
   @Deprecated
   void addItem(@NotNull ItemStack var1, @NotNull LangItem var2, int var3, @NotNull LinkHandler<T> var4, @Nullable ItemOptions var5);

   /** @deprecated */
   @Deprecated
   void addItem(@NotNull NightItem var1, @NotNull LangItem var2, int var3, @NotNull LinkHandler<T> var4);

   /** @deprecated */
   @Deprecated
   void addItem(@NotNull NightItem var1, @NotNull LangItem var2, int var3, @NotNull LinkHandler<T> var4, @Nullable ItemOptions var5);

   void addItem(@NotNull Material var1, @NotNull LangUIButton var2, int var3, @NotNull LinkHandler<T> var4);

   void addItem(@NotNull Material var1, @NotNull LangUIButton var2, int var3, @NotNull LinkHandler<T> var4, @Nullable ItemOptions var5);

   void addItem(@NotNull ItemStack var1, @NotNull LangUIButton var2, int var3, @NotNull LinkHandler<T> var4);

   void addItem(@NotNull ItemStack var1, @NotNull LangUIButton var2, int var3, @NotNull LinkHandler<T> var4, @Nullable ItemOptions var5);

   void addItem(@NotNull NightItem var1, @NotNull LangUIButton var2, int var3, @NotNull LinkHandler<T> var4);

   void addItem(@NotNull NightItem var1, @NotNull LangUIButton var2, int var3, @NotNull LinkHandler<T> var4, @Nullable ItemOptions var5);

   void addItem(@NotNull NightItem var1, int var2, @NotNull LinkHandler<T> var3);

   void addItem(@NotNull NightItem var1, int var2, @NotNull LinkHandler<T> var3, @Nullable ItemOptions var4);
}
