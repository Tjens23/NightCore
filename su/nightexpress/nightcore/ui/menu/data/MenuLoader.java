package su.nightexpress.nightcore.ui.menu.data;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.MenuType.Typed;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.ui.menu.Menu;
import su.nightexpress.nightcore.ui.menu.click.ClickKey;
import su.nightexpress.nightcore.ui.menu.item.ItemClick;
import su.nightexpress.nightcore.ui.menu.item.ItemHandler;
import su.nightexpress.nightcore.ui.menu.item.MenuItem;
import su.nightexpress.nightcore.util.BukkitThing;
import su.nightexpress.nightcore.util.Lists;
import su.nightexpress.nightcore.util.Players;
import su.nightexpress.nightcore.util.StringUtil;
import su.nightexpress.nightcore.util.bukkit.NightItem;

public class MenuLoader {
   private static final String ITEM_SECTION = "Content";
   private final Menu menu;
   private final FileConfig config;
   private final Map<String, MenuItem> defaultItems;
   private final Map<String, ItemHandler> handlerMap;

   public MenuLoader(@NotNull Menu menu, @NotNull FileConfig config) {
      this.menu = menu;
      this.config = config;
      this.defaultItems = new LinkedHashMap();
      this.handlerMap = new LinkedHashMap();
      this.addHandler(ItemHandler.forClose(menu));
      if (menu instanceof Filled) {
         this.addHandler(ItemHandler.forNextPage(menu));
         this.addHandler(ItemHandler.forPreviousPage(menu));
      }

   }

   public void addDefaultItem(@NotNull MenuItem.Builder builder) {
      this.addDefaultItem(builder.build());
   }

   public void addDefaultItem(@NotNull MenuItem menuItem) {
      String name = BukkitThing.toString(menuItem.getItem().getMaterial());
      ItemHandler handler = menuItem.getHandler();
      if (handler != null) {
         name = handler.getName();
         this.addHandler(handler);
      }

      name = name.toLowerCase();
      if (this.defaultItems.containsKey(name)) {
         name = name + "_" + UUID.randomUUID().toString().substring(0, 8);
      }

      this.defaultItems.put(name.toLowerCase(), menuItem);
   }

   @NotNull
   public ItemHandler addHandler(@NotNull String name, @NotNull ItemClick click) {
      return this.addHandler(new ItemHandler(name, click));
   }

   @NotNull
   public ItemHandler addHandler(@NotNull ItemHandler handler) {
      this.handlerMap.put(handler.getName(), handler);
      return handler;
   }

   public void loadSettings() {
      if (this.config.contains("Settings.Inventory_Type")) {
         InventoryType oldType = (InventoryType)this.config.getEnum("Settings.Inventory_Type", InventoryType.class, InventoryType.CHEST);
         int oldSize = this.config.getInt("Settings.Size", 27);
         MenuType newType = getNewType(oldType, oldSize);
         this.config.set("Settings.MenuType", BukkitThing.toString(newType));
         this.config.remove("Settings.Inventory_Type");
         this.config.remove("Settings.Size");
      }

      MenuType menuType = BukkitThing.getMenuType((String)ConfigValue.create("Settings.MenuType", BukkitThing.toString(this.menu.getMenuType())).read(this.config));
      this.menu.setMenuType((MenuType)(menuType == null ? MenuType.GENERIC_9X3 : menuType));
      this.menu.setTitle((String)ConfigValue.create("Settings.Title", this.menu.getTitle()).read(this.config));
      this.menu.setAutoRefreshInterval((Integer)ConfigValue.create("Settings.Auto_Refresh", this.menu.getAutoRefreshInterval()).read(this.config));
      this.menu.setApplyPlaceholderAPI((Boolean)ConfigValue.create("Settings.PlaceholderAPI.Enabled", this.menu.isApplyPlaceholderAPI()).read(this.config));
   }

   private static MenuType getNewType(InventoryType oldType, int oldSize) {
      Typed newType;
      if (oldType == InventoryType.CHEST) {
         if (oldSize == 54) {
            newType = MenuType.GENERIC_9X6;
         } else if (oldSize == 45) {
            newType = MenuType.GENERIC_9X5;
         } else if (oldSize == 36) {
            newType = MenuType.GENERIC_9X4;
         } else if (oldSize == 27) {
            newType = MenuType.GENERIC_9X3;
         } else if (oldSize == 18) {
            newType = MenuType.GENERIC_9X2;
         } else {
            newType = MenuType.GENERIC_9X1;
         }
      } else {
         Typed var10000;
         switch(oldType) {
         case CARTOGRAPHY:
            var10000 = MenuType.CARTOGRAPHY_TABLE;
            break;
         case ANVIL:
            var10000 = MenuType.ANVIL;
            break;
         case LOOM:
            var10000 = MenuType.LOOM;
            break;
         case SMITHING:
            var10000 = MenuType.SMITHING;
            break;
         case GRINDSTONE:
            var10000 = MenuType.GRINDSTONE;
            break;
         case STONECUTTER:
            var10000 = MenuType.STONECUTTER;
            break;
         case SMOKER:
            var10000 = MenuType.SMOKER;
            break;
         case BEACON:
            var10000 = MenuType.BEACON;
            break;
         case HOPPER:
            var10000 = MenuType.HOPPER;
            break;
         case BREWING:
            var10000 = MenuType.BREWING_STAND;
            break;
         case DROPPER:
         case DISPENSER:
            var10000 = MenuType.GENERIC_3X3;
            break;
         case FURNACE:
            var10000 = MenuType.FURNACE;
            break;
         case LECTERN:
            var10000 = MenuType.LECTERN;
            break;
         case ENCHANTING:
            var10000 = MenuType.ENCHANTMENT;
            break;
         case BLAST_FURNACE:
            var10000 = MenuType.BLAST_FURNACE;
            break;
         default:
            var10000 = MenuType.GENERIC_9X3;
         }

         newType = var10000;
      }

      return newType;
   }

   public void loadItems() {
      if (!this.config.contains("Content")) {
         this.defaultItems.forEach((id, menuItem) -> {
            this.writeItem(menuItem, "Content." + id);
         });
      }

      this.config.getSection("Content").forEach((sId) -> {
         MenuItem menuItem = this.readItem("Content." + sId);
         this.menu.addItem(menuItem);
      });
   }

   public void loadComments() {
      String[] var10000 = new String[25];
      String var10003 = "=".repeat(20);
      var10000[0] = var10003 + " [SECTION] SETTINGS " + "=".repeat(20);
      var10000[1] = "> [MenuType] : String | Represents the menu type. Allowed values: https://hub.spigotmc.org/javadocs/spigot/org/bukkit/inventory/MenuType.html";
      var10000[2] = "> [Title] : String | Sets menu title.";
      var10000[3] = "> [Auto_Refresh] : Integer | Defines menu refresh rate in seconds. Set 0 to disable.";
      var10000[4] = "> [PlaceholderAPI -> Enabled] : Boolean | When enabled, applies PlaceholderAPI placeholders for all items in the menu per player.";
      var10000[5] = " ";
      var10003 = "=".repeat(20);
      var10000[6] = var10003 + " [SECTION] CONTENT " + "=".repeat(20);
      var10000[7] = "You can freely edit items in this section as you wish (add, remove, modify items).";
      var10000[8] = "> [Item] : Section | Item to display.";
      var10000[9] = "    [*] Navigate to https://nightexpressdev.com/nightcore/configuration/item-formation/ for a list of available options.";
      var10000[10] = "> [Priority] : Integer | Item priority. Higher values will override other item(s) in the same slot(s).";
      var10000[11] = "> [Slots] : Int Array | Item slots, starts from 0. Split with commas.";
      var10000[12] = "    Slots: '0,4,9,10'";
      var10000[13] = "> [Type] : String | Defines item click action.";
      Stream var10004 = this.handlerMap.keySet().stream();
      var10000[14] = "    [*] Available types: [" + String.join(", ", var10004.map((str) -> {
         return "'" + str + "'";
      }).toList()) + "]";
      var10000[15] = "> [Click_Commands] : Section | Executes commands on click with PlaceholderAPI support.";
      var10000[16] = "    [*] Works only if [Type] is not set (null).";
      var10000[17] = "    [*] Available click types: [" + String.join(", ", Lists.getEnums(ClickKey.class)) + "]";
      var10000[18] = "    [*] Use prefix 'player:' to run command by a player.";
      var10000[19] = "    Click_Commands:";
      var10000[20] = "      " + ClickKey.LEFT.name() + ":";
      var10000[21] = "      - say Hello";
      var10000[22] = "      - give %player_name% diamond 1";
      var10000[23] = "      - player: warp shop";
      var10000[24] = "=".repeat(50);
      List<String> list = Lists.newList(var10000);
      this.config.setComments("Settings", list);
   }

   @NotNull
   protected MenuItem readItem(@NotNull String path) {
      NightItem item = this.config.getCosmeticItem(path + ".Item");
      int priority = this.config.getInt(path + ".Priority");
      int[] slots = this.config.getIntArray(path + ".Slots");
      String handlerName = this.config.getString(path + ".Type", "default");
      ItemHandler typedHandler = (ItemHandler)this.handlerMap.get(handlerName.toLowerCase());
      ItemHandler commandHandler;
      if (this.config.contains(path + ".Click_Commands")) {
         Map<ClickKey, List<String>> commandMap = new HashMap();
         Iterator var9 = this.config.getSection(path + ".Click_Commands").iterator();

         while(var9.hasNext()) {
            String sType = (String)var9.next();
            ClickKey clickType = (ClickKey)StringUtil.getEnum(sType, ClickKey.class).orElse((Object)null);
            if (clickType != null) {
               List<String> commands = this.config.getStringList(path + ".Click_Commands." + sType);
               if (!commands.isEmpty()) {
                  commandMap.put(clickType, commands);
               }
            }
         }

         commandHandler = ItemHandler.forClick((viewer, event) -> {
            List<String> commands = (List)commandMap.getOrDefault(ClickKey.from(event), Collections.emptyList());
            commands.forEach((command) -> {
               Players.dispatchCommand(viewer.getPlayer(), command);
            });
         });
      } else {
         commandHandler = null;
      }

      ItemHandler handler = typedHandler == null ? commandHandler : typedHandler;
      return new MenuItem(item, priority, slots, handler);
   }

   protected void writeItem(@NotNull MenuItem menuItem, @NotNull String path) {
      this.config.set(path + ".Priority", menuItem.getPriority());
      this.config.set(path + ".Item", menuItem.getItem());
      this.config.setIntArray(path + ".Slots", menuItem.getSlots());
      this.config.set(path + ".Type", menuItem.getHandler() == null ? "null" : menuItem.getHandler().getName());
   }
}
